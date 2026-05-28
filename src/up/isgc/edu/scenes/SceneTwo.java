package up.isgc.edu.scenes;

import up.isgc.edu.core.Camera;
import up.isgc.edu.core.Intersection;
import up.isgc.edu.Lights.Light;
import up.isgc.edu.core.Ray;
import up.isgc.edu.core.Scene;
import up.isgc.edu.math.Vector3D;
import up.isgc.edu.core.Raytracer;
import up.isgc.edu.objects.CheckerPlane;
import up.isgc.edu.objects.Triangle;
import up.isgc.edu.OBJreader;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;

public class SceneTwo {

    public static void render() throws Exception {

        // ─── 4K PROFESIONAL ───────────────────────────────────
        int width = 3850;
        int height = 2160;

        Scene scene = new Scene();

        // piso
        CheckerPlane floor = new CheckerPlane(
                0, new Color(45, 40, 35), new Color(25, 22, 18), 5.0);
        floor.setMaterial(0.01, 0.35, 0.20, 60);
        floor.setReflectivity(0.72);
        scene.add(floor);

        // pared
        addWall(scene, 'Y', 14.0, new Color(22, 18, 14), true);
        addWall(scene, 'X', -14.0, new Color(20, 16, 12), false);
        addWall(scene, 'X', 14.0, new Color(20, 16, 12), true);

        // pared trasera
        Color wall = new Color(18, 14, 10);
        addBox(scene, -15, 0, -22, -1.0, 14, -21.8, wall, 0.01, 0.28, 0.01, 3, 0.0);
        addBox(scene, 1.0, 0, -22, 15, 14, -21.8, wall, 0.01, 0.28, 0.01, 3, 0.0);
        addBox(scene, -1.0, 10.5, -22, 1.0, 14, -21.8, wall, 0.01, 0.28, 0.01, 3, 0.0);

        // panel de luz
        addBox(scene, -0.88, 0.1, -21.95, 0.88, 10.3, -21.85,
                new Color(255, 232, 172), 600.0, 0.0, 0.0, 1, 0.0);

        // fila de atras

        // estatua
        double ss = 0.01027, sYoff = 13.82 * ss, sPH = 1.2;
        double s1X = -3.8, s1Z = -11.0;
        addBox(scene, s1X - 1.8, 0, s1Z - 1.8, s1X + 1.8, sPH, s1Z + 1.8,
                new Color(14, 11, 8), 0.01, 0.30, 0.10, 20, 0.06);
        loadAndPlace(scene, "src/up/isgc/edu/utils/Statue.obj",
                new Color(215, 205, 188), ss, s1X, sPH + sYoff, s1Z,
                0.02, 0.60, 0.30, 50, 0.08);

        //dog fondo derecha
        double ds = 0.15;
        double dPH = 1.6;

        double dX = 4.1;
        double dZ = -12.0;

        //pedestal
        addBox(
                scene,
                dX - 1.6, 0, dZ - 1.6,
                dX + 1.6, dPH, dZ + 1.6,
                new Color(14, 11, 8),
                0.01, 0.30, 0.10, 20, 0.06
        );

        List<Triangle> dog = OBJreader.loadOBJ(
                "src/up/isgc/edu/utils/dog.obj",
                new Color(185, 170, 145)
        );

        for (Triangle t : dog) {

            Vector3D[] vs = {t.v0, t.v1, t.v2};
            Vector3D[] nv = new Vector3D[3];

            for (int i = 0; i < 3; i++) {

                Vector3D v = vs[i];

                double x = (v.x - 11.4) * ds;
                double y = (v.z - 21.2) * ds;
                double z = -(v.y - 9.0) * ds;

                nv[i] = new Vector3D(
                        x + dX,
                        y + dPH + 3.2,
                        z + dZ
                );
            }

            Triangle tri = new Triangle(
                    nv[0],
                    nv[1],
                    nv[2],
                    t.n0,
                    t.n1,
                    t.n2,
                    new Color(185, 170, 145)
            );

            // marmol
            tri.setMaterial(
                    0.03,
                    0.82,
                    0.04,
                    10
            );

            tri.setReflectivity(0.02);

            scene.add(tri);
        }

        System.out.println("Dog: " + dog.size() + " tris");

        // fila de enfrente

        // cat
        double cs = 1.2862, cYoff = 1.4161, cPH = 1.0, cX = -5.0, cZ = -3.0;
        addBox(scene, cX - 1.6, 0, cZ - 1.6, cX + 1.6, cPH, cZ + 1.6,
                new Color(14, 11, 8), 0.01, 0.30, 0.10, 20, 0.06);
        loadAndPlace(scene, "src/up/isgc/edu/utils/cat.obj",
                new Color(210, 202, 190), cs, cX, cPH + cYoff, cZ,
                0.02, 0.60, 0.22, 42, 0.05);

        //  statua abstracta
        double as = 3.2, aYoff = 0.07 * as, aPH = 0.8, aX = 5.0, aZ = -3.5;
        addBox(scene, aX - 1.5, 0, aZ - 1.5, aX + 1.5, aPH, aZ + 1.5,
                new Color(14, 11, 8), 0.01, 0.30, 0.10, 20, 0.06);
        loadAndPlace(scene, "src/up/isgc/edu/utils/abstract.obj",
                new Color(140, 85, 30), as, aX, aPH + aYoff, aZ,
                0.02, 0.50, 0.55, 140, 0.28);

        // camara
        Camera camera = new Camera(new Vector3D(0, 4.5, 18.0), 46, width, height, 0.1, 340);
        Raytracer rt = new Raytracer(scene, camera, new Color(1, 1, 1));

        // luces
        rt.addLight(Light.point(new Vector3D(0, 2.0, -22.0),
                new Color(255, 195, 110), 55));
        rt.addLight(Light.point(new Vector3D(0, 5.5, -22.0),
                new Color(255, 208, 128), 100));
        rt.addLight(Light.point(new Vector3D(0, 8.5, -22.0),
                new Color(255, 212, 135), 90));
        rt.addLight(Light.point(new Vector3D(0, 10.0, -22.0),
                new Color(255, 205, 118), 60));

        // Paredes laterales
        rt.addLight(Light.point(new Vector3D(-3.0, 6.0, -19.0),
                new Color(210, 145, 62), 70));
        rt.addLight(Light.point(new Vector3D(3.0, 6.0, -19.0),
                new Color(210, 145, 62), 70));

        // Key izq suave — estatua y cat
        rt.addLight(Light.point(new Vector3D(-10, 12, 4),
                new Color(255, 200, 140), 10));
        rt.addLight(Light.point(new Vector3D(11, 8, 0),
                new Color(60, 80, 130), 4));

        System.out.println("Rendering 4K ...");
        System.out.println("  AA=4, Shadows=8, Depth=6 ");
        long t0 = System.currentTimeMillis();
        BufferedImage image = rt.render();
        System.out.printf("Done in %.2fs%n", (System.currentTimeMillis() - t0) / 1000.0);
        File out = new File("src/up/isgc/edu/rendersfinales/Scene_two_final.png");
        ImageIO.write(image, "png", out);
        System.out.println("Saved -> " + out.getAbsolutePath());
    }

