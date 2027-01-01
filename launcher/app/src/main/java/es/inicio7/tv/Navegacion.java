package es.inicio7.tv;

/** Grafo de foco sin dependencias de Android para poder probar cada recorrido localmente. */
final class Navegacion {
    static final int ARRIBA=0, ABAJO=1, IZQUIERDA=2, DERECHA=3;
    static final int[] INICIO = {7, 7}, AJUSTES = {1,1,1,1,1,1,1,1,1}, OPCIONES={1,1,1,1}, FUENTES={1,1,1,1,1,1,1};
    static int mover(int[] filas, int origen, int sentido) {
        int base=0, fila=0;
        while (fila<filas.length && origen>=base+filas[fila]) base+=filas[fila++];
        if(fila==filas.length || origen<0) throw new IllegalArgumentException("Foco fuera del menú");
        int ancho=filas[fila], x=origen-base;
        if(sentido==IZQUIERDA) return x>0 ? origen-1 : origen;
        if(sentido==DERECHA) return x+1<ancho ? origen+1 : origen;
        int otra=fila+(sentido==ARRIBA ? -1 : 1);
        if(otra<0 || otra>=filas.length) return origen;
        int nuevaBase=otra<fila ? base-filas[otra] : base+ancho;
        return nuevaBase+Math.min(filas[otra]-1,Math.round((x+.5f)*filas[otra]/ancho-.5f));
    }
    private Navegacion() {}
}
