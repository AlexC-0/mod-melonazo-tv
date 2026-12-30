package es.inicio7.tv;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.media.tv.TvContract;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.net.Uri;
import android.widget.Toast;

/** Resuelve destinos mediante Android TV, sin consultar archivos ni contenido de canales. */
final class Rutas {
    static final String[] NOMBRES = {"SmartTube","Stremio","YouTube","Prime Video","HBO Max","Spotify","Downloader",
        "TV en directo","Canales","Guía","Consola","Fuentes","Multimedia","Ajustes"};
    static final String[] PAQUETES = {
        "org.smarttube.stable",
        "com.stremio.one",
        "com.google.android.youtube.tv",
        "com.amazon.amazonvideo.livingroom",
        "com.wbd.stream",
        "com.spotify.tv.android",
        "com.esaba.downloader"};
    static final String GOOGLE="com.google.android.apps.tv.launcherx/.home.HomeActivity";
    static final String TV="com.mitv.livetv/.tv.MainActivity";
    static final String FUENTES="com.mitv.livetv/.input.SelectInputActivity";
    static final String MULTIMEDIA="com.xiaomi.mitv.mediaexplorer/.NewScraperMainEntryActivity";
    static final String[] ENTRADAS={
        "com.mediatek.tvinput/.hdmi.HDMIInputService/HW4",
        "com.mediatek.tvinput/.hdmi.HDMIInputService/HW5",
        "com.mediatek.tvinput/.hdmi.HDMIInputService/HW6",
        "com.mediatek.tvinput/.composite.CompositeInputService/HW1"};
    static final String[][] AJUSTES={
        {"android.settings.SETTINGS","com.android.tv.settings/.MainSettings"},
        {"android.settings.DISPLAY_SETTINGS","com.android.tv.settings/.partnercustomizer.picture.PictureActivity"},
        {"android.settings.SOUND_SETTINGS","com.android.tv.settings/.device.sound.SoundActivity"},
        {"android.settings.WIFI_SETTINGS","com.android.tv.settings/.connectivity.NetworkActivity"},
        {"android.settings.BLUETOOTH_SETTINGS",null},
        {"android.settings.MANAGE_APPLICATIONS_SETTINGS","com.android.tv.settings/.device.apps.AppsActivity"},
        {"android.settings.INTERNAL_STORAGE_SETTINGS","com.android.tv.settings/.device.StorageResetActivity"},
        {"android.settings.DEVICE_INFO_SETTINGS","com.android.tv.settings/.about.AboutActivity"}};
    private final Activity host;
    private final PackageManager pm;
    Rutas(Activity activity) { host=activity; pm=host.getPackageManager(); }
    private void aviso(String msg) { Toast.makeText(host,msg,Toast.LENGTH_SHORT).show(); }
    private boolean abrir(Intent i) {
        if(i==null || i.getComponent()==null) return false;
        try {
            ActivityInfo info=pm.getActivityInfo(i.getComponent(),0);
            if(!info.exported || !info.enabled || !info.applicationInfo.enabled ||
               (info.permission!=null && host.checkSelfPermission(info.permission)!=PackageManager.PERMISSION_GRANTED)) return false;
            boolean desdeMod=host.hasWindowFocus();
            // Ajustes exportados de lanzamiento estándar conservan MOD como destino de Atrás.
            boolean ajustesEnTareaPropia="com.android.tv.settings".equals(info.packageName)&&
                (info.launchMode==ActivityInfo.LAUNCH_MULTIPLE||info.launchMode==ActivityInfo.LAUNCH_SINGLE_TOP);
            if(ajustesEnTareaPropia)i.setFlags(i.getFlags()&~Intent.FLAG_ACTIVITY_NEW_TASK);
            else i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            host.startActivity(i);
            if(desdeMod){Redireccion.salidaConfirmada();DiagnosticoAvisos.salida();}
            return true;
        } catch (PackageManager.NameNotFoundException | RuntimeException e) { return false; }
    }
    private boolean accion(String accion,String destino) {
        if(destino==null) return false;
        return abrir(new Intent(accion).setComponent(ComponentName.unflattenFromString(destino)));
    }
    boolean app(int id) {
        try {
            String pkg=PAQUETES[id];
            Intent it=pm.getLeanbackLaunchIntentForPackage(pkg);
            return it!=null && it.getComponent()!=null && pkg.equals(it.getComponent().getPackageName()) && abrir(it);
        } catch(RuntimeException e) { return false; }
    }
    private boolean principal(String destino,String categoria) {
        return abrir(new Intent(Intent.ACTION_MAIN).addCategory(categoria)
            .setComponent(ComponentName.unflattenFromString(destino)));
    }
    void google() {
        if(!principal(GOOGLE,Intent.CATEGORY_HOME)) aviso("Google TV no está disponible.");
    }
    void ajustes(int id) {
        if(id==4) aviso("En Ajustes, elige Mandos y accesorios.");
        if(accion(AJUSTES[id][0],AJUSTES[id][1])) return;
        if(id!=0 && accion(AJUSTES[0][0],AJUSTES[0][1])) return;
        aviso("No se han podido abrir los ajustes del televisor.");
    }
    void dashboard(){
        if(!accion("android.settings.SETTINGS","com.google.android.apps.tv.launcherx/.dashboard.DashboardActivity")){
            aviso("El panel SET de Xiaomi no está disponible desde MOD. Se abren Ajustes generales.");
            ajustes(0);
        }
    }
    boolean selectorNativo() {return fuentes();}
    private boolean fuentes() { return accion("com.android.tv.action.VIEW_INPUTS",FUENTES); }
    private boolean tv() { return principal(TV,Intent.CATEGORY_LEANBACK_LAUNCHER); }
    private boolean ver(Uri destino,String tipo) {
        return abrir(new Intent(Intent.ACTION_VIEW).setDataAndType(destino,tipo)
            .setComponent(ComponentName.unflattenFromString(TV)));
    }
    boolean entradaDisponible(String id) {
        try {
            TvInputManager manager=host.getSystemService(TvInputManager.class);
            if(manager!=null) for(TvInputInfo info:manager.getTvInputList()) if(info.isPassthroughInput() && id.equals(info.getId())) return true;
        } catch(RuntimeException ignored) {}
        return false;
    }
    private boolean entrada(String id) {
        try {
            TvInputManager manager=host.getSystemService(TvInputManager.class);
            if(manager!=null) for(TvInputInfo info:manager.getTvInputList()) {
                if(info.isPassthroughInput() && id.equals(info.getId()))
                    return ver(TvContract.buildChannelUriForPassthroughInput(id),"vnd.android.cursor.item/channel");
            }
        } catch(RuntimeException ignored) { /* El selector sigue disponible sin privilegios. */ }
        return false;
    }
    void acceso(int id) {
        boolean ok=false;
        if(id==7) ok=tv() || fuentes();
        if(id==8 || id==9) {
            ok=(id==8 ? ver(Uri.parse("content://android.media.tv/channel"),"vnd.android.cursor.dir/channel") :
                        ver(Uri.parse("content://android.media.tv/program"),"vnd.android.cursor.dir/program")) || tv() || fuentes();
        }
        if(id>=10 && id<=13) ok=entrada(ENTRADAS[id-10]) || fuentes();
        if(id==14) ok=fuentes();
        if(id==15) {
            ok=principal(MULTIMEDIA,Intent.CATEGORY_LEANBACK_LAUNCHER);
            if(!ok) { aviso("El gestor original no está disponible."); ajustes(5); return; }
        }
        if(id>=16 && id<=18) { ajustes(id-15); return; }
        if(!ok) aviso("Este acceso no está disponible ahora.");
    }
}
