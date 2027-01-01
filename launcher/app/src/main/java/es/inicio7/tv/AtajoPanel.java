package es.inicio7.tv;

/** Atajos únicamente cuando la actividad propia recibe estas dos teclas de Android. */
final class AtajoPanel {
    static final int PASAR=-2, CONSUMIR=-1, INPUT=0, SET=1;
    private int pendiente=-1;
    int evento(int codigo,boolean bajar,boolean repetir,boolean cancelado,boolean foco){
        // KeyEvent.KEYCODE_TV_INPUT y KeyEvent.KEYCODE_SETTINGS.
        int modo=codigo==178?INPUT:codigo==176?SET:PASAR;
        if(modo==PASAR||!foco)return PASAR;
        if(bajar){
            if(!repetir)pendiente=modo;
            return CONSUMIR;
        }
        boolean abrir=pendiente==modo&&!cancelado;
        pendiente=-1;
        return abrir?modo:CONSUMIR;
    }
    void cancelar(){pendiente=-1;}
}
