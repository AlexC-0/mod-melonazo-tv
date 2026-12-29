package es.inicio7.tv;

public final class PruebaIconos {
    private static void exigir(boolean resultado){
        if(!resultado)throw new AssertionError("Estado de carga incorrecto");
    }
    public static void main(String[] args){
        EstadoIcono estado=new EstadoIcono();
        exigir(estado.pendiente());
        int primera=estado.empezar();
        exigir(estado.completar(primera,true)&&!estado.pendiente());
        estado.invalidar();
        exigir(estado.pendiente()&&!estado.completar(primera,true));
        int segunda=estado.empezar();
        estado.cancelar();
        exigir(estado.pendiente()&&!estado.completar(segunda,true));
        int tercera=estado.empezar();
        exigir(estado.completar(tercera,false)&&estado.pendiente());
        int cuarta=estado.empezar();
        exigir(!estado.completar(tercera,true));
        exigir(estado.completar(cuarta,true)&&!estado.pendiente());
        estado.invalidar();
        int reemplazo=estado.empezar();
        estado.invalidar();
        exigir(!estado.completar(reemplazo,true)&&estado.pendiente());
        exigir(estado.completar(estado.empezar(),true)&&!estado.pendiente());
        System.out.println("Caché, cancelación, actualización de paquete y reintento verificados.");
    }
}
