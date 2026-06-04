package up.isgc.edu.scenes;

import up.isgc.edu.OBJreader;
import up.isgc.edu.Lights.Light;
import up.isgc.edu.core.*;
import up.isgc.edu.math.Vector3D;
import up.isgc.edu.objects.CheckerPlane;
import up.isgc.edu.objects.Sphere;
import up.isgc.edu.objects.Triangle;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;

public class SceneThree {

    public static void render() throws Exception {

        int width  = 4096;
        int height = 2160;

        Scene scene = new Scene();

        addRoom(scene);
        addDesk(scene);
        addDeskMirror(scene);
        addCeilingLamp(scene);

        // Monitor
        placeOBJFitZUp(scene, "src/up/isgc/edu/utils/monitor/monitor.obj",
                2.35, 0.0, 1.45, -7.15,
                new Color(18,20,24),
                0.03,0.38,0.30,100,
                0.12,0.0,1.0);

        // Screen glow, chiquito y limpio
        addScreen(scene);

        // Keyboard
        placeOBJFitZUp(scene, "src/up/isgc/edu/utils/keyboard/keyboard.obj",
                0.15, -0.25, 1.52, -4.65,
                new Color(18,18,20),
                0.03,0.42,0.22,70,
                0.07,0.0,1.0);

        // Mouse detrás de la esfera para que se vea refracción
        placeOBJFitZUp(scene, "src/up/isgc/edu/utils/mouse/mouse.obj",
                0.34, 2.15, 1.52, -5.55,
                new Color(170,95,55),
                0.03,0.42,0.40,110,
                0.18,0.0,1.0);

        // Esfera de cristal enfrente del mouse
        addCrystalSphere(scene);

        // Serpiente decorativa
        placeOBJFitYUp(scene, "src/up/isgc/edu/utils/snake.obj",
                1.05, 3.35, 1.52, -5.55,
                new Color(70,200,160),
                0.03,0.55,0.35,120,
                0.20,0.0,1.0);

        Camera camera = new Camera(
                new Vector3D(-0.25, 2.25, 6.35),
                32,
                width,
                height,
                0.1,
                450);

        Raytracer rt = new Raytracer(scene, camera, new Color(2,3,5));

        rt.addLight(Light.point(
                new Vector3D(0,5.2,-5.8),
                new Color(255,190,120),
                280));

        rt.addLight(Light.point(
                new Vector3D(0,3.0,-7.0),
                new Color(65,140,240),
                100));

        rt.addLight(Light.point(
                new Vector3D(2.1,3.1,-4.8),
                new Color(190,230,255),
                95));

        rt.addLight(Light.point(
                new Vector3D(6.5,2.8,-3.8),
                new Color(255,120,55),
                40));

        rt.addLight(Light.directional(
                new Vector3D(0.1,-1.0,-0.2),
                new Color(25,30,40),
                0.012));

        System.out.println("Rendering SceneThree — Final Clean Workstation...");
        long t0 = System.currentTimeMillis();
        BufferedImage image = rt.render();
        System.out.printf("Done in %.2fs%n", (System.currentTimeMillis()-t0)/1000.0);

        File out = new File("src/up/isgc/edu/rendersfinales/scene_three_final.png");
        ImageIO.write(image, "png", out);
        System.out.println("Saved -> " + out.getAbsolutePath());
    }

    private static void addRoom(Scene scene) {
        addWall(scene,'Z',-18,new Color(5,6,8),false);
        addWall(scene,'X',-13,new Color(4,5,7),false);
        addWall(scene,'X', 13,new Color(12,8,7),true);
        addWall(scene,'Y',  9,new Color(3,3,5),true);

        CheckerPlane floor = new CheckerPlane(
                0,
                new Color(10,11,14),
                new Color(5,6,8),
                3.0);

        floor.setMaterial(0.01,0.25,0.55,200);
        floor.setReflectivity(0.50);
        scene.add(floor);
    }

    private static void addDesk(Scene scene) {
        Color desk = new Color(72,55,38);

        addBox(scene,-5.0,1.20,-8.4, 5.0,1.45,-4.1, desk,0.04,0.50,0.22,70,0.16);
        addBox(scene,-4.7,0.0,-8.0, -4.25,1.20,-7.55, desk,0.04,0.50,0.16,50,0.06);
        addBox(scene, 4.25,0.0,-8.0, 4.7,1.20,-7.55, desk,0.04,0.50,0.16,50,0.06);
        addBox(scene,-4.7,0.0,-4.75, -4.25,1.20,-4.3, desk,0.04,0.50,0.16,50,0.06);
        addBox(scene, 4.25,0.0,-4.75, 4.7,1.20,-4.3, desk,0.04,0.50,0.16,50,0.06);
    }

