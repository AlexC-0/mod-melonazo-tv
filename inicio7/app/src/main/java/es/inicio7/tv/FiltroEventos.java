package es.inicio7.tv;

// Decisión independiente de Android. No se conserva el historial de eventos.
final class FiltroEventos {
    static final String GOOGLE="com.google.android.apps.tv.launcherx", TV="com.mitv.livetv";
    static final String PRINCIPAL=GOOGLE+".home.HomeActivity", SELECTOR=TV+".input.SelectInputActivity";
    private long ultimo=-5000;
    boolean acepta(boolean fuentes, String pkg, String clase, int cambios, long instante, long ahora,
                   boolean autorizada, boolean bloqueada) {
        if(!autorizada || bloqueada || cambios!=0 || ahora<instante || ahora-instante>800 ||
           ahora-ultimo<3000 || !(fuentes?TV:GOOGLE).equals(pkg) ||
           !(fuentes?SELECTOR:PRINCIPAL).equals(clase)) return false;
        ultimo=ahora;
        return true;
    }
}
