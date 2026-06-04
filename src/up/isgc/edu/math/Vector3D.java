package up.isgc.edu.math;

public class Vector3D {
    public double x, y, z;

    public Vector3D(double x, double y, double z) {
        this.x = x; this.y = y; this.z = z;
    }

    public Vector3D add(Vector3D v)      { return new Vector3D(x+v.x, y+v.y, z+v.z); }
    public Vector3D subtract(Vector3D v) { return new Vector3D(x-v.x, y-v.y, z-v.z); }
    public Vector3D scale(double t)      { return new Vector3D(x*t, y*t, z*t); }

    public double dot(Vector3D v) { return x*v.x + y*v.y + z*v.z; }

    public Vector3D cross(Vector3D v) {
        return new Vector3D(
                y * v.z - z * v.y,
                z * v.x - x * v.z,
                x * v.y - y * v.x
        );
    }

    public double lengthSquared() { return x*x + y*y + z*z; }
    public double length()        { return Math.sqrt(lengthSquared()); }

    public Vector3D normalize() {

        double l = length();

        if (l < 1e-12)
            return new Vector3D(0,0,0);

        return new Vector3D(
                x / l,
                y / l,
                z / l
        );
    }

    @Override
    public String toString() {
        return String.format("(%.2f, %.2f, %.2f)", x, y, z);
    }
}