package up.isgc.edu.core;

import up.isgc.edu.objects.Object3D;
import up.isgc.edu.objects.Triangle;

import java.util.ArrayList;
import java.util.List;

public class Scene {

    private final List<Object3D> genericObjects = new ArrayList<>();
    private final List<Triangle> triangles       = new ArrayList<>();
    private BVHNode bvh = null;

    public void add(Object3D obj) {
        if (obj instanceof Triangle) {
            triangles.add((Triangle) obj);
        } else {
            genericObjects.add(obj);
        }
    }

    public void buildBVH() {
        if (!triangles.isEmpty()) {
            System.out.printf("Construyendo BVH sobre %,d triángulos...%n", triangles.size());
            long t0 = System.currentTimeMillis();
            bvh = BVHNode.build(triangles);
            System.out.printf("  BVH listo en %.2fs%n", (System.currentTimeMillis() - t0) / 1000.0);
        }
    }


    public Intersection closestIntersection(Ray ray, Camera camera) {
        Intersection closest = null;

        for (Object3D obj : genericObjects) {
            Intersection hit = obj.intersect(ray);
            if (hit != null && camera.inClipRange(hit.t)) {
                if (closest == null || hit.t < closest.t) closest = hit;
            }
        }

        if (bvh != null) {
            double tMax = closest != null ? closest.t : Double.MAX_VALUE;
            Intersection hit = bvh.intersect(ray, tMax);
            if (hit != null && camera.inClipRange(hit.t)) {
                if (closest == null || hit.t < closest.t) closest = hit;
            }
        } else {
            for (Triangle tri : triangles) {
                Intersection hit = tri.intersect(ray);
                if (hit != null && camera.inClipRange(hit.t)) {
                    if (closest == null || hit.t < closest.t) closest = hit;
                }
            }
        }

        return closest;
    }

    public boolean anyIntersection(Ray ray, double maxDist) {
        for (Object3D obj : genericObjects) {
            Intersection hit = obj.intersect(ray);
            if (hit != null && hit.t > 1e-4 && hit.t < maxDist
                    && obj.transparency <= 0.5) return true;
        }
        if (bvh != null) {
            return bvh.intersectAny(ray, maxDist);
        } else {
            for (Triangle tri : triangles) {
                Intersection hit = tri.intersect(ray);
                if (hit != null && hit.t > 1e-4 && hit.t < maxDist
                        && tri.transparency <= 0.5) return true;
            }
        }
        return false;
    }
}