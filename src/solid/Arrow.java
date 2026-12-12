package solid;

import transforms.Point3D;

public class Arrow extends Solid{

    public Arrow(){
        //TODO:Naplnit VB
        //FIXME: nyní zadáváme v souřadnicích rasteru, ale až bude celá pipeline, zadáváme v souřadnicích

        //v0
        vb.add(new Point3D(0,0,0));
        //v1
        vb.add(new Point3D(0.8,0,0));
        //v2
        vb.add(new Point3D(0.8,-0.25,0));
        //v3
        vb.add(new Point3D(1,0,0));
        //v4
        vb.add(new Point3D(0.8,0.25,0));

        //TODO: Naplnit IB

        ib.add(0);
        ib.add(1);

        ib.add(4);
        ib.add(2);

        ib.add(2);
        ib.add(3);

        ib.add(4);
        ib.add(3);
    }
}
