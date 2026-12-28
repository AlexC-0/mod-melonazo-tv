package es.inicio7.tv;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

public final class AccesosRapidos extends AccessibilityService {
    private static AccesosRapidos conectado;
    private static final String[] CLAVES={"rapidoInput","rapidoSet"};
    private final FiltroTeclas filtro=new FiltroTeclas();
    static boolean habilitado(Context c,int i){return c.getSharedPreferences("vista",MODE_PRIVATE).getBoolean(CLAVES[i],false);}
    static boolean vinculado(){return conectado!=null;}
    static void activar(Context c,int i,boolean valor){
        c.getSharedPreferences("vista",MODE_PRIVATE).edit().putBoolean(CLAVES[i],valor).apply();
        if(conectado!=null)conectado.sincronizar();
    }
    static boolean pausar(Context c) {
        boolean ok=c.getSharedPreferences("vista",MODE_PRIVATE).edit().putBoolean(CLAVES[0],false).putBoolean(CLAVES[1],false).commit();
        if(conectado!=null)try{conectado.sincronizar();conectado.disableSelf();}catch(RuntimeException e){ok=false;}
        return ok;
    }
    private void sincronizar(){
        AccessibilityServiceInfo info=getServiceInfo();
        if(info==null)return;
        // La capacidad está declarada, pero el sistema solo entrega teclas tras una opción local explícita.
        if(habilitado(this,0)||habilitado(this,1))info.flags|=AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        else info.flags&=~AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        setServiceInfo(info);
    }
    @Override protected void onServiceConnected(){conectado=this;sincronizar();}
    @Override public boolean onUnbind(Intent i){if(conectado==this)conectado=null;return super.onUnbind(i);}
    @Override public void onDestroy(){if(conectado==this)conectado=null;super.onDestroy();}
    @Override public void onAccessibilityEvent(AccessibilityEvent e){}
    @Override public void onInterrupt(){}
    @Override protected boolean onKeyEvent(KeyEvent e){
        int codigo=e.getKeyCode(),i=FiltroTeclas.indice(codigo);
        if(i<0)return false;
        try{
            boolean interactiva=getSystemService(PowerManager.class).isInteractive() &&
                !getSystemService(KeyguardManager.class).isKeyguardLocked();
            if(!filtro.consume(codigo,e.getAction(),e.getRepeatCount(),habilitado(this,i),interactiva))return false;
            if(e.getAction()==KeyEvent.ACTION_DOWN && e.getRepeatCount()==0) {
                Intent panel=new Intent(this,PanelRapidoActivity.class).setAction(i==0?PanelRapidoActivity.INPUT:PanelRapidoActivity.SET)
                    .putExtra("evento",e.getEventTime()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(panel);
            }
            return true;
        }catch(RuntimeException ignorado){filtro.fallo(codigo);return false;}
    }
}
