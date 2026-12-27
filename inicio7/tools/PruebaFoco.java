package es.inicio7.tv;
import java.util.*;
public class PruebaFoco {
    public static void main(String[] args) {
        int pares=0, teclas=0;
        for(int[] filas:new int[][]{Navegacion.INICIO,Navegacion.AJUSTES,Navegacion.OPCIONES,Navegacion.FUENTES}) {
            int n=Arrays.stream(filas).sum();
            for(int i=0;i<n;i++) {
                Set<Integer> vistos=new HashSet<>();
                Queue<Integer> cola=new ArrayDeque<>();
                cola.add(i);
                while(!cola.isEmpty()) {
                    int x=cola.remove();
                    if(!vistos.add(x))continue;
                    for(int t=0;t<4;t++) {
                        int y=Navegacion.mover(filas,x,t);
                        if(y<0 || y>=n) throw new AssertionError("Foco fuera de pantalla");
                        cola.add(y); teclas++;
                    }
                }
                if(vistos.size()!=n)throw new AssertionError("Tarjeta inaccesible");
                pares+=vistos.size();
                if(Navegacion.mover(filas,0,0)!=0 || Navegacion.mover(filas,n-1,1)!=n-1 ||
                    Navegacion.mover(filas,0,2)!=0 || Navegacion.mover(filas,n-1,3)!=n-1)
                    throw new AssertionError("Bucle en un borde");
            }
        }
        System.out.println("Foco: "+pares+" pares alcanzables. "+teclas+" transiciones comprobadas.");
    }
}
