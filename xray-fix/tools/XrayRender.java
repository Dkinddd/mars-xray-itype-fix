package mars.tools;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.*;
import java.util.List;
import javax.imageio.ImageIO;

/** Renders the final X-Ray datapath state for one instruction, using the real
 *  Vertex objects MARS builds and the same fillRect track logic as paintComponent. */
public class XrayRender {

    public static void main(String[] args) throws Exception {
        String code = args[0], outPath = args[1], caption = args[2];

        Class<?> xr = Class.forName("mars.tools.MipsXray");
        Object tool = xr.getDeclaredConstructor().newInstance();
        Class<?> da = Class.forName("mars.tools.MipsXray$DatapathAnimation");
        Constructor<?> ctor = da.getDeclaredConstructor(xr, String.class);
        ctor.setAccessible(true);
        Object anim = ctor.newInstance(tool, code);

        Field vlf = da.getDeclaredField("vertexList");
        vlf.setAccessible(true);
        List<?> list = (List<?>) vlf.get(anim);

        BufferedImage bg = ImageIO.read(XrayRender.class.getResource("/images/datapath.png"));
        BufferedImage img = new BufferedImage(bg.getWidth(), bg.getHeight() + 34,
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        g.drawImage(bg, 0, 34, null);
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.drawString(caption, 10, 22);
        g.translate(0, 34);

        Class<?> vx = Class.forName("mars.tools.MipsXray$Vertex");
        Method gInit = vx.getMethod("getInit"), gEnd = vx.getMethod("getEnd"),
               gOpp = vx.getMethod("getOppositeAxis"), gMovX = vx.getMethod("isMovingXaxis"),
               gCol = vx.getMethod("getColor"), gIsTxt = vx.getMethod("isText");

        int drawn = 0;
        for (Object v : list) {
            if ((Boolean) gIsTxt.invoke(v)) continue;          // skip label vertices
            int init = (Integer) gInit.invoke(v), end = (Integer) gEnd.invoke(v),
                opp = (Integer) gOpp.invoke(v);
            g.setColor((Color) gCol.invoke(v));
            int lo = Math.min(init, end), hi = Math.max(init, end);
            for (int t = lo; t < hi; t++) {
                if ((Boolean) gMovX.invoke(v)) g.fillRect(t, opp, 3, 3);
                else                           g.fillRect(opp, t, 3, 3);
            }
            drawn++;
        }
        g.dispose();
        ImageIO.write(img, "png", new File(outPath));
        System.out.println("wrote " + outPath + "  (" + drawn + " wire vertices drawn)");
    }
}
