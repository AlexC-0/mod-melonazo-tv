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
        System.out.println("Filtro de eventos y bloqueo de bucles: "+pruebas+" casos superados.");
    }
}
