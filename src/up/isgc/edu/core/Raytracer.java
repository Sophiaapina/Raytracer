package up.isgc.edu.core;

import up.isgc.edu.Lights.Light;
import up.isgc.edu.math.Vector3D;
import up.isgc.edu.objects.Object3D;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

public class Raytracer {

    private Scene scene;
    private Camera camera;
    private Color background;
    private List<Light> lights = new ArrayList<>();
    private double ambientStrength = 0.015;
    private static final double EXPOSURE     = 0.28;

    private static final double SHADOW_BIAS  = 1e-4;
    private static final int    MAX_DEPTH    = 6;
    private static final int    SHADOW_SAMPLES = 8;
    private static final int    AA_SAMPLES   = 4;

    private static final ThreadLocal<Random> TL_RNG =
            ThreadLocal.withInitial(Random::new);

    public Raytracer(Scene scene, Camera camera, Color background) {
        this.scene      = scene;
        this.camera     = camera;
        this.background = background;
    }

    public void addLight(Light light) { lights.add(light); }

    // sombras

    private double shadowFactor(Vector3D point, Light light) {
        Vector3D dir    = light.directionFrom(point).normalize();
        Vector3D origin = point.add(dir.scale(SHADOW_BIAS));
        double maxD     = light.distanceFrom(point);
        return scene.anyIntersection(new Ray(origin, dir), maxD) ? 0.0 : 1.0;
    }

    // iluminacion

    private double[] localPhong(Intersection hit, Ray ray) {
        Object3D obj = hit.object;
        Vector3D N   = hit.normal.normalize();
        Vector3D V   = ray.direction.scale(-1).normalize();
        Color base   = obj.getColor(hit.point);

        double br = base.getRed()   / 255.0;
        double bg = base.getGreen() / 255.0;
        double bb = base.getBlue()  / 255.0;

        double r = ambientStrength * obj.ambient * br;
        double g = ambientStrength * obj.ambient * bg;
        double b = ambientStrength * obj.ambient * bb;

        for (Light light : lights) {
            double shadow = shadowFactor(hit.point, light);
            if (shadow <= 0.001) continue;
            Vector3D L   = light.directionFrom(hit.point);
            double NdotL = Math.max(0, N.dot(L));
            if (NdotL <= 0) continue;
            Vector3D R   = N.scale(2*NdotL).subtract(L).normalize();
            double RdotV = Math.max(0, R.dot(V));
            double diff  = obj.diffuse  * NdotL;
            double spec  = obj.specular * Math.pow(RdotV, obj.shininess);
            double lr = light.color.getRed()   / 255.0;
            double lg = light.color.getGreen() / 255.0;
            double lb = light.color.getBlue()  / 255.0;
            double li = light.intensity * light.attenuation(hit.point) * shadow;
            r += li * (diff * br * lr + spec * lr);
            g += li * (diff * bg * lg + spec * lg);
            b += li * (diff * bb * lb + spec * lb);
        }
        return new double[]{r, g, b};
    }

    // trace ray

