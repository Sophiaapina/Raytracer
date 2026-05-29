package up.isgc.edu.scenes;

import up.isgc.edu.Lights.Light;
import up.isgc.edu.OBJreader;
import up.isgc.edu.core.*;
import up.isgc.edu.math.Vector3D;
import up.isgc.edu.objects.CheckerPlane;
import up.isgc.edu.objects.Sphere;
import up.isgc.edu.objects.Triangle;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

public class SceneOne {

    public static void render() throws Exception {
        int width = 4096;
        int height = 2160;
        Scene scene = new Scene();

        // piso

        CheckerPlane floor = new CheckerPlane(
                0,
                new Color(95,95,100),
                new Color(28,28,30),
                3.8
        );

        floor.setMaterial(
                0.02,
                0.72,
                0.18,
                80
        );

        floor.setReflectivity(0.22);

        scene.add(floor);

        // pared trasera
        CheckerPlane backWall = new CheckerPlane(
                0,
                new Color(26,26,30),
                new Color(26,26,30),
                999
        ) {
            @Override
            public Intersection intersect(Ray ray) {

                if (Math.abs(ray.direction.z) < 1e-8) return null;

                double t = (-10 - ray.origin.z) / ray.direction.z;

                if (t < 1e-4) return null;

                Vector3D point = ray.pointAt(t);

                if (point.y < 0 || point.y > 10 ||
                        point.x < -14 || point.x > 14)
                    return null;

                return new Intersection(
                        t,
                        this,
                        point,
                        new Vector3D(0,0,1)
                );
            }
        };

        backWall.setMaterial(
                0.02,
                0.55,
                0.0,
                1
        );

        scene.add(backWall);

        // pared

        CheckerPlane leftWall = new CheckerPlane(
                0,
                new Color(32,32,38),
                new Color(32,32,38),
                999
        ) {
            @Override
            public Intersection intersect(Ray ray) {

                if (Math.abs(ray.direction.x) < 1e-8) return null;

                double t = (-11 - ray.origin.x) / ray.direction.x;

                if (t < 1e-4) return null;

                Vector3D point = ray.pointAt(t);

                if (point.y < 0 || point.y > 10 ||
                        point.z < -10 || point.z > 18)
                    return null;

                return new Intersection(
                        t,
                        this,
                        point,
                        new Vector3D(1,0,0)
                );
            }
        };

        leftWall.setMaterial(
                0.02,
                0.50,
                0.0,
                1
        );

        scene.add(leftWall);

        // pared
        CheckerPlane rightWall = new CheckerPlane(
                0,
                new Color(32,32,38),
                new Color(32,32,38),
                999
        ) {
            @Override
            public Intersection intersect(Ray ray) {

                if (Math.abs(ray.direction.x) < 1e-8) return null;

                double t = (11 - ray.origin.x) / ray.direction.x;

                if (t < 1e-4) return null;

                Vector3D point = ray.pointAt(t);

                if (point.y < 0 || point.y > 10 ||
                        point.z < -10 || point.z > 18)
                    return null;

                return new Intersection(
                        t,
                        this,
                        point,
                        new Vector3D(-1,0,0)
                );
            }
        };

        rightWall.setMaterial(
                0.02,
                0.50,
                0.0,
                1
        );

        scene.add(rightWall);

        // techo

        CheckerPlane ceiling = new CheckerPlane(
                0,
                new Color(20,20,24),
                new Color(20,20,24),
                999
        ) {
            @Override
            public Intersection intersect(Ray ray) {

                if (Math.abs(ray.direction.y) < 1e-8) return null;

                double t = (8 - ray.origin.y) / ray.direction.y;

                if (t < 1e-4) return null;

                Vector3D point = ray.pointAt(t);

                if (point.x < -11 || point.x > 11 ||
                        point.z < -10 || point.z > 18)
                    return null;

                return new Intersection(
                        t,
                        this,
                        point,
                        new Vector3D(0,-1,0)
                );
            }
        };

        ceiling.setMaterial(
                0.02,
                0.42,
                0.0,
                1
        );

        scene.add(ceiling);

        // ventana

        CheckerPlane window = new CheckerPlane(
                0,
                new Color(205,200,190),
                new Color(205,200,190),
                999
        ) {
            @Override
            public Intersection intersect(Ray ray) {

                if (Math.abs(ray.direction.x) < 1e-8)
                    return null;

                double t = (-10.9 - ray.origin.x) / ray.direction.x;

                if (t < 1e-4)
                    return null;

                Vector3D p = ray.pointAt(t);

                if (p.y < 2.2 || p.y > 6.5 ||
                        p.z < -1 || p.z > 5.5)
                    return null;

                return new Intersection(
                        t,
                        this,
                        p,
                        new Vector3D(1,0,0)
                );
            }
        };

        window.setMaterial(
                0.35,
                0.25,
                0.0,
                1
        );

        scene.add(window);

        // esfera cromada

        Sphere chrome = new Sphere(
                new Vector3D(-3.8,1.8,0.5),
                1.8,
                new Color(220,220,225)
        );

        chrome.setMaterial(
                0.01,
                0.05,
                1.0,
                320
        );

        chrome.setReflectivity(0.82);

        scene.add(chrome);

        //esfera vidrio

        Sphere glass = new Sphere(
                new Vector3D(0.5,1.9,1.8),
                1.9,
                new Color(240,245,255)
        );

        glass.setMaterial(
                0.01,
                0.03,
                1.0,
                700
        );

        glass.setReflectivity(0.05);

        glass.setTransparency(
                0.95,
                1.52
        );

        scene.add(glass);

        //sfera

        Sphere inner = new Sphere(
                new Vector3D(0.15,1.05,1.4),
                0.65,
                new Color(170,30,25)
        );

        inner.setMaterial(
                0.06,
                0.88,
                0.08,
                18
        );

        scene.add(inner);

        // esfera

        Sphere red = new Sphere(
                new Vector3D(5.2,1.55,1.2),
                1.55,
                new Color(170,38,25)
        );

        red.setMaterial(
                0.04,
                0.95,
                0.04,
                12
        );

        red.setReflectivity(0.02);

        scene.add(red);

        //taza
        // ─────────────────────────────────────────────
// TETERA REALISTA
// ─────────────────────────────────────────────

        addBox(
                scene,
                1.2,0,-5.9,
                5.1,1.5,-2.0,
                new Color(18,18,20),
                0.02,0.65,0.15,40,0.18
        );

        List<Triangle> teapot = OBJreader.loadOBJ(
                "src/up/isgc/edu/utils/Teapot.obj",
                new Color(230,230,228)
        );

        for (Triangle t : teapot) {

            Triangle tri = new Triangle(

                    tv(t.v0,0.55,3.1,1.5,-4.0),
                    tv(t.v1,0.55,3.1,1.5,-4.0),
                    tv(t.v2,0.55,3.1,1.5,-4.0),

                    t.n0,
                    t.n1,
                    t.n2,

                    new Color(230,230,228)
            );

            // material porcelana/vidrio elegante
            tri.setMaterial(
                    0.02,   // ambient
                    0.08,   // diffuse
                    1.0,    // specular
                    320     // shininess
            );

            // reflexión suave
            tri.setReflectivity(0.04);

            // transparencia más realista
            tri.setTransparency(
                    0.76,
                    1.5
            );

            scene.add(tri);
        }

        System.out.println("Teapot tris: " + teapot.size());

        Camera camera = new Camera(
                new Vector3D(2.2,3.2,12.5),
                58,
                width,
                height,
                0.1,
                100
        );

        Raytracer rt = new Raytracer(
                scene,
                camera,
                new Color(4,4,5)
        );

        // KEY LIGHT
        rt.addLight(Light.point(
                new Vector3D(-10,5,2),
                new Color(255,248,230),
                18
        ));

        // warm side light
        rt.addLight(Light.point(
                new Vector3D(8,5,-1),
                new Color(255,175,95),
                10
        ));

        // blue rim
        rt.addLight(Light.point(
                new Vector3D(-2,7,-12),
                new Color(120,170,255),
                5
        ));

        // top fill
        rt.addLight(Light.directional(
                new Vector3D(0,-1,-0.1),
                new Color(100,120,180),
                0.28
        ));

        //render

        System.out.println("Rendering...");
        long start = System.currentTimeMillis();

        BufferedImage image = rt.render();

        System.out.printf(
                "Done in %.2fs%n",
                (System.currentTimeMillis()-start)/1000.0
        );

        File out = new File(
                "src/up/isgc/edu/rendersfinales/scene_one_final.png"
        );

        ImageIO.write(image,"png",out);

        System.out.println(
                "Saved -> " + out.getAbsolutePath()
        );
    }

