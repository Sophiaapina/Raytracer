package up.isgc.edu.scenes;

import up.isgc.edu.OBJreader;
import up.isgc.edu.Lights.Light;
import up.isgc.edu.core.*;
import up.isgc.edu.math.Vector3D;
import up.isgc.edu.objects.CheckerPlane;
import up.isgc.edu.objects.Triangle;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;

public class SceneFour {

    public static void render() throws Exception {

        int width  = 4096;
        int height = 2160;

        Scene scene = new Scene();

        addRoom(scene);
        addCeilingLight(scene);

        // CUBO ESPEJO
        addMaterialCube(scene,
                -2.8, 0.0, -5.2,
                1.45,
                new Color(220, 220, 220),
                0.02, 0.08, 1.0, 500,
                0.97,
                0.0,
                1.0);

        // GATO CENTRAL ROTADO
        placeOBJFitYUpRot(scene,
                "src/up/isgc/edu/utils/cat.obj",
                2.45,
                0.0, 0.0, -5.2,
                270,
                new Color(175, 170, 165),
                0.03, 0.42, 0.35, 120,
                0.16,
                0.0,
                1.0);

        // CUBO DE CRISTAL
        addMaterialCube(scene,
                2.8, 0.0, -5.2,
                1.45,
                new Color(180, 220, 255),
                0.01, 0.04, 1.0, 450,
                0.08,
                0.96,
                1.52);

        Camera camera = new Camera(
                new Vector3D(0, 2.1, 7.0),
                42,
                width,
                height,
                0.1,
                200);

        Raytracer rt = new Raytracer(scene, camera, new Color(5, 5, 7));

        rt.addLight(Light.point(
                new Vector3D(0, 5.15, -4.8),
                new Color(255, 225, 200),
                38));

        rt.addLight(Light.point(
                new Vector3D(-4.8, 2.8, -4.5),
                new Color(220, 70, 80),
                35));

        rt.addLight(Light.point(
                new Vector3D(4.8, 2.8, -4.5),
                new Color(80, 90, 230),
                35));

        rt.addLight(Light.directional(
                new Vector3D(0.0, -1.0, -0.15),
                new Color(20, 20, 28),
                0.002));

        System.out.println("Rendering SceneFour — Dark Material Test Room...");
        long t0 = System.currentTimeMillis();

        BufferedImage image = rt.render();

        System.out.printf("Done in %.2fs%n", (System.currentTimeMillis() - t0) / 1000.0);

        File out = new File("src/up/isgc/edu/rendersfinales/scene_four_final.png");
        ImageIO.write(image, "png", out);

        System.out.println("Saved -> " + out.getAbsolutePath());
    }

    private static void addRoom(Scene scene) {

        CheckerPlane floor = new CheckerPlane(
                0,
                new Color(55, 53, 52),
                new Color(42, 40, 40),
                999);

        floor.setMaterial(0.03, 0.40, 0.38, 150);
        floor.setReflectivity(0.42);
        scene.add(floor);

        addWall(scene, 'X', -5.8, new Color(90, 25, 35), false);
        addWall(scene, 'X',  5.8, new Color(25, 30, 90), true);
        addWall(scene, 'Z', -9.5, new Color(42, 42, 48), false);
        addWall(scene, 'Y',  5.8, new Color(28, 27, 34), true);
    }

    private static void addCeilingLight(Scene scene) {

        addQuad(scene,
                new Vector3D(-1.35, 5.35, -5.85),
                new Vector3D( 1.35, 5.35, -5.85),
                new Vector3D( 1.35, 5.35, -3.75),
                new Vector3D(-1.35, 5.35, -3.75),
                new Color(255, 235, 205),
                35.0, 0.0, 0.0, 1,
                0.0);

        addBox(scene,
                -1.55, 5.32, -6.05,
                1.55, 5.34, -3.55,
                new Color(25, 22, 20),
                0.03, 0.45, 0.15, 20,
                0.03, 0.0, 1.0);
    }

    private static void addMaterialCube(Scene scene,
                                        double cx, double y0, double cz,
                                        double size,
                                        Color color,
                                        double ka, double kd, double ks, double sh,
                                        double refl,
                                        double transparency,
                                        double ior) {

        double x0 = cx - size * 0.5;
        double x1 = cx + size * 0.5;
        double z0 = cz - size * 0.5;
        double z1 = cz + size * 0.5;
        double y1 = y0 + size;

        addBox(scene, x0, y0, z0, x1, y1, z1,
                color, ka, kd, ks, sh, refl, transparency, ior);
    }

    private static void placeOBJFitYUpRot(Scene scene, String path,
                                          double desiredHeight,
                                          double tx, double groundY, double tz,
                                          double rotYDegrees,
                                          Color color,
                                          double ka, double kd, double ks, double sh,
                                          double reflectivity,
                                          double transparency,
                                          double ior) {

        List<Triangle> tris = OBJreader.loadOBJ(path, color);

        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;

        for (Triangle t : tris) {
            Vector3D[] vs = {t.v0, t.v1, t.v2};
            for (Vector3D v : vs) {
                minX = Math.min(minX, v.x);
                maxX = Math.max(maxX, v.x);
                minY = Math.min(minY, v.y);
                maxY = Math.max(maxY, v.y);
                minZ = Math.min(minZ, v.z);
                maxZ = Math.max(maxZ, v.z);
            }
        }

        double scale = desiredHeight / (maxY - minY);
        double objCx = (minX + maxX) * 0.5;
        double objCz = (minZ + maxZ) * 0.5;

        double a = Math.toRadians(rotYDegrees);
        double cos = Math.cos(a);
        double sin = Math.sin(a);

        for (Triangle t : tris) {
            Vector3D p0 = transformYRot(t.v0, objCx, minY, objCz, scale, tx, groundY, tz, cos, sin);
            Vector3D p1 = transformYRot(t.v1, objCx, minY, objCz, scale, tx, groundY, tz, cos, sin);
            Vector3D p2 = transformYRot(t.v2, objCx, minY, objCz, scale, tx, groundY, tz, cos, sin);

            Triangle tri = new Triangle(p0, p1, p2, t.n0, t.n1, t.n2, color);
            tri.setMaterial(ka, kd, ks, sh);
            tri.setReflectivity(reflectivity);
            tri.transparency = transparency;
            tri.ior = ior;

            scene.add(tri);
        }
    }

