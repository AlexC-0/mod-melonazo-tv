package es.inicio7.tv;

final class Preferencias {
    static int[] orden(String guardado) {
        int[] base={0,1,2,3,4,5,6};
        if(guardado==null) return base;
        String[] partes=guardado.split(",",-1);
        if(partes.length!=7)return base;
        boolean[] vistos=new boolean[7];
        int[] orden=new int[7];
        for(int i=0;i<7;i++){
            int n=partes[i].length()==1?partes[i].charAt(0)-'0':-1;
            if(n<0||n>6||vistos[n])return base;
            vistos[n]=true; orden[i]=n;
        }
        return orden;
    }
    static String guardar(int[] orden) {
        StringBuilder s=new StringBuilder();
        for(int n:orden){if(s.length()>0)s.append(',');s.append(n);}
        return s.toString();
    }
    static void mover(int[] orden,int de,int a) {
        int n=orden[de];
        if(de<a)System.arraycopy(orden,de+1,orden,de,a-de);
        if(de>a)System.arraycopy(orden,a,orden,a+1,de-a);
        orden[a]=n;
    }
    static int hdmi(String id,String[] entradas) {
        for(int i=0;i<3;i++)if(entradas[i].equals(id))return i;
        return -1;
    }
    static int migrarFoco(int anterior) {
        if(anterior>=0&&anterior<=9)return anterior;
        if(anterior>=10&&anterior<=13)return 10;
        if(anterior==14)return 11;
        if(anterior==15)return 12;
        return 13;
    }
}