    private static void addDeskMirror(Scene scene) {
        addQuad(scene,
                new Vector3D(-4.35,1.475,-7.75),
                new Vector3D( 4.35,1.475,-7.75),
                new Vector3D( 4.35,1.475,-4.25),
                new Vector3D(-4.35,1.475,-4.25),
                new Color(16,19,24),
                0.01,0.05,1.0,700,
                0.90);
    }

    private static void addCrystalSphere(Scene scene) {
        Sphere crystal = new Sphere(
                new Vector3D(2.15,2.18,-4.72),
                0.62,
                new Color(215,240,255));

        crystal.setMaterial(0.01,0.02,1.0,850);
        crystal.setReflectivity(0.18);
        crystal.transparency = 0.78;
        crystal.ior = 1.52;

        scene.add(crystal);
    }

    private static void addScreen(Scene scene) {
        addQuad(scene,
                new Vector3D(-1.75,2.35,-6.86),
                new Vector3D( 1.75,2.35,-6.86),
                new Vector3D( 1.75,3.75,-6.86),
                new Vector3D(-1.75,3.75,-6.86),
                new Color(45,110,190),
                12.0,0.0,0.0,1,
                0.0);
    }

    private static void addCeilingLamp(Scene scene) {
        addBox(scene,
                -0.55,5.05,-6.25,
                0.55,5.18,-5.25,
                new Color(255,215,150),
                120.0,0.0,0.0,1,0.0);

        addBox(scene,
                -0.04,5.18,-5.80,
                0.04,8.4,-5.70,
                new Color(20,18,16),
                0.03,0.45,0.10,20,0.02);
    }

    private static void placeOBJFitYUp(Scene scene, String path,
                                       double desiredHeight,
                                       double tx, double groundY, double tz,
                                       Color color,
                                       double ka, double kd, double ks, double sh,
                                       double reflectivity,
                                       double transparency,
                                       double ior) {

        List<Triangle> tris = OBJreader.loadOBJ(path, color);

        double minX=Double.POSITIVE_INFINITY,maxX=Double.NEGATIVE_INFINITY;
        double minY=Double.POSITIVE_INFINITY,maxY=Double.NEGATIVE_INFINITY;
        double minZ=Double.POSITIVE_INFINITY,maxZ=Double.NEGATIVE_INFINITY;

        for (Triangle t : tris) {
            Vector3D[] vs = {t.v0,t.v1,t.v2};
            for (Vector3D v : vs) {
                minX=Math.min(minX,v.x); maxX=Math.max(maxX,v.x);
                minY=Math.min(minY,v.y); maxY=Math.max(maxY,v.y);
                minZ=Math.min(minZ,v.z); maxZ=Math.max(maxZ,v.z);
            }
        }

        double scale = desiredHeight / (maxY-minY);
        double cx = (minX+maxX)*0.5;
        double cz = (minZ+maxZ)*0.5;

        System.out.println(path+" tris: "+tris.size()+" scale="+scale);

        for (Triangle t : tris) {
            Vector3D p0 = new Vector3D((t.v0.x-cx)*scale+tx,(t.v0.y-minY)*scale+groundY,(t.v0.z-cz)*scale+tz);
            Vector3D p1 = new Vector3D((t.v1.x-cx)*scale+tx,(t.v1.y-minY)*scale+groundY,(t.v1.z-cz)*scale+tz);
            Vector3D p2 = new Vector3D((t.v2.x-cx)*scale+tx,(t.v2.y-minY)*scale+groundY,(t.v2.z-cz)*scale+tz);

            Triangle tri = new Triangle(p0,p1,p2,t.n0,t.n1,t.n2,color);
            tri.setMaterial(ka,kd,ks,sh);
            tri.setReflectivity(reflectivity);
            tri.transparency = transparency;
            tri.ior = ior;
            scene.add(tri);
        }
    }