    private static void loadAndPlaceDog180(Scene scene, String path, Color color,
                                           double scale, double tx, double ty, double tz,
                                           double cx, double cz,
                                           double ka, double kd, double ks, double sh, double refl) {
        List<Triangle> tris = OBJreader.loadOBJ(path, color);
        System.out.println("dog.obj: " + tris.size() + " tris (rot180Y)");
        for (Triangle t : tris) {
            Vector3D p0 = dog180(t.v0, scale, tx, ty, tz, cx, cz);
            Vector3D p1 = dog180(t.v1, scale, tx, ty, tz, cx, cz);
            Vector3D p2 = dog180(t.v2, scale, tx, ty, tz, cx, cz);
            Vector3D n0 = t.n0 != null ? new Vector3D(-t.n0.x, t.n0.y, -t.n0.z) : null;
            Vector3D n1 = t.n1 != null ? new Vector3D(-t.n1.x, t.n1.y, -t.n1.z) : null;
            Vector3D n2 = t.n2 != null ? new Vector3D(-t.n2.x, t.n2.y, -t.n2.z) : null;
            Triangle tri = new Triangle(p0, p1, p2, n0, n1, n2, color);
            tri.setMaterial(ka, kd, ks, sh);
            tri.setReflectivity(refl);
            scene.add(tri);
        }
    }