    private Color traceRay(Ray ray, int depth) {
        if (depth > MAX_DEPTH) return background;

        Intersection hit = scene.closestIntersection(ray, camera);
        if (hit == null) return background;

        Object3D obj = hit.object;
        Vector3D N   = hit.normal.normalize();
        double[] local = localPhong(hit, ray);
        double rr = local[0], rg = local[1], rb = local[2];

        // Reflexión y fresnel
        if (obj.reflectivity > 0 && depth < MAX_DEPTH) {
            Vector3D I    = ray.direction.normalize();
            Vector3D refl = I.subtract(N.scale(2*I.dot(N))).normalize();
            Color reflColor = traceRay(
                    new Ray(hit.point.add(refl.scale(SHADOW_BIAS)), refl), depth+1);
            double fresnel = Math.pow(1.0 - Math.max(0, -I.dot(N)), 5.0);
            double rf = obj.reflectivity + (1.0-obj.reflectivity)*fresnel;
            rr = rr*(1-rf) + (reflColor.getRed()  /255.0)*rf;
            rg = rg*(1-rf) + (reflColor.getGreen()/255.0)*rf;
            rb = rb*(1-rf) + (reflColor.getBlue() /255.0)*rf;
        }

        // Refraccion
        if (obj.transparency > 0 && depth < MAX_DEPTH) {
            Vector3D I   = ray.direction.normalize();
            double cosI  = -N.dot(I);
            boolean entering = cosI > 0;
            Vector3D n   = entering ? N : N.scale(-1);
            double ni    = entering ? 1.0 : obj.ior;
            double nt    = entering ? obj.ior : 1.0;
            double ratio = ni/nt;
            double cos2t = 1 - ratio*ratio*(1-cosI*cosI);
            if (cos2t >= 0) {
                Vector3D rd = I.scale(ratio)
                        .add(n.scale(ratio*Math.abs(cosI)-Math.sqrt(cos2t))).normalize();
                Color rc = traceRay(new Ray(hit.point.add(rd.scale(SHADOW_BIAS)), rd), depth+1);
                double tr = obj.transparency;
                rr = rr*(1-tr) + (rc.getRed()  /255.0)*tr;
                rg = rg*(1-tr) + (rc.getGreen()/255.0)*tr;
                rb = rb*(1-tr) + (rc.getBlue() /255.0)*tr;
            }
        }

        // Tone mapping ACES filmic + exposición + gamma
        rr = acesToneMap(rr * EXPOSURE);
        rg = acesToneMap(rg * EXPOSURE);
        rb = acesToneMap(rb * EXPOSURE);

        // gama
        rr = Math.pow(rr, 1.0/2.2);
        rg = Math.pow(rg, 1.0/2.2);
        rb = Math.pow(rb, 1.0/2.2);

        return new Color(
                (int)(Math.min(1, Math.max(0, rr))*255),
                (int)(Math.min(1, Math.max(0, rg))*255),
                (int)(Math.min(1, Math.max(0, rb))*255));
    }

    // tone mapping
    private static double acesToneMap(double x) {
        double a = 2.51, b = 0.03, c = 2.43, d = 0.59, e = 0.14;
        return Math.max(0, Math.min(1, (x*(a*x+b)) / (x*(c*x+d)+e)));
    }

    // render

    public BufferedImage render() throws InterruptedException {
        scene.buildBVH();

        BufferedImage image = new BufferedImage(
                camera.width, camera.height, BufferedImage.TYPE_INT_RGB);

        int threads = Runtime.getRuntime().availableProcessors();
        System.out.println("Usando " + threads + " hilos");
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        AtomicInteger rowsDone = new AtomicInteger(0);
        List<Future<?>> futures = new ArrayList<>();

        for (int startY = 0; startY < camera.height; startY += 16) {
            final int y0 = startY;
            final int y1 = Math.min(startY+16, camera.height);
            futures.add(pool.submit(() -> {
                Random rng = TL_RNG.get();
                for (int py = y0; py < y1; py++) {
                    for (int px = 0; px < camera.width; px++) {
                        double r=0,g=0,b=0;
                        for (int s=0; s<AA_SAMPLES; s++) {
                            Color c = traceRay(camera.generateRay(
                                    px+rng.nextDouble(), py+rng.nextDouble()), 0);
                            r+=c.getRed(); g+=c.getGreen(); b+=c.getBlue();
                        }
                        image.setRGB(px, py, new Color(
                                (int)(r/AA_SAMPLES),
                                (int)(g/AA_SAMPLES),
                                (int)(b/AA_SAMPLES)).getRGB());
                    }
                    int done = rowsDone.incrementAndGet();
                    if (done%50==0||done==camera.height)
                        System.out.printf("  %.1f%%%n", 100.0*done/camera.height);
                }
            }));
        }

        for (Future<?> f : futures) {
            try { f.get(); }
            catch (ExecutionException e) { e.printStackTrace(); }
        }
        pool.shutdown();
        return image;
    }
}