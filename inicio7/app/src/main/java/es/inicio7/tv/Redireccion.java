package es.inicio7.tv;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;

public abstract class Redireccion extends AccessibilityService {
    public static final class Inicio extends Redireccion {}
    public static final class Fuentes extends Redireccion {}
    static final String PANEL="es.inicio7.tv.MOSTRAR_FUENTES";
    private static final Redireccion[] activas=new Redireccion[2];
    private static boolean reserva=false;
    private static long proteccion;
    private final FiltroEventos filtro=new FiltroEventos();
    private int indice(){return this instanceof Fuentes?1:0;}
    private static String clave(int n){return n==1?"permisoFuentes":"permisoInicio";}
    static void aceptar(Context c,int n) {
        c.getSharedPreferences("vista",MODE_PRIVATE).edit().putBoolean(clave(n),true).apply();
    }
    static boolean permitida(Context c,int n) {
        return c.getSharedPreferences("vista",MODE_PRIVATE).getBoolean(clave(n),false);
    }
    static boolean activa(Context c,int n) {return activas[n]!=null && permitida(c,n);}
    static void original() {reserva=true;}
    static void regreso(){
        if(reserva){reserva=false;proteccion=SystemClock.uptimeMillis()+1500;}
    }
    static boolean pausar(Context c) {
        boolean ok=c.getSharedPreferences("vista",MODE_PRIVATE).edit()
            .putBoolean(clave(0),false).putBoolean(clave(1),false).commit();
        reserva=false;
        for(Redireccion servicio:activas) if(servicio!=null) {
            try {servicio.disableSelf();} catch(RuntimeException ignored) {ok=false;}
        }
        return ok;
    }
    @Override protected void onServiceConnected(){activas[indice()]=this;}
    @Override public boolean onUnbind(Intent intent){
        if(activas[indice()]==this)activas[indice()]=null;
        return super.onUnbind(intent);
    }
    @Override public void onDestroy(){
        if(activas[indice()]==this)activas[indice()]=null;
        super.onDestroy();
    }
    @Override public void onInterrupt() {}
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        int n=indice();
        if(e==null || e.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
           !activa(this,n) || e.getPackageName()==null || e.getClassName()==null) return;
        try {
            long reloj=SystemClock.uptimeMillis();
            boolean bloqueada=reserva || reloj<proteccion ||
                !getSystemService(PowerManager.class).isInteractive() ||
                getSystemService(KeyguardManager.class).isKeyguardLocked() ||
                getSystemService(AudioManager.class).isMusicActive();
            if(!filtro.acepta(n==1,e.getPackageName().toString(),e.getClassName().toString(),
                e.getContentChangeTypes(),e.getEventTime(),reloj,true,bloqueada))return;
            proteccion=reloj+1700;
            Intent i=new Intent(this,InicioActivity.class).setAction(n==1?PANEL:Intent.ACTION_MAIN)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        } catch(RuntimeException ignorado) { /* Conservar la pantalla del fabricante. */ }
    }
}
