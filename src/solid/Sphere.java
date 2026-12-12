package solid;

import transforms.Point3D;


public class Sphere extends Solid{
    public Sphere(int segments, int latitudeSegments, double radius){
        if(segments < 3 || latitudeSegments < 3){
            throw new IllegalArgumentException(
                    "Sphere needs at least 3 segments."
            );
        }
        if(!Double.isFinite(radius) || radius <= 0){
            throw new IllegalArgumentException("Radius must be positive and finite.");
        }

        int southPole = vb.size();
        vb.add(new Point3D(0.5,0.5,0.5 - radius));

        //Vytvoří kružnici mezi oběma póly.
        for(int latitude = 1; latitude < latitudeSegments; latitude++){
            double phi = -Math.PI /2
                        + Math.PI * latitude / latitudeSegments;

            for(int segment = 0; segment < segments; segment++){
                double theta = 2*Math.PI * segment / segments;
                double ringRadius = radius * Math.cos(phi);

                double x = 0.5 + ringRadius * Math.cos(theta);
                double y = 0.5 + ringRadius * Math.sin(theta);
                double z = 0.5 + radius * Math.sin(phi);

                vb.add(new Point3D(x,y,z));
            }
        }

        int northPole = vb.size();
        vb.add(new Point3D(0.5,0.5,0.5 + radius));

        //Kružnicové hrany
        for(int latitude = 0; latitude < latitudeSegments -1 ; latitude++){
            int ringStart = 1 + latitude * segments;

            for(int segment = 0; segment < segments; segment++){
                int nextSegment = (segment + 1) % segments;

                // Hrana kolem kružnice
                ib.add(ringStart + segment);
                ib.add(ringStart + nextSegment);

                //Spojení se stejným segmentem další kružnice
                if(latitude < latitudeSegments -2){
                    int nextRingStart = ringStart + segments;
                    ib.add(ringStart + segment);
                    ib.add(nextRingStart + segment);
                }
            }
        }

        // Spojení prvního a posledního kruhu s póly
        int firstRingStart = 1;
        int lastRingStart = 1 + (latitudeSegments -2) * segments;

        for(int segment = 0; segment < segments; segment++){
            ib.add(southPole);
            ib.add(firstRingStart + segment);

            ib.add(northPole);
            ib.add(lastRingStart + segment);
        }
    }
}
