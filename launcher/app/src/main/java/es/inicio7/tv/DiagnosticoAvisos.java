package es.inicio7.tv;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;

/** Registro privado, sin texto, contenido de ventanas, red ni sondeos. */
final class DiagnosticoAvisos {
    private static final String ARCHIVO="diagnostico_avisos", CLAVE="registro";
    private static RegistroAvisos.Sesion sesion;
    private static SharedPreferences almacen;
    private static boolean invalido,modVisible,modFoco,panelVisible,panelFoco,salidaVoluntaria;
    private static long escrituras;
    private static int arranque=-1;
    private DiagnosticoAvisos(){}
    private static long ahora(){return System.currentTimeMillis();}
    private static long mono(){return SystemClock.elapsedRealtime();}
    private static void cargar(Context c){
        if(almacen!=null)return;
        Context app=c.getApplicationContext();
        almacen=app.getSharedPreferences(ARCHIVO,Context.MODE_PRIVATE);
        try{arranque=Settings.Global.getInt(app.getContentResolver(),Settings.Global.BOOT_COUNT,-1);}
        catch(RuntimeException ignored){arranque=-1;}
        try{
            String raw=almacen.getString(CLAVE,null);
            if(raw==null)return;
            if(raw.getBytes(StandardCharsets.UTF_8).length>RegistroAvisos.MAX_BYTES)throw new JSONException("Tamano");
            JSONObject j=new JSONObject(raw);
            if(j.getInt("version")!=1)throw new JSONException("Version");
            RegistroAvisos.Sesion s=new RegistroAvisos.Sesion(j.getLong("inicio"),j.getLong("inicioMono"),
                j.getLong("fin")-j.getLong("inicio"),j.getInt("arranque"));
            if(j.getLong("finMono")!=s.finMono)throw new JSONException("Tiempo");
            s.activa=j.getBoolean("activa");s.motivo=j.getString("motivo");
            if(!RegistroAvisos.motivo(s.motivo)||s.activa!="activo".equals(s.motivo))throw new JSONException("Estado");
            JSONArray a=j.getJSONArray("eventos");
            if(a.length()>RegistroAvisos.CAPACIDAD)throw new JSONException("Capacidad");
            long previo=s.inicio;
            for(int i=0;i<a.length();i++){
                JSONObject e=a.getJSONObject(i);
                String pkg=e.getString("paquete"),clase=e.isNull("clase")?null:e.getString("clase"),estado=e.getString("estado");
                long instante=e.getLong("instante");
                int tipo=e.getInt("tipo");
                if(instante<previo||instante>=s.fin||!RegistroAvisos.paquete(pkg)||!RegistroAvisos.tipo(tipo)||
                    !RegistroAvisos.estado(estado)||(clase!=null&&!clase.equals(RegistroAvisos.clase(pkg,clase))))
                    throw new JSONException("Registro");
                s.eventos.add(new RegistroAvisos.Evento(instante,tipo,pkg,clase,estado));previo=instante;
            }
            sesion=s;
        }catch(JSONException|RuntimeException e){invalido=true;sesion=null;}
    }
    private static JSONArray eventos(RegistroAvisos.Sesion s) throws JSONException{
        JSONArray a=new JSONArray();
        for(RegistroAvisos.Evento e:s.eventos){
            a.put(new JSONObject().put("instante",e.instante).put("tipo",e.tipo).put("paquete",e.paquete)
                .put("clase",e.clase==null?JSONObject.NULL:e.clase).put("estado",e.estado));
        }
        return a;
    }
    private static String serializar(RegistroAvisos.Sesion s) throws JSONException{
        return new JSONObject().put("version",1).put("inicio",s.inicio).put("fin",s.fin)
            .put("inicioMono",s.inicioMono).put("finMono",s.finMono).put("arranque",s.arranque)
            .put("activa",s.activa).put("motivo",s.motivo).put("eventos",eventos(s)).toString();
    }
    private static boolean guardar(boolean inmediata){
        if(invalido||sesion==null)return false;
        try{
            String raw=serializar(sesion);
            if(raw.getBytes(StandardCharsets.UTF_8).length>RegistroAvisos.MAX_BYTES){
                if(!sesion.eventos.isEmpty())sesion.eventos.remove(sesion.eventos.size()-1);
                sesion.detener("capacidad");raw=serializar(sesion);
                if(raw.getBytes(StandardCharsets.UTF_8).length>RegistroAvisos.MAX_BYTES)return false;
            }
            SharedPreferences.Editor editor=almacen.edit().putString(CLAVE,raw);
            if(inmediata){if(!editor.commit())return false;}else editor.apply();
            escrituras++;
            return true;
        }catch(JSONException|RuntimeException e){return false;}
    }
    static boolean activa(Context c){
        cargar(c);
        if(sesion==null||invalido)return false;
        boolean antes=sesion.activa,actual=sesion.vigente(ahora(),mono(),arranque);
        if(antes&&!actual)guardar(true);
        return actual;
    }
    static long restante(Context c){
        return activa(c)?sesion.restante(ahora(),mono(),arranque):0;
    }
    static boolean activar(Context c,int minutos,long archivadoInicio,int archivadoTotal){
        cargar(c);
        if(invalido||!Redireccion.activa(c,0)||minutos<1||minutos>RegistroAvisos.MAX_MINUTOS)return false;
        if(activa(c)){Redireccion.sincronizarDiagnostico();return activa(c);}
        if(sesion!=null&&!sesion.eventos.isEmpty()&&
            (sesion.inicio!=archivadoInicio||sesion.eventos.size()!=archivadoTotal))return false;
        RegistroAvisos.Sesion anterior=sesion;
        sesion=new RegistroAvisos.Sesion(ahora(),mono(),minutos*RegistroAvisos.MINUTO,arranque);
        if(!guardar(true)){sesion=anterior;return false;}
        Redireccion.sincronizarDiagnostico();
        return activa(c);
    }
    static void detener(Context c,String motivo){
        detenerSinSincronizar(c,motivo);
        Redireccion.sincronizarDiagnostico();
    }
    static void detenerSinSincronizar(Context c,String motivo){
        cargar(c);
        if(sesion!=null&&sesion.activa){sesion.detener(motivo);guardar(true);}
    }
    static boolean visible(){return !salidaVoluntaria&&(modVisible||panelVisible);}
    private static String estado(){
        if(!visible())return null;
        if(panelVisible)return panelFoco?"PANEL_FOCO":"PANEL_VISIBLE";
        return modFoco?"MOD_FOCO":"MOD_VISIBLE";
    }
    static void vista(boolean panel,boolean visible){
        boolean antes=visible();
        if(panel){panelVisible=visible;if(!visible)panelFoco=false;}
        else{modVisible=visible;if(!visible)modFoco=false;}
        if(antes!=visible())Redireccion.sincronizarDiagnostico();
    }
    static void foco(boolean panel,boolean foco){
        boolean antes=visible();
        if(panel)panelFoco=foco;else modFoco=foco;
        if(foco)salidaVoluntaria=false;
        if(antes!=visible())Redireccion.sincronizarDiagnostico();
    }
    static void salida(){
        boolean antes=visible();
        salidaVoluntaria=true;
        if(antes)Redireccion.sincronizarDiagnostico();
    }
    static void evento(Context c,AccessibilityEvent e){
        if(!activa(c)){Redireccion.sincronizarDiagnostico();return;}
        String estado=estado();
        if(estado==null||e==null||!RegistroAvisos.tipo(e.getEventType())||e.getPackageName()==null)return;
        long age=SystemClock.uptimeMillis()-e.getEventTime(),wall=ahora();
        if(age<0||age>2000)return;
        String pkg=e.getPackageName().toString();
        if(!RegistroAvisos.paquete(pkg))return;
        if(sesion.registrar(wall-age,e.getEventType(),pkg,e.getClassName(),estado,wall,mono(),arranque)){
            if(!guardar(false)){sesion.detener("almacenamiento");guardar(true);}
            if(!sesion.activa)Redireccion.sincronizarDiagnostico();
        }
    }
    static JSONObject estado(Context c,boolean incluirEventos) throws JSONException{
        boolean activa=activa(c);
        if(activa&&!Redireccion.activa(c,0)){detenerSinSincronizar(c,"servicio");activa=false;}
        if(!activa&&Redireccion.diagnosticoAmpliado())Redireccion.sincronizarDiagnostico();
        JSONObject j=new JSONObject().put("activa",activa).put("ampliada",Redireccion.diagnosticoAmpliado())
            .put("motivo",invalido?"almacenamiento":sesion==null?"sin_registro":sesion.motivo)
            .put("inicio",sesion==null?0:sesion.inicio).put("fin",sesion==null?0:sesion.fin)
            .put("restanteMs",activa?restante(c):0).put("total",sesion==null?0:sesion.eventos.size())
            .put("capacidad",RegistroAvisos.CAPACIDAD).put("escriturasProceso",escrituras)
            .put("bytesRegistro",sesion==null?0:serializar(sesion).getBytes(StandardCharsets.UTF_8).length);
        if(incluirEventos)j.put("eventos",sesion==null?new JSONArray():eventos(sesion));
        return j;
    }
}