    private static Vector3D dog180(Vector3D v, double s, double tx, double ty, double tz, double cx, double cz) {
        return new Vector3D(-(v.x - cx) * s + tx, (v.y + 7.4405) * s + ty, -(v.z - cz) * s + tz);
    }
    /** Dog sin rotación, solo centra */
    private static void loadAndPlaceDog(Scene scene, String path, Color color,
                                        double scale, double tx, double ty, double tz,
                                        double cx, double cz,
                                        double ka, double kd, double ks, double sh, double refl) {
        List<Triangle> tris = OBJreader.loadOBJ(path, color);
        System.out.println("dog.obj: "+tris.size()+" tris (no rot)");
        for (Triangle t : tris) {
            Vector3D p0=new Vector3D((t.v0.x-cx)*scale+tx, t.v0.y*scale+ty, (t.v0.z-cz)*scale+tz);
            Vector3D p1=new Vector3D((t.v1.x-cx)*scale+tx, t.v1.y*scale+ty, (t.v1.z-cz)*scale+tz);
            Vector3D p2=new Vector3D((t.v2.x-cx)*scale+tx, t.v2.y*scale+ty, (t.v2.z-cz)*scale+tz);
            Triangle tri=new Triangle(p0,p1,p2,t.n0,t.n1,t.n2,color);
            tri.setMaterial(ka,kd,ks,sh); tri.setReflectivity(refl);
            scene.add(tri);
        }
    }

    private static void loadAndPlace(Scene scene, String path, Color color,
                                     double scale, double tx, double ty, double tz,
                                     double ka, double kd, double ks, double sh, double refl) {
        List<Triangle> tris = OBJreader.loadOBJ(path, color);
        System.out.println(path.substring(path.lastIndexOf('/')+1)+": "+tris.size()+" tris");
        for (Triangle t : tris) {
            Vector3D p0=new Vector3D(t.v0.x*scale+tx,t.v0.y*scale+ty,t.v0.z*scale+tz);
            Vector3D p1=new Vector3D(t.v1.x*scale+tx,t.v1.y*scale+ty,t.v1.z*scale+tz);
            Vector3D p2=new Vector3D(t.v2.x*scale+tx,t.v2.y*scale+ty,t.v2.z*scale+tz);
            Triangle tri=new Triangle(p0,p1,p2,t.n0,t.n1,t.n2,color);
            tri.setMaterial(ka,kd,ks,sh); tri.setReflectivity(refl);
            scene.add(tri);
        }
    }

    private static void loadAndPlaceRotY(Scene scene, String path, Color color,
                                         double scale, double tx, double ty, double tz,
                                         double cx, double cy, double cz,
                                         double ka, double kd, double ks, double sh, double refl) {
        List<Triangle> tris = OBJreader.loadOBJ(path, color);
        System.out.println(path.substring(path.lastIndexOf('/')+1)+": "+tris.size()+" tris (rotY)");
        for (Triangle t : tris) {
            Vector3D p0=rotY(t.v0,scale,tx,ty,tz,cx,cy,cz);
            Vector3D p1=rotY(t.v1,scale,tx,ty,tz,cx,cy,cz);
            Vector3D p2=rotY(t.v2,scale,tx,ty,tz,cx,cy,cz);
            Vector3D n0=rotNY(t.n0), n1=rotNY(t.n1), n2=rotNY(t.n2);
            Triangle tri=new Triangle(p0,p1,p2,n0,n1,n2,color);
            tri.setMaterial(ka,kd,ks,sh); tri.setReflectivity(refl);
            scene.add(tri);
        }
    }