    private static Vector3D tv(
            Vector3D v,
            double s,
            double tx,
            double ty,
            double tz
    ) {
        return new Vector3D(
                v.x*s+tx,
                v.y*s+ty,
                v.z*s+tz
        );
    }

    private static void addBox(
            Scene scene,
            double x0,double y0,double z0,
            double x1,double y1,double z1,
            Color c,
            double ka,double kd,double ks,double sh,double r
    ) {

        double lx=Math.min(x0,x1);
        double hx=Math.max(x0,x1);

        double ly=Math.min(y0,y1);
        double hy=Math.max(y0,y1);

        double lz=Math.min(z0,z1);
        double hz=Math.max(z0,z1);

        Vector3D[] v={
                new Vector3D(lx,ly,lz),
                new Vector3D(hx,ly,lz),
                new Vector3D(hx,hy,lz),
                new Vector3D(lx,hy,lz),

                new Vector3D(lx,ly,hz),
                new Vector3D(hx,ly,hz),
                new Vector3D(hx,hy,hz),
                new Vector3D(lx,hy,hz)
        };

        addQuad(scene,v[0],v[1],v[2],v[3],c,ka,kd,ks,sh,r);
        addQuad(scene,v[5],v[4],v[7],v[6],c,ka,kd,ks,sh,r);
        addQuad(scene,v[4],v[0],v[3],v[7],c,ka,kd,ks,sh,r);
        addQuad(scene,v[1],v[5],v[6],v[2],c,ka,kd,ks,sh,r);
        addQuad(scene,v[3],v[2],v[6],v[7],c,ka,kd,ks,sh,r);
        addQuad(scene,v[4],v[5],v[1],v[0],c,ka,kd,ks,sh,r);
    }

    private static void addQuad(
            Scene scene,
            Vector3D a,
            Vector3D b,
            Vector3D c,
            Vector3D d,
            Color col,
            double ka,
            double kd,
            double ks,
            double sh,
            double r
    ) {

        Triangle t1 = new Triangle(a,b,c,col);
        Triangle t2 = new Triangle(a,c,d,col);

        t1.setMaterial(ka,kd,ks,sh);
        t1.setReflectivity(r);

        t2.setMaterial(ka,kd,ks,sh);
        t2.setReflectivity(r);

        scene.add(t1);
        scene.add(t2);
    }
}