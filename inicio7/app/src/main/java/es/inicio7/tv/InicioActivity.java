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

public final class InicioActivity extends Activity {
    private static final String[] FUENTES={"MOD ALEX TV","Canales / TDT",
        "HDMI 1","HDMI 2","HDMI 3","AV"};
        private static final String[] AJUSTES={"Ajustes del televisor","Bluetooth y accesorios","Aplicaciones",
        "Almacenamiento interno","Información del dispositivo","Configurar MOD ALEX TV","Ajustes avanzados"};
    private final ExecutorService iconos=Executors.newSingleThreadExecutor();
    private final int[] version=new int[7];
    private final boolean[] listos=new boolean[7];
    private Tablero tablero;
    private Rutas rutas;
    private SharedPreferences preferencias;
    private int tarjeta, nivel, opcion, ultimaAccion=-1;
    private boolean registrado, iniciado;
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
        tarjeta=Math.min(19,Math.max(0,preferencias.getInt("ultima",0)));
        ultimaAccion=preferencias.getInt("ultimaAccion",-1);
        for(int n=0;n<20;n++) {
            final int i=n;
            tablero.tarjetas[i].setOnClickListener(v->elegir(i));
            // El foco provisional de Android al cerrar el panel no cambia la última tarjeta.
        }
        for(int n=0;n<tablero.panel.filas.length;n++) {
            final int i=n;
            tablero.panel.filas[i].setOnClickListener(v->menu(i));
        }
        setContentView(tablero);
        if(Redireccion.PANEL.equals(getIntent().getAction())) panel(3,0);
        else foco();
        for(int i=0;i<7;i++) cargar(i);
    }
    @Override protected void onStart() {
        super.onStart();
        tablero.fecha();
        IntentFilter f=new IntentFilter();
        f.addAction(Intent.ACTION_PACKAGE_ADDED); f.addAction(Intent.ACTION_PACKAGE_REMOVED);
        f.addAction(Intent.ACTION_PACKAGE_CHANGED); f.addAction(Intent.ACTION_PACKAGE_REPLACED);
        f.addDataScheme("package");
        registerReceiver(actualizador,f);
        IntentFilter tiempo=new IntentFilter(Intent.ACTION_DATE_CHANGED);
        tiempo.addAction(Intent.ACTION_TIMEZONE_CHANGED); tiempo.addAction(Intent.ACTION_TIME_CHANGED);
        registerReceiver(actualizador,tiempo); registrado=true;
        if(iniciado) for(int i=0;i<7;i++) if(!listos[i]) cargar(i);
        iniciado=true;
    }
    @Override protected void onStop() {
        if(registrado) { unregisterReceiver(actualizador); registrado=false; }
        super.onStop();
    }
    @Override protected void onDestroy() { iconos.shutdownNow(); super.onDestroy(); }
    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i); setIntent(i);
        if(Redireccion.PANEL.equals(i.getAction())) panel(3,0);
        else if(nivel!=0) panel(0,0);
    }
    @Override protected void onResume() {
        super.onResume();
        Redireccion.regreso();
        if(nivel==2 || nivel==4) panel(nivel,opcion);
        tablero.post(this::foco);
    }
    @Override protected void onPause() {
        preferencias.edit().putInt("ultima",tarjeta).putInt("ultimaAccion",ultimaAccion).apply();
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
        if(id==19) { panel(1,0); return; }
        if(id==14) { panel(3,0); return; }
        if(id<7) {
            if(!rutas.app(id)) {
                cargar(id);
                aviso(Rutas.NOMBRES[id]+" no está disponible. Pulsa OK para reintentar.");
            }
        } else rutas.acceso(id);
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
        if(nivel==0 && previo!=0) tarjeta=previo==3?14:19;
        if(nivel==0) {
            // Entregar el foco a la tarjeta de origen antes de retirar la vista que lo conserva.
            tablero.tarjetas[tarjeta].setFocusable(true);
            tablero.tarjetas[tarjeta].requestFocus();
            tablero.panel.setVisibility(View.GONE);
        }
        for(View t:tablero.tarjetas) t.setFocusable(nivel==0);
        if(nivel==3) tablero.panel.mostrar("Fuentes","Inicio, televisión y entradas",FUENTES);
        if(nivel==4) tablero.panel.mostrar("Ajustes avanzados","Control del mando y recuperación",new String[]{
            "Pausar ambas redirecciones",estadoServicio(0),estadoServicio(1),
            "Selector de fuentes de Xiaomi","Accesibilidad del televisor","Recuperar Google TV…"});
        if(nivel==1) tablero.panel.mostrar("Ajustes","Televisor y preferencias",AJUSTES);
        if(nivel==2) tablero.panel.mostrar("MOD ALEX TV",titular()?"Inicio actual según Android: MOD ALEX TV":
            "El sistema gestiona el botón Inicio",new String[]{
                titular()?"Revisar el Inicio actual":"Elegir MOD ALEX TV como Inicio",
                "Selector de Inicio del sistema",
                tablero.pistas?"Ocultar ayudas del mando":"Mostrar ayudas del mando",
                "Ajustes avanzados"});
        foco(); tablero.post(this::foco);
    }
    private String estadoServicio(int n) {
        return (n==0?"Redirigir Inicio":"Redirigir Fuentes")+
            (Redireccion.activa(this,n)?"  ·  Activo":"  ·  Apagado");
    }
    private void accesibilidad() {
        try {
            Intent i=new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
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
            boolean ok=Redireccion.pausar(this);
            panel(4,0);
            aviso(ok?"Redirecciones en pausa":"Revisa los servicios en Accesibilidad.");
        } else if(n==1 || n==2) {
            int k=n-1;
            if(Redireccion.activa(this,k)) { accesibilidad(); return; }
            String tipo=k==0?"Inicio":"Fuentes";
            String efecto=k==0?
                "Al aparecer el Inicio de Google TV se abrirá MOD ALEX TV. Google TV seguirá instalado.":
                "Solo al aparecer el selector de Xiaomi se mostrará el panel propio. No cambia la señal.";
            confirmar("Redirigir "+tipo,efecto+" Detecta la actividad sin leer ventanas ni teclas. "+
                "Activa personalmente MOD ALEX TV · "+tipo+" en Accesibilidad. Para parar, elige Pausar en este panel.",
                "Aceptar y abrir ajustes",()->{Redireccion.aceptar(this,k);accesibilidad();});
        } else if(n==3) {
            Redireccion.original();
            if(!rutas.selectorNativo()) { Redireccion.regreso(); aviso("Selector de Xiaomi no disponible."); }
        } else if(n==4) accesibilidad();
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
            if(i==5) panel(2,0);
            else if(i==6) panel(4,0);
            else rutas.ajustes(i==0?0:i+3);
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
            else opcion=Navegacion.mover(nivel==1?Navegacion.AJUSTES:nivel==2?Navegacion.OPCIONES:Navegacion.FUENTES,opcion,d);
            foco();
        }
        return true;
    }
    @Override public void onBackPressed() {
        if(nivel==4) panel(1,6);
        else if(nivel==2) panel(1,5);
        else if(nivel==1 || nivel==3) panel(0,0);
        else if(titular() || Redireccion.activa(this,0) || Redireccion.activa(this,1)) { tarjeta=0; foco(); }
        else finish();
    }

    // Los recursos se descodifican a tamaño de tarjeta en un único hilo. Nada de red ni de almacenamiento.
    private void cargar(int i) {
        final int v=++version[i];
        iconos.execute(()->{
            Bitmap bitmap=null; boolean hay=false;
            try {
                PackageManager pm=getPackageManager();
                String pkg=Rutas.PAQUETES[i];
                Intent launch=pm.getLeanbackLaunchIntentForPackage(pkg);
                if(launch!=null && launch.getComponent()!=null && pkg.equals(launch.getComponent().getPackageName())) {
                    ActivityInfo info=pm.getActivityInfo(launch.getComponent(),0);
                    hay=info.enabled && info.applicationInfo.enabled && info.exported;
                    if(hay) {
                        Drawable d=null;
                        try { d=info.loadBanner(pm); } catch(RuntimeException ignored) {}
                        if(d==null) try { d=info.applicationInfo.loadBanner(pm); } catch(RuntimeException ignored) {}
                        boolean icono=d==null;
                        if(icono) d=info.loadIcon(pm);
                        if(d!=null) {
                            bitmap=Bitmap.createBitmap(320,180,Bitmap.Config.ARGB_8888);
                            Canvas lienzo=new Canvas(bitmap); lienzo.drawColor(0xff242e38);
                            int ancho=Math.max(1,d.getIntrinsicWidth()),alto=Math.max(1,d.getIntrinsicHeight());
                            float factor=icono?Math.min(126f/ancho,126f/alto):Math.min(320f/ancho,180f/alto);
                            int x=Math.round(ancho*factor/2),y=Math.round(alto*factor/2);
                            d.setBounds(160-x,90-y,160+x,90+y); d.draw(lienzo);
                        }
                    }
                }
            } catch (PackageManager.NameNotFoundException | RuntimeException e) { bitmap=null; }
            final Bitmap imagen=bitmap;
            final boolean ok=hay;
            runOnUiThread(()->{
                if(!isDestroyed() && version[i]==v) {
                    listos[i]=ok; tablero.tarjetas[i].actualizar(imagen,ok);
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
        out.println(prefijo+"MODALEXTV nivel="+nivel+" tarjeta="+tarjeta+" opcion="+opcion+
            " foco="+(hasWindowFocus()&&v.hasFocus()?1:0)+" apps="+n+" ultima="+ultimaAccion+
            " rol="+estadoRol()+
            " desvioInicio="+(Redireccion.activa(this,0)?1:0)+" desvioFuentes="+(Redireccion.activa(this,1)?1:0));
    }
}
