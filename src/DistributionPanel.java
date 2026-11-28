import java.awt.*;
import javax.swing.*;

public class DistributionPanel extends JPanel {
    private final WealthModel model;
    private boolean semiLogScale = false;

    public DistributionPanel(WealthModel model) {
        this.model = model;
        setBackground(new Color(18, 22, 30));
    }

    public void setSemiLogScale(boolean semiLogScale) {
        this.semiLogScale = semiLogScale;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int padLeft = 55, padRight = 30, padTop = 40, padBottom = 40;
        int plotW = w - padLeft - padRight;
        int plotH = h - padTop - padBottom;
        if (plotW <= 0 || plotH <= 0) return;

        double[] emp = model.getEmpiricalPdf();
        double[] teo = model.getTheoreticalPdf();
        int bins = WealthModel.NUM_BINS;

        g2.setColor(new Color(35, 42, 55));
        for (int i = 0; i <= 5; i++) {
            int y = padTop + (i * plotH) / 5;
            g2.drawLine(padLeft, y, padLeft + plotW, y);
        }

        double maxY = semiLogScale ? 1.0 : 1.5;
        double minY = semiLogScale ? -6.0 : 0.0;
        if (!semiLogScale) {
            for (double v : emp) maxY = Math.max(maxY, v * 1.15);
        }

        double barW = (double) plotW / bins;

        for (int k = 0; k < bins; k++) {
            if (emp[k] <= 0) continue;
            double val = semiLogScale ? Math.log(emp[k]) : emp[k];
            if (val < minY) continue;

            double norm = (val - minY) / (maxY - minY);
            int barH = (int) (Math.min(1.0, norm) * plotH);
            int x = padLeft + (int) (k * barW);
            int bw = Math.max(2, (int) Math.ceil(barW) - 1);

            g2.setColor(new Color(52, 152, 219, 195));
            g2.fillRect(x, padTop + plotH - barH, bw, barH);
        }

        g2.setColor(new Color(241, 196, 15));
        g2.setStroke(new BasicStroke(2.3f));
        for (int k = 0; k < bins - 1; k++) {
            if (Double.isNaN(teo[k]) || Double.isNaN(teo[k + 1])) continue;
            if (teo[k] <= 0 || teo[k + 1] <= 0) continue;

            double v1 = semiLogScale ? Math.log(teo[k]) : teo[k];
            double v2 = semiLogScale ? Math.log(teo[k + 1]) : teo[k + 1];
            if (v1 < minY || v2 < minY || v1 > maxY || v2 > maxY) continue;

            int x1 = padLeft + (int) ((k + 0.5) * barW);
            int x2 = padLeft + (int) ((k + 1.5) * barW);
            int y1 = padTop + plotH - (int) (((v1 - minY) / (maxY - minY)) * plotH);
            int y2 = padTop + plotH - (int) (((v2 - minY) / (maxY - minY)) * plotH);
            g2.drawLine(x1, y1, x2, y2);
        }

        g2.setColor(new Color(180, 190, 205));
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawLine(padLeft, padTop + plotH, padLeft + plotW, padTop + plotH);
        g2.drawLine(padLeft, padTop, padLeft, padTop + plotH);

        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        String title = semiLogScale
                ? "Distribución Estacionaria en Escala Semi-Log: ln P(m) vs m"
                : "Distribución de Riqueza P(m) vs Solución Analítica";
        g2.drawString(title, padLeft, 24);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString("Riqueza individual m (en unidades de T_e)", padLeft + plotW / 2 - 90, h - 10);
        g2.drawString(String.format("%.1f", maxY), 14, padTop + 10);
        g2.drawString(String.format("%.1f", minY), 14, padTop + plotH);
        g2.drawString(String.format("%.1f", WealthModel.MAX_WEALTH_BIN), padLeft + plotW - 15, padTop + plotH + 15);
    }
}