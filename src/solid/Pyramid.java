package solid;
import transforms.Point3D;

public class Pyramid extends Solid{

    public Pyramid(){
        //VB

        //v0
        vb.add(new Point3D(0,0,0));
        //v1
        vb.add(new Point3D(1,0,0));
        //v2
        vb.add(new Point3D(1,1,0));
        //v3
        vb.add(new Point3D(0,1,0));
        //v4
        vb.add(new Point3D(0.5,0.5,1));

        //IB

        ib.add(0);
        ib.add(1);

        ib.add(1);
        ib.add(2);

        ib.add(2);
        ib.add(3);

        ib.add(3);
        ib.add(0);

        ib.add(0);
        ib.add(4);

        ib.add(1);
        ib.add(4);

        ib.add(2);
        ib.add(4);

        ib.add(3);
        ib.add(4);
    }
}
