package es.inicio7.tv;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import java.util.LinkedHashSet;
import java.util.Arrays;
import android.content.Intent;
import android.media.AudioManager;
import android.hardware.display.DisplayManager;
import android.view.Display;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import android.os.PowerManager;
import android.os.Handler;
import android.os.Looper;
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
        for(Redireccion servicio:activas)if(servicio!=null){servicio.cancelarTransicion();servicio.filtro.visible();servicio.ultimoFoco=SystemClock.uptimeMillis();}
    }
    static void tableroSinFoco(){
        Redireccion inicio=activas[0];
        if(inicio!=null&&activa(inicio,0))inicio.filtro.perdido(SystemClock.uptimeMillis());
    }
    static void salidaConfirmada(){
        Redireccion inicio=activas[0];
        if(inicio!=null && activa(inicio,0)){inicio.cancelarTransicion();inicio.filtro.salida(SystemClock.uptimeMillis());}
    }
    private final FiltroEventos filtro=new FiltroEventos();
    private final TransicionInicio transicion=new TransicionInicio();
    private final Handler plazoInicio=new Handler(Looper.getMainLooper());
    private final Runnable aperturaPendiente=this::completarTransicion;
    private boolean filtroTransicion, energiaRegistrada, pantallaActiva=true;
    private long vinculado=-1,ultimoEncendido=-1,ultimoApagado=-1,ultimoHome=-1,homeRecibido=-1,ultimaPeticion=-1,ultimoFoco=-1;
    private int eventosHome;
    private final BroadcastReceiver energia=new BroadcastReceiver(){
        @Override public void onReceive(Context c,Intent i){
            if(activas[indice()]!=Redireccion.this)return;
            if(Intent.ACTION_SCREEN_OFF.equals(i.getAction())){
                ultimoApagado=SystemClock.uptimeMillis();pantallaActiva=false;cancelarTransicion();filtro.reiniciar(ultimoApagado);
                actualizarDiagnostico();
                resultado[indice()]="REPOSO";
            }
            // El encendido no abre una actividad por s? mismo. Se exige un nuevo HOME exacto.
            if(Intent.ACTION_SCREEN_ON.equals(i.getAction())){
                ultimoEncendido=SystemClock.uptimeMillis();pantallaActiva=true;actualizarDiagnostico();
                if(!transicion.pendiente())resultado[indice()]="PANTALLA_ACTIVA";
            }
        }
    };
    private static String[] paquetesTransicion(boolean ampliar){
        LinkedHashSet<String> nombres=new LinkedHashSet<>();
        if(ampliar)nombres.addAll(Arrays.asList(RegistroAvisos.paquetes()));
        nombres.add(FiltroEventos.GOOGLE);
        nombres.add("es.inicio7.tv");
        nombres.addAll(Arrays.asList(Rutas.PAQUETES));
        nombres.addAll(Arrays.asList("com.android.tv.settings","com.android.systemui","android",
            "com.mitv.livetv","com.xiaomi.mitv.mediaexplorer","com.google.android.apps.tv.dreamx",
            "com.google.android.permissioncontroller","com.google.android.tungsten.setupwraith"));
        return nombres.toArray(new String[0]);
    }
    private void cancelarTransicion(){
        if(!transicion.pendiente()&&!filtroTransicion)return;
        transicion.cancelar();plazoInicio.removeCallbacks(aperturaPendiente);
        actualizarDiagnostico();
    }
    private boolean interactiva(){return getSystemService(PowerManager.class).isInteractive();}
    private boolean pantallaEncendida(){
        DisplayManager manager=getSystemService(DisplayManager.class);
        Display pantalla=manager==null?null:manager.getDisplay(Display.DEFAULT_DISPLAY);
        return pantalla!=null&&pantalla.getState()==Display.STATE_ON;
    }
    private boolean comprobarEntorno(boolean admitirEspera){
        int n=indice();
        if(activas[n]!=this||!activa(this,n))return false;
        if(!interactiva()&&(!admitirEspera||!pantallaEncendida())){resultado[n]="REPOSO";return false;}
        if(getSystemService(KeyguardManager.class).isKeyguardLocked()){resultado[n]="BLOQUEADA";return false;}
        if(getSystemService(AudioManager.class).isMusicActive()){resultado[n]="AUDIO";return false;}
        return true;
    }
    private void solicitar(long ahora,long instante,boolean repetir){
        int n=indice();
        Intent i=new Intent(this,InicioActivity.class).setAction(n==1?PANEL:Intent.ACTION_MAIN)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
        filtro.solicitado(ahora,instante,repetir);ultimaPeticion=ahora;
        resultado[n]=repetir?"REINTENTO_SOLICITADO":"SOLICITADO";
        confirmados[n]++;
    }
    private void completarTransicion(){
        try{
            long ahora=SystemClock.uptimeMillis();
            if(!transicion.pendiente())return;
            if(transicion.espera(ahora)>0){plazoInicio.postDelayed(aperturaPendiente,transicion.espera(ahora));return;}
            if(!comprobarEntorno(true)){cancelarTransicion();return;}
            if(!interactiva()){
                if(transicion.aplazarPantalla(ahora)){
                    resultado[0]="ESPERA_PANTALLA";
                    plazoInicio.postDelayed(aperturaPendiente,transicion.espera(ahora));
                }else{resultado[0]="REPOSO";actualizarDiagnostico();}
                return;
            }
            long instante=transicion.tomar(ahora);
            actualizarDiagnostico();
            if(instante<0){
                if(transicion.pendiente())plazoInicio.postDelayed(aperturaPendiente,transicion.espera(ahora));
                return;
            }
            if(!comprobarEntorno(false))return;
            String decision=filtro.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,instante,ahora,true,false);
            resultado[0]=decision;
            if("ACEPTADO".equals(decision)||"REINTENTO".equals(decision))
                solicitar(ahora,instante,"REINTENTO".equals(decision));
        }catch(RuntimeException ignored){
            transicion.cancelar();plazoInicio.removeCallbacks(aperturaPendiente);
            try{actualizarDiagnostico();}catch(RuntimeException falloIgnorado){}
            if(activas[0]==this)resultado[0]="ERROR_APERTURA";
        }
    }
    private final Handler plazoDiagnostico=new Handler(Looper.getMainLooper());
    private boolean filtroAmpliado,falloConfiguracion;
    private long vencimientoProgramado=-1;
    private final Runnable caducidad=()->{vencimientoProgramado=-1;actualizarDiagnostico();};
    static void sincronizarDiagnostico(){
        Redireccion inicio=activas[0];
        if(inicio!=null)inicio.actualizarDiagnostico();
    }
    static boolean diagnosticoAmpliado(){
        Redireccion inicio=activas[0];
        if(inicio==null)return false;
        try{
            AccessibilityServiceInfo info=inicio.getServiceInfo();
            return info==null||(info.eventTypes&AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED)!=0;
        }catch(RuntimeException e){return inicio.filtroAmpliado||inicio.falloConfiguracion;}
    }
    private void configurarDiagnostico(boolean ampliar){
        AccessibilityServiceInfo info=getServiceInfo();
        if(info==null)throw new IllegalStateException("Configuracion no disponible");
        info.eventTypes=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED|
            (ampliar?AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED:0);
        boolean enTransicion=transicion.pendiente();
        info.packageNames=enTransicion?paquetesTransicion(ampliar):
            ampliar?RegistroAvisos.paquetes():new String[]{FiltroEventos.GOOGLE};
        setServiceInfo(info);
        filtroAmpliado=ampliar;filtroTransicion=enTransicion;falloConfiguracion=false;
    }
    private void actualizarDiagnostico(){
        if(indice()!=0||activas[0]!=this)return;
        long restante=permitida(this,0)?DiagnosticoAvisos.restante(this):0;
        boolean ampliar=restante>0&&pantallaActiva&&DiagnosticoAvisos.visible();
        if(ampliar!=filtroAmpliado||filtroTransicion!=transicion.pendiente()||falloConfiguracion){
            try{configurarDiagnostico(ampliar);}
            catch(RuntimeException e){
                transicion.cancelar();plazoInicio.removeCallbacks(aperturaPendiente);
                DiagnosticoAvisos.detenerSinSincronizar(this,"configuracion");
                restante=0;
                try{configurarDiagnostico(false);}
                catch(RuntimeException ignored){filtroAmpliado=false;falloConfiguracion=true;}
            }
        }
        long fin=SystemClock.elapsedRealtime()+restante;
        if(restante<=0){
            plazoDiagnostico.removeCallbacks(caducidad);vencimientoProgramado=-1;
        }else if(vencimientoProgramado<0||Math.abs(fin-vencimientoProgramado)>1000){
            plazoDiagnostico.removeCallbacks(caducidad);vencimientoProgramado=fin;
            plazoDiagnostico.postDelayed(caducidad,Math.max(1,restante));
        }
    }
    private void limpiarDiagnostico(boolean actual){
        if(indice()!=0)return;
        plazoDiagnostico.removeCallbacks(caducidad);vencimientoProgramado=-1;
        transicion.cancelar();plazoInicio.removeCallbacks(aperturaPendiente);
        filtroTransicion=false;filtroAmpliado=false;
        if(energiaRegistrada){unregisterReceiver(energia);energiaRegistrada=false;}
        if(actual)DiagnosticoAvisos.detenerSinSincronizar(this,"servicio");
    }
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
        DiagnosticoAvisos.detener(c,"servicio");
        for(Redireccion servicio:activas) if(servicio!=null) {
            try {servicio.disableSelf();} catch(RuntimeException ignored) {ok=false;}
        }
        return ok;
    }
    @Override protected void onServiceConnected(){
        activas[indice()]=this;resultado[indice()]="CONECTADO";
        vinculado=SystemClock.uptimeMillis();ultimoEncendido=ultimoApagado=ultimoHome=homeRecibido=ultimaPeticion=ultimoFoco=-1;eventosHome=0;
        filtro.reiniciar(-1);transicion.cancelar();plazoInicio.removeCallbacks(aperturaPendiente);
        if(indice()==0){
            pantallaActiva=getSystemService(PowerManager.class).isInteractive();
            if(!energiaRegistrada){
                IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_OFF);f.addAction(Intent.ACTION_SCREEN_ON);
                registerReceiver(energia,f);energiaRegistrada=true;
            }
            // Restaurar la configuración efectiva aunque el sistema conserve la de una vinculación anterior.
            falloConfiguracion=true;actualizarDiagnostico();
        }
    }
    private void desvincular(){
        boolean actual=activas[indice()]==this;
        limpiarDiagnostico(actual);
        if(actual)activas[indice()]=null;
    }
    @Override public boolean onUnbind(Intent intent){desvincular();return super.onUnbind(intent);}
    @Override public void onDestroy(){desvincular();super.onDestroy();}
    @Override public void onInterrupt() {cancelarTransicion();}
    private String cronologia(){
        return "MOD_REDIRECCION tipo="+indice()+" vinculadoMs="+vinculado+" pantallaOnMs="+ultimoEncendido+
            " pantallaOffMs="+ultimoApagado+" homeEventoMs="+ultimoHome+" homeRecibidoMs="+homeRecibido+
            " solicitudMs="+ultimaPeticion+" focoMs="+ultimoFoco+" eventosHome="+eventosHome+" estado="+resultado[indice()];
    }
    @Override protected void dump(FileDescriptor fd,PrintWriter out,String[] args){out.println(cronologia());}
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        int n=indice();
        if(activas[n]!=this)return;
        if(n==0&&filtroAmpliado&&activa(this,0)){
            try{DiagnosticoAvisos.evento(this,e);}
            catch(RuntimeException eDiagnostico){DiagnosticoAvisos.detener(this,"almacenamiento");}
        }
        if(e==null || e.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || !activa(this,n))return;
        String pkg=e.getPackageName()==null?"":e.getPackageName().toString();
        String clase=e.getClassName()==null?"":e.getClassName().toString();
        if(!filtro.exacto(n==1,pkg,clase)){
            // Durante la transición se verifican solo paquetes conocidos, sin registrar su contenido.
            if(n==0&&transicion.cancelarPor(e.getEventTime())){
                plazoInicio.removeCallbacks(aperturaPendiente);actualizarDiagnostico();
                resultado[n]="TRANSICION_CANCELADA";
            }
            return;
        }
        try {
            long reloj=SystemClock.uptimeMillis();
            if(n==0){ultimoHome=e.getEventTime();homeRecibido=reloj;eventosHome++;}
            // La reserva del selector nativo pertenece únicamente a Fuentes.
            if(n==1 && (reserva || reloj<proteccionFuentes)){resultado[n]="RESERVA";return;}
            if(!comprobarEntorno(n==0)){cancelarTransicion();return;}
            String decision=filtro.decidir(n==1,pkg,clase,e.getContentChangeTypes(),e.getEventTime(),reloj,true,false);
            resultado[n]=decision;
            boolean repetir="REINTENTO".equals(decision);
            if(!"ACEPTADO".equals(decision)&&!repetir)return;
            if(n==0&&!repetir){
                if(transicion.ofrecer(e.getEventTime(),reloj)){
                    resultado[n]="ESTABILIZANDO";actualizarDiagnostico();
                    plazoInicio.removeCallbacks(aperturaPendiente);
                    if(transicion.pendiente())plazoInicio.postDelayed(aperturaPendiente,transicion.espera(reloj));
                }
                return;
            }
            if(comprobarEntorno(false))solicitar(reloj,e.getEventTime(),repetir);
        } catch(RuntimeException ignorado) {
            transicion.cancelar();plazoInicio.removeCallbacks(aperturaPendiente);
            try{actualizarDiagnostico();}catch(RuntimeException falloIgnorado){}
            resultado[n]="ERROR_APERTURA";
        }
    }
}
