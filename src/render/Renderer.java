package render;

import rasterize.LineRasterizer;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

public class Renderer {
    private int width, height;
    private LineRasterizer lineRasterizer;

    private Mat4 view, proj;

    public Renderer(int width, int height, LineRasterizer lineRasterizer, Mat4 view, Mat4 proj) {
        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.view = view;
        this.proj = proj;
    }

    public void render(Solid solid) {
        render(solid, solid.getColor());
    }

    public void render(Solid solid, int color) {

        Mat4 mvp = solid.getModel().mul(view).mul(proj);

        for(int i = 0; i < solid.getIb().size() - 1; i += 2) {
            int indexA = solid.getIb().get(i);
            int indexB = solid.getIb().get(i + 1);

            Point3D pA = solid.getVb().get(indexA);
            Point3D pB = solid.getVb().get(indexB);

//            // Model space -> world space
//            pA = pA.mul(solid.getModel());
//            pB = pB.mul(solid.getModel());
//            // World space -> view space
//            pA = pA.mul(view);
//            pB = pB.mul(view);
//            // View space -> clip space
//            pA = pA.mul(proj);
//            pB = pB.mul(proj);

            //nejdřív vypočítat MVP matici a pak násobit s ní
            // MVP
            pA = pA.mul(mvp);
            pB = pB.mul(mvp);

            //ořezání
            if(outside(pA) || outside(pB)) continue;

            //dehomogenizace, pozor na nulu
            // pozor na dělení nulou
            // Po dehomogenizaci je vhodné zavolat point.ingoreW() a dále pracovat s instancí třídy Vec3D
            var a = pA.dehomog();
            var b = pB.dehomog();

            if(a.isEmpty() || b.isEmpty()) continue;

            Vec3D vA = a.get();
            Vec3D vB = b.get();

            //transformace do okna obrazovky TODO:(metodou)
            vA = vA.mul(new Vec3D(1,-1,1))
                    .add(new Vec3D(1,1,0))
                    .mul(new Vec3D((width -1) / 2.d, (height - 1) / 2.d, 1));

            vB = vB.mul(new Vec3D(1,-1,1))
                    .add(new Vec3D(1,1,0))
                    .mul(new Vec3D((width -1) / 2.d, (height - 1) / 2.d, 1));

            //rasterizace

            lineRasterizer.rasterize(
                    (int) Math.round(vA.getX()),
                    (int) Math.round(vA.getY()),
                    (int) Math.round(vB.getX()),
                    (int) Math.round(vB.getY()),
                    color
            );

        }
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }

    private boolean outside(Point3D p) {
        return p.getX() < -p.getW() || p.getX() > p.getW()
                || p.getY() < -p.getW() || p.getY() > p.getW()
                || p.getZ() < 0        || p.getZ() > p.getW();
    }



}
