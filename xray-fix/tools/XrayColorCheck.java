package mars.tools;

import java.awt.Color;
import java.lang.reflect.*;
import java.util.*;

/** Drives the real DatapathAnimation code path and prints the colour each
 *  vertex of interest gets for a given instruction word. */
public class XrayColorCheck {

    static final int[] WATCH = {20, 21, 44, 50, 51, 52, 53, 54, 55, 56, 59, 73, 74};

    public static void main(String[] args) throws Exception {
        String[] cases = {
            "00100100000101000000000000000110|addiu $s4, $zero, 6",
            "00000010001100100100000000100000|add   $t0, $s1, $s2",
            "10001100000101000000000000000000|lw    $s4, 0($zero)",
            "10101100000101000000000000000000|sw    $s4, 0($zero)",
        };
        for (String c : cases) {
            int bar = c.indexOf(124); String code = c.substring(0, bar), label = c.substring(bar + 1);
            System.out.println("=== " + label + "   opcode=" + code.substring(0, 6)
                    + " rt=" + code.substring(11, 16) + " ===");
            run(code);
            System.out.println();
        }
    }

    static void run(String code) throws Exception {
        Class<?> xr = Class.forName("mars.tools.MipsXray");
        Object tool = xr.getDeclaredConstructor().newInstance();
        Class<?> da = Class.forName("mars.tools.MipsXray$DatapathAnimation");
        Constructor<?> ctor = da.getDeclaredConstructor(xr, String.class);
        ctor.setAccessible(true);
        Object anim = ctor.newInstance(tool, code);

        Method imp = da.getDeclaredMethod("importXmlDatapathMap", String.class, String.class);
        imp.setAccessible(true);
        // constructor already imports the datapath map via loadHashMapValues()

        Field vl = da.getDeclaredField("vertexList");
        vl.setAccessible(true);
        List<?> list = (List<?>) vl.get(anim);
        System.out.println("  vertices loaded: " + list.size());

        Class<?> vx = Class.forName("mars.tools.MipsXray$Vertex");
        Method getIdx = vx.getMethod("getNumIndex"), getNm = vx.getMethod("getName"),
               getCol = vx.getMethod("getColor");
        for (Object o : list) {
            int idx = (Integer) getIdx.invoke(o);
            for (int w : WATCH) {
                if (w != idx) continue;
                Color col = (Color) getCol.invoke(o);
                System.out.printf("  v%-3d %-22s %-18s %s%n", idx, getNm.invoke(o),
                        col.getRed() + "," + col.getGreen() + "," + col.getBlue(), describe(col));
            }
        }
    }

    static String describe(Color c) {
        if (c.equals(new Color(100, 100, 100))) return "XAM  (Inactive)";
        if (c.equals(new Color(255, 0, 0)))     return "DO   (Active)";
        if (c.equals(new Color(0, 0, 255)))     return "XANH DAM  (duong rt)";
        if (c.equals(new Color(0, 191, 255)))   return "XANH NHAT (duong rd)";
        if (c.equals(new Color(255, 127, 36)))  return "CAM  (bit 15-11, khong duoc chon)";
        if (c.equals(new Color(139, 115, 85)))  return "NAU  (hang so sign-extend)";
        if (c.equals(new Color(255, 255, 0)))   return "VANG (gia tri thanh ghi 2)";
        return "";
    }
}
