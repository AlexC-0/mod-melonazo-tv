package es.inicio7.tv;

/** Estado de una carga de icono, utilizado exclusivamente en el hilo de interfaz. */
final class EstadoIcono {
    private int revision;
    private boolean pendiente=true;

    boolean pendiente(){return pendiente;}
    int empezar(){return ++revision;}
    void invalidar(){pendiente=true;revision++;}
    void cancelar(){revision++;}
    boolean completar(int solicitud,boolean disponible){
        if(solicitud!=revision)return false;
        pendiente=!disponible;
        return true;
    }
}
