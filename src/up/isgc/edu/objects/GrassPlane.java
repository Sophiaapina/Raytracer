package up.isgc.edu.objects;

import up.isgc.edu.math.Vector3D;

import java.awt.Color;

public class GrassPlane extends CheckerPlane {

    public GrassPlane(double y) {
        super(
                y,
                new Color(60, 90, 45),
                new Color(50, 75, 35),
                999
        );
    }

    @Override
    public Color getColor(Vector3D p) {

        double noise =
                Math.sin(p.x * 0.8) * 0.5 +
                        Math.cos(p.z * 0.7) * 0.5 +
                        Math.sin((p.x + p.z) * 0.3);

        noise = (noise + 2.0) / 4.0;

        int r = clamp((int)(45 + noise * 25));
        int g = clamp((int)(70 + noise * 40));
        int b = clamp((int)(25 + noise * 15));

        return new Color(r, g, b);
    }

    private int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }
}