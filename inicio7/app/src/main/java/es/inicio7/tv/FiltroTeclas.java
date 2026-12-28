package es.inicio7.tv;

// Solo los dos códigos contrastados con la política de este firmware.
final class FiltroTeclas {
    static final int SET=176, INPUT=178;
    private final boolean[] consumidas=new boolean[2];
    static int indice(int codigo){return codigo==INPUT?0:codigo==SET?1:-1;}
    boolean consume(int codigo,int accion,int repeticion,boolean habilitada,boolean interactiva){
        int i=indice(codigo);
        if(i<0)return false;
        if(accion==1){boolean anterior=consumidas[i];consumidas[i]=false;return anterior;}
        if(accion!=0)return false;
        if(repeticion>0)return consumidas[i];
        consumidas[i]=habilitada&&interactiva;
        return consumidas[i];
    }
    void fallo(int codigo){int i=indice(codigo);if(i>=0)consumidas[i]=false;}
}
