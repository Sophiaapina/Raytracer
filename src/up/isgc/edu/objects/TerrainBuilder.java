package up.isgc.edu.objects;

import up.isgc.edu.core.Scene;
import up.isgc.edu.math.Vector3D;

import java.awt.Color;

public class TerrainBuilder {

    public static void build(Scene scene) {
        int stepsX = 48;
        int stepsZ = 40;
        double x0 = -22, x1 = 22;
        double z0 = -32, z1 =  8;   // z1=8 para que haya terreno DELANTE de la cámara
        double dx = (x1 - x0) / stepsX;
        double dz = (z1 - z0) / stepsZ;

        double[][] h = new double[stepsX + 1][stepsZ + 1];
        for (int ix = 0; ix <= stepsX; ix++)
            for (int iz = 0; iz <= stepsZ; iz++)
                h[ix][iz] = heightAt(x0 + ix * dx, z0 + iz * dz);

        for (int ix = 0; ix < stepsX; ix++) {
            for (int iz = 0; iz < stepsZ; iz++) {
                double x  = x0 + ix * dx,  xn = x + dx;
                double z  = z0 + iz * dz,  zn = z + dz;

                Vector3D v00 = new Vector3D(x,  h[ix  ][iz  ], z);
                Vector3D v10 = new Vector3D(xn, h[ix+1][iz  ], z);
                Vector3D v01 = new Vector3D(x,  h[ix  ][iz+1], zn);
                Vector3D v11 = new Vector3D(xn, h[ix+1][iz+1], zn);

                addTri(scene, v00, v10, v11, terrainColor(x,  h[ix  ][iz  ], z));
                addTri(scene, v00, v11, v01, terrainColor(xn, h[ix+1][iz+1], zn));
            }
        }
    }

    public static double heightAt(double x, double z) {
        double absX = Math.abs(x);

        // Valle más ancho (5.0) y colinas más bajas (2.2) para no tapar la vista
        double valleyWidth = 5.0;
        double hillHeight  = 2.2;

        double h;
        if (absX < valleyWidth) {
            // Fondo del valle — plano
            h = 0.0;
        } else {
            // Colinas suaves — parábola gentil
            double t = (absX - valleyWidth) / (22.0 - valleyWidth);
            h = hillHeight * t * t;
        }

        // Micro-relieve sutil — no tan pronunciado para no verse raro
        h += Math.sin(x * 0.35) * Math.cos(z * 0.28) * 0.15;

        // El terreno delante de la cámara (z > 0) baja hacia la cámara
        // para no tapar la vista
        if (z > 0) {
            h -= z * 0.15;  // baja suavemente hacia el espectador
        }

        return h;
    }

    private static void addTri(Scene scene, Vector3D a, Vector3D b, Vector3D c, Color col) {
        Triangle t = new Triangle(a, b, c, col);
        t.setMaterial(0.04, 0.55, 0.03, 8);
        t.setReflectivity(0.04);
        scene.add(t);
    }

    private static Color terrainColor(double x, double y, double z) {
        double noise = Math.sin(x*0.8)*0.5 + Math.cos(z*0.7)*0.5
                + Math.sin((x+z)*0.3)*0.3;
        noise = (noise + 1.3) / 2.6;

        if (Math.abs(x) < 5.5 || y < 0.2) {
            // Tierra cerca del río — marrón cálido
            return new Color(
                    clamp((int)(60 + noise*18)),
                    clamp((int)(48 + noise*14)),
                    clamp((int)(28 + noise*8)));
        } else {
            // Pasto en las colinas — verde oscuro
            return new Color(
                    clamp((int)(35 + noise*20)),
                    clamp((int)(58 + noise*28)),
                    clamp((int)(20 + noise*10)));
        }
    }

    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }
}