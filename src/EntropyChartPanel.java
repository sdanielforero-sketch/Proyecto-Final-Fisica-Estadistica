import java.awt.*;
import java.util.List;
import javax.swing.*;

public class EntropyChartPanel extends JPanel {
    private final WealthModel model;

    public EntropyChartPanel(WealthModel model) {
        this.model = model;
        setBackground(new Color(18, 22, 30));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int padLeft = 55, padRight = 30, padTop = 40, padBottom = 35;
        int plotW = w - padLeft - padRight;
        int plotH = h - padTop - padBottom;
        if (plotW <= 0 || plotH <= 0) return;

        double maxS = Math.log(WealthModel.NUM_BINS);

        g2.setColor(new Color(35, 42, 55));
        for (int i = 0; i <= 4; i++) {
            int y = padTop + (i * plotH) / 4;
            g2.drawLine(padLeft, y, padLeft + plotW, y);
        }

        List<Double> sHist = model.getEntropyHistory();
        if (sHist.size() > 1) {
            g2.setColor(new Color(46, 204, 113));
            g2.setStroke(new BasicStroke(2.2f));
            double dx = (double) plotW / Math.max(1, sHist.size() - 1);
            for (int i = 0; i < sHist.size() - 1; i++) {
                int x1 = padLeft + (int) (i * dx);
                int x2 = padLeft + (int) ((i + 1) * dx);
                int y1 = padTop + plotH - (int) ((sHist.get(i) / maxS) * plotH);
                int y2 = padTop + plotH - (int) ((sHist.get(i + 1) / maxS) * plotH);
                g2.drawLine(x1, y1, x2, y2);
            }
        }

        g2.setColor(new Color(180, 190, 205));
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawLine(padLeft, padTop + plotH, padLeft + plotW, padTop + plotH);
        g2.drawLine(padLeft, padTop, padLeft, padTop + plotH);

        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString("Relajación hacia el Equilibrio: Entropía de Shannon S(t)", padLeft, 24);

        List<Double> gHist = model.getGiniHistory();
        double currentS = sHist.isEmpty() ? 0.0 : sHist.get(sHist.size() - 1);
        double currentG = gHist.isEmpty() ? 0.0 : gHist.get(gHist.size() - 1);
        double relFluct = model.getSubEnsembleRelativeFluctuation();
        double theoFluct = 1.0 / Math.sqrt(model.getSubEnsembleSize());

        int hudX = padLeft + plotW - 355;
        int hudY = padTop + 12;
        g2.setColor(new Color(28, 34, 46, 230));
        g2.fillRoundRect(hudX, hudY, 340, 105, 10, 10);
        g2.setColor(new Color(70, 85, 110));
        g2.drawRoundRect(hudX, hudY, 340, 105, 10, 10);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g2.setColor(new Color(230, 235, 245));
        g2.drawString(String.format("Pasos MCS (t)     : %d (N = %d)", model.getMcsCount(), model.getNumAgents()), hudX + 12, hudY + 20);
        g2.drawString(String.format("Entropía S(t)     : %.4f", currentS), hudX + 12, hudY + 38);
        g2.drawString(String.format("Coeficiente Gini  : %.4f", currentG), hudX + 12, hudY + 56);
        g2.drawString(String.format("Error Conserv. ΔM : %.2e", model.getConservationError()), hudX + 12, hudY + 74);
        g2.setColor(new Color(241, 196, 15));
        String fluctStr = Double.isNaN(relFluct) ? "..." : String.format("%.4f (1/√n = %.3f)", relFluct, theoFluct);
        g2.drawString("Fluct. σ/<M_sub>  : " + fluctStr, hudX + 12, hudY + 92);
    }
}