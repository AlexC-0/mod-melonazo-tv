package es.inicio7.tv;
import java.util.Arrays;

public class PruebaPreferencias {
    private static void exigir(boolean v){if(!v)throw new AssertionError();}
    public static void main(String[] args) {
        int[] normal={0,1,2,3,4,5,6};
        for(String invalido:new String[]{null,"","0,0,2,3,4,5,6","0,1,2,3,4,5,7","0,1,2,3,4,5,6,0","0,1,2,3,4,5,x"})
            exigir(Arrays.equals(normal,Preferencias.orden(invalido)));
        for(int i=0;i<7;i++)for(int k=0;k<7;k++){
            int[] copia=normal.clone();
            Preferencias.mover(copia,i,k);
            exigir(copia[k]==i);
            exigir(Arrays.equals(copia,Preferencias.orden(Preferencias.guardar(copia))));
            exigir(Arrays.equals(normal,Preferencias.orden(null)));
        }
        for(int i=0;i<7;i++){
            exigir(Navegacion.mover(Navegacion.INICIO,i,Navegacion.ABAJO)==i+7);
            exigir(Navegacion.mover(Navegacion.INICIO,i+7,Navegacion.ARRIBA)==i);
        }
        String[] ids={"hdmi1","hdmi2","hdmi3","av"};
        exigir(Preferencias.hdmi("av",ids)==-1 && Preferencias.hdmi(null,ids)==-1);
        for(int i=0;i<3;i++)exigir(Preferencias.hdmi(ids[i],ids)==i);
        for(int i=0;i<20;i++)exigir(Preferencias.migrarFoco(i)>=0&&Preferencias.migrarFoco(i)<14);
        System.out.println("Preferencias, 49 movimientos con persistencia, columnas, HDMI y migración verificados.");
    }
}
