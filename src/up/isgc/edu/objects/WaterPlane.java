package up.isgc.edu.objects;

import up.isgc.edu.core.Intersection;
import up.isgc.edu.core.Ray;
import up.isgc.edu.math.Vector3D;

import java.awt.Color;

public class WaterPlane extends CheckerPlane {

    public WaterPlane(double y) {
        super(y,
                new Color(30, 50, 80),
                new Color(30, 50, 80),
                999);
    }


    @Override
    public Intersection intersect(Ray ray) {
        if (Math.abs(ray.direction.y) < 1e-8) return null;
        double t = (y - ray.origin.y) / ray.direction.y;
        if (t < 1e-4) return null;
        Vector3D pt = ray.pointAt(t);


        if (pt.x < -3.2 || pt.x > 3.2)   return null;
        if (pt.z < -30.0 || pt.z > -1.0)  return null;

        return new Intersection(t, this, pt, new Vector3D(0, 1, 0));
    }

    @Override
    public Color getColor(Vector3D p) {
        double wave =
                Math.sin(p.x * 5.0) * 0.4 +
                        Math.cos(p.z * 3.0) * 0.4 +
                        Math.sin((p.x + p.z) * 4.0) * 0.2;
        wave = (wave + 1.0) * 0.5;

        int r = clamp((int)(20 + wave * 20));
        int g = clamp((int)(40 + wave * 35));
        int b = clamp((int)(70 + wave * 60));
        return new Color(r, g, b);
    }

    public int clamp(int v) { return Math.max(0, Math.min(255, v)); }
}