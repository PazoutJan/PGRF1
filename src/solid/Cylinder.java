package solid;

import transforms.Point3D;

public class Cylinder extends Solid {
    public Cylinder(int segments, double radius, double height) {

        if(segments < 3){
            throw new IllegalArgumentException("segments must be greater than or equal to 3");
        }

        if(!Double.isFinite(radius) || radius <= 0 || !Double.isFinite(height) || height <= 0 ){
            throw new IllegalArgumentException("radius and height must be greater than or equal to 0");
        }

        //Spodní a horní kružnice
        for(int ring = 0; ring < 2; ring++){
            double z = ring == 0 ? 0 : height; //Když je ring 0, nastaví z na 0, jinak nastaví z na height

            for(int i = 0; i < segments; i++){
                double angle = 2 * Math.PI * i / segments;
                double x = 0.5 + radius * Math.cos(angle);
                double y = 0.5 + radius * Math.sin(angle);

                vb.add(new Point3D(x,y,z));
            }
        }

        //Každý vrchol spodního kruhu odpovídá vrcholu horního kruhu
        // se stejným indexem plus počet segmentů
        for(int i = 0; i < segments; i++){
            int next = ((i+1) % segments);

            //Hana spodního kruhu
            ib.add(i);
            ib.add(next);

            //Hrana horního kruhu
            ib.add(i + segments);
            ib.add(next + segments);

            //Svislá hrana
            ib.add(i);
            ib.add(i + segments);
        }
    }
}
