package es.inicio7.tv;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.Objects;
import java.util.regex.Pattern;

/** Metadatos de un periodo temporal de observación. No depende de Android. */
final class RegistroAvisos {
    static final int CAPACIDAD=64;
    static final int MAX_MINUTOS=24*60;
    static final int MAX_BYTES=32768;
    static final long MINUTO=60000L;
    static final int VENTANA=32, NOTIFICACION=64;
    private static final String[] PAQUETES={
        "com.google.android.apps.tv.launcherx","com.android.systemui","com.android.tv.settings",
        "com.mitv.livetv","com.mitv.tvhome.atv","com.mitv.tvhome.mitvplus",
        "com.mitv.tvhome.oemtab","com.mitv.tvhome.michannel","com.xm.webcontent",
        "com.xiaomi.mitv.updateservice"
    };
    private static final Set<String> ADMITIDOS=new HashSet<>(Arrays.asList(PAQUETES));
    private static final Set<String> CLASES_SISTEMA=new HashSet<>(Arrays.asList(
        "android.app.Dialog","android.app.AlertDialog","android.app.Notification",
        "android.widget.Toast","android.widget.PopupWindow","android.view.View"));
    private static final Pattern NOMBRE=Pattern.compile("[A-Za-z0-9_.$]{1,160}");
    static String[] paquetes(){return PAQUETES.clone();}
    static boolean paquete(String value){return ADMITIDOS.contains(value);}
    static boolean tipo(int value){return value==VENTANA||value==NOTIFICACION;}
    static boolean estado(String value){
        return "MOD_FOCO".equals(value)||"MOD_VISIBLE".equals(value)||
            "PANEL_FOCO".equals(value)||"PANEL_VISIBLE".equals(value);
    }
    static String clase(String pkg,CharSequence value){
        if(!paquete(pkg)||value==null||value.length()>160)return null;
        String nombre=value.toString();
        if(!NOMBRE.matcher(nombre).matches())return null;
        if(CLASES_SISTEMA.contains(nombre)||nombre.startsWith(pkg+"."))return nombre;
        if(pkg.startsWith("com.mitv.")&&nombre.startsWith("com.mitv."))return nombre;
        return null;
    }
    static boolean motivo(String value){
        return "activo".equals(value)||"caducado".equals(value)||"reinicio".equals(value)||
            "reloj".equals(value)||"capacidad".equals(value)||"manual".equals(value)||
            "servicio".equals(value)||"configuracion".equals(value)||"almacenamiento".equals(value);
    }
    static final class Evento {
        final long instante;
        final int tipo;
        final String paquete,clase,estado;
        Evento(long instante,int tipo,String paquete,String clase,String estado){
            this.instante=instante;this.tipo=tipo;this.paquete=paquete;this.clase=clase;this.estado=estado;
        }
        boolean igual(Evento otro){
            return tipo==otro.tipo&&paquete.equals(otro.paquete)&&Objects.equals(clase,otro.clase)&&estado.equals(otro.estado);
        }
    }
    static final class Sesion {
        final long inicio,fin,inicioMono,finMono;
        final int arranque;
        final ArrayList<Evento> eventos=new ArrayList<>();
        boolean activa=true;
        String motivo="activo";
        Sesion(long inicio,long mono,long duracion,int arranque){
            if(inicio<=0||mono<0||duracion<MINUTO||duracion>MAX_MINUTOS*MINUTO||arranque<-1)
                throw new IllegalArgumentException("Periodo no admitido");
            this.inicio=inicio;this.inicioMono=mono;this.fin=Math.addExact(inicio,duracion);
            this.finMono=Math.addExact(mono,duracion);this.arranque=arranque;
        }
        void detener(String razon){if(activa){activa=false;motivo=razon;}}
        boolean vigente(long ahora,long mono,int arranqueActual){
            if(!activa)return false;
            if(arranque>=0&&arranqueActual>=0&&arranque!=arranqueActual)detener("reinicio");
            else if(ahora<inicio||mono<inicioMono)detener("reloj");
            else if(ahora>=fin||mono>=finMono)detener("caducado");
            else if(eventos.size()>=CAPACIDAD)detener("capacidad");
            return activa;
        }
        long restante(long ahora,long mono,int arranqueActual){
            return vigente(ahora,mono,arranqueActual)?Math.min(fin-ahora,finMono-mono):0;
        }
        boolean registrar(long instante,int tipo,String pkg,CharSequence clase,String estado,long ahora,long mono,int boot){
            if(!vigente(ahora,mono,boot)||!RegistroAvisos.tipo(tipo)||!paquete(pkg)||!RegistroAvisos.estado(estado)||
                instante<inicio||instante>ahora||ahora-instante>2000)return false;
            String componente=RegistroAvisos.clase(pkg,clase);
            // Los retornos normales de Inicio y el foco de sus propios menús no son avisos.
            if(tipo==VENTANA&&FiltroEventos.GOOGLE.equals(pkg)&&FiltroEventos.PRINCIPAL.equals(componente))return false;
            Evento nuevo=new Evento(instante,tipo,pkg,componente,estado);
            for(int i=eventos.size()-1;i>=0;i--){
                Evento anterior=eventos.get(i);
                if(instante-anterior.instante>3000)break;
                if(instante<anterior.instante||nuevo.igual(anterior))return false;
            }
            eventos.add(nuevo);
            if(eventos.size()==CAPACIDAD)detener("capacidad");
            return true;
        }
    }
}
