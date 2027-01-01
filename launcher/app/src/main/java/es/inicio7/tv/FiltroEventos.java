package es.inicio7.tv;

// Decisión independiente de Android. Solo conserva el último intento exitoso en memoria.
final class FiltroEventos {
    static final String GOOGLE="com.google.android.apps.tv.launcherx", TV="com.mitv.livetv";
    static final String PRINCIPAL=GOOGLE+".home.HomeActivity", SELECTOR=TV+".input.SelectInputActivity";
    private long ultimo=-5000;
    private boolean pendiente=false, reintento=false;
    private long evento=-1;
    private long salida=-1;
    private boolean focoConfirmado=false, focoPerdido=false;
    boolean exacto(boolean fuentes,String pkg,String clase){
        return (fuentes?TV:GOOGLE).equals(pkg) && (fuentes?SELECTOR:PRINCIPAL).equals(clase);
    }
    String decidir(boolean fuentes,String pkg,String clase,int cambios,long instante,long ahora,
                   boolean autorizada,boolean bloqueada){
        if(!exacto(fuentes,pkg,clase))return "ACTIVIDAD";
        if(!autorizada)return "PAUSA";
        if(bloqueada)return "BLOQUEO";
        if(cambios!=0)return "CAMBIO";
        if(ahora<instante || ahora-instante>800)return "CADUCADO";
        if(instante<=evento)return "REPETIDO";
        if(ahora-ultimo<3000) {
            // Una salida iniciada desde MOD permite un regreso nuevo, incluso durante el plazo antirrebote.
            if(!fuentes && !pendiente && salida>ultimo && instante>=salida)return "ACEPTADO";
            // Inicio puede reintentar una sola vez si Google reaparece antes de estabilizarse el foco.
            boolean esperaFoco=pendiente||(!fuentes&&focoPerdido);
            long plazoReintento=fuentes?1200:2000;
            if(esperaFoco && !reintento && instante>evento && ahora-ultimo>=120 && ahora-ultimo<=plazoReintento)
                return "REINTENTO";
            return "REPETIDO";
        }
        return "ACEPTADO";
    }
    void solicitado(long ahora,long instante,boolean repetir){
        if(repetir){reintento=true;pendiente=true;evento=Math.max(evento,instante);focoConfirmado=false;focoPerdido=false;}
        else {ultimo=ahora;reintento=false;pendiente=true;evento=instante;salida=-1;focoConfirmado=false;focoPerdido=false;}
    }
    void reiniciar(long instante){ultimo=-5000;evento=instante;salida=-1;pendiente=reintento=focoConfirmado=focoPerdido=false;}
    void visible(){pendiente=false;salida=-1;focoConfirmado=true;focoPerdido=false;}
    void perdido(long ahora){
        if(focoConfirmado&&!pendiente&&!reintento&&ahora>=ultimo&&ahora-ultimo<=2000)focoPerdido=true;
        focoConfirmado=false;
    }
    void salida(long ahora){
        if(!pendiente && focoConfirmado && ahora>ultimo){salida=ahora;focoConfirmado=false;focoPerdido=false;}
    }
    void confirmado(long ahora){solicitado(ahora,ahora,false);visible();}
    boolean acepta(boolean fuentes,String pkg,String clase,int cambios,long instante,long ahora,
                   boolean autorizada,boolean bloqueada){
        if(!"ACEPTADO".equals(decidir(fuentes,pkg,clase,cambios,instante,ahora,autorizada,bloqueada)))return false;
        confirmado(ahora);
        return true;
    }
}
