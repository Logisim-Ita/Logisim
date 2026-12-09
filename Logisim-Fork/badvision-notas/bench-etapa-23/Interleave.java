import java.io.File;
import java.lang.reflect.Method;
import java.net.*;
import java.util.*;
import java.awt.image.BufferedImage;

/** java -Dbench.root=. -Dbench.cp=<jars separated by the path separator> -cp work Interleave ...
 *  args: theme(on|off) scale reps png-prefix name1 name2 ... ; runs frames of each build interleaved in one JVM. */
public class Interleave {
    public static void main(String[] a) throws Exception {
        boolean theme = a[0].equals("on"); double scale = Double.parseDouble(a[1]); int reps = Integer.parseInt(a[2]); String pngPrefix = a[3];
        String S = System.getProperty("bench.root", ".") + "/"; // folder with work/<build>/ and work/bench_<build>/
        List<URL> libs = new ArrayList<URL>();
        for (String p : System.getProperty("bench.cp").split(File.pathSeparator)) libs.add(new File(p).toURI().toURL());
        int n = a.length - 4;
        Runnable[] r = new Runnable[n]; BufferedImage[] imgs = new BufferedImage[n];
        for (int i = 0; i < n; i++) {
            List<URL> u = new ArrayList<URL>();
            u.add(new File(S + "work/bench_" + a[4 + i] + "/").toURI().toURL());
            u.add(new File(S + "work/" + a[4 + i] + "/").toURI().toURL());
            u.addAll(libs);
            URLClassLoader cl = new URLClassLoader(u.toArray(new URL[0]), ClassLoader.getPlatformClassLoader());
            Class<?> c = cl.loadClass("DrawBench");
            r[i] = (Runnable) c.getMethod("make", boolean.class, double.class).invoke(null, theme, scale);
            imgs[i] = (BufferedImage) c.getField("lastImage").get(null);
        }
        long[][] t = new long[n][reps];
        java.lang.management.ThreadMXBean mx = java.lang.management.ManagementFactory.getThreadMXBean();
        for (int rep = 0; rep < reps; rep++) {
            for (int i = 0; i < n; i++) {
                int k = (i + rep) % n; // rotate order
                long t0 = mx.getCurrentThreadCpuTime(); r[k].run(); t[k][rep] = mx.getCurrentThreadCpuTime() - t0;
            }
        }
        for (int i = 0; i < n; i++) {
            long[] x = Arrays.copyOfRange(t[i], reps / 3, reps); Arrays.sort(x);
            double sum = 0; for (long v : x) sum += v;
            System.out.printf("%-8s theme=%s median %.2f ms  mean %.2f ms  p10 %.2f ms%n", a[4 + i], a[0], x[x.length / 2] / 1e6, sum / x.length / 1e6, x[x.length / 10] / 1e6);
            if (!pngPrefix.equals("-")) javax.imageio.ImageIO.write(imgs[i], "png", new File(pngPrefix + a[4 + i] + "_" + a[0] + ".png"));
        }
        System.exit(0);
    }
}
