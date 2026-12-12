package solid;

import transforms.Cubic;
import transforms.Point3D;

import java.awt.*;

public class BezierCurve extends Solid{
    public BezierCurve(
            Point3D p0,
            Point3D p1,
            Point3D p2,
            Point3D p3,
            int segments
    ){
        if(segments < 1){
            throw new IllegalArgumentException("segments must be greater than 0");
        }

        Cubic cubic = new Cubic(Cubic.BEZIER, p0,p1,p2,p3);

        for(int i = 0; i <= segments; i++){
            double t = i / (double)segments;
            vb.add(cubic.compute(t));
        }

        for(int i = 0; i < segments; i++){
            ib.add(i);
            ib.add(i+1);
        }

    }
}
