import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.List;
import javax.swing.*;

public class EntropyChartPanel extends JPanel {
    private final WealthModel model;
    private boolean showGiniCurve = true;
    private int hoverIdx = -1;

    private static final int PAD_LEFT = 55;
    private static final int PAD_RIGHT = 30;
    private static final int PAD_TOP = 38;
    private static final int PAD_BOTTOM = 35;

    public EntropyChartPanel(WealthModel model) {
        this.model = model;
        setBackground(new Color(18, 22, 30));

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int plotW = getWidth() - PAD_LEFT - PAD_RIGHT;
                List<Double> sHist = model.getEntropyHistory();
                if (plotW <= 0 || sHist.size() < 2) return;
                int relX = e.getX() - PAD_LEFT;
                if (relX >= 0 && relX <= plotW) {
                    int idx = (int) Math.round((relX / (double) plotW) * (sHist.size() - 1));
                    hoverIdx = Math.min(sHist.size() - 1, Math.max(0, idx));
                } else {
                    hoverIdx = -1;
                }
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoverIdx = -1;
                repaint();
            }
        });
    }

    public void setShowGiniCurve(boolean showGiniCurve) {
        this.showGiniCurve = showGiniCurve;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int plotW = w - PAD_LEFT - PAD_RIGHT;
        int plotH = h - PAD_TOP - PAD_BOTTOM;
        if (plotW <= 0 || plotH <= 0) return;

        double maxS = Math.log(WealthModel.NUM_BINS);

        g2.setColor(new Color(35, 42, 55));
        for (int i = 0; i <= 4; i++) {
            int y = PAD_TOP + (i * plotH) / 4;
            g2.drawLine(PAD_LEFT, y, PAD_LEFT + plotW, y);
        }

        List<Double> sHist = model.getEntropyHistory();
        List<Double> gHist = model.getGiniHistory();

        if (sHist.size() > 1) {
            double dx = (double) plotW / Math.max(1, sHist.size() - 1);

            g2.setColor(new Color(46, 204, 113));
            g2.setStroke(new BasicStroke(2.2f));
            for (int i = 0; i < sHist.size() - 1; i++) {
                int x1 = PAD_LEFT + (int) (i * dx);
                int x2 = PAD_LEFT + (int) ((i + 1) * dx);
                int y1 = PAD_TOP + plotH - (int) ((sHist.get(i) / maxS) * plotH);
                int y2 = PAD_TOP + plotH - (int) ((sHist.get(i + 1) / maxS) * plotH);
                g2.drawLine(x1, y1, x2, y2);
            }

            if (showGiniCurve && gHist.size() == sHist.size()) {
                g2.setColor(new Color(231, 76, 60));
                g2.setStroke(new BasicStroke(1.8f));
                for (int i = 0; i < gHist.size() - 1; i++) {
                    int x1 = PAD_LEFT + (int) (i * dx);
                    int x2 = PAD_LEFT + (int) ((i + 1) * dx);
                    int y1 = PAD_TOP + plotH - (int) (gHist.get(i) * plotH);
                    int y2 = PAD_TOP + plotH - (int) (gHist.get(i + 1) * plotH);
                    g2.drawLine(x1, y1, x2, y2);
                }
            }

            if (hoverIdx >= 0 && hoverIdx < sHist.size()) {
                int hx = PAD_LEFT + (int) (hoverIdx * dx);
                g2.setColor(new Color(255, 255, 255, 130));
                g2.setStroke(new BasicStroke(1.0f));
                g2.drawLine(hx, PAD_TOP, hx, PAD_TOP + plotH);

                int tipX = Math.min(PAD_LEFT + plotW - 195, hx + 8);
                int tipY = PAD_TOP + 12;
                g2.setColor(new Color(15, 20, 28, 240));
                g2.fillRoundRect(tipX, tipY, 185, 52, 8, 8);
                g2.setColor(new Color(46, 204, 113));
                g2.drawRoundRect(tipX, tipY, 185, 52, 8, 8);
                g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
                g2.setColor(Color.WHITE);
                g2.drawString(String.format("Entropía S : %.4f", sHist.get(hoverIdx)), tipX + 10, tipY + 20);
                g2.drawString(String.format("Gini G     : %.4f", gHist.get(hoverIdx)), tipX + 10, tipY + 38);
            }
        }

        g2.setColor(new Color(180, 190, 205));
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawLine(PAD_LEFT, PAD_TOP + plotH, PAD_LEFT + plotW, PAD_TOP + plotH);
        g2.drawLine(PAD_LEFT, PAD_TOP, PAD_LEFT, PAD_TOP + plotH);

        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString("Relajación al Equilibrio (Teorema H): Entropía S(t) [verde] y Gini G(t) [rojo]", PAD_LEFT, 24);

        double currentS = sHist.isEmpty() ? 0.0 : sHist.get(sHist.size() - 1);
        double currentG = gHist.isEmpty() ? 0.0 : gHist.get(gHist.size() - 1);
        double relFluct = model.getSubEnsembleRelativeFluctuation();
        double theoFluct = 1.0 / Math.sqrt(model.getSubEnsembleSize());

        int hudX = PAD_LEFT + plotW - 365;
        int hudY = PAD_TOP + 10;
        g2.setColor(new Color(24, 30, 42, 235));
        g2.fillRoundRect(hudX, hudY, 355, 118, 10, 10);
        g2.setColor(new Color(70, 85, 110));
        g2.drawRoundRect(hudX, hudY, 355, 118, 10, 10);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g2.setColor(new Color(230, 235, 245));
        g2.drawString(String.format("Tiempo MCS (t)    : %d (N = %d)", model.getMcsCount(), model.getNumAgents()), hudX + 12, hudY + 20);
        g2.drawString(String.format("Temp. Económ. T_e : %.4f", model.getEconomicTemperature()), hudX + 12, hudY + 38);
        g2.drawString(String.format("Entropía S(t)     : %.4f (S_max=%.2f)", currentS, maxS), hudX + 12, hudY + 56);
        g2.drawString(String.format("Coeficiente Gini  : %.4f", currentG), hudX + 12, hudY + 74);
        g2.drawString(String.format("Error Conserv. ΔM : %.2e", model.getConservationError()), hudX + 12, hudY + 92);
        g2.setColor(new Color(241, 196, 15));
        String fluctStr = Double.isNaN(relFluct) ? "Calculando..." : String.format("%.4f (1/√%d = %.3f)", relFluct, model.getSubEnsembleSize(), theoFluct);
        g2.drawString("Fluct. σ/<M_sub>  : " + fluctStr, hudX + 12, hudY + 110);
    }
}