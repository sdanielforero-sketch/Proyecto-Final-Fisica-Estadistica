import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.*;

public class DistributionPanel extends JPanel {
    private final WealthModel model;
    private boolean semiLogScale = false;
    private int hoverBin = -1;

    private static final int PAD_LEFT = 55;
    private static final int PAD_RIGHT = 30;
    private static final int PAD_TOP = 38;
    private static final int PAD_BOTTOM = 38;

    public DistributionPanel(WealthModel model) {
        this.model = model;
        setBackground(new Color(18, 22, 30));

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int plotW = getWidth() - PAD_LEFT - PAD_RIGHT;
                if (plotW <= 0) return;
                int relX = e.getX() - PAD_LEFT;
                if (relX >= 0 && relX <= plotW) {
                    int bin = (int) ((relX / (double) plotW) * WealthModel.NUM_BINS);
                    hoverBin = Math.min(WealthModel.NUM_BINS - 1, Math.max(0, bin));
                } else {
                    hoverBin = -1;
                }
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoverBin = -1;
                repaint();
            }
        });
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
        int plotW = w - PAD_LEFT - PAD_RIGHT;
        int plotH = h - PAD_TOP - PAD_BOTTOM;
        if (plotW <= 0 || plotH <= 0) return;

        double[] emp = model.getEmpiricalPdf();
        double[] teo = model.getTheoreticalPdf();
        int bins = WealthModel.NUM_BINS;

        g2.setColor(new Color(35, 42, 55));
        for (int i = 0; i <= 5; i++) {
            int y = PAD_TOP + (i * plotH) / 5;
            g2.drawLine(PAD_LEFT, y, PAD_LEFT + plotW, y);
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
            int x = PAD_LEFT + (int) (k * barW);
            int bw = Math.max(2, (int) Math.ceil(barW) - 1);

            if (k == hoverBin) {
                g2.setColor(new Color(102, 204, 255, 240));
            } else {
                g2.setColor(new Color(52, 152, 219, 195));
            }
            g2.fillRect(x, PAD_TOP + plotH - barH, bw, barH);
        }

        // Línea de moda teórica si lambda > 0
        double mode = model.getTheoreticalMode();
        if (mode > 0 && mode < WealthModel.MAX_WEALTH_BIN) {
            int modeX = PAD_LEFT + (int) ((mode / WealthModel.MAX_WEALTH_BIN) * plotW);
            g2.setColor(new Color(46, 204, 113, 180));
            Stroke old = g2.getStroke();
            g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0));
            g2.drawLine(modeX, PAD_TOP, modeX, PAD_TOP + plotH);
            g2.setStroke(old);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.drawString(String.format("Moda = %.2f", mode), modeX + 4, PAD_TOP + 14);
        }

        // Curva teórica analítica
        g2.setColor(new Color(241, 196, 15));
        g2.setStroke(new BasicStroke(2.4f));
        for (int k = 0; k < bins - 1; k++) {
            if (Double.isNaN(teo[k]) || Double.isNaN(teo[k + 1])) continue;
            if (teo[k] <= 0 || teo[k + 1] <= 0) continue;

            double v1 = semiLogScale ? Math.log(teo[k]) : teo[k];
            double v2 = semiLogScale ? Math.log(teo[k + 1]) : teo[k + 1];
            if (v1 < minY || v2 < minY || v1 > maxY || v2 > maxY) continue;

            int x1 = PAD_LEFT + (int) ((k + 0.5) * barW);
            int x2 = PAD_LEFT + (int) ((k + 1.5) * barW);
            int y1 = PAD_TOP + plotH - (int) (((v1 - minY) / (maxY - minY)) * plotH);
            int y2 = PAD_TOP + plotH - (int) (((v2 - minY) / (maxY - minY)) * plotH);
            g2.drawLine(x1, y1, x2, y2);
        }

        // Ejes
        g2.setColor(new Color(180, 190, 205));
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawLine(PAD_LEFT, PAD_TOP + plotH, PAD_LEFT + plotW, PAD_TOP + plotH);
        g2.drawLine(PAD_LEFT, PAD_TOP, PAD_LEFT, PAD_TOP + plotH);

        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        String title = semiLogScale
                ? "Distribución Estacionaria Semi-Log: ln P(m) vs m (Pendiente = -1/T_e)"
                : "Distribución de Riqueza P(m) vs Predicción Analítica";
        g2.drawString(title, PAD_LEFT, 24);

        // Leyenda superior derecha
        int legX = PAD_LEFT + plotW - 220;
        int legY = PAD_TOP + 8;
        g2.setColor(new Color(26, 32, 44, 220));
        g2.fillRoundRect(legX, legY, 210, 48, 8, 8);
        g2.setColor(new Color(65, 80, 105));
        g2.drawRoundRect(legX, legY, 210, 48, 8, 8);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(new Color(52, 152, 219));
        g2.fillRect(legX + 10, legY + 10, 12, 10);
        g2.setColor(Color.WHITE);
        g2.drawString("Histograma Empírico (Monte Carlo)", legX + 28, legY + 19);
        g2.setColor(new Color(241, 196, 15));
        g2.fillRect(legX + 10, legY + 29, 12, 3);
        g2.setColor(Color.WHITE);
        g2.drawString("Solución Analítica (BG / Gamma)", legX + 28, legY + 35);

        // Tooltip interactivo al pasar el cursor
        if (hoverBin >= 0 && hoverBin < bins) {
            double binWidth = WealthModel.MAX_WEALTH_BIN / bins;
            double mVal = (hoverBin + 0.5) * binWidth;
            double pEmp = emp[hoverBin];
            double pTeo = teo[hoverBin];

            int tipX = Math.min(PAD_LEFT + plotW - 225, PAD_LEFT + (int) ((hoverBin + 0.5) * barW) + 10);
            int tipY = PAD_TOP + 62;
            g2.setColor(new Color(15, 20, 28, 240));
            g2.fillRoundRect(tipX, tipY, 215, 68, 8, 8);
            g2.setColor(new Color(102, 204, 255));
            g2.drawRoundRect(tipX, tipY, 215, 68, 8, 8);

            g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
            g2.setColor(Color.WHITE);
            g2.drawString(String.format("Riqueza m      : %.3f T_e", mVal), tipX + 10, tipY + 18);
            g2.drawString(String.format("P_emp(m)       : %.4f", pEmp), tipX + 10, tipY + 36);
            String teoStr = Double.isNaN(pTeo) ? "N/A (Pareto)" : String.format("%.4f", pTeo);
            g2.drawString("P_teórica(m)   : " + teoStr, tipX + 10, tipY + 54);
        }

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(new Color(180, 190, 205));
        g2.drawString("Riqueza individual m (en unidades de temperatura económica T_e)", PAD_LEFT + plotW / 2 - 150, h - 10);
        g2.drawString(String.format("%.1f", maxY), 14, PAD_TOP + 10);
        g2.drawString(String.format("%.1f", minY), 14, PAD_TOP + plotH);
        g2.drawString(String.format("%.1f", WealthModel.MAX_WEALTH_BIN), PAD_LEFT + plotW - 15, PAD_TOP + plotH + 15);
    }
}