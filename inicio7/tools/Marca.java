import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

// Recursos raster locales para los lanzadores de TV que no admiten banners vectoriales.
class Marca {
    static void marca(Graphics2D g, int x, int y, int lado) {
        Graphics2D p=(Graphics2D)g.create();
        p.translate(x,y);
        p.scale(lado/100.,lado/100.);
        p.translate(50,50); p.rotate(-.23); p.translate(-50,-50);
        p.setColor(new Color(0x95b366)); p.fillRoundRect(4,28,92,16,6,6); p.fillArc(4,9,92,83,180,180);
        p.setColor(new Color(0x0b0c0b)); p.fillArc(7,7,86,76,180,180);
        p.setColor(new Color(0xdfefb5)); p.fillArc(8,3,84,76,180,180);
        p.fillRoundRect(8,31,84,14,5,5);
        p.setColor(new Color(0x0b0c0b)); p.fillPolygon(new int[]{42,42,64},new int[]{39,63,51},3);
        p.setColor(new Color(0x566c40)); p.fillOval(24,42,5,10);p.fillOval(73,42,5,10);
        p.dispose();
    }
    public static void main(String[] args) throws Exception {
        File dir=new File(args[0],"drawable-xhdpi");
        dir.mkdirs();
        for(boolean banner:new boolean[]{false,true}) {
            int w=banner?320:192, h=banner?180:192;
            BufferedImage img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g=img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if(banner) {
                g.setPaint(new GradientPaint(0,0,new Color(0x35452b),320,150,new Color(0x0b0c0b)));
                g.fillRect(0,0,w,h);
                marca(g,112,12,96);
                g.setFont(new Font("Segoe UI",Font.BOLD,22));
                g.setColor(Color.WHITE);
                String rotulo="MOD - MELONAZO TV";
                g.drawString(rotulo,160-g.getFontMetrics().stringWidth(rotulo)/2,132);
            } else {
                g.setColor(new Color(0x171916));
                g.fillRoundRect(4,4,184,184,46,46);
                marca(g,43,20,106);
                g.setFont(new Font("Segoe UI",Font.BOLD,22));
                String rotulo="MOD - MELONAZO TV";
                while(g.getFontMetrics().stringWidth(rotulo)>158) g.setFont(g.getFont().deriveFont(g.getFont().getSize2D()-1f));
                g.setColor(Color.WHITE);
                g.drawString(rotulo,96-g.getFontMetrics().stringWidth(rotulo)/2,161);
            }
            g.dispose();
            ImageIO.write(img,"png",new File(dir,banner?"banner.png":"icono.png"));
        }
    }
}
