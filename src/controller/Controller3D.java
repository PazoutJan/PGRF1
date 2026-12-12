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
    //Camera
    private Camera camera;
    private static final double MOVE_SPEED = 0.1;
    private static final double ROTATION_SPEED = 0.05;
    private static final double MOUSE_SENSITIVITY = 0.005;
    //Projection
    private Mat4 projPR;
    private Mat4 projOR;

    public Controller3D(Panel panel) {
        this.panel = panel;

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
                    //PROJEKCE
                    case KeyEvent.VK_P -> renderer.setProj(projPR);
                    case KeyEvent.VK_O -> renderer.setProj(projOR);

                    //KAMERA
                    case KeyEvent.VK_W -> camera = camera.forward(MOVE_SPEED);
                    case KeyEvent.VK_A-> camera = camera.left(MOVE_SPEED);
                    case KeyEvent.VK_S-> camera = camera.backward(MOVE_SPEED);
                    case KeyEvent.VK_D-> camera = camera.right(MOVE_SPEED);
                    case KeyEvent.VK_SHIFT-> camera = camera.up(MOVE_SPEED);
                    case KeyEvent.VK_CONTROL-> camera = camera.down(MOVE_SPEED);
                    case KeyEvent.VK_Q -> camera = camera.addAzimuth(-ROTATION_SPEED);
                    case KeyEvent.VK_E -> camera = camera.addAzimuth(ROTATION_SPEED);

                }


                renderer.setView(camera.getViewMatrix());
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

        renderer.render(arrow);

        renderer.render(axisX);
        renderer.render(axisY);
        renderer.render(axisZ);

        panel.repaint();
    }
}