    private static Vector3D rotY(Vector3D v,double s,double tx,double ty,double tz,
                                 double cx,double cy,double cz){
        return new Vector3D(
                (v.z-cz)*s+tx,
                (v.y+cy)*s+ty,
                -(v.x-cx)*s+tz);
    }

    private static Vector3D rotNY(Vector3D n){
        if(n==null)return null;
        return new Vector3D(n.z,n.y,-n.x);
    }

    private static void addWall(Scene scene,char axis,double pos,Color color,boolean flip){
        CheckerPlane p=new CheckerPlane(0,color,color,999){
            @Override public Intersection intersect(Ray ray){
                double d=axis=='X'?ray.direction.x:axis=='Y'?ray.direction.y:ray.direction.z;
                double o=axis=='X'?ray.origin.x:axis=='Y'?ray.origin.y:ray.origin.z;
                if(Math.abs(d)<1e-8)return null;
                double t=(pos-o)/d; if(t<1e-4)return null;
                Vector3D pt=ray.pointAt(t);
                if(axis=='X'&&(pt.y<0||pt.y>14||pt.z<-25||pt.z>20))return null;
                if(axis=='Y'&&(pt.x<-15||pt.x>15||pt.z<-25||pt.z>20))return null;
                if(axis=='Z'&&(pt.x<-15||pt.x>15||pt.y<0||pt.y>14))return null;
                Vector3D n=axis=='X'?new Vector3D(flip?-1:1,0,0)
                        :axis=='Y'?new Vector3D(0,flip?-1:1,0)
                        :           new Vector3D(0,0,flip?-1:1);
                return new Intersection(t,this,pt,n);
            }
        };
        p.setMaterial(0.01,0.30,0.01,3);
        scene.add(p);
    }

    private static void addBox(Scene scene,
                               double x0,double y0,double z0,
                               double x1,double y1,double z1,
                               Color c,double ka,double kd,double ks,double sh,double r){
        double lx=Math.min(x0,x1),hx=Math.max(x0,x1);
        double ly=Math.min(y0,y1),hy=Math.max(y0,y1);
        double lz=Math.min(z0,z1),hz=Math.max(z0,z1);
        Vector3D[] v={
                new Vector3D(lx,ly,lz),new Vector3D(hx,ly,lz),
                new Vector3D(hx,hy,lz),new Vector3D(lx,hy,lz),
                new Vector3D(lx,ly,hz),new Vector3D(hx,ly,hz),
                new Vector3D(hx,hy,hz),new Vector3D(lx,hy,hz)};
        addQuad(scene,v[0],v[1],v[2],v[3],c,ka,kd,ks,sh,r);
        addQuad(scene,v[5],v[4],v[7],v[6],c,ka,kd,ks,sh,r);
        addQuad(scene,v[4],v[0],v[3],v[7],c,ka,kd,ks,sh,r);
        addQuad(scene,v[1],v[5],v[6],v[2],c,ka,kd,ks,sh,r);
        addQuad(scene,v[3],v[2],v[6],v[7],c,ka,kd,ks,sh,r);
        addQuad(scene,v[4],v[5],v[1],v[0],c,ka,kd,ks,sh,r);
    }

    private static void addQuad(Scene scene,Vector3D a,Vector3D b,Vector3D c,Vector3D d,
                                Color col,double ka,double kd,double ks,double sh,double r){
        Triangle t1=new Triangle(a,b,c,col); t1.setMaterial(ka,kd,ks,sh); t1.setReflectivity(r);
        Triangle t2=new Triangle(a,c,d,col); t2.setMaterial(ka,kd,ks,sh); t2.setReflectivity(r);
        scene.add(t1); scene.add(t2);
    }
}

