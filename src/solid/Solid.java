package solid;

import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Point3D;
import view.ColorPalette;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public abstract class Solid {
    protected List<Point3D> vb = new ArrayList<>();
    protected List<Integer> ib = new ArrayList<>();

    protected Mat4 model = new Mat4Identity();

    private int color = 0xFFFFFF;
    protected ColorPalette colorPalette = new ColorPalette();

    public List<Point3D> getVb() {
        return vb;
    }

    public List<Integer> getIb() {
        return ib;
    }

    public Mat4 getModel() {
        return model;
    }

    public void setModel(Mat4 model) {
        this.model = model;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = colorPalette.getColor(color);
    }
}