    private static Vector3D transformYRot(Vector3D v,
                                          double objCx, double minY, double objCz,
                                          double scale,
                                          double tx, double groundY, double tz,
                                          double cos, double sin) {

        double x = (v.x - objCx) * scale;
        double y = (v.y - minY) * scale;
        double z = (v.z - objCz) * scale;

        double rx = x * cos + z * sin;
        double rz = -x * sin + z * cos;

        return new Vector3D(
                rx + tx,
                y + groundY,
                rz + tz);
    }

    private static void addBox(Scene scene,
                               double x0, double y0, double z0,
                               double x1, double y1, double z1,
                               Color color,
                               double ka, double kd, double ks, double sh,
                               double refl,
                               double transparency,
                               double ior) {

        Vector3D A = new Vector3D(x0, y0, z0);
        Vector3D B = new Vector3D(x1, y0, z0);
        Vector3D C = new Vector3D(x1, y1, z0);
        Vector3D D = new Vector3D(x0, y1, z0);

        Vector3D E = new Vector3D(x0, y0, z1);
        Vector3D F = new Vector3D(x1, y0, z1);
        Vector3D G = new Vector3D(x1, y1, z1);
        Vector3D H = new Vector3D(x0, y1, z1);

        addQuad(scene, A, B, C, D, color, ka, kd, ks, sh, refl, transparency, ior);
        addQuad(scene, F, E, H, G, color, ka, kd, ks, sh, refl, transparency, ior);
        addQuad(scene, E, A, D, H, color, ka, kd, ks, sh, refl, transparency, ior);
        addQuad(scene, B, F, G, C, color, ka, kd, ks, sh, refl, transparency, ior);
        addQuad(scene, D, C, G, H, color, ka, kd, ks, sh, refl, transparency, ior);
        addQuad(scene, E, F, B, A, color, ka, kd, ks, sh, refl, transparency, ior);
    }

    private static void addWall(Scene scene, char axis, double pos,
                                Color color, boolean flip) {

        CheckerPlane wall = new CheckerPlane(0, color, color, 999) {
            @Override
            public Intersection intersect(Ray ray) {

                double d =
                        axis == 'X' ? ray.direction.x :
                                axis == 'Y' ? ray.direction.y :
                                        ray.direction.z;

                double o =
                        axis == 'X' ? ray.origin.x :
                                axis == 'Y' ? ray.origin.y :
                                        ray.origin.z;

                if (Math.abs(d) < 1e-8) return null;

                double t = (pos - o) / d;
                if (t < 1e-4) return null;

                Vector3D p = ray.pointAt(t);

                if (axis == 'X' && (p.y < -0.1 || p.y > 5.8 || p.z < -9.5 || p.z > 4.5)) return null;
                if (axis == 'Y' && (p.x < -5.8 || p.x > 5.8 || p.z < -9.5 || p.z > 4.5)) return null;
                if (axis == 'Z' && (p.x < -5.8 || p.x > 5.8 || p.y < -0.1 || p.y > 5.8)) return null;

                Vector3D n =
                        axis == 'X' ? new Vector3D(flip ? -1 : 1, 0, 0) :
                                axis == 'Y' ? new Vector3D(0, flip ? -1 : 1, 0) :
                                        new Vector3D(0, 0, flip ? -1 : 1);

                return new Intersection(t, this, p, n);
            }
        };

        wall.setMaterial(0.04, 0.50, 0.04, 8);
        wall.setReflectivity(0.02);

        scene.add(wall);
    }

    private static void addQuad(Scene scene,
                                Vector3D a, Vector3D b, Vector3D c, Vector3D d,
                                Color color,
                                double ka, double kd, double ks, double sh,
                                double refl) {
        addQuad(scene, a, b, c, d, color, ka, kd, ks, sh, refl, 0.0, 1.0);
    }

    private static void addQuad(Scene scene,
                                Vector3D a, Vector3D b, Vector3D c, Vector3D d,
                                Color color,
                                double ka, double kd, double ks, double sh,
                                double refl,
                                double transparency,
                                double ior) {

        Triangle t1 = new Triangle(a, b, c, null, null, null, color);
        t1.setMaterial(ka, kd, ks, sh);
        t1.setReflectivity(refl);
        t1.transparency = transparency;
        t1.ior = ior;
        scene.add(t1);

        Triangle t2 = new Triangle(a, c, d, null, null, null, color);
        t2.setMaterial(ka, kd, ks, sh);
        t2.setReflectivity(refl);
        t2.transparency = transparency;
        t2.ior = ior;
        scene.add(t2);
    }
}