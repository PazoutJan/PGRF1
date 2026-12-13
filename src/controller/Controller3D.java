package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import render.Renderer;
import solid.*;
import transforms.*;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class Controller3D {
    private final Panel panel;
    // Rasterizers
    private LineRasterizer lineRasterizer;
    // Renderers
    private Renderer renderer;
    // Solids
    private Solid arrow;
    private final Solid axisX;
    private final Solid axisY;
    private final Solid axisZ;
    private Solid pyramid;
    private Solid cylinder;
    private Solid sphere;
    private Solid curve;

    //Selection
    private static final int HIGHLIGHT_COLOR = 0xFFFF00;
    private int selectionState = 0;

    //Transformation
    private enum TransformMode {
        NONE, TRANSLATE, ROTATE, SCALE
    }
    private enum RotationAxis {
        X, Y, Z
    }

    private TransformMode transformMode = TransformMode.NONE;
    private RotationAxis rotationAxis = RotationAxis.Z;

    private static final double TRANSLATE_STEP = 0.1;
    private static final double ROTATE_STEP = Math.toRadians(5);
    private static final double SCALE_STEP = 1.1;

    //Camera
    private Camera camera;
    private static final double MOVE_SPEED = 0.1;
    private static final double ROTATION_SPEED = 0.05;
    private static final double MOUSE_SENSITIVITY = 0.005;
    //Projection
    private final Mat4 projPR;
    private final Mat4 projOR;

    public Controller3D(Panel panel) {
        this.panel = panel;
        updateUiStatus();

        // vytvořím kameru
        camera = new Camera()
                .withPosition(new Vec3D(0.2, -1.5, 1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-23))
                .withFirstPerson(true);

        // vytvořím projekční matici
        projPR = new Mat4PerspRH(
                Math.toRadians(90),
                panel.getRaster().getHeight() / (double) panel.getRaster().getWidth(),
                0.1,
                100
        );

        double viewHeight = 4.0;
        double aspect = panel.getRaster().getWidth() / (double) panel.getRaster().getHeight();
        double viewWidth = viewHeight * aspect;
        projOR = new Mat4OrthoRH(
                viewWidth,
                viewHeight,
                0.1,
                100
        );
        // Rasterizers
        lineRasterizer = new LineRasterizerTrivial(panel.getRaster());
        // Renderer
        renderer = new Renderer(
                panel.getRaster().getWidth(),
                panel.getRaster().getHeight(),
                lineRasterizer,
                camera.getViewMatrix(),
                projPR
        );

        // Solids
        arrow = new Arrow();

        pyramid = new Pyramid();
        cylinder = new Cylinder(16,0.5,1);
        sphere = new Sphere(12,8,0.5);
        curve = new BezierCurve(
                new Point3D(-1,0.5,1.5), //začátek
                new Point3D(-0.5,1.8,2), //ovlivňuje výstupní směr
                new Point3D(1.5,-0.3,2), // ovlivňuje příjezdový směr
                new Point3D(2.5,0.5,1.5), // konec
                32 //Počet úseček
        );

        pyramid.setModel(new Mat4Transl(-1.5, 0, 0));
        cylinder.setModel(new Mat4Transl(0.5, 0, 0));
        sphere.setModel(new Mat4Transl(2.0, 0, 0));

        axisX = new Axis(new Vec3D(1,0,0),2);
        axisY = new Axis(new Vec3D(0,1,0),3);
        axisZ = new Axis(new Vec3D(0,0,1),4);

        initListeners();

        drawScene();
    }

    private void initListeners() {
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    //HELP UI
                    case KeyEvent.VK_H -> panel.ToggleHelp();

                    //PROJEKCE
                    case KeyEvent.VK_P -> {renderer.setProj(projPR); panel.setProjectionText("perspektivní");}
                    case KeyEvent.VK_O -> {renderer.setProj(projOR); panel.setProjectionText("pravoúhlá"); }

                    //KAMERA
                    case KeyEvent.VK_W -> camera = camera.forward(MOVE_SPEED);
                    case KeyEvent.VK_A-> camera = camera.left(MOVE_SPEED);
                    case KeyEvent.VK_S-> camera = camera.backward(MOVE_SPEED);
                    case KeyEvent.VK_D-> camera = camera.right(MOVE_SPEED);
                    case KeyEvent.VK_SHIFT-> camera = camera.up(MOVE_SPEED);
                    case KeyEvent.VK_CONTROL-> camera = camera.down(MOVE_SPEED);
                    case KeyEvent.VK_Q -> camera = camera.addAzimuth(-ROTATION_SPEED);
                    case KeyEvent.VK_E -> camera = camera.addAzimuth(ROTATION_SPEED);

                    //SELEKCE
                    case KeyEvent.VK_TAB -> selectionState = (selectionState + 1) % 6;

                    //TRANSFORMACE
                    case KeyEvent.VK_ESCAPE -> transformMode = TransformMode.NONE;
                    case KeyEvent.VK_T -> transformMode = TransformMode.TRANSLATE;
                    case KeyEvent.VK_R -> transformMode = TransformMode.ROTATE;
                    case KeyEvent.VK_F -> transformMode = TransformMode.SCALE;

                }
                if(transformMode == TransformMode.TRANSLATE) {
                    switch(e.getKeyCode()) {
                        case KeyEvent.VK_LEFT -> translateSelected(-TRANSLATE_STEP,0,0);
                        case KeyEvent.VK_RIGHT -> translateSelected(TRANSLATE_STEP,0,0);
                        case KeyEvent.VK_UP -> translateSelected(0,TRANSLATE_STEP,0);
                        case KeyEvent.VK_DOWN -> translateSelected(0,-TRANSLATE_STEP,0);
                        case KeyEvent.VK_M -> translateSelected(0,0,TRANSLATE_STEP);
                        case KeyEvent.VK_N -> translateSelected(0,0,-TRANSLATE_STEP);
                        default -> { }
                    }
                }
                if(transformMode == TransformMode.ROTATE) {
                    switch(e.getKeyCode()) {
                        case KeyEvent.VK_X -> rotationAxis = RotationAxis.X;
                        case KeyEvent.VK_Y -> rotationAxis = RotationAxis.Y;
                        case KeyEvent.VK_Z -> rotationAxis = RotationAxis.Z;
                        case KeyEvent.VK_LEFT -> rotateSelected(-ROTATE_STEP);
                        case KeyEvent.VK_RIGHT -> rotateSelected(ROTATE_STEP);
                        default -> { }
                    }
                }
                if(transformMode == TransformMode.SCALE) {
                    switch(e.getKeyCode()) {
                        case KeyEvent.VK_DOWN -> scaleSelected(1 / SCALE_STEP);
                        case KeyEvent.VK_UP -> scaleSelected(SCALE_STEP);
                    }
                }


                renderer.setView(camera.getViewMatrix());
                updateUiStatus();
                drawScene();
            }

        });
        MouseAdapter mouseLook = new MouseAdapter() {
            private int lastX;
            private int lastY;

            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3) {
                    lastX = e.getX();
                    lastY = e.getY();
                    panel.requestFocusInWindow();
                }
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                if((e.getModifiersEx() & MouseEvent.BUTTON3_DOWN_MASK) == 0) return ;

                int dx = e.getX() - lastX;
                int dy = e.getY() - lastY;
                lastX = e.getX();
                lastY = e.getY();

                camera = camera.addAzimuth(-dx *MOUSE_SENSITIVITY)
                        .addZenith(-dy *MOUSE_SENSITIVITY);

                renderer.setView(camera.getViewMatrix());
                drawScene();

            }
        };
        panel.addMouseListener(mouseLook);
        panel.addMouseMotionListener(mouseLook);
    }

    private void drawScene() {
        panel.getRaster().clear();

        renderObject(pyramid, selectionState == 1 || selectionState == 5);
        renderObject(cylinder, selectionState == 2 || selectionState == 5);
        renderObject(sphere, selectionState == 3 || selectionState == 5);
        renderObject(curve, selectionState == 4 || selectionState == 5);

        renderer.render(axisX);
        renderer.render(axisY);
        renderer.render(axisZ);

        panel.repaint();
    }

    private void renderObject(Solid solid, boolean selected) {
        int color = selected ? HIGHLIGHT_COLOR : solid.getColor();
        renderer.render(solid, color);
    }

    private List<Solid> getSelectedSolids(){
        return switch (selectionState){
            case 1 -> List.of(pyramid);
            case 2 -> List.of(cylinder);
            case 3 -> List.of(sphere);
            case 4 -> List.of(curve);
            case 5 -> List.of(pyramid, cylinder, sphere, curve);
            default -> List.of();
        };
    }

    private void translateSelected(double dx, double dy, double dz){
        Mat4 translation = new Mat4Transl(dx,dy,dz);

        for(Solid solid : getSelectedSolids()){
            solid.setModel(solid.getModel().mul(translation));
        }
    }

    private void rotateSelected(double alpha){
        Mat4 rotation = switch (rotationAxis){
            case X -> rotation = new Mat4RotX(alpha);
            case Y -> rotation = new Mat4RotY(alpha);
            default -> rotation = new Mat4RotZ(alpha);
        };

        for(Solid solid : getSelectedSolids()){
            Vec3D center = solid.getLocalCenter();

            Mat4 aroundCenter =
                    new Mat4Transl(-center.getX(), -center.getY(), -center.getZ())
                    .mul(rotation)
                    .mul(new Mat4Transl(center.getX(), center.getY(), center.getZ()));

            solid.setModel(aroundCenter.mul(solid.getModel()));
        }
    }

    private void scaleSelected(double scale){
        Mat4 scaling = new Mat4Scale(scale);

        for(Solid solid : getSelectedSolids()){
            Vec3D center = solid.getLocalCenter();

            Mat4 aroundCenter =
                    new Mat4Transl(-center.getX(), -center.getY(), -center.getZ())
                    .mul(scaling)
                    .mul(new Mat4Transl(center.getX(), center.getY(), center.getZ()));

            solid.setModel(aroundCenter.mul(solid.getModel()));
        }
    }

    private void updateUiStatus(){
        String selection = switch(selectionState){
            case 1 -> "jehlan";
            case 2 -> "válec";
            case 3 -> "koule";
            case 4 -> "křivka";
            case 5 -> "všechny objekty";
            default -> "žádný";

        };
        String mode = switch (transformMode) {
            case TRANSLATE -> "posun";
            case ROTATE -> "rotace";
            case SCALE -> "měřítko";
            case NONE -> "žádný";
        };
        panel.setStatus(selection,mode,rotationAxis.name());
    }
}
