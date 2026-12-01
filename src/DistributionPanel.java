import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.*;

public class DistributionPanel extends JPanel {
    private final WealthModel model;
    private boolean semiLogScale = false;
    private int hoverBin = -1;

    private static final int PAD_LEFT = 58;
    private static final int PAD_RIGHT = 30;
    private static final int PAD_TOP = 46;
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

        WealthModel.EnsembleMode ens = model.getEnsembleMode();
        double[] empGlobal = model.getEmpiricalPdfGlobal();
        double[] empCanon = model.getEmpiricalPdfCanonical();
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
            double[] primary = (ens == WealthModel.EnsembleMode.CANONICAL) ? empCanon : empGlobal;
            for (double v : primary) maxY = Math.max(maxY, v * 1.15);
        }

        double barW = (double) plotW / bins;

        // Histograma principal según el ensamble seleccionado
        double[] activeBars = (ens == WealthModel.EnsembleMode.CANONICAL) ? empCanon : empGlobal;
        Color barBaseColor = (ens == WealthModel.EnsembleMode.CANONICAL)
                ? new Color(16, 185, 129, 195)   // Verde esmeralda para Canónico C(n, T_e)
                : new Color(52, 152, 219, 195);  // Azul para Microcanónico M(N, M)

        for (int k = 0; k < bins; k++) {
            if (activeBars[k] <= 0) continue;
            double val = semiLogScale ? Math.log(activeBars[k]) : activeBars[k];
            if (val < minY) continue;

            double norm = (val - minY) / (maxY - minY);
            int barH = (int) (Math.min(1.0, norm) * plotH);
            int x = PAD_LEFT + (int) (k * barW);
            int bw = Math.max(2, (int) Math.ceil(barW) - 1);

            g2.setColor(k == hoverBin ? new Color(125, 211, 252, 245) : barBaseColor);
            g2.fillRect(x, PAD_TOP + plotH - barH, bw, barH);
        }

        // En modo Equivalencia (M ≡ C), superponer el contorno del sub-ensamble canónico
        if (ens == WealthModel.EnsembleMode.EQUIVALENCE) {
            g2.setColor(new Color(45, 212, 191, 230));
            g2.setStroke(new BasicStroke(1.8f));
            for (int k = 0; k < bins; k++) {
                if (empCanon[k] <= 0) continue;
                double val = semiLogScale ? Math.log(empCanon[k]) : empCanon[k];
                if (val < minY) continue;
                double norm = (val - minY) / (maxY - minY);
                int barH = (int) (Math.min(1.0, norm) * plotH);
                int x = PAD_LEFT + (int) (k * barW);
                int bw = Math.max(2, (int) Math.ceil(barW) - 1);
                g2.drawRect(x, PAD_TOP + plotH - barH, bw, barH);
            }
        }

        // Línea de moda teórica si lambda > 0
        double mode = model.getTheoreticalMode();
        if (mode > 0 && mode < WealthModel.MAX_WEALTH_BIN) {
            int modeX = PAD_LEFT + (int) ((mode / WealthModel.MAX_WEALTH_BIN) * plotW);
            g2.setColor(new Color(167, 243, 208, 200));
            Stroke old = g2.getStroke();
            g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0));
            g2.drawLine(modeX, PAD_TOP, modeX, PAD_TOP + plotH);
            g2.setStroke(old);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.drawString(String.format("m_moda = %.2f T_e", mode), modeX + 4, PAD_TOP + 15);
        }

        // Curva teórica analítica
        g2.setColor(new Color(241, 196, 15));
        g2.setStroke(new BasicStroke(2.5f));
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

        // Título explícito con notación del ensamble activo
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        String title;
        if (ens == WealthModel.EnsembleMode.MICROCANONICAL) {
            title = String.format("Ensamble Microcanónico M(N=%d, M=%.0f) — Proyección en el Símplex: P(m) = Ω(M-m, N-1)/Ω(M, N)",
                    model.getNumAgents(), model.getTotalWealth());
        } else if (ens == WealthModel.EnsembleMode.CANONICAL) {
            title = String.format("Ensamble Canónico C(n=%d, T_e=%.2f) — Sub-sistema en Baño (N-n=%d): P(m) = e^(-βm) / Z_1(β)",
                    model.getSubEnsembleSize(), model.getEconomicTemperature(), model.getNumAgents() - model.getSubEnsembleSize());
        } else {
            title = String.format("Equivalencia de Ensambles M(N=%d) ≡ C(n=%d) — Límite Termodinámico (N ≫ n)",
                    model.getNumAgents(), model.getSubEnsembleSize());
        }
        g2.drawString(title, PAD_LEFT, 20);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(new Color(148, 163, 184));
        String subTitle = semiLogScale
                ? "Representación Semi-Logarítmica: ln P(m) vs m  (Pendiente lineal = -β = -1/T_e)"
                : "Densidad de Probabilidad P(m) vs Riqueza Individual m";
        g2.drawString(subTitle, PAD_LEFT, 36);

        // Leyenda explícita superior derecha
        int legW = 245;
        int legH = (ens == WealthModel.EnsembleMode.EQUIVALENCE) ? 66 : 50;
        int legX = PAD_LEFT + plotW - legW - 6;
        int legY = PAD_TOP + 8;
        g2.setColor(new Color(22, 28, 40, 230));
        g2.fillRoundRect(legX, legY, legW, legH, 8, 8);
        g2.setColor(new Color(71, 85, 105));
        g2.drawRoundRect(legX, legY, legW, legH, 8, 8);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));

        if (ens == WealthModel.EnsembleMode.MICROCANONICAL) {
            g2.setColor(new Color(52, 152, 219));
            g2.fillRect(legX + 10, legY + 10, 12, 10);
            g2.setColor(Color.WHITE);
            g2.drawString("M(N): Universo Aislado (N agentes)", legX + 28, legY + 19);
            g2.setColor(new Color(241, 196, 15));
            g2.fillRect(legX + 10, legY + 30, 12, 3);
            g2.setColor(Color.WHITE);
            g2.drawString("Límite analítico (N → ∞)", legX + 28, legY + 36);
        } else if (ens == WealthModel.EnsembleMode.CANONICAL) {
            g2.setColor(new Color(16, 185, 129));
            g2.fillRect(legX + 10, legY + 10, 12, 10);
            g2.setColor(Color.WHITE);
            g2.drawString("C(n): Sub-sistema abierto (n agentes)", legX + 28, legY + 19);
            g2.setColor(new Color(241, 196, 15));
            g2.fillRect(legX + 10, legY + 30, 12, 3);
            g2.setColor(Color.WHITE);
            g2.drawString("Factor de Boltzmann e^(-βm)/Z_1", legX + 28, legY + 36);
        } else {
            g2.setColor(new Color(52, 152, 219));
            g2.fillRect(legX + 10, legY + 10, 12, 10);
            g2.setColor(Color.WHITE);
            g2.drawString("Microcanónico M(N) — Global", legX + 28, legY + 19);
            g2.setColor(new Color(45, 212, 191));
            g2.drawRect(legX + 10, legY + 27, 12, 10);
            g2.setColor(Color.WHITE);
            g2.drawString("Canónico C(n) — Sub-ensamble", legX + 28, legY + 36);
            g2.setColor(new Color(241, 196, 15));
            g2.fillRect(legX + 10, legY + 48, 12, 3);
            g2.setColor(Color.WHITE);
            g2.drawString("Predicción teórica exacta", legX + 28, legY + 54);
        }

        // Tooltip interactivo al pasar el cursor
        if (hoverBin >= 0 && hoverBin < bins) {
            double binWidth = WealthModel.MAX_WEALTH_BIN / bins;
            double mVal = (hoverBin + 0.5) * binWidth;
            double pMic = empGlobal[hoverBin];
            double pCan = empCanon[hoverBin];
            double pTeo = teo[hoverBin];

            int tipX = Math.min(PAD_LEFT + plotW - 235, PAD_LEFT + (int) ((hoverBin + 0.5) * barW) + 10);
            int tipY = PAD_TOP + legH + 16;
            g2.setColor(new Color(15, 20, 28, 242));
            g2.fillRoundRect(tipX, tipY, 225, 84, 8, 8);
            g2.setColor(new Color(102, 204, 255));
            g2.drawRoundRect(tipX, tipY, 225, 84, 8, 8);

            g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
            g2.setColor(Color.WHITE);
            g2.drawString(String.format("Riqueza m       : %.3f T_e", mVal), tipX + 10, tipY + 18);
            g2.drawString(String.format("P_Micro M(N)    : %.4f", pMic), tipX + 10, tipY + 36);
            g2.drawString(String.format("P_Canon C(n)    : %.4f", pCan), tipX + 10, tipY + 54);
            String teoStr = Double.isNaN(pTeo) ? "N/A (Pareto)" : String.format("%.4f", pTeo);
            g2.drawString("P_Teórica       : " + teoStr, tipX + 10, tipY + 72);
        }

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(new Color(180, 190, 205));
        g2.drawString("Riqueza individual m (en unidades de temperatura económica T_e = M/N)", PAD_LEFT + plotW / 2 - 170, h - 10);
        g2.drawString(String.format("%.1f", maxY), 14, PAD_TOP + 10);
        g2.drawString(String.format("%.1f", minY), 14, PAD_TOP + plotH);
        g2.drawString(String.format("%.1f", WealthModel.MAX_WEALTH_BIN), PAD_LEFT + plotW - 15, PAD_TOP + plotH + 15);
    }
}