package es.inicio7.tv;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.FileDescriptor;
import java.io.PrintWriter;

public final class PanelRapidoActivity extends Activity {
    static final String INPUT="es.inicio7.tv.RAPIDO_INPUT", SET="es.inicio7.tv.RAPIDO_SET";
    private static final String AVANZADOS="es.inicio7.tv.RAPIDO_AVANZADOS";
    private static final String[] FUENTES={"MOD - MELONAZO TV","Canales / TDT","HDMI 1","HDMI 2","HDMI 3","AV","Fuentes originales"};
    private static final String[] AJUSTES={"Imagen","Sonido","Red","Bluetooth","Ajustes generales","Ajustes avanzados","Panel original de SET"};
    private LinearLayout contenido;
    private android.view.ViewTreeObserver.OnDrawListener observador;
    private final Runnable retirarDibujo=this::limpiarObservador;
    private Rutas rutas;
    private boolean input,dibujado;
    private long instanteDibujo=-1;
    private long evento,latencia=-1;
    private int seleccionado=0,reusos;
    private float densidad;
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        getWindow().setDimAmount(.25f);
        rutas=new Rutas(this);
        configurar(getIntent());
    }
    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);configurar(i);}
    @Override protected void onStart(){super.onStart();DiagnosticoAvisos.vista(true,true);}
    @Override protected void onStop(){DiagnosticoAvisos.vista(true,false);super.onStop();}
    @Override protected void onDestroy(){DiagnosticoAvisos.vista(true,false);limpiarObservador();super.onDestroy();}
    private void limpiarObservador(){
        if(contenido!=null){
            contenido.removeCallbacks(retirarDibujo);
            if(observador!=null&&contenido.getViewTreeObserver().isAlive())
                contenido.getViewTreeObserver().removeOnDrawListener(observador);
        }
        observador=null;
    }
    private int dp(float v){return Math.round(v*densidad);}
    private GradientDrawable fondo(int color){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(10));return d;
    }
    private StateListDrawable estado(){
        StateListDrawable d=new StateListDrawable();
        d.addState(new int[]{android.R.attr.state_focused},fondo(Tablero.ACENTO));
        d.addState(new int[]{},fondo(0xff232621));return d;
    }
    private TextView label(String texto,float tam,int color){
        TextView v=new TextView(this);v.setText(texto);v.setTextSize(tam);v.setTextColor(color);
        v.setGravity(Gravity.CENTER_VERTICAL);return v;
    }
    private void configurar(Intent i){
        boolean modo=INPUT.equals(i.getAction());
        if(!modo&&!SET.equals(i.getAction())){finish();return;}
        if(contenido!=null&&modo==input){
            reusos++;limpiarObservador();
            prepararMedida(i);
            observarDibujo();
            contenido.postInvalidate();
            return;
        }
        limpiarObservador();
        input=modo;
        android.util.DisplayMetrics metrics=getResources().getDisplayMetrics();
        densidad=metrics.density;
        prepararMedida(i);seleccionado=0;
        contenido=new LinearLayout(this);
        contenido.setOrientation(LinearLayout.VERTICAL);
        contenido.setBackgroundColor(0xff171916);contenido.setPadding(dp(18),dp(12),dp(18),dp(12));
        TextView titulo=label(input?"Fuentes":"Ajustes rápidos",22,Color.WHITE);
        contenido.addView(titulo,new LinearLayout.LayoutParams(-1,dp(36)));
        String[] opciones=input?FUENTES:AJUSTES;
        ColorStateList textoOpcion=new ColorStateList(new int[][]{{android.R.attr.state_focused},{}},new int[]{0xff0b0c0b,Color.WHITE});
        View primera=null;
        for(int p=0;p<opciones.length;p++){
            final int n=p;
            TextView item=label(opciones[p],17,Color.WHITE);
            item.setPadding(dp(16),0,dp(16),0);item.setFocusable(true);item.setFocusableInTouchMode(true);item.setClickable(true);
            item.setBackground(estado());item.setDefaultFocusHighlightEnabled(false);
            item.setTextColor(textoOpcion);
            item.setOnFocusChangeListener((view,foco)->{if(foco)seleccionado=n;});
            item.setOnClickListener(v->elegir(n));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(43));lp.topMargin=dp(4);
            contenido.addView(item,lp);
            if(primera==null)primera=item;
        }
        contenido.addView(label("Atrás para volver",13,Tablero.SUAVE),new LinearLayout.LayoutParams(-1,dp(30)));
        setContentView(contenido);
        getWindow().setLayout(Math.min(dp(370),metrics.widthPixels-dp(40)),WindowManager.LayoutParams.WRAP_CONTENT);
        if(primera!=null)primera.requestFocus();
        observarDibujo();
    }
    private void prepararMedida(Intent i){
        evento=i.getLongExtra("evento",-1);dibujado=false;instanteDibujo=-1;latencia=-1;
    }
    private void observarDibujo(){
        final View raiz=contenido;
        observador=new android.view.ViewTreeObserver.OnDrawListener(){
            @Override public void onDraw(){
                if(!dibujado && raiz==contenido){
                    dibujado=true;instanteDibujo=SystemClock.uptimeMillis();
                    completarMedida();
                    raiz.post(retirarDibujo);
                }
            }
        };
        raiz.getViewTreeObserver().addOnDrawListener(observador);
    }
    private void completarMedida(){
        // Primer dibujo y foco pueden llegar en distinto orden.
        if(!dibujado || !hasWindowFocus() || contenido==null || contenido.findFocus()==null || latencia>=0)return;
        long ahora=Math.max(instanteDibujo,SystemClock.uptimeMillis());
        if(evento>=0&&ahora>=evento)latencia=ahora-evento;
    }
    @Override public void onWindowFocusChanged(boolean foco){
        super.onWindowFocusChanged(foco);
        DiagnosticoAvisos.foco(true,foco);
        if(foco&&contenido!=null){completarMedida();if(!dibujado)contenido.postInvalidate();}
    }
    private void tablero(boolean avanzado){
        Intent i=new Intent(this,InicioActivity.class).setAction(avanzado?AVANZADOS:Intent.ACTION_MAIN)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }
    static boolean avanzado(Intent i){return i!=null&&AVANZADOS.equals(i.getAction());}
    private void elegir(int id){
        if(input){
            if(id==0)tablero(false);else if(id==1)rutas.acceso(7);else if(id<=5)rutas.acceso(id+8);
            else {Redireccion.original();if(!rutas.selectorNativo())Redireccion.regreso();}
        }else{
            if(id<=3)rutas.ajustes(id+1);
            else if(id==4)rutas.ajustes(0);
            else if(id==5)tablero(true);
            else rutas.dashboard();
        }
        finish();
    }
    @Override public void dump(String prefijo,FileDescriptor fd,PrintWriter out,String[] args){
        out.println(prefijo+"MELONAZO_RAPIDO modo="+(input?"INPUT":"SET")+" foco="+(hasWindowFocus()&&contenido!=null&&contenido.findFocus()!=null?1:0)+" dibujo="+(dibujado?1:0)+" opcion="+seleccionado+" latenciaMs="+latencia+" reusos="+reusos);
    }
}
