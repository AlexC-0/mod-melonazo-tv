package es.inicio7.tv;

/** Una sola transición, basada en un evento HOME exacto y cancelable por observaciones posteriores. */
final class TransicionInicio {
    // La colisión observada ocurri? 166 ms despu?s de la solicitud.
    static final long ASENTAMIENTO=220, LIMITE=400, EDAD_MAXIMA=800;
    private long primero=-1, evento=-1, ejecutar=-1;

    boolean pendiente(){return ejecutar>=0;}
    boolean ofrecer(long instante,long ahora){
        if(instante<0 || ahora<instante || ahora-instante>EDAD_MAXIMA ||
           (pendiente() && (instante<=evento || ahora>=primero+LIMITE)))return false;
        if(!pendiente())primero=ahora;
        evento=instante;
        ejecutar=Math.min(Math.min(primero+LIMITE,ahora+ASENTAMIENTO),instante+EDAD_MAXIMA);
        return true;
    }
    boolean cancelarPor(long instante){
        if(!pendiente()||instante<evento)return false;
        cancelar();return true;
    }
    // Solo se aplaza un HOME exacto que ya estaba pendiente al encenderse la pantalla.
    boolean aplazarPantalla(long ahora){
        if(!pendiente()||ahora<ejecutar)return false;
        long fin=Math.min(evento+EDAD_MAXIMA,primero+EDAD_MAXIMA);
        if(ahora>=fin){cancelar();return false;}
        ejecutar=Math.min(ahora+50,fin);return true;
    }
    long espera(long ahora){return pendiente()?Math.max(0,ejecutar-ahora):-1;}
    long tomar(long ahora){
        if(!pendiente()||ahora<ejecutar)return -1;
        long instante=evento;
        cancelar();
        return ahora>=instante&&ahora-instante<=EDAD_MAXIMA?instante:-1;
    }
    void cancelar(){primero=evento=ejecutar=-1;}
}
