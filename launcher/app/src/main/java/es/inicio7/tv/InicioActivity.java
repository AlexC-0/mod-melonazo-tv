package es.inicio7.tv;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.role.RoleManager;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.*;
import android.widget.Toast;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class InicioActivity extends Activity {
    private static final String[] FUENTES={"MOD - MELONAZO TV","Canales / TDT",
        "HDMI 1","HDMI 2","HDMI 3","AV","Vista rápida de Fuentes"};
        private static final String[] AJUSTES={"Ordenar aplicaciones","HDMI de Consola","Imagen","Sonido","Red",
        "Bluetooth","Ajustes generales","Ajustes avanzados","Vista rápida de Ajustes"};
    private static final String[] SISTEMA={"Administrar aplicaciones","Almacenamiento interno","Información del dispositivo",
        "Configuración del inicio y ayudas"};
    private static final String[] HDMI={"HDMI 1","HDMI 2","HDMI 3"};
    private int[] orden, borrador;
    private boolean moviendo, asignarDesdeConsola;
    private final Bitmap[] imagenes=new Bitmap[7];
    private final long[] versionesPaquete=new long[7];
    private boolean visible;
    private ThreadPoolExecutor iconos;
    private final Future<?>[] trabajos=new Future<?>[7];
    private final EstadoIcono[] estadoIconos=new EstadoIcono[7];
    private final boolean[] listos=new boolean[7];
    private final Handler entregas=new Handler(Looper.getMainLooper());
    private final Object entregasIconos=new Object();
    private int cargasIconos;
    private Tablero tablero;
    private Rutas rutas;
    private SharedPreferences preferencias;
    private int tarjeta, nivel, opcion, ultimaAccion=-1;
    private boolean tiempoRegistrado, paquetesRegistrados;
    private int focoSolicitudes, focoReintentos;
    private final Runnable focoPendiente=this::foco;
    private final AtajoPanel atajoPanel=new AtajoPanel();
    private final PulsacionLarga pulsacionLarga=new PulsacionLarga();
    private final BroadcastReceiver actualizador=new BroadcastReceiver() {
        @Override public void onReceive(Context ctx,Intent i) {
            if(i.getData()==null) return;
            String paquete=i.getData().getSchemeSpecificPart();
            for(int n=0;n<7;n++) if(Rutas.PAQUETES[n].equals(paquete)) cargar(n);
        }
    };
    private final BroadcastReceiver reloj=new BroadcastReceiver() {
        @Override public void onReceive(Context ctx,Intent i) { tablero.fecha(); }
    };
    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        preferencias=getSharedPreferences("vista",MODE_PRIVATE);
        if(preferencias.contains("rapidoInput")||preferencias.contains("rapidoSet"))
            preferencias.edit().remove("rapidoInput").remove("rapidoSet").apply();
        rutas=new Rutas(this);
        tablero=new Tablero(this);
        for(int i=0;i<estadoIconos.length;i++)estadoIconos[i]=new EstadoIcono();
        tablero.pistas=preferencias.getBoolean("pistas",true);
        tablero.atajosLocales=preferencias.getBoolean("atajosLocales",true);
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
        // Los cambios de paquetes se reciben también con el tablero oculto.
        IntentFilter f=new IntentFilter();
        f.addAction(Intent.ACTION_PACKAGE_ADDED); f.addAction(Intent.ACTION_PACKAGE_REMOVED);
        f.addAction(Intent.ACTION_PACKAGE_CHANGED); f.addAction(Intent.ACTION_PACKAGE_REPLACED);
        f.addDataScheme("package");
        registerReceiver(actualizador,f); paquetesRegistrados=true;
        iconos=new ThreadPoolExecutor(1,1,5,TimeUnit.SECONDS,new LinkedBlockingQueue<>());
        iconos.allowCoreThreadTimeOut(true);
        actualizarTarjetas();
        if(PanelRapidoActivity.avanzado(getIntent())){tarjeta=13;panel(4,0);}
        else if(Redireccion.PANEL.equals(getIntent().getAction())) panel(3,0);
        else if(estado!=null)restaurarVista(estado);
        else foco();
    }
    private void restaurarVista(Bundle estado){
        tarjeta=Math.max(0,Math.min(13,estado.getInt("tarjeta",tarjeta)));
        ultimaAccion=estado.getInt("ultimaAccion",-1);
        int n=estado.getInt("nivel",0),o=estado.getInt("opcion",0);
        int[] cantidades={14,AJUSTES.length,4,FUENTES.length,9,7,3,4,7};
        if(n<0||n>=cantidades.length||o<0||o>=cantidades[n]){panel(0,0);return;}
        asignarDesdeConsola=estado.getBoolean("asignarDesdeConsola",false);
        if(n==5){
            int[] copia=estado.getIntArray("borrador");
            if(copia!=null&&copia.length==7&&java.util.Arrays.equals(copia,Preferencias.orden(Preferencias.guardar(copia))))
                borrador=copia.clone();
            else borrador=orden.clone();
            moviendo=estado.getBoolean("moviendo",false);
        }
        panel(n,o);
    }
    @Override protected void onSaveInstanceState(Bundle estado){
        super.onSaveInstanceState(estado);
        estado.putInt("tarjeta",tarjeta);estado.putInt("nivel",nivel);estado.putInt("opcion",opcion);
        estado.putInt("ultimaAccion",ultimaAccion);estado.putBoolean("moviendo",moviendo);
        estado.putBoolean("asignarDesdeConsola",asignarDesdeConsola);
        if(borrador!=null)estado.putIntArray("borrador",borrador.clone());
    }
    @Override protected void onStart() {
        super.onStart();
        visible=true;
        DiagnosticoAvisos.vista(false,true);
        tablero.fecha();
        // TextClock gestiona el avance de los minutos; la fecha solo cambia con estos eventos.
        IntentFilter tiempo=new IntentFilter(Intent.ACTION_DATE_CHANGED);
        tiempo.addAction(Intent.ACTION_TIMEZONE_CHANGED); tiempo.addAction(Intent.ACTION_TIME_CHANGED);
        registerReceiver(reloj,tiempo); tiempoRegistrado=true;
        for(int i=0;i<7;i++) solicitarIcono(i);
    }
    @Override protected void onStop() {
        visible=false;
        DiagnosticoAvisos.vista(false,false);
        cancelarIconos();
        tablero.removeCallbacks(focoPendiente);
        if(tiempoRegistrado) { unregisterReceiver(reloj); tiempoRegistrado=false; }
        super.onStop();
    }
    @Override protected void onDestroy() {
        visible=false;
        DiagnosticoAvisos.vista(false,false);
        cancelarIconos();
        if(iconos!=null){iconos.shutdownNow();iconos=null;}
        if(paquetesRegistrados){unregisterReceiver(actualizador);paquetesRegistrados=false;}
        tablero.removeCallbacks(focoPendiente);
        super.onDestroy();
    }
    private void cancelarIconos(){
        for(int i=0;i<7;i++) {
            if(trabajos[i]==null)continue;
            estadoIconos[i].cancelar();
            trabajos[i].cancel(true);trabajos[i]=null;
        }
        entregas.removeCallbacksAndMessages(entregasIconos);
        if(iconos!=null)iconos.purge();
    }
    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i); setIntent(i);
        pulsacionLarga.cancelar();
        if(PanelRapidoActivity.avanzado(i)){tarjeta=13;panel(4,0);}
        else if(Redireccion.PANEL.equals(i.getAction())) panel(3,0);
        else if(nivel!=0) panel(0,0);
    }
    @Override protected void onResume() {
        super.onResume();
        Redireccion.regreso();
        if(nivel==2 || nivel==4 || nivel==8) panel(nivel,opcion);
        else solicitarFoco();
    }
    @Override public void onWindowFocusChanged(boolean tieneFoco) {
        super.onWindowFocusChanged(tieneFoco);
        DiagnosticoAvisos.foco(false,tieneFoco);
        if(tieneFoco){
            Redireccion.tableroVisible();
            if(tablero!=null){
                View destino=nivel==0?tablero.tarjetas[tarjeta]:tablero.panel.filas[opcion];
                if(!destino.hasFocus())solicitarFoco();
            }
        }else {pulsacionLarga.cancelar();Redireccion.tableroSinFoco();}
    }
    @Override protected void onPause() {
        atajoPanel.cancelar();pulsacionLarga.cancelar();
        tablero.removeCallbacks(focoPendiente);
        if(preferencias.getInt("ultima",-1)!=tarjeta || preferencias.getInt("ultimaAccion",-2)!=ultimaAccion ||
           !preferencias.getBoolean("cuadricula14",false))
            preferencias.edit().putInt("ultima",tarjeta).putInt("ultimaAccion",ultimaAccion).putBoolean("cuadricula14",true).apply();
        super.onPause();
    }
    private boolean foco() {
        if(isDestroyed() || isFinishing()) return false;
        View v=nivel==0 ? tablero.tarjetas[tarjeta] : tablero.panel.filas[opcion];
        if(v.hasFocus())return true;
        focoSolicitudes++;
        return v.requestFocus();
    }
    private void solicitarFoco(){
        tablero.removeCallbacks(focoPendiente);
        if(!foco() && visible){
            focoReintentos++;
            tablero.post(focoPendiente);
        }
    }
    private void elegir(int id) {
        if(nivel!=0) return;
        tarjeta=id; ultimaAccion=id;
        if(id==13) { panel(1,AJUSTES.length-1); return; }
        if(id==11) { panel(3,FUENTES.length-1); return; }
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
    private boolean titular() {return "propio".equals(inicioResuelto());}
    private String inicioResuelto(){
        try {
            Intent i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
            ResolveInfo r=getPackageManager().resolveActivity(i,PackageManager.MATCH_DEFAULT_ONLY);
            if(r==null||r.activityInfo==null)return "indeterminado";
            if(getPackageName().equals(r.activityInfo.packageName)&&InicioActivity.class.getName().equals(r.activityInfo.name))return "propio";
            if(FiltroEventos.GOOGLE.equals(r.activityInfo.packageName)&&FiltroEventos.PRINCIPAL.equals(r.activityInfo.name))return "google";
            return "indeterminado";
        } catch(RuntimeException e){return "indeterminado";}
    }
    private void panel(int pantalla,int indice) {
        pulsacionLarga.cancelar();nivel=pantalla; opcion=indice;
        // La tarjeta que abrió el panel conserva el foco.
        if(nivel==0 && tablero.panel.getVisibility()!=View.GONE) {
            // Entregar el foco a la tarjeta de origen antes de retirar la vista que lo conserva.
            tablero.tarjetas[tarjeta].setFocusable(true);
            foco();
            tablero.panel.setVisibility(View.GONE);
        }
        for(View t:tablero.tarjetas)if(t.isFocusable()!=(nivel==0))t.setFocusable(nivel==0);
        if(nivel==3) tablero.panel.mostrar("Fuentes","Inicio, televisión y entradas",FUENTES);
        if(nivel==4) tablero.panel.mostrar("Ajustes avanzados","Control del mando y recuperación",new String[]{
            "Pausar redirecciones",estadoServicio(0),estadoServicio(1),
            "Selector de fuentes de Xiaomi","Accesibilidad del televisor","Recuperar Google TV…","Más ajustes del sistema","Accesos rápidos del mando",
            "Diagnóstico de avisos · "+(DiagnosticoAvisos.activa(this)?"Activo":"Apagado")});
        if(nivel==8) tablero.panel.mostrar("Accesos rápidos","OK y Atrás mantenidos en el tablero",new String[]{"INPUT original","SET original","Vista rápida de Fuentes","Vista rápida de Ajustes","Volver a Ajustes avanzados","Accesibilidad del televisor","Atajos mantenidos · "+(tablero.atajosLocales?"Activos":"Apagados")});
        if(nivel==1) tablero.panel.mostrar("Ajustes","Televisor y preferencias",AJUSTES);
        if(nivel==5) mostrarOrden();
        if(nivel==6) tablero.panel.mostrar("HDMI de Consola","OK asigna el puerto sin cambiar la señal",HDMI);
        if(nivel==7) tablero.panel.mostrar("Más ajustes","Funciones y recuperación",SISTEMA);
        if(nivel==2){
            String inicio=inicioResuelto();
            boolean propio="propio".equals(inicio);
            boolean elegido="propio".equals(estadoRol());
            String detalle=propio?"Inicio resuelto por Android: MOD":
                "google".equals(inicio)?(elegido?"Google TV sigue siendo el Inicio efectivo":"Inicio resuelto por Android: Google TV"):
                "Inicio de Android sin confirmar";
            tablero.panel.mostrar("MOD - MELONAZO TV",detalle,new String[]{
                propio||elegido?"Revisar el Inicio actual":"Elegir MOD - MELONAZO TV como Inicio",
                "Selector de Inicio del sistema",
                tablero.pistas?"Ocultar ayudas del mando":"Mostrar ayudas del mando",
                "Ajustes avanzados"});
        }
        solicitarFoco();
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
    private void vistaRapida(int n){
        startActivity(new Intent(this,PanelRapidoActivity.class).setAction(n==0?PanelRapidoActivity.INPUT:PanelRapidoActivity.SET)
            .putExtra("evento",SystemClock.uptimeMillis()));
    }
    private void menuRapido(int n){
        if(n==0){
            Redireccion.original();
            if(!rutas.selectorNativo()){Redireccion.regreso();aviso("Selector de Xiaomi no disponible.");}
        }else if(n==1)rutas.dashboard();
        else if(n==2||n==3)vistaRapida(n-2);
        else if(n==4)panel(4,7);
        else if(n==5)accesibilidad();
        else if(n==6){
            tablero.atajosLocales=!tablero.atajosLocales;
            preferencias.edit().putBoolean("atajosLocales",tablero.atajosLocales).apply();
            tablero.invalidate();panel(8,6);
        }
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
                DiagnosticoAvisos.salida();return;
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
            boolean ok=Redireccion.pausar(this);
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
        else if(n==8){
            if(DiagnosticoAvisos.activa(this)){
                DiagnosticoAvisos.detener(this,"manual");panel(4,8);
            }else confirmar("Diagnóstico temporal de avisos",
                "Durante un máximo de 24 horas o 64 eventos se guardarán localmente solo los metadatos de ventanas y notificaciones de un conjunto limitado de paquetes mientras MOD esté visible. No se lee contenido. Puedes detenerlo aquí.",
                "Activar",()->{
                    if(!DiagnosticoAvisos.activar(this,RegistroAvisos.MAX_MINUTOS,-1,-1))
                        aviso("Servicio no disponible o registro anterior pendiente de consulta.");
                    panel(4,8);
                });
        }
        else if(n==5) {
            confirmar("Recuperar Google TV","Se pausarán las redirecciones y se abrirá Google TV. "+
                "Para volver a usarlo siempre, elige Google TV en el selector de Inicio del sistema.",
                "Pausar y abrir Google TV",()->{
                    if(Redireccion.pausar(this)) {panel(0,0);rutas.google();}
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
                startActivity(i.setClassName(r.activityInfo.packageName,r.activityInfo.name));DiagnosticoAvisos.salida();return;
            }
        } catch(RuntimeException ignored) {}
        aviso("Busca Aplicaciones predeterminadas en Ajustes.");
        rutas.ajustes(0);
    }
    private void pedirInicio() {
        if(disponible() && !"propio".equals(estadoRol())) {
            try {
                startActivityForResult(getSystemService(RoleManager.class)
                    .createRequestRoleIntent(RoleManager.ROLE_HOME),71);
                DiagnosticoAvisos.salida();return;
            } catch(RuntimeException ignored) {}
        }
        selector();
    }
    @Override protected void onActivityResult(int solicitud,int resultado,Intent datos) {
        super.onActivityResult(solicitud,resultado,datos);
        if(solicitud==71) {
            if(titular()) panel(0,0);
            else {panel(2,0);aviso("Android no ha confirmado MOD como Inicio efectivo.");}
        }
    }
    private void menu(int i) {
        opcion=i;
        if(nivel==3) {
            if(i==FUENTES.length-1){vistaRapida(0);return;}
            if(i==0)tarjeta=0;
            panel(0,0);
            if(i!=0)rutas.acceso(i==1?7:i+8);
        } else if(nivel==1) {
            if(i==0){borrador=orden.clone();moviendo=false;panel(5,0);}
            else if(i==1){asignarDesdeConsola=false;panel(6,Math.max(0,Preferencias.hdmi(preferencias.getString("hdmiConsola",null),Rutas.ENTRADAS)));}
            else if(i>=2&&i<=5)rutas.ajustes(i-1);
            else if(i==6)rutas.ajustes(0);
            else if(i==7)panel(4,0);
            else vistaRapida(1);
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
        if(e.getAction()==KeyEvent.ACTION_DOWN||e.getAction()==KeyEvent.ACTION_UP){
            boolean tableroConFoco=tablero!=null&&tablero.atajosLocales&&nivel==0&&hasWindowFocus()&&tablero.tarjetas[tarjeta].hasFocus();
            int gesto=pulsacionLarga.evento(e.getKeyCode(),e.getAction()==KeyEvent.ACTION_DOWN,
                e.getRepeatCount()!=0,e.isLongPress(),e.isCanceled(),tableroConFoco,tarjeta,
                e.getDownTime(),e.getEventTime(),Math.max(600,ViewConfiguration.getLongPressTimeout()));
            if(gesto!=PulsacionLarga.PASAR){
                if(gesto==PulsacionLarga.FUENTES||gesto==PulsacionLarga.AJUSTES)vistaRapida(gesto);
                else if(gesto==PulsacionLarga.OK_CORTO)tablero.tarjetas[tarjeta].performClick();
                else if(gesto==PulsacionLarga.ATRAS_CORTO)onBackPressed();
                return true;
            }
            int atajo=atajoPanel.evento(e.getKeyCode(),e.getAction()==KeyEvent.ACTION_DOWN,
                e.getRepeatCount()!=0,e.isCanceled(),hasWindowFocus());
            if(atajo>=0){vistaRapida(atajo);return true;}
            if(atajo==AtajoPanel.CONSUMIR)return true;
        }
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
        estadoIconos[i].invalidar();
        if(trabajos[i]!=null){trabajos[i].cancel(true);trabajos[i]=null;}
        if(iconos!=null)iconos.purge();
        solicitarIcono(i);
    }
    private void solicitarIcono(int i) {
        if(!visible||iconos==null||!estadoIconos[i].pendiente()||trabajos[i]!=null)return;
        final int v=estadoIconos[i].empezar();
        final Bitmap cache=imagenes[i];
        final long versionCache=versionesPaquete[i];
        cargasIconos++;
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
            entregas.postAtTime(()->{
                if(!isDestroyed() && visible && estadoIconos[i].completar(v,ok)) {
                    trabajos[i]=null;
                    listos[i]=ok; imagenes[i]=imagen; versionesPaquete[i]=sello;
                    for(int pos=0;pos<orden.length;pos++)
                        if(orden[pos]==i)tablero.tarjetas[pos].actualizar(imagen,ok);
                }
            },entregasIconos,SystemClock.uptimeMillis());
        });
    }

    // Canal de verificación de la actividad. Solo índices, foco y disponibilidad; sin datos de otras ventanas.
    @Override public void dump(String prefijo,FileDescriptor fd,PrintWriter out,String[] args) {
        if(tablero==null) return;
        int n=0;
        for(boolean ok:listos) if(ok) n++;
        View v=nivel==0?tablero.tarjetas[tarjeta]:tablero.panel.filas[opcion];
        int bytes=0;
        for(Bitmap b:imagenes)if(b!=null)bytes+=b.getAllocationByteCount();
        out.println(prefijo+"MELONAZOTV nivel="+nivel+" tarjeta="+tarjeta+" opcion="+opcion+
            " foco="+(hasWindowFocus()&&v.hasFocus()?1:0)+" apps="+n+" ultima="+ultimaAccion+
            " rol="+estadoRol()+
            " orden="+Preferencias.guardar(orden)+" hdmi="+Preferencias.hdmi(preferencias.getString("hdmiConsola",null),Rutas.ENTRADAS)+" desvioInicio="+(Redireccion.activa(this,0)?1:0)+" desvioFuentes="+(Redireccion.activa(this,1)?1:0)+
            " ultimoInicio="+Redireccion.resultado(0)+" aperturasInicio="+Redireccion.confirmados(0)+
            " rapidoInput=0 rapidoSet=0 rapidoVinculado=0 atajosLocales="+(tablero.atajosLocales?1:0)+" cargasIconos="+cargasIconos+" bytesIconos="+bytes+
            " homeResuelto="+inicioResuelto()+" panelActualizaciones="+tablero.panel.actualizaciones+" panelReusos="+tablero.panel.reusos+
            " focoSolicitudes="+focoSolicitudes+" focoReintentos="+focoReintentos);
    }
}
