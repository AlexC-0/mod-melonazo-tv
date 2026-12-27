package es.inicio7.tv;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// Única operación de rescate invocable por el PC. No tiene ruta de activación.
public final class Pausa extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent i) {
        if(i==null || !"es.inicio7.tv.PAUSA".equals(i.getAction()))return;
        if(Redireccion.pausar(c))setResultCode(1501);
    }
}
