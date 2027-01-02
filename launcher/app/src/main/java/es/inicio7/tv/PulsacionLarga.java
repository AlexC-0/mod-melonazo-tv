package es.inicio7.tv;

/** Gestos locales en el tablero. Cada pulsación se decide al soltar la tecla. */
final class PulsacionLarga {
    static final int PASAR=-2, CONSUMIR=-1, FUENTES=0, AJUSTES=1, OK_CORTO=2, ATRAS_CORTO=3;
    private int tecla=-1, tarjeta=-1;
    private long inicio=-1;
    private boolean cancelada, larga;

    int evento(int codigo,boolean bajar,boolean repetir,boolean largaAndroid,
               boolean cancelado,boolean habilitado,int foco,long desde,long ahora,long umbral){
        boolean ok=codigo==23||codigo==66;
        if(!ok&&codigo!=4){
            if(bajar&&!repetir&&tecla>=0)cancelada=true;
            return PASAR;
        }
        if(bajar){
            if(tecla>=0){
                if(codigo!=tecla){cancelada=true;return PASAR;}
                if(!habilitado||tarjeta!=foco||cancelado)cancelada=true;
                if(largaAndroid)larga=true;
                return CONSUMIR;
            }
            if(!habilitado||repetir||cancelado||desde<0||ahora<desde)return PASAR;
            tecla=codigo;tarjeta=foco;inicio=desde;larga=largaAndroid;cancelada=false;
            return CONSUMIR;
        }
        if(tecla!=codigo)return PASAR;
        boolean valido=habilitado&&!cancelado&&!cancelada&&tarjeta==foco&&ahora>=inicio;
        boolean prolongado=larga||ahora-inicio>=umbral;
        cancelar();
        if(!valido)return CONSUMIR;
        return prolongado?(ok?FUENTES:AJUSTES):(ok?OK_CORTO:ATRAS_CORTO);
    }
    void cancelar(){tecla=tarjeta=-1;inicio=-1;cancelada=larga=false;}
}
