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
    private static long proteccionFuentes;
    private static final String[] resultado={"SIN_EVENTO","SIN_EVENTO"};
    private static final int[] confirmados={0,0};
    static String resultado(int i){return resultado[i];}
    static int confirmados(int i){return confirmados[i];}
    static void tableroVisible(){
        for(Redireccion servicio:activas)if(servicio!=null)servicio.filtro.visible();
    }
    static void tableroSinFoco(){
        Redireccion inicio=activas[0];
        if(inicio!=null&&activa(inicio,0))inicio.filtro.perdido(SystemClock.uptimeMillis());
    }
    static void salidaConfirmada(){
        Redireccion inicio=activas[0];
        if(inicio!=null && activa(inicio,0))inicio.filtro.salida(SystemClock.uptimeMillis());
    }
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
        if(reserva){reserva=false;proteccionFuentes=SystemClock.uptimeMillis()+1500;}
    }
    static boolean pausar(Context c) {
        boolean ok=c.getSharedPreferences("vista",MODE_PRIVATE).edit()
            .putBoolean(clave(0),false).putBoolean(clave(1),false)
            .remove("rapidoInput").remove("rapidoSet").commit();
        reserva=false;
        for(Redireccion servicio:activas) if(servicio!=null) {
            try {servicio.disableSelf();} catch(RuntimeException ignored) {ok=false;}
        }
        return ok;
    }
    @Override protected void onServiceConnected(){activas[indice()]=this; resultado[indice()]="CONECTADO";}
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
        if(!filtro.exacto(n==1,e.getPackageName().toString(),e.getClassName().toString()))return;
        try {
            long reloj=SystemClock.uptimeMillis();
            // La reserva del selector nativo pertenece únicamente a Fuentes.
            if(n==1 && (reserva || reloj<proteccionFuentes)){resultado[n]="RESERVA";return;}
            if(!getSystemService(PowerManager.class).isInteractive()){resultado[n]="REPOSO";return;}
            if(getSystemService(KeyguardManager.class).isKeyguardLocked()){resultado[n]="BLOQUEADA";return;}
            if(getSystemService(AudioManager.class).isMusicActive()){resultado[n]="AUDIO";return;}
            String decision=filtro.decidir(n==1,e.getPackageName().toString(),e.getClassName().toString(),
                e.getContentChangeTypes(),e.getEventTime(),reloj,true,false);
            resultado[n]=decision;
            boolean repetir="REINTENTO".equals(decision);
            if(!"ACEPTADO".equals(decision)&&!repetir)return;
            Intent i=new Intent(this,InicioActivity.class).setAction(n==1?PANEL:Intent.ACTION_MAIN)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
            filtro.solicitado(reloj,e.getEventTime(),repetir);
            resultado[n]=repetir?"REINTENTO_SOLICITADO":"SOLICITADO";
            confirmados[n]++;
        } catch(RuntimeException ignorado) {resultado[n]="ERROR_APERTURA";}
    }
}
