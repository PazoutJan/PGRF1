package solid;

import transforms.Point3D;
import transforms.Vec3D;

public class Axis extends Solid{
    public Axis(Vec3D direction, int colorIndex){
        vb.add(new Point3D(direction.mul(0))); //-1 pro zobrazení os do záporných hodnot
        vb.add(new Point3D(direction.mul(1)));
        ib.add(0);
        ib.add(1);
        setColor(colorIndex);
    }
}