    private static void placeOBJFitZUp(Scene scene, String path,
                                       double desiredHeight,
                                       double tx, double groundY, double tz,
                                       Color color,
                                       double ka, double kd, double ks, double sh,
                                       double reflectivity,
                                       double transparency,
                                       double ior) {

        List<Triangle> tris = OBJreader.loadOBJ(path, color);

        double minX=Double.POSITIVE_INFINITY,maxX=Double.NEGATIVE_INFINITY;
        double minY=Double.POSITIVE_INFINITY,maxY=Double.NEGATIVE_INFINITY;
        double minZ=Double.POSITIVE_INFINITY,maxZ=Double.NEGATIVE_INFINITY;

        for (Triangle t : tris) {
            Vector3D[] vs = {t.v0,t.v1,t.v2};
            for (Vector3D v : vs) {
                minX=Math.min(minX,v.x); maxX=Math.max(maxX,v.x);
                minY=Math.min(minY,v.y); maxY=Math.max(maxY,v.y);
                minZ=Math.min(minZ,v.z); maxZ=Math.max(maxZ,v.z);
            }
        }

        double scale = desiredHeight / (maxZ-minZ);
        double cx = (minX+maxX)*0.5;
        double cy = (minY+maxY)*0.5;

        System.out.println(path+" tris: "+tris.size()+" scale="+scale);

        for (Triangle t : tris) {
            Vector3D p0 = new Vector3D((t.v0.x-cx)*scale+tx,(t.v0.z-minZ)*scale+groundY,-(t.v0.y-cy)*scale+tz);
            Vector3D p1 = new Vector3D((t.v1.x-cx)*scale+tx,(t.v1.z-minZ)*scale+groundY,-(t.v1.y-cy)*scale+tz);
            Vector3D p2 = new Vector3D((t.v2.x-cx)*scale+tx,(t.v2.z-minZ)*scale+groundY,-(t.v2.y-cy)*scale+tz);

            Triangle tri = new Triangle(p0,p1,p2,t.n0,t.n1,t.n2,color);
            tri.setMaterial(ka,kd,ks,sh);
            tri.setReflectivity(reflectivity);
            tri.transparency = transparency;
            tri.ior = ior;
            scene.add(tri);
        }
    }

    private static void addBox(Scene scene,
                               double x0,double y0,double z0,
                               double x1,double y1,double z1,
                               Color color,
                               double ka,double kd,double ks,double sh,double refl) {

        Vector3D A=new Vector3D(x0,y0,z0);
        Vector3D B=new Vector3D(x1,y0,z0);
        Vector3D C=new Vector3D(x1,y1,z0);
        Vector3D D=new Vector3D(x0,y1,z0);

        Vector3D E=new Vector3D(x0,y0,z1);
        Vector3D F=new Vector3D(x1,y0,z1);
        Vector3D G=new Vector3D(x1,y1,z1);
        Vector3D H=new Vector3D(x0,y1,z1);

        addQuad(scene,A,B,C,D,color,ka,kd,ks,sh,refl);
        addQuad(scene,F,E,H,G,color,ka,kd,ks,sh,refl);
        addQuad(scene,E,A,D,H,color,ka,kd,ks,sh,refl);
        addQuad(scene,B,F,G,C,color,ka,kd,ks,sh,refl);
        addQuad(scene,D,C,G,H,color,ka,kd,ks,sh,refl);
        addQuad(scene,E,F,B,A,color,ka,kd,ks,sh,refl);
    }

    private static void addQuad(Scene scene,
                                Vector3D a,Vector3D b,Vector3D c,Vector3D d,
                                Color color,
                                double ka,double kd,double ks,double sh,double refl) {

        Triangle t1 = new Triangle(a,b,c,null,null,null,color);
        t1.setMaterial(ka,kd,ks,sh);
        t1.setReflectivity(refl);
        scene.add(t1);

        Triangle t2 = new Triangle(a,c,d,null,null,null,color);
        t2.setMaterial(ka,kd,ks,sh);
        t2.setReflectivity(refl);
        scene.add(t2);
    }

    private static void addWall(Scene scene, char axis, double pos,
                                Color color, boolean flip) {

        CheckerPlane wall = new CheckerPlane(0,color,color,999) {
            @Override
            public Intersection intersect(Ray ray) {
                double d = axis=='X'?ray.direction.x:axis=='Y'?ray.direction.y:ray.direction.z;
                double o = axis=='X'?ray.origin.x   :axis=='Y'?ray.origin.y   :ray.origin.z;

                if (Math.abs(d)<1e-8) return null;

                double t = (pos-o)/d;
                if (t<1e-4) return null;

                Vector3D p = ray.pointAt(t);

                if (axis=='X'&&(p.y<-1||p.y>9||p.z<-20||p.z>12)) return null;
                if (axis=='Y'&&(p.x<-13||p.x>13||p.z<-20||p.z>12)) return null;
                if (axis=='Z'&&(p.x<-13||p.x>13||p.y<-1||p.y>9)) return null;

                Vector3D n = axis=='X'
                        ? new Vector3D(flip?-1:1,0,0)
                        : axis=='Y'
                        ? new Vector3D(0,flip?-1:1,0)
                        : new Vector3D(0,0,flip?-1:1);

                return new Intersection(t,this,p,n);
            }
        };

        wall.setMaterial(0.04,0.50,0.03,10);
        wall.setReflectivity(0.01);
        scene.add(wall);
    }
}