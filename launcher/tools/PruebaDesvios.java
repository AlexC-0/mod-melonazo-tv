package es.inicio7.tv;

public class PruebaDesvios {
    static int pruebas;
    static void comprobar(boolean condicion){ if(!condicion)throw new AssertionError("Caso "+pruebas); pruebas++; }
    public static void main(String[] args) {
        for(boolean fuentes:new boolean[]{false,true}) {
            FiltroEventos f=new FiltroEventos();
            String pkg=fuentes?FiltroEventos.TV:FiltroEventos.GOOGLE;
            String clase=fuentes?FiltroEventos.SELECTOR:FiltroEventos.PRINCIPAL;
            for(String otro:new String[]{"android.app.AlertDialog",pkg+".Perfil",pkg+".tv.MainActivity",
                    "com.android.tv.settings.MainSettings","com.google.android.katniss.Assistant",
                    pkg+".Reproductor",clase+"Extra",fuentes?FiltroEventos.PRINCIPAL:FiltroEventos.SELECTOR}) {
                comprobar(!f.acepta(fuentes,pkg,otro,0,5000,5100,true,false));
            }
            comprobar(!f.acepta(fuentes,"otro",clase,0,5000,5100,true,false));
            comprobar(!f.acepta(fuentes,pkg,clase,1,5000,5100,true,false));
            comprobar(!f.acepta(fuentes,pkg,clase,0,5000,5100,false,false));
            comprobar(!f.acepta(fuentes,pkg,clase,0,5000,5100,true,true));
            comprobar(!f.acepta(fuentes,pkg,clase,0,1000,5100,true,false));
            comprobar(!f.acepta(fuentes,pkg,clase,0,5200,5100,true,false));
            comprobar(f.acepta(fuentes,pkg,clase,0,5000,5100,true,false));
            comprobar(!f.acepta(fuentes,pkg,clase,0,5300,5500,true,false));
            comprobar(f.acepta(fuentes,pkg,clase,0,9000,9100,true,false));
        }
        FiltroEventos candidato=new FiltroEventos();
        comprobar("ACEPTADO".equals(candidato.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5000,5100,true,false)));
        // Sin confirmar la apertura se puede recibir de nuevo el evento legítimo.
        comprobar("ACEPTADO".equals(candidato.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5100,5200,true,false)));
        candidato.confirmado(5200);
        comprobar("REPETIDO".equals(candidato.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5300,5400,true,false)));
        comprobar("ACEPTADO".equals(candidato.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,9000,9100,true,false)));
        FiltroEventos pendiente=new FiltroEventos();
        pendiente.solicitado(5100,5000,false);
        comprobar("REPETIDO".equals(pendiente.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5000,5350,true,false)));
        comprobar("REINTENTO".equals(pendiente.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5300,5350,true,false)));
        pendiente.solicitado(5350,5300,true);
        comprobar("REPETIDO".equals(pendiente.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5500,5600,true,false)));
        pendiente.solicitado(9000,8950,false);pendiente.visible();
        comprobar("REPETIDO".equals(pendiente.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,9200,9300,true,false)));
        FiltroEventos regreso=new FiltroEventos();
        regreso.confirmado(5100);
        regreso.salida(5400);
        comprobar("REPETIDO".equals(regreso.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5300,5500,true,false)));
        comprobar("ACEPTADO".equals(regreso.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5500,5600,true,false)));
        regreso.solicitado(5600,5500,false);
        comprobar("REPETIDO".equals(regreso.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5570,5650,true,false)));
        regreso.visible();
        comprobar("REPETIDO".equals(regreso.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5700,5800,true,false)));
        regreso.salida(5900);regreso.visible();
        comprobar("REPETIDO".equals(regreso.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,6000,6100,true,false)));
        FiltroEventos fuentes=new FiltroEventos();
        fuentes.confirmado(5100);fuentes.salida(5400);
        comprobar("REPETIDO".equals(fuentes.decidir(true,FiltroEventos.TV,FiltroEventos.SELECTOR,0,5500,5600,true,false)));
        FiltroEventos sinFoco=new FiltroEventos();
        sinFoco.solicitado(5100,5000,false);sinFoco.salida(5150);
        comprobar("REPETIDO".equals(sinFoco.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5160,5190,true,false)));
        FiltroEventos recupera=new FiltroEventos();
        recupera.confirmado(5100);recupera.perdido(5600);
        comprobar("REINTENTO".equals(recupera.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5650,5800,true,false)));
        recupera.solicitado(5800,5650,true);recupera.visible();recupera.perdido(6000);
        comprobar("REPETIDO".equals(recupera.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,6100,6200,true,false)));
        FiltroEventos tardio=new FiltroEventos();
        tardio.confirmado(5100);tardio.perdido(6500);
        comprobar("REINTENTO".equals(tardio.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,6550,6700,true,false)));
        comprobar("REPETIDO".equals(tardio.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,7200,7250,true,false)));
        FiltroEventos conservado=new FiltroEventos();
        conservado.confirmado(5100);
        comprobar("REPETIDO".equals(conservado.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5650,5800,true,false)));
        conservado.perdido(5600);conservado.visible();
        comprobar("REPETIDO".equals(conservado.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5650,5800,true,false)));
        FiltroEventos selector=new FiltroEventos();
        selector.confirmado(5100);selector.perdido(5600);
        comprobar("REPETIDO".equals(selector.decidir(true,FiltroEventos.TV,FiltroEventos.SELECTOR,0,5650,5800,true,false)));
        System.out.println("Filtro de eventos y bloqueo de bucles: "+pruebas+" casos superados.");
    }
}
