package es.inicio7.tv;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import org.json.JSONObject;

/** Control técnico protegido por DUMP; opera únicamente sobre el registro privado. */
public final class ControlAvisos extends BroadcastReceiver {
    static final String ACCION="es.inicio7.tv.DIAGNOSTICO_AVISOS";
    @Override public void onReceive(Context c,Intent i){
        if(i==null||!ACCION.equals(i.getAction()))return;
        try{
            String op=i.getStringExtra("operacion");
            boolean ok=true;
            if("activar".equals(op))ok=DiagnosticoAvisos.activar(c,i.getIntExtra("minutos",0),
                i.getLongExtra("archivadoInicio",-1),i.getIntExtra("archivadoTotal",-1));
            else if("desactivar".equals(op))DiagnosticoAvisos.detener(c,"manual");
            else if(!"estado".equals(op)&&!"consultar".equals(op)){setResultCode(1700);return;}
            JSONObject data=DiagnosticoAvisos.estado(c,"consultar".equals(op));
            setResultCode(ok?1701:1702);
            setResultData(data.toString());
        }catch(Exception e){setResultCode(1700);}
    }
}
