package es.inicio7.tv;

public final class PruebaAvisos {
    private static int casos;
    private static void exigir(boolean resultado){if(!resultado)throw new AssertionError("Caso "+casos);casos++;}
    private static RegistroAvisos.Sesion sesion(long inicio,long mono){return new RegistroAvisos.Sesion(inicio,mono,60000,3);}
    private static final String PKG="com.mitv.tvhome.atv";
    public static void main(String[] args){
        long base=1700000000000L,mono=100000;
        RegistroAvisos.Sesion a=sesion(base,mono);
        exigir(a.vigente(base+1,mono+1,3));
        exigir(a.restante(base+1000,mono+1000,3)==59000);
        exigir(!a.vigente(base+60000,mono+60000,3)&&"caducado".equals(a.motivo));
        RegistroAvisos.Sesion b=sesion(base,mono);
        exigir(!b.vigente(base+1000,mono-1,3)&&"reloj".equals(b.motivo));
        b=sesion(base,mono);exigir(!b.vigente(base-1,mono+1000,3));
        b=sesion(base,mono);exigir(!b.vigente(base+1000,mono+1000,4)&&"reinicio".equals(b.motivo));
        b=sesion(base,mono);exigir(!b.vigente(base+1000,mono+60000,3));
        b=sesion(base,mono);b.detener("manual");exigir(!b.vigente(base+1000,mono+1000,3));
        exigir(RegistroAvisos.paquete(PKG)&&!RegistroAvisos.paquete("com.example.personal"));
        exigir(RegistroAvisos.clase(PKG,"com.mitv.androidtv.notifications.PushTriggerReceiver")!=null);
        exigir(RegistroAvisos.clase(PKG,"mensaje privado") == null);
        exigir(RegistroAvisos.clase(PKG,"com.example.personal.Cuenta")==null);
        exigir(RegistroAvisos.clase(PKG,"android.widget.Toast").equals("android.widget.Toast"));
        exigir(RegistroAvisos.clase(PKG,"android.widget.EditText")==null);
        RegistroAvisos.Sesion c=sesion(base,mono);
        exigir(!c.registrar(base+1,32,PKG,"android.widget.Toast","INVISIBLE",base+1,mono+1,3));
        exigir(!c.registrar(base+1,1,PKG,"android.widget.Toast","MOD_FOCO",base+1,mono+1,3));
        exigir(!c.registrar(base+1,32,"com.example.personal","android.widget.Toast","MOD_FOCO",base+1,mono+1,3));
        exigir(!c.registrar(base+1,32,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,"MOD_FOCO",base+1,mono+1,3));
        exigir(c.registrar(base+1,32,PKG,"android.widget.Toast","MOD_FOCO",base+1,mono+1,3));
        exigir(!c.registrar(base+2,32,PKG,"android.widget.Toast","MOD_FOCO",base+2,mono+2,3));
        exigir(c.registrar(base+3,64,PKG,"dato privado","MOD_VISIBLE",base+3,mono+3,3));
        exigir(c.eventos.size()==2&&c.eventos.get(1).clase==null);
        exigir(!c.registrar(base+2,64,PKG,null,"MOD_FOCO",base+3,mono+3,3));
        exigir(!c.registrar(base+4,32,PKG,null,"MOD_FOCO",base+4000,mono+4000,3));
        RegistroAvisos.Sesion limite=new RegistroAvisos.Sesion(base,mono,RegistroAvisos.MAX_MINUTOS*RegistroAvisos.MINUTO,3);
        for(int i=0;i<RegistroAvisos.CAPACIDAD;i++){
            long desplazamiento=i*3100L;
            exigir(limite.registrar(base+desplazamiento,32,PKG,"android.widget.Toast","MOD_FOCO",base+desplazamiento,mono+desplazamiento,3));
        }
        exigir(limite.eventos.size()==RegistroAvisos.CAPACIDAD&&!limite.activa&&"capacidad".equals(limite.motivo));
        exigir(!limite.registrar(base+200000,32,PKG,null,"MOD_FOCO",base+200000,mono+200000,3));
        boolean fuera=false;try{new RegistroAvisos.Sesion(base,mono,RegistroAvisos.MAX_MINUTOS*RegistroAvisos.MINUTO+1,3);}catch(IllegalArgumentException e){fuera=true;}
        exigir(fuera);
        System.out.println("Registro de avisos temporal y filtrado: "+casos+" casos superados.");
    }
}
