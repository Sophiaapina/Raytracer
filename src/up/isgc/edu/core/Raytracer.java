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

    // Exposición: valores > 1 aclaran, < 1 oscurecen
    // 0.72 da contraste dramático como la referencia
    private static final double EXPOSURE     = 0.28;

    private static final double SHADOW_BIAS  = 1e-4;
    private static final int    MAX_DEPTH    = 6;
    private static final int    SHADOW_SAMPLES = 1;
    private static final int    AA_SAMPLES   = 1;

    private static final ThreadLocal<Random> TL_RNG =
            ThreadLocal.withInitial(Random::new);

    public Raytracer(Scene scene, Camera camera, Color background) {
        this.scene      = scene;
        this.camera     = camera;
        this.background = background;
    }

    public void addLight(Light light) { lights.add(light); }

    // ── sombras ──────────────────────────────────────────────────────────────

    private double shadowFactor(Vector3D point, Light light) {
        Vector3D dir    = light.directionFrom(point).normalize();
        Vector3D origin = point.add(dir.scale(SHADOW_BIAS));
        double maxD     = light.distanceFrom(point);
        return scene.anyIntersection(new Ray(origin, dir), maxD) ? 0.0 : 1.0;
    }

    // ── iluminación local ─────────────────────────────────────────────────────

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

    // ── traceRay ─────────────────────────────────────────────────────────────

    private Color traceRay(Ray ray, int depth) {
        if (depth > MAX_DEPTH) return background;

        Intersection hit = scene.closestIntersection(ray, camera);
        if (hit == null) return background;

        Object3D obj = hit.object;
        Vector3D N   = hit.normal.normalize();
        double[] local = localPhong(hit, ray);
        double rr = local[0], rg = local[1], rb = local[2];

        // ── Reflexión + Refracción con Fresnel Schlick correcto ────────────
        if ((obj.reflectivity > 0 || obj.transparency > 0) && depth < MAX_DEPTH) {

            Vector3D I = ray.direction.normalize();

            // Determinar si el rayo entra o sale del material
            // N siempre apunta hacia afuera de la superficie
            boolean entering = I.dot(N) < 0;
            Vector3D faceN = entering ? N : N.scale(-1); // normal hacia el lado del rayo

            // cosTheta = ángulo entre el rayo incidente y la normal orientada
            // Siempre positivo y consistente con la orientación
            double cosTheta = Math.max(0.0, -I.dot(faceN));

            // F0 correcto: derivado del IOR del material, no de reflectivity
            // F0 = ((n1-n2)/(n1+n2))^2  con n1=1 (aire), n2=obj.ior
            double n1 = 1.0, n2 = obj.ior > 0 ? obj.ior : 1.5;
            double F0 = (n1 - n2) / (n1 + n2);
            F0 = F0 * F0;
            // Fresnel Schlick: F = F0 + (1-F0)*(1-cosTheta)^5
            double fresnel = F0 + (1.0 - F0) * Math.pow(1.0 - cosTheta, 5.0);

            // Para objetos solo reflectivos (no transparentes), usar reflectivity directamente
            if (obj.transparency <= 0) {
                fresnel = obj.reflectivity + (1.0 - obj.reflectivity)
                        * Math.pow(1.0 - cosTheta, 5.0);
            }

            // Rayo de reflexión (usa N original, no faceN)
            Vector3D refl = I.subtract(N.scale(2.0 * I.dot(N))).normalize();
            Color reflColor = traceRay(
                    new Ray(hit.point.add(faceN.scale(SHADOW_BIAS)), refl), depth + 1);
            double reflR = reflColor.getRed()   / 255.0;
            double reflG = reflColor.getGreen() / 255.0;
            double reflB = reflColor.getBlue()  / 255.0;

            if (obj.transparency > 0) {
                // IOR correcto según dirección
                double ni = entering ? n1 : n2;
                double nt = entering ? n2 : n1;
                double ratio = ni / nt;
                double sin2t = ratio * ratio * (1.0 - cosTheta * cosTheta);

                if (sin2t <= 1.0) {
                    // Refracción normal — vector de Snell correcto
                    double cosT = Math.sqrt(1.0 - sin2t);
                    // rd = ratio*I + (ratio*cosTheta - cosT)*faceN
                    Vector3D rd = I.scale(ratio)
                            .add(faceN.scale(ratio * cosTheta - cosT))
                            .normalize();
                    Color rc = traceRay(
                            new Ray(hit.point.add(faceN.scale(-SHADOW_BIAS)), rd), depth + 1);
                    double refrR = rc.getRed()   / 255.0;
                    double refrG = rc.getGreen() / 255.0;
                    double refrB = rc.getBlue()  / 255.0;

                    // Conservación de energía:
                    // fresnel  → reflexión
                    // (1-fresnel)*transparency → refracción
                    // resto    → componente local (diffuse/ambient)
                    double kr = fresnel;
                    double kt = (1.0 - fresnel) * obj.transparency;
                    double kd = Math.max(0.0, 1.0 - kr - kt);

                    rr = rr * kd + reflR * kr + refrR * kt;
                    rg = rg * kd + reflG * kr + refrG * kt;
                    rb = rb * kd + reflB * kr + refrB * kt;

                } else {
                    // Reflexión interna total — toda la energía va a reflexión
                    rr = reflR;
                    rg = reflG;
                    rb = reflB;
                }
            } else {
                // Solo reflexión
                rr = rr * (1.0 - fresnel) + reflR * fresnel;
                rg = rg * (1.0 - fresnel) + reflG * fresnel;
                rb = rb * (1.0 - fresnel) + reflB * fresnel;
            }
        }

        // Tone mapping ACES filmic + exposición + gamma
        // ACES da más contraste y colores más vivos que Reinhard
        rr = acesToneMap(rr * EXPOSURE);
        rg = acesToneMap(rg * EXPOSURE);
        rb = acesToneMap(rb * EXPOSURE);

        // Gamma 2.2
        rr = Math.pow(rr, 1.0/2.2);
        rg = Math.pow(rg, 1.0/2.2);
        rb = Math.pow(rb, 1.0/2.2);

        return new Color(
                (int)(Math.min(1, Math.max(0, rr))*255),
                (int)(Math.min(1, Math.max(0, rg))*255),
                (int)(Math.min(1, Math.max(0, rb))*255));
    }

    // ACES filmic tone mapping — preserva colores saturados y da negros más profundos
    private static double acesToneMap(double x) {
        double a = 2.51, b = 0.03, c = 2.43, d = 0.59, e = 0.14;
        return Math.max(0, Math.min(1, (x*(a*x+b)) / (x*(c*x+d)+e)));
    }

    // ── render ────────────────────────────────────────────────────────────────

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