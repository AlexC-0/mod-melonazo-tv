package es.inicio7.tv;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextClock;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class Tablero extends FrameLayout {
    static final int TINTA=0xffffffff, SUAVE=0xffc2c7bd, ACENTO=0xffdfefb5, FONDO=0xff0b0c0b;
    static final String[] TITULOS={"Aplicaciones","Accesos rápidos"};
    private static Path dibujo(int id) {
        Path p=new Path();
        switch(id) {
            case 0: p.moveTo(3f,5f); p.lineTo(21f,5f); p.lineTo(21f,18f); p.lineTo(3f,18f); p.close(); p.moveTo(9f,21f); p.lineTo(15f,21f); p.moveTo(10f,9f); p.lineTo(15f,11.5f); p.lineTo(10f,14f); p.close(); break;
            case 1: p.moveTo(8f,6f); p.lineTo(21f,6f); p.moveTo(8f,12f); p.lineTo(21f,12f); p.moveTo(8f,18f); p.lineTo(21f,18f); p.moveTo(3f,6f); p.lineTo(4f,6f); p.moveTo(3f,12f); p.lineTo(4f,12f); p.moveTo(3f,18f); p.lineTo(4f,18f); break;
            case 2: p.moveTo(5f,5f); p.lineTo(19f,5f); p.quadTo(21f,5f,21f,7f); p.lineTo(21f,19f); p.quadTo(21f,21f,19f,21f); p.lineTo(5f,21f); p.quadTo(3f,21f,3f,19f); p.lineTo(3f,7f); p.quadTo(3f,5f,5f,5f); p.close(); p.moveTo(3f,10f); p.lineTo(21f,10f); p.moveTo(8f,3f); p.lineTo(8f,7f); p.moveTo(16f,3f); p.lineTo(16f,7f); p.moveTo(8f,14f); p.lineTo(11f,14f); p.moveTo(14f,14f); p.lineTo(16f,14f); p.moveTo(8f,17f); p.lineTo(11f,17f); break;
            case 3: p.moveTo(3f,7f); p.lineTo(21f,7f); p.lineTo(21f,13f); p.lineTo(17f,17f); p.lineTo(7f,17f); p.lineTo(3f,13f); p.close(); p.moveTo(7f,11f); p.lineTo(17f,11f); break;
            case 4: p.moveTo(3f,7f); p.lineTo(21f,7f); p.lineTo(21f,13f); p.lineTo(17f,17f); p.lineTo(7f,17f); p.lineTo(3f,13f); p.close(); p.moveTo(7f,11f); p.lineTo(17f,11f); break;
            case 5: p.moveTo(3f,7f); p.lineTo(21f,7f); p.lineTo(21f,13f); p.lineTo(17f,17f); p.lineTo(7f,17f); p.lineTo(3f,13f); p.close(); p.moveTo(7f,11f); p.lineTo(17f,11f); break;
            case 6: p.moveTo(12f,2f); p.lineTo(12f,7f); p.moveTo(8f,7f); p.lineTo(16f,7f); p.lineTo(16f,15f); p.quadTo(16f,17f,14f,17f); p.lineTo(10f,17f); p.quadTo(8f,17f,8f,15f); p.close(); p.moveTo(8f,10f); p.lineTo(16f,10f); p.moveTo(12f,17f); p.lineTo(12f,22f); break;
            case 7: p.moveTo(4f,8f); p.lineTo(4f,5f); p.quadTo(4f,3f,6f,3f); p.lineTo(19f,3f); p.quadTo(21f,3f,21f,5f); p.lineTo(21f,19f); p.quadTo(21f,21f,19f,21f); p.lineTo(6f,21f); p.quadTo(4f,21f,4f,19f); p.lineTo(4f,16f); p.moveTo(2f,12f); p.lineTo(15f,12f); p.moveTo(11f,8f); p.lineTo(15f,12f); p.lineTo(11f,16f); break;
            case 8: p.moveTo(2f,7f); p.lineTo(2f,5f); p.quadTo(2f,4f,4f,4f); p.lineTo(9f,4f); p.lineTo(12f,7f); p.lineTo(20f,7f); p.quadTo(22f,7f,22f,9f); p.lineTo(22f,18f); p.quadTo(22f,20f,20f,20f); p.lineTo(4f,20f); p.quadTo(2f,20f,2f,18f); p.close(); p.moveTo(10f,11f); p.lineTo(15f,13.5f); p.lineTo(10f,16f); p.close(); break;
            case 9: p.moveTo(3f,6f); p.quadTo(3f,4f,5f,4f); p.lineTo(19f,4f); p.quadTo(21f,4f,21f,6f); p.lineTo(21f,18f); p.quadTo(21f,20f,19f,20f); p.lineTo(5f,20f); p.quadTo(3f,20f,3f,18f); p.close(); p.moveTo(3f,17f); p.lineTo(9f,11f); p.lineTo(14f,16f); p.lineTo(17f,13f); p.lineTo(21f,17f); p.moveTo(15f,8f); p.lineTo(16f,8f); break;
            case 10: p.moveTo(3f,9f); p.lineTo(7f,9f); p.lineTo(13f,4f); p.lineTo(13f,20f); p.lineTo(7f,15f); p.lineTo(3f,15f); p.close(); p.moveTo(16f,9f); p.quadTo(19f,12f,16f,15f); p.moveTo(19f,6f); p.quadTo(25f,12f,19f,18f); break;
            case 11: p.moveTo(2f,8f); p.quadTo(12f,-1f,22f,8f); p.moveTo(5f,12f); p.quadTo(12f,5f,19f,12f); p.moveTo(8f,16f); p.quadTo(12f,12f,16f,16f); p.moveTo(12f,20f); p.lineTo(12f,19.6f); break;
            case 12: p.moveTo(3f,6f); p.lineTo(7f,6f); p.moveTo(11f,6f); p.lineTo(21f,6f); p.moveTo(3f,12f); p.lineTo(14f,12f); p.moveTo(18f,12f); p.lineTo(21f,12f); p.moveTo(3f,18f); p.lineTo(6f,18f); p.moveTo(10f,18f); p.lineTo(21f,18f); p.moveTo(7f,4f); p.lineTo(11f,4f); p.lineTo(11f,8f); p.lineTo(7f,8f); p.close(); p.moveTo(14f,10f); p.lineTo(18f,10f); p.lineTo(18f,14f); p.lineTo(14f,14f); p.close(); p.moveTo(6f,16f); p.lineTo(10f,16f); p.lineTo(10f,20f); p.lineTo(6f,20f); p.close(); break;
            case 14: p.moveTo(6,5); p.quadTo(2,5,1,19); p.quadTo(1,23,5,20); p.lineTo(9,16); p.lineTo(15,16); p.lineTo(19,20); p.quadTo(23,23,23,19); p.quadTo(22,5,18,5); p.lineTo(6,5); p.moveTo(5,11); p.lineTo(11,11); p.moveTo(8,8); p.lineTo(8,14); p.moveTo(17,10); p.lineTo(18,10); p.moveTo(19,13); p.lineTo(20,13); break;
            case 13: p.moveTo(5,21); p.lineTo(5,7); p.lineTo(9,7); p.lineTo(14,14); p.lineTo(19,7); p.lineTo(23,7); p.lineTo(23,21); p.lineTo(19,21); p.lineTo(19,14); p.lineTo(14,21); p.lineTo(9,14); p.lineTo(9,21); p.close(); break;
        }
        return p;
    }
    static final Typeface MEDIUM=Typeface.create("sans-serif-medium",Typeface.NORMAL);
    static final Typeface BOLD=Typeface.create("sans-serif",Typeface.BOLD);
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    final Tarjeta[] tarjetas=new Tarjeta[14];
    final TextClock reloj;
    final Panel panel;
    boolean pistas=true;
    boolean atajosLocales=true;
    String fecha;
    private final SimpleDateFormat formatoFecha=new SimpleDateFormat("EEEE, d 'de' MMMM",new Locale("es","ES"));
    float unidad,dx,dy;
    private Shader brillo;
    private final android.graphics.drawable.Drawable marca=getContext().getDrawable(R.drawable.ic_melonazo);

    Tablero(Context ctx) {
        super(ctx);
        setWillNotDraw(false); setClipChildren(false); setClipToPadding(false);
        setBackgroundColor(FONDO);
        for(int i=0;i<tarjetas.length;i++) {
            tarjetas[i]=new Tarjeta(ctx,i,Rutas.NOMBRES[i]);
            addView(tarjetas[i]);
        }
        reloj=new TextClock(ctx);
        reloj.setFormat12Hour("HH:mm"); reloj.setFormat24Hour("HH:mm");
        reloj.setTextColor(TINTA); reloj.setTypeface(MEDIUM);
        reloj.setIncludeFontPadding(false); reloj.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        reloj.setSingleLine(true); reloj.setFocusable(false);
        addView(reloj);
        panel=new Panel(ctx); panel.setVisibility(GONE); addView(panel);
        fecha();
    }
    void fecha() {
        formatoFecha.setTimeZone(java.util.TimeZone.getDefault());
        String f=formatoFecha.format(new Date());
        String hoy=Character.toUpperCase(f.charAt(0))+f.substring(1);
        if(!hoy.equals(fecha)){fecha=hoy;invalidate();}
    }
    private void situar(View v,float x,float y,float w,float h) {
        int l=Math.round(dx+x*unidad), t=Math.round(dy+y*unidad);
        int r=Math.round(dx+(x+w)*unidad), b=Math.round(dy+(y+h)*unidad);
        v.measure(MeasureSpec.makeMeasureSpec(r-l,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(b-t,MeasureSpec.EXACTLY));
        v.layout(l,t,r,b);
    }
    @Override protected void onLayout(boolean cambio,int l,int t,int r,int b) {
        unidad=Math.min((r-l)/960f,(b-t)/540f);
        dx=((r-l)-960*unidad)/2; dy=((b-t)-540*unidad)/2;
        for(int i=0;i<14;i++) {
            int fila=i/7, col=i%7;
            situar(tarjetas[i],50+col*125f,fila==0?145:333,111,fila==0?124:108);
        }
        reloj.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,unidad*22);
        situar(reloj,840,27,72,35);
        if(panel.getVisibility()==VISIBLE) situar(panel,0,0,960,540);
    }
    @Override protected void onDraw(Canvas c) {
        c.save(); c.translate(dx,dy); c.scale(unidad,unidad);
        if(brillo==null) brillo=new RadialGradient(940,510,780,0xff222a1c,FONDO,Shader.TileMode.CLAMP);
        p.setShader(brillo); c.drawRect(0,0,960,540,p); p.setShader(null);
        marca.setBounds(45,24,97,76);
        marca.draw(c);
        texto(c,p,"MOD - MELONAZO TV",105,58,25,TINTA,BOLD,Paint.Align.LEFT);
        texto(c,p,fecha,819,49,14,SUAVE,Typeface.DEFAULT,Paint.Align.RIGHT);
        p.setColor(0xff42473c); c.drawRect(837,36,838,54,p);
        for(int i=0;i<2;i++) {
            float y=i==0?120:309;
            texto(c,p,TITULOS[i],50,y,21,TINTA,MEDIUM,Paint.Align.LEFT);
        }
        if(pistas) {
            p.setColor(0xff42473c); c.drawRect(48,480,912,481,p);
            tecla(c,48,494,28,"OK"); texto(c,p,"Abrir",84,507,12,SUAVE,Typeface.DEFAULT,Paint.Align.LEFT);
            tecla(c,136,494,43,"Atrás"); texto(c,p,"Volver",187,507,12,SUAVE,Typeface.DEFAULT,Paint.Align.LEFT);
            if(atajosLocales)texto(c,p,"Mantén OK · Fuentes     Mantén Atrás · Ajustes",475,507,11.5f,SUAVE,Typeface.DEFAULT,Paint.Align.CENTER);
            texto(c,p,"Cruceta para moverte",912,507,12,SUAVE,Typeface.DEFAULT,Paint.Align.RIGHT);
        }
        c.restore();
    }
    private void tecla(Canvas c,float x,float y,float w,String txt) {
        p.setColor(0xff232621); c.drawRoundRect(x,y,x+w,y+18,5,5,p);
        texto(c,p,txt,x+w/2,y+13,11,TINTA,MEDIUM,Paint.Align.CENTER);
    }
    static void texto(Canvas c,Paint p,String s,float x,float y,float size,int color,Typeface tipo,Paint.Align dir) {
        p.setStyle(Paint.Style.FILL); p.setColor(color); p.setTypeface(tipo); p.setTextAlign(dir);
        p.setTextSize(size); c.drawText(s,x,y,p);
    }

    static final class Tarjeta extends View {
        final int indice;
        private String titulo;
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        private final Path figura;
        private final RectF destino=new RectF();
        private Bitmap imagen;
        private boolean disponible=true;
        Tarjeta(Context ctx,int id,String nombre) {
            super(ctx); indice=id; titulo=nombre;
            figura=id<7?null:dibujo(new int[]{0,1,2,14,7,8,12}[id-7]);
            setContentDescription(nombre); setFocusable(true); setClickable(true);
            setDefaultFocusHighlightEnabled(false);
        }
        void nombre(String texto) {
            if(titulo.equals(texto))return;
            titulo=texto;
            describir();invalidate();
        }
        void actualizar(Bitmap b,boolean hay) {
            if(imagen==b&&disponible==hay)return;
            imagen=b; disponible=hay;
            describir();invalidate();
        }
        private void describir(){setContentDescription(disponible?titulo:titulo+", no disponible. Pulsa OK para reintentar");}
        @Override public CharSequence getAccessibilityClassName() { return "android.widget.Button"; }
        @Override protected void onFocusChanged(boolean f,int dir,Rect anterior) {
            super.onFocusChanged(f,dir,anterior);
            // Foco inmediato: el contorno y la superficie cambian sin animación.
            invalidate();
        }
        @Override protected void onDraw(Canvas c) {
            boolean f=isFocused(), app=indice<7;
            float w=111, h=app?87:74, r=10;
            c.save(); c.scale(getWidth()/w,getHeight()/(app?124f:108f));
            // Contorno interior, con espacio reservado para la ampliación entre tarjetas.
            destino.set(0,0,w,h);
            p.setStyle(Paint.Style.FILL); p.setColor(f?ACENTO:(app?0xff35452b:0xff232621));
            c.drawRoundRect(destino,r,r,p);
            if(app) {
                if(imagen!=null && disponible) {
                    destino.set(19,8,92,79);
                    p.setColor(Color.WHITE);
                    c.drawBitmap(imagen,null,destino,p);
                    destino.set(0,0,w,h);
                } else {
                    texto(c,p,disponible?titulo.substring(0,1):"Reintentar",w/2,disponible?52:47,
                        disponible?26:13,f?FONDO:ACENTO,MEDIUM,Paint.Align.CENTER);
                }
                texto(c,p,titulo,w/2,115,15,f?ACENTO:TINTA,MEDIUM,Paint.Align.CENTER);
            } else {
                c.save(); c.translate(w/2-17,19); c.scale(1.42f,1.42f);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.7f);
                p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
                p.setColor(f?FONDO:ACENTO); c.drawPath(figura,p); c.restore();
                texto(c,p,titulo,w/2,99,15,f?ACENTO:TINTA,MEDIUM,Paint.Align.CENTER);
            }
            if(f) {
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3.9f); p.setColor(FONDO);
                c.drawRoundRect(2.1f,2.1f,w-2.1f,h-2.1f,r-2,r-2,p);
                p.setStrokeWidth(2.25f); p.setColor(ACENTO);
                c.drawRoundRect(1.15f,1.15f,w-1.15f,h-1.15f,r-1,r-1,p);
            }
            c.restore();
        }
    }

    static final class Panel extends FrameLayout {
        final android.widget.TextView[] filas=new android.widget.TextView[9];
        String titulo,subtitulo;
        int cantidad,actualizaciones,reusos;
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Panel(Context ctx) {
            super(ctx); setBackgroundColor(0xc00b0c0b); setWillNotDraw(false);
            ColorStateList textoOpcion=new ColorStateList(new int[][]{{android.R.attr.state_focused},{}},new int[]{FONDO,TINTA});
            for(int i=0;i<filas.length;i++) {
                android.widget.TextView t=new android.widget.TextView(ctx);
                t.setGravity(Gravity.CENTER_VERTICAL); t.setTypeface(MEDIUM);
                t.setSingleLine(true); t.setEllipsize(TextUtils.TruncateAt.END);
                t.setFocusable(true); t.setClickable(true); t.setDefaultFocusHighlightEnabled(false);
                StateListDrawable estado=new StateListDrawable();
                estado.addState(new int[]{android.R.attr.state_focused},fondo(ACENTO));
                estado.addState(new int[]{},fondo(0xff232621));
                t.setBackground(estado);
                t.setTextColor(textoOpcion);
                filas[i]=t; addView(t);
            }
        }
        private android.graphics.drawable.GradientDrawable fondo(int color) {
            android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
            d.setCornerRadius(8*getResources().getDisplayMetrics().density); d.setColor(color); return d;
        }
        void mostrar(String title,String subtitle,String[] items) {
            boolean cabecera=!TextUtils.equals(titulo,title)||!TextUtils.equals(subtitulo,subtitle);
            boolean estructura=cantidad!=items.length;
            boolean cambios=cabecera||estructura||getVisibility()!=VISIBLE;
            titulo=title; subtitulo=subtitle; cantidad=items.length;
            for(int i=0;i<filas.length;i++) {
                int visibilidad=i<cantidad?VISIBLE:GONE;
                if(filas[i].getVisibility()!=visibilidad){filas[i].setVisibility(visibilidad);cambios=true;}
                if(i<cantidad&&!TextUtils.equals(filas[i].getText(),items[i])){filas[i].setText(items[i]);cambios=true;}
            }
            if(!cambios){reusos++;return;}
            actualizaciones++;
            if(getVisibility()!=VISIBLE)setVisibility(VISIBLE);
            if(estructura)requestLayout();
            if(cabecera||estructura)invalidate();
        }
        @Override protected void onLayout(boolean cambio,int l,int t,int r,int b) {
            float u=(r-l)/960f;
            for(int i=0;i<cantidad;i++) {
                android.widget.TextView v=filas[i];
                int salto=cantidad>7?42:52, alto=cantidad>7?36:43;
                int y=104+salto*i;
                v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,15*u);
                v.setPadding((int)(16*u),0,(int)(12*u),0);
                v.measure(MeasureSpec.makeMeasureSpec((int)(307*u),MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec((int)(alto*u),MeasureSpec.EXACTLY));
                v.layout((int)(605*u),(int)(y*u),(int)(912*u),(int)((y+alto)*u));
            }
        }
        @Override protected void onDraw(Canvas c) {
            c.save(); c.scale(getWidth()/960f,getHeight()/540f);
            p.setColor(0xff171916); c.drawRect(574,0,960,540,p);
            texto(c,p,titulo,605,55,23,TINTA,BOLD,Paint.Align.LEFT);
            texto(c,p,subtitulo,605,81,12.5f,SUAVE,Typeface.DEFAULT,Paint.Align.LEFT);
            texto(c,p,"Atrás para volver",605,502,13,SUAVE,Typeface.DEFAULT,Paint.Align.LEFT);
            c.restore();
        }
    }
}
