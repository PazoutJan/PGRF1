package clipping;

import transforms.Point3D;

public class HomogenousLineClipper {

    public Point3D[] clip(Point3D a, Point3D b) {
        double tEnter = 0.0;
        double tLeave = 1.0;

        // Každá rovina je zapsaná jako ax + by + cz + dw >= 0.
        double[][] planes = {
                { 1,  0,  0,  1}, // x >= -w
                {-1,  0,  0,  1}, // x <=  w
                { 0,  1,  0,  1}, // y >= -w
                { 0, -1,  0,  1}, // y <=  w
                { 0,  0,  1,  0}, // z >= 0
                { 0,  0, -1,  1}  // z <= w
        };

        for (double[] plane : planes) {
            double fA = plane[0] * a.getX() + plane[1] * a.getY()
                    + plane[2] * a.getZ() + plane[3] * a.getW();
            double fB = plane[0] * b.getX() + plane[1] * b.getY()
                    + plane[2] * b.getZ() + plane[3] * b.getW();

            double delta = fB - fA;

            if (delta == 0.0) {
                if (fA < 0.0) return null;
                continue;
            }

            double t = -fA / delta;

            if (delta > 0.0) {
                tEnter = Math.max(tEnter, t);
            } else {
                tLeave = Math.min(tLeave, t);
            }

            if (tEnter > tLeave) return null;
        }

        return new Point3D[] {
                interpolate(a, b, tEnter),
                interpolate(a, b, tLeave)
        };
    }

    public Point3D interpolate(Point3D a, Point3D b, double t) {
        return a.mul(1.0 - t).add(b.mul(t));
    }
}
