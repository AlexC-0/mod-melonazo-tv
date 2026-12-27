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
        p.setColor(new Color(0x66e5ce));
        p.fillRoundRect(0,0,100,100,27,27);
        p.setColor(new Color(0x102326));
        p.scale(100./28,100./28);
        p.fillPolygon(new int[]{5,5,9,14,19,23,23,19,19,14,9,9},
                      new int[]{21,7,7,14,7,7,21,21,14,21,14,21},12);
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
                g.setPaint(new GradientPaint(0,0,new Color(0x1d3439),320,150,new Color(0x101419)));
                g.fillRect(0,0,w,h);
                marca(g,24,58,64);
                g.setFont(new Font("Segoe UI",Font.BOLD,29));
                g.setColor(Color.WHITE);
                String nombre="MOD ALEX";
                while(g.getFontMetrics().stringWidth(nombre)>151) g.setFont(g.getFont().deriveFont(g.getFont().getSize2D()-1f));
                g.drawString(nombre,101,99);
                g.setColor(new Color(0x66e5ce));
                g.fillRoundRect(259,75,40,30,11,11);
                g.setFont(new Font("Segoe UI",Font.BOLD,19));
                g.setColor(new Color(0x102326));
                g.drawString("TV",279-g.getFontMetrics().stringWidth("TV")/2,97);
            } else {
                g.setColor(new Color(0x102326));
                g.fillRoundRect(4,4,184,184,46,46);
                marca(g,43,20,106);
                g.setFont(new Font("Segoe UI",Font.BOLD,22));
                String rotulo="MOD ALEX TV";
                while(g.getFontMetrics().stringWidth(rotulo)>158) g.setFont(g.getFont().deriveFont(g.getFont().getSize2D()-1f));
                g.setColor(Color.WHITE);
                g.drawString(rotulo,96-g.getFontMetrics().stringWidth(rotulo)/2,161);
            }
            g.dispose();
            ImageIO.write(img,"png",new File(dir,banner?"banner.png":"icono.png"));
        }
    }
}
