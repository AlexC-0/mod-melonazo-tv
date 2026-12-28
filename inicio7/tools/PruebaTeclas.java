package es.inicio7.tv;
public class PruebaTeclas {
 public static void main(String[] args){
    FiltroTeclas f=new FiltroTeclas();
    for(int codigo:new int[]{24,25,19,20,21,22,23,4,26,85,87,88,192,3})
       for(int accion:new int[]{0,1})if(f.consume(codigo,accion,0,true,true))throw new AssertionError("Tecla ajena");
    for(int codigo:new int[]{176,178}){
      if(f.consume(codigo,0,0,false,true))throw new AssertionError();
      if(f.consume(codigo,1,0,false,true))throw new AssertionError();
      if(f.consume(codigo,0,0,true,false))throw new AssertionError();
      if(!f.consume(codigo,0,0,true,true)||!f.consume(codigo,0,3,true,true)||!f.consume(codigo,1,0,false,true))throw new AssertionError();
      if(f.consume(codigo,1,0,true,true))throw new AssertionError();
      if(!f.consume(codigo,0,0,true,true))throw new AssertionError();
      f.fallo(codigo);if(f.consume(codigo,1,0,true,true))throw new AssertionError();
    }
    System.out.println("Teclas ajenas, independencia INPUT/SET, repetición, pausa y fallo verificados.");
 }
}
