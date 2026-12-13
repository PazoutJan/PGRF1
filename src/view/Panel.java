package view;

import raster.Raster;
import raster.RasterBufferedImage;

import javax.swing.*;
import java.awt.*;

public class Panel extends JPanel {
    private final Raster raster;
    private boolean helpVisible = true;
    private String selectionText = "žádný";
    private String modeText = "žádný";
    private String axisText = "Z";
    private String projectionText = "perspektivní";

    public Panel(int width, int height) {
        setPreferredSize(new Dimension(width, height));
        raster = new RasterBufferedImage(width, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(((RasterBufferedImage) raster).getImage(), 0, 0, null);

        //UI
        if (helpVisible) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Color.WHITE);
            g2.drawString("NÁPOVĚDA (H)", 16, 20);

            g2.drawString("KAMERA", 16, 40);
            g2.drawString("W / A / S / D    pohyb", 16, 60);
            g2.drawString("Shift / Ctrl     nahoru / dolů", 16, 80);
            g2.drawString("Q / E    otočení kamery", 16, 100);
            g2.drawString("Pravé tlačítko   otáčení", 16, 120);

            g2.drawString("OBJEKT", 16, 160);
            g2.drawString("TAB      výběr objektu", 16, 180);
            g2.drawString("T / R / F    posun / rotace / měřítko", 16, 200);
            g2.drawString("Šipky    změna podle režimu", 16, 220);
            g2.drawString("X / Y / Z    osa rotace", 16, 240);
            g2.drawString("M / N    posun ve směru Z", 16, 260);
            g2.drawString("Esc  konec režimu", 16, 280);
            g2.drawString("P / O    projekce", 16, 310);

            g2.setColor(Color.YELLOW);
            drawRightAligned(g2,"Projekce: " + projectionText, 40);
            drawRightAligned(g2,"Výběr: " + selectionText, 60);
            drawRightAligned(g2,"Režim: " + modeText, 80);
            drawRightAligned(g2,"Osa: " + axisText, 100);

            g2.dispose();
        }
    }

    public Raster getRaster() {
        return raster;
    }

    public void ToggleHelp() {
        helpVisible = !helpVisible;
        repaint();
    }

    public void setStatus(String selection, String mode, String axis) {
        this.selectionText = selection;
        this.modeText = mode;
        this.axisText = axis;
        repaint();
    }

    public void setProjectionText(String projectionText) {
        this.projectionText = projectionText;
    }

    private void drawRightAligned(Graphics g2, String text, int y) {
        int rightMargin = 16;
        int x = getWidth() - rightMargin - g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, x, y);
    }
}
