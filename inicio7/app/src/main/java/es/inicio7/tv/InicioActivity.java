package es.inicio7.tv;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.role.RoleManager;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.Toast;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class InicioActivity extends Activity {
    private static final String[] FUENTES={"MOD - MELONAZO TV","Canales / TDT",
        "HDMI 1","HDMI 2","HDMI 3","AV"};
        private static final String[] AJUSTES={"Ordenar aplicaciones","HDMI de Consola","Imagen","Sonido","Red",
        "Bluetooth","Ajustes generales","Ajustes avanzados"};
    private static final String[] SISTEMA={"Administrar aplicaciones","Almacenamiento interno","Información del dispositivo",
        "Configuración del inicio y ayudas"};
    private static final String[] HDMI={"HDMI 1","HDMI 2","HDMI 3"};
    private int[] orden, borrador;
    private boolean moviendo, asignarDesdeConsola;
    private final Bitmap[] imagenes=new Bitmap[7];
    private final long[] versionesPaquete=new long[7];
    private boolean visible;
    private ExecutorService iconos;
    private final Future<?>[] trabajos=new Future<?>[7];
    private final int[] version=new int[7];
    private final boolean[] listos=new boolean[7];
    private Tablero tablero;
    private Rutas rutas;
    private SharedPreferences preferencias;
    private int tarjeta, nivel, opcion, ultimaAccion=-1;
    private boolean registrado;
    private final BroadcastReceiver actualizador=new BroadcastReceiver() {
        @Override public void onReceive(Context ctx,Intent i) {
            if(i.getData()==null) { tablero.fecha(); return; }
            String paquete=i.getData().getSchemeSpecificPart();
            for(int n=0;n<7;n++) if(Rutas.PAQUETES[n].equals(paquete)) cargar(n);
        }
    };
    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        preferencias=getSharedPreferences("vista",MODE_PRIVATE);
        rutas=new Rutas(this);
        tablero=new Tablero(this);
        tablero.pistas=preferencias.getBoolean("pistas",true);
        orden=Preferencias.orden(preferencias.getString("ordenApps",null));
        int anterior=preferencias.getInt("ultima",0);
        tarjeta=preferencias.getBoolean("cuadricula14",false)?Math.max(0,Math.min(13,anterior)):Preferencias.migrarFoco(anterior);
        ultimaAccion=-1;
        for(int n=0;n<14;n++) {
            final int i=n;
            tablero.tarjetas[i].setOnClickListener(v->elegir(i));
            // El foco provisional de Android al cerrar el panel no cambia la última tarjeta.
        }
        for(int n=0;n<tablero.panel.filas.length;n++) {
            final int i=n;
            tablero.panel.filas[i].setOnClickListener(v->menu(i));
        }
        setContentView(tablero);
        actualizarTarjetas();
        if(PanelRapidoActivity.avanzado(getIntent())){tarjeta=13;panel(4,0);}
        else if(Redireccion.PANEL.equals(getIntent().getAction())) panel(3,0);
        else foco();
    }
    @Override protected void onStart() {
        super.onStart();
        visible=true;
        iconos=Executors.newSingleThreadExecutor();
        actualizarTarjetas();
        tablero.fecha();
        IntentFilter f=new IntentFilter();
        f.addAction(Intent.ACTION_PACKAGE_ADDED); f.addAction(Intent.ACTION_PACKAGE_REMOVED);
        f.addAction(Intent.ACTION_PACKAGE_CHANGED); f.addAction(Intent.ACTION_PACKAGE_REPLACED);
        f.addDataScheme("package");
        registerReceiver(actualizador,f);
        IntentFilter tiempo=new IntentFilter(Intent.ACTION_DATE_CHANGED);
        tiempo.addAction(Intent.ACTION_TIME_TICK);
        tiempo.addAction(Intent.ACTION_TIMEZONE_CHANGED); tiempo.addAction(Intent.ACTION_TIME_CHANGED);
        registerReceiver(actualizador,tiempo); registrado=true;
        for(int i=0;i<7;i++) cargar(i);
    }
    @Override protected void onStop() {
        visible=false;
        cancelarIconos();
        if(registrado) { unregisterReceiver(actualizador); registrado=false; }
        super.onStop();
    }
    @Override protected void onDestroy() { cancelarIconos(); super.onDestroy(); }
    private void cancelarIconos(){
        for(int i=0;i<7;i++){version[i]++;if(trabajos[i]!=null)trabajos[i].cancel(true);trabajos[i]=null;}
        if(iconos!=null){iconos.shutdownNow();iconos=null;}
    }
    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i); setIntent(i);
        if(PanelRapidoActivity.avanzado(i)){tarjeta=13;panel(4,0);}
        else if(Redireccion.PANEL.equals(i.getAction())) panel(3,0);
        else if(nivel!=0) panel(0,0);
    }
    @Override protected void onResume() {
        super.onResume();
        Redireccion.regreso();
        if(nivel==2 || nivel==4 || nivel==8) panel(nivel,opcion);
        tablero.post(this::foco);
    }
    @Override public void onWindowFocusChanged(boolean tieneFoco) {
        super.onWindowFocusChanged(tieneFoco);
        if(tieneFoco)Redireccion.tableroVisible();
    }
    @Override protected void onPause() {
        preferencias.edit().putInt("ultima",tarjeta).putInt("ultimaAccion",ultimaAccion).putBoolean("cuadricula14",true).apply();
        super.onPause();
    }
    private void foco() {
        if(isDestroyed() || isFinishing()) return;
        View v=nivel==0 ? tablero.tarjetas[tarjeta] : tablero.panel.filas[opcion];
        v.requestFocus();
    }
    private void elegir(int id) {
        if(nivel!=0) return;
        tarjeta=id; ultimaAccion=id;
        if(id==13) { panel(1,0); return; }
        if(id==11) { panel(3,0); return; }
        if(id==10) {
            int puerto=Preferencias.hdmi(preferencias.getString("hdmiConsola",null),Rutas.ENTRADAS);
            if(puerto<0) { asignarDesdeConsola=true; panel(6,0); }
            else rutas.acceso(10+puerto);
            return;
        }
        if(id<7) {
            int app=orden[id];
            if(!rutas.app(app)) {
                cargar(app);
                aviso(Rutas.NOMBRES[app]+" no está disponible. Pulsa OK para reintentar.");
            }
        } else rutas.acceso(id==12?15:id);
    }
    private void aviso(String msg) { Toast.makeText(this,msg,Toast.LENGTH_SHORT).show(); }
    private boolean disponible() {
        try {
            RoleManager r=getSystemService(RoleManager.class);
            return r!=null && r.isRoleAvailable(RoleManager.ROLE_HOME);
        } catch(RuntimeException e) { return false; }
    }
    private String estadoRol() {
        try {
            RoleManager r=getSystemService(RoleManager.class);
            if(r==null || !r.isRoleAvailable(RoleManager.ROLE_HOME)) return "ausente";
            return r.isRoleHeld(RoleManager.ROLE_HOME)?"propio":"disponible";
        } catch(RuntimeException e) {return "indeterminado";}
    }
    private boolean titular() {
        try {
            return disponible() && getSystemService(RoleManager.class).isRoleHeld(RoleManager.ROLE_HOME);
        } catch(RuntimeException e) { return false; }
    }
    private void panel(int pantalla,int indice) {
        int previo=nivel;
        nivel=pantalla; opcion=indice;
        // La tarjeta que abrió el panel conserva el foco.
        if(nivel==0) {
            // Entregar el foco a la tarjeta de origen antes de retirar la vista que lo conserva.
            tablero.tarjetas[tarjeta].setFocusable(true);
            tablero.tarjetas[tarjeta].requestFocus();
            tablero.panel.setVisibility(View.GONE);
        }
        for(View t:tablero.tarjetas) t.setFocusable(nivel==0);
        if(nivel==3) tablero.panel.mostrar("Fuentes","Inicio, televisión y entradas",FUENTES);
        if(nivel==4) tablero.panel.mostrar("Ajustes avanzados","Control del mando y recuperación",new String[]{
            "Pausar redirecciones y accesos rápidos",estadoServicio(0),estadoServicio(1),
            "Selector de fuentes de Xiaomi","Accesibilidad del televisor","Recuperar Google TV…","Más ajustes del sistema","Accesos rápidos del mando"});
        if(nivel==8) tablero.panel.mostrar("Accesos rápidos","Activa cada tecla solo si lo deseas",new String[]{estadoRapido(0),estadoRapido(1),"Vista rápida de Fuentes","Vista rápida de Ajustes","Restablecer INPUT y SET","Accesibilidad del televisor"});
        if(nivel==1) tablero.panel.mostrar("Ajustes","Televisor y preferencias",AJUSTES);
        if(nivel==5) mostrarOrden();
        if(nivel==6) tablero.panel.mostrar("HDMI de Consola","OK asigna el puerto sin cambiar la señal",HDMI);
        if(nivel==7) tablero.panel.mostrar("Más ajustes","Funciones y recuperación",SISTEMA);
        if(nivel==2) tablero.panel.mostrar("MOD - MELONAZO TV",titular()?"Inicio actual según Android: MOD - MELONAZO TV":
            "El sistema gestiona el botón Inicio",new String[]{
                titular()?"Revisar el Inicio actual":"Elegir MOD - MELONAZO TV como Inicio",
                "Selector de Inicio del sistema",
                tablero.pistas?"Ocultar ayudas del mando":"Mostrar ayudas del mando",
                "Ajustes avanzados"});
        foco(); tablero.post(this::foco);
    }
    private void actualizarTarjetas() {
        for(int i=0;i<7;i++){
            int app=orden[i];
            tablero.tarjetas[i].nombre(Rutas.NOMBRES[app]);
            tablero.tarjetas[i].actualizar(imagenes[app],listos[app]);
        }
    }
    private void mostrarOrden() {
        String[] nombres=new String[7];
        for(int i=0;i<7;i++) nombres[i]=(i+1)+". "+Rutas.NOMBRES[borrador[i]]+(moviendo&&i==opcion?"   ↑ ↓":"");
        tablero.panel.mostrar("Ordenar aplicaciones",moviendo?"Mueve con ↑ ↓ y guarda con OK":"OK para elegir · Atrás cancela",nombres);
    }
    private void seleccionarPuerto(int i) {
        if(i<0||i>2)return;
        preferencias.edit().putString("hdmiConsola",Rutas.ENTRADAS[i]).apply();
        aviso("Consola asignada a "+HDMI[i]);
        if(asignarDesdeConsola)panel(0,0);else panel(1,1);
    }
    private String estadoRapido(int n){
        return (n==0?"INPUT rápido":"SET rápido")+(AccesosRapidos.habilitado(this,n)?
            (AccesosRapidos.vinculado()?"  ·  Activo":"  ·  Pendiente de Accesibilidad"):"  ·  Original");
    }
    private void vistaRapida(int n){
        startActivity(new Intent(this,PanelRapidoActivity.class).setAction(n==0?PanelRapidoActivity.INPUT:PanelRapidoActivity.SET));
    }
    private void menuRapido(int n){
        if(n==0||n==1){
            if(AccesosRapidos.habilitado(this,n)){AccesosRapidos.activar(this,n,false);panel(8,n);return;}
            confirmar(n==0?"Activar INPUT rápido":"Activar SET rápido",
                "Android permite filtrar esta tecla mediante Accesibilidad. Las otras teclas conservan su función. "+
                "Si notas problemas de volumen o navegación, restablece ambos accesos en este menú.",
                "Activar",()->{AccesosRapidos.activar(this,n,true);panel(8,n);if(!AccesosRapidos.vinculado())accesibilidad();});
        } else if(n==2||n==3)vistaRapida(n-2);
        else if(n==4){AccesosRapidos.pausar(this);panel(8,0);}
        else accesibilidad();
    }
    private String estadoServicio(int n) {
        return (n==0?"Redirigir Inicio":"Redirigir Fuentes")+
            (Redireccion.activa(this,n)?"  ·  Activo":"  ·  Apagado");
    }
    private void accesibilidad() {
        try {
            Intent i=new Intent("android.settings.ACCESSIBILITY_TV_OEM_LINK").setPackage("com.android.tv.settings");
            ResolveInfo r=getPackageManager().resolveActivity(i,PackageManager.MATCH_DEFAULT_ONLY);
            if(r!=null && r.activityInfo!=null && r.activityInfo.exported &&
                "com.android.tv.settings".equals(r.activityInfo.packageName)) {
                startActivity(i.setClassName(r.activityInfo.packageName,r.activityInfo.name));
                return;
            }
        } catch(RuntimeException ignored) {}
        aviso("Busca Accesibilidad en los ajustes del televisor.");
        rutas.ajustes(0);
    }
    private void confirmar(String titulo,String detalle,String aceptar,Runnable accion) {
        AlertDialog d=new AlertDialog.Builder(this).setTitle(titulo).setMessage(detalle)
            .setNegativeButton("Cancelar",null)
            .setPositiveButton(aceptar,(dlg,btn)->accion.run()).create();
        d.setOnShowListener(x->d.getButton(AlertDialog.BUTTON_NEGATIVE).requestFocus());
        d.show();
    }
    private void avanzado(int n) {
        if(n==0) {
            boolean ok=AccesosRapidos.pausar(this);ok=Redireccion.pausar(this)&&ok;
            panel(4,0);
            aviso(ok?"Redirecciones en pausa":"Revisa los servicios en Accesibilidad.");
        } else if(n==1 || n==2) {
            int k=n-1;
            if(Redireccion.activa(this,k)) { accesibilidad(); return; }
            String tipo=k==0?"Inicio":"Fuentes";
            String efecto=k==0?
                "Al aparecer el Inicio de Google TV se abrirá MOD - MELONAZO TV. Google TV seguirá instalado.":
                "Solo al aparecer el selector de Xiaomi se mostrará el panel propio. No cambia la señal.";
            confirmar("Redirigir "+tipo,efecto+" Detecta la actividad sin leer ventanas ni teclas. "+
                "Activa personalmente MOD - MELONAZO TV · "+tipo+" en Accesibilidad. Para parar, elige Pausar en este panel.",
                "Aceptar y abrir ajustes",()->{Redireccion.aceptar(this,k);accesibilidad();});
        } else if(n==3) {
            Redireccion.original();
            if(!rutas.selectorNativo()) { Redireccion.regreso(); aviso("Selector de Xiaomi no disponible."); }
        } else if(n==4) accesibilidad();
        else if(n==6) panel(7,0);
        else if(n==7)panel(8,0);
        else if(n==5) {
            confirmar("Recuperar Google TV","Se pausarán las redirecciones y se abrirá Google TV. "+
                "Para volver a usarlo siempre, elige Google TV en el selector de Inicio del sistema.",
                "Pausar y abrir Google TV",()->{
                    boolean ok=AccesosRapidos.pausar(this);if(Redireccion.pausar(this)&&ok) {panel(0,0);rutas.google();}
                    else aviso("Antes, desactiva los dos servicios en Accesibilidad.");
                });
        }
    }
    private void selector() {
        try {
            Intent i=new Intent(Settings.ACTION_HOME_SETTINGS);
            ResolveInfo r=getPackageManager().resolveActivity(i,PackageManager.MATCH_DEFAULT_ONLY);
            if(r!=null && r.activityInfo!=null && r.activityInfo.exported &&
                ("com.google.android.permissioncontroller".equals(r.activityInfo.packageName) ||
                 "com.android.tv.settings".equals(r.activityInfo.packageName)) &&
                !r.activityInfo.name.endsWith("EmptyStubActivity")) {
                startActivity(i.setClassName(r.activityInfo.packageName,r.activityInfo.name)); return;
            }
        } catch(RuntimeException ignored) {}
        aviso("Busca Aplicaciones predeterminadas en Ajustes.");
        rutas.ajustes(0);
    }
    private void pedirInicio() {
        if(disponible() && !titular()) {
            try {
                startActivityForResult(getSystemService(RoleManager.class)
                    .createRequestRoleIntent(RoleManager.ROLE_HOME),71);
                return;
            } catch(RuntimeException ignored) {}
        }
        selector();
    }
    @Override protected void onActivityResult(int solicitud,int resultado,Intent datos) {
        super.onActivityResult(solicitud,resultado,datos);
        if(solicitud==71) {
            if(titular()) panel(0,0);
            else aviso("Sin cambio de Inicio confirmado. Puedes revisar el selector del sistema.");
        }
    }
    private void menu(int i) {
        opcion=i;
        if(nivel==3) {
            panel(0,0);
            if(i==0) { tarjeta=0; foco(); }
            else rutas.acceso(i==1?7:i+8);
        } else if(nivel==1) {
            if(i==0){borrador=orden.clone();moviendo=false;panel(5,0);}
            else if(i==1){asignarDesdeConsola=false;panel(6,Math.max(0,Preferencias.hdmi(preferencias.getString("hdmiConsola",null),Rutas.ENTRADAS)));}
            else if(i>=2&&i<=5)rutas.ajustes(i-1);
            else if(i==6)rutas.ajustes(0);
            else panel(4,0);
        } else if(nivel==5) {
            if(!moviendo){moviendo=true;mostrarOrden();foco();}
            else {
                orden=borrador.clone();preferencias.edit().putString("ordenApps",Preferencias.guardar(orden)).apply();
                moviendo=false;actualizarTarjetas();panel(1,0);
            }
        } else if(nivel==6) seleccionarPuerto(i);
        else if(nivel==7) {
            if(i<3)rutas.ajustes(i+5);else panel(2,0);
        } else if(nivel==2) {
            if(i==0) pedirInicio();
            if(i==1) selector();
            if(i==2) {
                tablero.pistas=!tablero.pistas;
                preferencias.edit().putBoolean("pistas",tablero.pistas).apply();
                tablero.invalidate(); panel(2,i);
            }
            if(i==3) panel(4,0);
        } else if(nivel==4) avanzado(i);
        else if(nivel==8) menuRapido(i);
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int d;
        switch(e.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_UP: d=Navegacion.ARRIBA; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: d=Navegacion.ABAJO; break;
            case KeyEvent.KEYCODE_DPAD_LEFT: d=Navegacion.IZQUIERDA; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: d=Navegacion.DERECHA; break;
            default: return super.dispatchKeyEvent(e);
        }
        if(e.getAction()==KeyEvent.ACTION_DOWN) {
            if(nivel==0) tarjeta=Navegacion.mover(Navegacion.INICIO,tarjeta,d);
            else {
                int anterior=opcion;
                if(d==Navegacion.ARRIBA)opcion=Math.max(0,opcion-1);
                if(d==Navegacion.ABAJO)opcion=Math.min(tablero.panel.cantidad-1,opcion+1);
                if(nivel==5 && moviendo && anterior!=opcion){
                    Preferencias.mover(borrador,anterior,opcion);mostrarOrden();
                }
            }
            foco();
        }
        return true;
    }
    @Override public void onBackPressed() {
        if(nivel==5){moviendo=false;borrador=null;panel(1,0);}
        else if(nivel==6){if(asignarDesdeConsola)panel(0,0);else panel(1,1);}
        else if(nivel==7)panel(4,6);
        else if(nivel==4) panel(1,7);
        else if(nivel==8)panel(4,7);
        else if(nivel==2) panel(7,3);
        else if(nivel==1 || nivel==3) panel(0,0);
        else if(titular() || Redireccion.activa(this,0) || Redireccion.activa(this,1)) { tarjeta=0; foco(); }
        else finish();
    }

    // Los recursos se descodifican a tamaño de tarjeta en un único hilo. Nada de red ni de almacenamiento.
    private void cargar(int i) {
        if(!visible||iconos==null)return;
        final int v=++version[i];
        if(trabajos[i]!=null)trabajos[i].cancel(true);
        final Bitmap cache=imagenes[i];
        final long versionCache=versionesPaquete[i];
        trabajos[i]=iconos.submit(()->{
            Bitmap bitmap=null; boolean hay=false; long actual=0;
            try {
                PackageManager pm=getPackageManager();
                String pkg=Rutas.PAQUETES[i];
                Intent launch=pm.getLeanbackLaunchIntentForPackage(pkg);
                if(launch!=null && launch.getComponent()!=null && pkg.equals(launch.getComponent().getPackageName())) {
                    ActivityInfo info=pm.getActivityInfo(launch.getComponent(),0);
                    hay=info.enabled && info.applicationInfo.enabled && info.exported;
                    if(hay) {
                        actual=pm.getPackageInfo(pkg,0).lastUpdateTime;
                        if(actual==versionCache && cache!=null)bitmap=cache;
                        if(bitmap==null){
                        Drawable d=null;
                        try { d=info.loadIcon(pm); } catch(RuntimeException ignored) {}
                        if(d==null) try {d=info.loadBanner(pm);} catch(RuntimeException ignored) {}
                        if(d!=null) {
                            bitmap=Bitmap.createBitmap(144,144,Bitmap.Config.ARGB_8888);
                            Canvas lienzo=new Canvas(bitmap);
                            int ancho=Math.max(1,d.getIntrinsicWidth()),alto=Math.max(1,d.getIntrinsicHeight());
                            float factor=Math.min(138f/ancho,138f/alto);
                            int x=Math.round(ancho*factor/2),y=Math.round(alto*factor/2);
                            d.setBounds(72-x,72-y,72+x,72+y); d.draw(lienzo);
                        }
                        }
                    }
                }
            } catch (PackageManager.NameNotFoundException | RuntimeException e) { bitmap=null; }
            final long sello=actual;
            final Bitmap imagen=bitmap;
            final boolean ok=hay;
            if(Thread.currentThread().isInterrupted())return;
            runOnUiThread(()->{
                if(!isDestroyed() && visible && version[i]==v) {
                    listos[i]=ok; imagenes[i]=imagen; versionesPaquete[i]=sello;
                    if(visible) actualizarTarjetas();
                }
            });
        });
    }

    // Canal de verificación de la actividad. Solo índices, foco y disponibilidad; sin datos de otras ventanas.
    @Override public void dump(String prefijo,FileDescriptor fd,PrintWriter out,String[] args) {
        if(tablero==null) return;
        int n=0;
        for(boolean ok:listos) if(ok) n++;
        View v=nivel==0?tablero.tarjetas[tarjeta]:tablero.panel.filas[opcion];
        out.println(prefijo+"MELONAZOTV nivel="+nivel+" tarjeta="+tarjeta+" opcion="+opcion+
            " foco="+(hasWindowFocus()&&v.hasFocus()?1:0)+" apps="+n+" ultima="+ultimaAccion+
            " rol="+estadoRol()+
            " orden="+Preferencias.guardar(orden)+" hdmi="+Preferencias.hdmi(preferencias.getString("hdmiConsola",null),Rutas.ENTRADAS)+" desvioInicio="+(Redireccion.activa(this,0)?1:0)+" desvioFuentes="+(Redireccion.activa(this,1)?1:0)+
            " ultimoInicio="+Redireccion.resultado(0)+" aperturasInicio="+Redireccion.confirmados(0)+
            " rapidoInput="+(AccesosRapidos.habilitado(this,0)?1:0)+" rapidoSet="+(AccesosRapidos.habilitado(this,1)?1:0)+" rapidoVinculado="+(AccesosRapidos.vinculado()?1:0));
    }
}
