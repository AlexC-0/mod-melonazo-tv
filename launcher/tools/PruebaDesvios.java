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
        // Eventos atrasados no reabren HOME tras el antirrebote ni después de suspender.
        FiltroEventos ordenado=new FiltroEventos();
        ordenado.solicitado(5000,4900,false);
        comprobar("REPETIDO".equals(ordenado.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,4800,5100,true,false)));
        ordenado.reiniciar(6000);
        comprobar("REPETIDO".equals(ordenado.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,5999,6050,true,false)));
        comprobar("ACEPTADO".equals(ordenado.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,6050,6100,true,false)));
        ordenado.solicitado(6100,6050,false);
        comprobar("REINTENTO".equals(ordenado.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,6266,6266,true,false)));
        ordenado.solicitado(6266,6266,true);
        comprobar("REPETIDO".equals(ordenado.decidir(false,FiltroEventos.GOOGLE,FiltroEventos.PRINCIPAL,0,6267,6300,true,false)));
        TransicionInicio transicion=new TransicionInicio();
        comprobar(transicion.ofrecer(1000,1010));
        comprobar(transicion.espera(1010)==220);
        comprobar(transicion.tomar(1200)==-1 && transicion.pendiente());
        comprobar(!transicion.ofrecer(999,1150));
        // La segunda solicitud a 166 ms se fusiona con la primera, sin un segundo lanzamiento.
        comprobar(transicion.ofrecer(1166,1176));
        comprobar(transicion.espera(1176)==220);
        comprobar(transicion.tomar(1396)==1166 && !transicion.pendiente());
        comprobar(transicion.tomar(1400)==-1);
        comprobar(transicion.ofrecer(2000,2010));
        comprobar(!transicion.cancelarPor(1999));
        comprobar(transicion.cancelarPor(2020));
        comprobar(!transicion.pendiente()&&transicion.tomar(2400)==-1);
        comprobar(transicion.ofrecer(3000,3010));
        comprobar(transicion.ofrecer(3190,3200));
        comprobar(transicion.ofrecer(3400,3400));
        comprobar(transicion.espera(3400)==10);
        comprobar(!transicion.ofrecer(3411,3411));
        comprobar(transicion.tomar(3410)==3400);
        comprobar(!transicion.ofrecer(4000,4900));
        comprobar(transicion.ofrecer(5000,5790));
        comprobar(transicion.tomar(5801)==-1&&!transicion.pendiente());
        comprobar(transicion.ofrecer(6000,6010));transicion.cancelar();
        comprobar(!transicion.pendiente()&&transicion.tomar(6400)==-1);
        AtajoPanel atajo=new AtajoPanel();
        comprobar(atajo.evento(24,true,false,false,true)==AtajoPanel.PASAR);
        comprobar(atajo.evento(25,true,true,false,true)==AtajoPanel.PASAR);
        comprobar(atajo.evento(178,true,false,false,true)==AtajoPanel.CONSUMIR);
        comprobar(atajo.evento(178,true,true,false,true)==AtajoPanel.CONSUMIR);
        comprobar(atajo.evento(178,false,false,false,true)==AtajoPanel.INPUT);
        comprobar(atajo.evento(176,true,false,false,false)==AtajoPanel.PASAR);
        comprobar(atajo.evento(176,true,false,false,true)==AtajoPanel.CONSUMIR);
        comprobar(atajo.evento(176,false,false,true,true)==AtajoPanel.CONSUMIR);
        comprobar(atajo.evento(176,true,false,false,true)==AtajoPanel.CONSUMIR);
        atajo.cancelar();
        comprobar(atajo.evento(176,false,false,false,true)==AtajoPanel.CONSUMIR);
        comprobar(atajo.evento(176,true,false,false,true)==AtajoPanel.CONSUMIR);
        comprobar(atajo.evento(176,false,false,false,true)==AtajoPanel.SET);
        // Un HOME exacto puede esperar brevemente a que el sistema sea interactivo.
        TransicionInicio encender=new TransicionInicio();
        comprobar(encender.ofrecer(1000,1010));
        comprobar(!encender.aplazarPantalla(1100));
        comprobar(encender.aplazarPantalla(1230));
        comprobar(encender.espera(1230)==50);
        comprobar(encender.tomar(1280)==1000);
        comprobar(encender.ofrecer(2000,2010));
        comprobar(encender.aplazarPantalla(2230));
        comprobar(encender.cancelarPor(2250));
        comprobar(!encender.aplazarPantalla(2300));
        comprobar(encender.ofrecer(3000,3010));
        comprobar(!encender.aplazarPantalla(3800)&&!encender.pendiente());
        PulsacionLarga gesto=new PulsacionLarga();
        comprobar(gesto.evento(24,true,false,false,false,true,0,100,100,600)==PulsacionLarga.PASAR);
        comprobar(gesto.evento(23,true,false,false,false,true,0,100,100,600)==PulsacionLarga.CONSUMIR);
        comprobar(gesto.evento(23,false,false,false,false,true,0,100,250,600)==PulsacionLarga.OK_CORTO);
        comprobar(gesto.evento(23,true,false,false,false,true,0,300,300,600)==PulsacionLarga.CONSUMIR);
        comprobar(gesto.evento(23,true,true,true,false,true,0,300,900,600)==PulsacionLarga.CONSUMIR);
        comprobar(gesto.evento(23,false,false,false,false,true,0,300,1000,600)==PulsacionLarga.FUENTES);
        comprobar(gesto.evento(4,true,false,false,false,true,0,1100,1100,600)==PulsacionLarga.CONSUMIR);
        comprobar(gesto.evento(4,false,false,false,false,true,0,1100,1200,600)==PulsacionLarga.ATRAS_CORTO);
        comprobar(gesto.evento(4,true,false,false,false,true,0,1300,1300,600)==PulsacionLarga.CONSUMIR);
        comprobar(gesto.evento(4,false,false,false,false,true,0,1300,1900,600)==PulsacionLarga.AJUSTES);
        comprobar(gesto.evento(23,true,false,false,false,false,0,2000,2000,600)==PulsacionLarga.PASAR);
        comprobar(gesto.evento(23,true,false,false,false,true,0,2100,2100,600)==PulsacionLarga.CONSUMIR);
        comprobar(gesto.evento(25,true,false,false,false,true,0,2200,2200,600)==PulsacionLarga.PASAR);
        comprobar(gesto.evento(23,false,false,false,false,true,0,2100,2800,600)==PulsacionLarga.CONSUMIR);
        comprobar(gesto.evento(23,true,false,false,false,true,0,2900,2900,600)==PulsacionLarga.CONSUMIR);
        comprobar(gesto.evento(23,false,false,false,false,true,1,2900,3600,600)==PulsacionLarga.CONSUMIR);
        comprobar(gesto.evento(4,true,false,false,false,true,1,3700,3700,600)==PulsacionLarga.CONSUMIR);
        comprobar(gesto.evento(4,false,false,false,true,true,1,3700,4400,600)==PulsacionLarga.CONSUMIR);
        comprobar(gesto.evento(4,true,false,false,false,true,0,4500,4500,600)==PulsacionLarga.CONSUMIR);
        gesto.cancelar();comprobar(gesto.evento(4,false,false,false,false,true,0,4500,5200,600)==PulsacionLarga.PASAR);
        System.out.println("Filtro de eventos y bloqueo de bucles: "+pruebas+" casos superados.");
    }
}
