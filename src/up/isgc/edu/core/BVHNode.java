package up.isgc.edu.core;

import up.isgc.edu.objects.Triangle;

import java.util.List;

public class BVHNode {

    private  double minX, minY, minZ;
    private  double maxX, maxY, maxZ;

    private BVHNode left, right;

    private Triangle[] leafTris;

    public static BVHNode build(List<Triangle> tris) {
        return build(tris.toArray(new Triangle[0]), 0, tris.size());
    }

    private static BVHNode build(Triangle[] tris, int start, int end) {
        BVHNode node = new BVHNode();

        node.computeAABB(tris, start, end);

        int count = end - start;

        if (count <= 4) {
            node.leafTris = new Triangle[count];
            System.arraycopy(tris, start, node.leafTris, 0, count);
            return node;
        }

        double extX = node.maxX - node.minX;
        double extY = node.maxY - node.minY;
        double extZ = node.maxZ - node.minZ;
        int axis = (extX >= extY && extX >= extZ) ? 0 : (extY >= extZ) ? 1 : 2;

        sortByAxis(tris, start, end, axis);

        int mid = (start + end) / 2;
        node.left  = build(tris, start, mid);
        node.right = build(tris, mid,   end);
        return node;
    }

    private void computeAABB(Triangle[] tris, int start, int end) {
        double lx = Double.MAX_VALUE, ly = Double.MAX_VALUE, lz = Double.MAX_VALUE;
        double hx = -Double.MAX_VALUE, hy = -Double.MAX_VALUE, hz = -Double.MAX_VALUE;
        for (int i = start; i < end; i++) {
            Triangle t = tris[i];
            lx = Math.min(lx, Math.min(t.v0.x, Math.min(t.v1.x, t.v2.x)));
            ly = Math.min(ly, Math.min(t.v0.y, Math.min(t.v1.y, t.v2.y)));
            lz = Math.min(lz, Math.min(t.v0.z, Math.min(t.v1.z, t.v2.z)));
            hx = Math.max(hx, Math.max(t.v0.x, Math.max(t.v1.x, t.v2.x)));
            hy = Math.max(hy, Math.max(t.v0.y, Math.max(t.v1.y, t.v2.y)));
            hz = Math.max(hz, Math.max(t.v0.z, Math.max(t.v1.z, t.v2.z)));
        }
        final double PAD = 1e-4;
        this.minX = lx - PAD; this.minY = ly - PAD; this.minZ = lz - PAD;
        this.maxX = hx + PAD; this.maxY = hy + PAD; this.maxZ = hz + PAD;
    }

    private static void sortByAxis(Triangle[] tris, int start, int end, int axis) {
        for (int i = start + 1; i < end; i++) {
            Triangle key = tris[i];
            double kc = centroid(key, axis);
            int j = i - 1;
            while (j >= start && centroid(tris[j], axis) > kc) {
                tris[j + 1] = tris[j];
                j--;
            }
            tris[j + 1] = key;
        }
    }

    private static double centroid(Triangle t, int axis) {
        if (axis == 0) return (t.v0.x + t.v1.x + t.v2.x) / 3.0;
        if (axis == 1) return (t.v0.y + t.v1.y + t.v2.y) / 3.0;
        return (t.v0.z + t.v1.z + t.v2.z) / 3.0;
    }

    public Intersection intersect(Ray ray, double tMax) {

        if (!aabbHit(ray, tMax)) return null;

        if (leafTris != null) {
            Intersection best = null;
            for (Triangle tri : leafTris) {
                Intersection hit = tri.intersect(ray);
                if (hit != null && hit.t < tMax && (best == null || hit.t < best.t)) {
                    best = hit;
                    tMax = hit.t; }
            }
            return best;
        }

        Intersection lHit = left  != null ? left.intersect(ray, tMax)  : null;
        if (lHit != null) tMax = lHit.t;
        Intersection rHit = right != null ? right.intersect(ray, tMax) : null;

        if (rHit != null) return rHit;
        return lHit;
    }

    public boolean intersectAny(Ray ray, double tMax) {
        if (!aabbHit(ray, tMax)) return false;
        if (leafTris != null) {
            for (Triangle tri : leafTris) {
                Intersection hit = tri.intersect(ray);
                if (hit != null && hit.t > 1e-4 && hit.t < tMax
                        && tri.transparency <= 0.5) return true;
            }
            return false;
        }
        return (left  != null && left.intersectAny(ray, tMax))
                || (right != null && right.intersectAny(ray, tMax));
    }

    private boolean aabbHit(Ray ray, double tMax) {
        double ox = ray.origin.x, oy = ray.origin.y, oz = ray.origin.z;
        double dx = ray.direction.x, dy = ray.direction.y, dz = ray.direction.z;

        double t0 = 0, t1 = tMax;

        double invD, tNear, tFar;
        invD = (dx == 0) ? Double.MAX_VALUE : 1.0 / dx;
        tNear = (minX - ox) * invD;
        tFar  = (maxX - ox) * invD;
        if (invD < 0) { double tmp = tNear; tNear = tFar; tFar = tmp; }
        t0 = Math.max(t0, tNear);
        t1 = Math.min(t1, tFar);
        if (t1 < t0) return false;

        invD = (dy == 0) ? Double.MAX_VALUE : 1.0 / dy;
        tNear = (minY - oy) * invD;
        tFar  = (maxY - oy) * invD;
        if (invD < 0) { double tmp = tNear; tNear = tFar; tFar = tmp; }
        t0 = Math.max(t0, tNear);
        t1 = Math.min(t1, tFar);
        if (t1 < t0) return false;

        invD = (dz == 0) ? Double.MAX_VALUE : 1.0 / dz;
        tNear = (minZ - oz) * invD;
        tFar  = (maxZ - oz) * invD;
        if (invD < 0) { double tmp = tNear; tNear = tFar; tFar = tmp; }
        t0 = Math.max(t0, tNear);
        t1 = Math.min(t1, tFar);

        return t1 >= t0;
    }
}