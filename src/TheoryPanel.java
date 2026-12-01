import java.awt.*;
import java.awt.font.TextAttribute;
import java.text.AttributedString;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class TheoryPanel extends JPanel {
    private int currentStep = 0;
    private final JPanel stepButtonsPanel;
    private final JPanel contentContainer;
    private final JLabel lblStepCounter;
    private final JButton btnPrev;
    private final JButton btnNext;

    private static final String[] STEP_TITLES = {
            "Idea Básica",
            "Ensambles (M vs C)",
            "Boltzmann-Gibbs",
            "Entropía y Teorema H",
            "Ahorro (Gamma)",
            "Pareto y Defensa"
    };

    public TheoryPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(15, 20, 30));

        // Barra superior de navegación por temas
        JPanel topNav = new JPanel(new BorderLayout(10, 0));
        topNav.setBackground(new Color(20, 27, 40));
        topNav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)),
                new EmptyBorder(10, 16, 10, 16)
        ));

        stepButtonsPanel = new JPanel(new GridLayout(1, STEP_TITLES.length, 6, 0));
        stepButtonsPanel.setOpaque(false);
        for (int i = 0; i < STEP_TITLES.length; i++) {
            final int idx = i;
            JButton btn = new JButton(STEP_TITLES[i]);
            btn.setFocusPainted(false);
            btn.setFont(new Font("SansSerif", Font.BOLD, 12));
            btn.addActionListener(e -> showStep(idx));
            stepButtonsPanel.add(btn);
        }
        topNav.add(stepButtonsPanel, BorderLayout.CENTER);
        add(topNav, BorderLayout.NORTH);

        // Contenedor central con scroll
        contentContainer = new JPanel(new BorderLayout());
        contentContainer.setBackground(new Color(15, 20, 30));
        JScrollPane scroll = new JScrollPane(contentContainer);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        // Barra inferior de navegación
        JPanel bottomNav = new JPanel(new BorderLayout());
        bottomNav.setBackground(new Color(20, 27, 40));
        bottomNav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(51, 65, 85)),
                new EmptyBorder(8, 18, 8, 18)
        ));

        btnPrev = new JButton("← Anterior");
        btnNext = new JButton("Siguiente →");
        lblStepCounter = new JLabel("", SwingConstants.CENTER);
        lblStepCounter.setForeground(new Color(241, 196, 15));
        lblStepCounter.setFont(new Font("SansSerif", Font.BOLD, 13));

        btnPrev.addActionListener(e -> showStep(currentStep - 1));
        btnNext.addActionListener(e -> showStep(currentStep + 1));

        bottomNav.add(btnPrev, BorderLayout.WEST);
        bottomNav.add(lblStepCounter, BorderLayout.CENTER);
        bottomNav.add(btnNext, BorderLayout.EAST);
        add(bottomNav, BorderLayout.SOUTH);

        showStep(0);
    }

    private void showStep(int idx) {
        if (idx < 0 || idx >= STEP_TITLES.length) return;
        currentStep = idx;

        Component[] comps = stepButtonsPanel.getComponents();
        for (int i = 0; i < comps.length; i++) {
            JButton b = (JButton) comps[i];
            if (i == currentStep) {
                b.setBackground(new Color(37, 99, 235));
                b.setForeground(Color.WHITE);
            } else {
                b.setBackground(new Color(30, 41, 59));
                b.setForeground(new Color(203, 213, 225));
            }
        }

        btnPrev.setEnabled(currentStep > 0);
        btnNext.setEnabled(currentStep < STEP_TITLES.length - 1);
        lblStepCounter.setText("Sección " + (currentStep + 1) + " de " + STEP_TITLES.length + "  ·  " + STEP_TITLES[currentStep]);

        contentContainer.removeAll();
        JPanel page;
        switch (currentStep) {
            case 0: page = buildStep1Basics(); break;
            case 1: page = buildStep2Ensembles(); break;
            case 2: page = buildStep3Boltzmann(); break;
            case 3: page = buildStep4Entropy(); break;
            case 4: page = buildStep5Gamma(); break;
            default: page = buildStep6ParetoAndDefense(); break;
        }
        contentContainer.add(page, BorderLayout.NORTH);
        contentContainer.revalidate();
        contentContainer.repaint();
    }

    private JPanel createPageColumn() {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBackground(new Color(15, 20, 30));
        col.setBorder(new EmptyBorder(18, 28, 24, 28));
        return col;
    }

    private JPanel createCard(String title, Color accent, String htmlBody) {
        JPanel card = new JPanel(new BorderLayout(0, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(24, 32, 48));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 6, getHeight(), 6, 6);
                g2.setColor(new Color(51, 65, 85));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(12, 18, 12, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTitle.setForeground(accent);

        JLabel lblBody = new JLabel("<html><body style='width:860px; color:#e2e8f0; font-family:SansSerif; font-size:12px; line-height:1.5;'>"
                + htmlBody + "</body></html>");

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblBody, BorderLayout.CENTER);
        return card;
    }

    // Dibuja texto matemático con subíndices/superíndices reales en Graphics2D (ej. "k_{B}T", "M^{N-1}")
    private static int drawMath(Graphics2D g2, String expr, int x, int y, Font baseFont, Color color) {
        g2.setColor(color);
        StringBuilder plain = new StringBuilder();
        java.util.List<int[]> subRanges = new java.util.ArrayList<>();
        java.util.List<int[]> supRanges = new java.util.ArrayList<>();

        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if ((c == '_' || c == '^') && i + 1 < expr.length()) {
                boolean isSub = (c == '_');
                int start = plain.length();
                if (expr.charAt(i + 1) == '{') {
                    int endBrace = expr.indexOf('}', i + 2);
                    if (endBrace > 0) {
                        plain.append(expr, i + 2, endBrace);
                        i = endBrace + 1;
                    } else {
                        plain.append(c);
                        i++;
                    }
                } else {
                    plain.append(expr.charAt(i + 1));
                    i += 2;
                }
                int end = plain.length();
                if (end > start) {
                    if (isSub) subRanges.add(new int[]{start, end});
                    else supRanges.add(new int[]{start, end});
                }
            } else {
                plain.append(c);
                i++;
            }
        }

        if (plain.length() == 0) return 0;
        AttributedString as = new AttributedString(plain.toString());
        as.addAttribute(TextAttribute.FONT, baseFont);
        for (int[] r : subRanges) {
            as.addAttribute(TextAttribute.SUPERSCRIPT, TextAttribute.SUPERSCRIPT_SUB, r[0], r[1]);
        }
        for (int[] r : supRanges) {
            as.addAttribute(TextAttribute.SUPERSCRIPT, TextAttribute.SUPERSCRIPT_SUPER, r[0], r[1]);
        }
        g2.drawString(as.getIterator(), x, y);
        FontMetrics fm = g2.getFontMetrics(baseFont);
        return fm.stringWidth(plain.toString());
    }

    // Dibuja una fracción horizontal limpia con numerador y denominador centrados
    private static int drawFraction(Graphics2D g2, String num, String den, int x, int centerY, Font font, Color color) {
        Font fracFont = font.deriveFont((float) (font.getSize() - 2));
        FontMetrics fm = g2.getFontMetrics(fracFont);
        String cleanNum = num.replaceAll("[_{}^]", "");
        String cleanDen = den.replaceAll("[_{}^]", "");
        int wNum = fm.stringWidth(cleanNum);
        int wDen = fm.stringWidth(cleanDen);
        int width = Math.max(wNum, wDen) + 12;

        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.3f));
        g2.drawLine(x, centerY - 5, x + width, centerY - 5);

        drawMath(g2, num, x + (width - wNum) / 2, centerY - 10, fracFont, color);
        drawMath(g2, den, x + (width - wDen) / 2, centerY + fm.getAscent() - 2, fracFont, color);
        return width;
    }

    // Dibuja una raíz cuadrada con barra horizontal superior (vinculum)
    private static int drawSqrt(Graphics2D g2, String inside, int x, int y, Font font, Color color) {
        FontMetrics fm = g2.getFontMetrics(font);
        String clean = inside.replaceAll("[_{}^]", "");
        int wIn = fm.stringWidth(clean) + 6;
        int hTop = y - fm.getAscent() + 2;

        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawLine(x, y - 6, x + 4, y);
        g2.drawLine(x + 4, y, x + 9, hTop);
        g2.drawLine(x + 9, hTop, x + 12 + wIn, hTop);

        drawMath(g2, inside, x + 12, y, font, color);
        return 14 + wIn;
    }

    // Contenedor estilizado tipo bloque matemático de artículo científico / PDF
    private JPanel createPdfFormulaBox(String caption, Color borderCol, int height, java.util.function.BiConsumer<Graphics2D, Integer> painter) {
        JPanel box = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                g2.setColor(new Color(18, 25, 38));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(borderCol);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                g2.setColor(new Color(148, 163, 184));
                g2.drawString(caption, 16, 20);

                painter.accept(g2, getWidth());
            }
        };
        box.setOpaque(false);
        box.setPreferredSize(new Dimension(900, height));
        box.setMaximumSize(new Dimension(1150, height));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        return box;
    }

    // PASO 1: LA IDEA BÁSICA + DIAGRAMA CON TIPOGRAFÍA MATEMÁTICA
    private JPanel buildStep1Basics() {
        JPanel col = createPageColumn();

        col.add(createCard(
                "¿De qué trata este laboratorio? (Intuición física desde cero)",
                new Color(241, 196, 15),
                "Imagina una habitación cerrada con <i>N</i> = 10 000 personas. Cada persona comienza con exactamente 1 moneda (riqueza <i>m</i><sub><i>i</i></sub> = 1). "
                        + "En cada instante, dos personas elegidas al azar hacen una transacción justa: juntan su dinero y lo reparten en una proporción aleatoria <i>ϵ</i> ∈ (0, 1). "
                        + "<b>Pregunta fundamental:</b> Tras millones de intercambios justos, ¿todos conservan cerca de 1 moneda, o emerge espontáneamente una distribución desigual?"
        ));
        col.add(Box.createVerticalStrut(12));

        JPanel diagram = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(22, 30, 44));
                g2.fillRoundRect(0, 0, w, h, 14, 14);
                g2.setColor(new Color(59, 130, 246));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

                int mid = w / 2;
                g2.setColor(new Color(51, 65, 85));
                g2.drawLine(mid, 16, mid, h - 16);

                Font mathFont = new Font("Serif", Font.ITALIC | Font.BOLD, 15);
                Font textFont = new Font("SansSerif", Font.PLAIN, 12);

                // Izquierda: Física
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.setColor(new Color(96, 165, 250));
                g2.drawString("1. FÍSICA: Gas Ideal en Equilibrio", 24, 28);

                g2.setColor(new Color(59, 130, 246));
                g2.fillOval(50, 56, 38, 38);
                g2.fillOval(215, 56, 38, 38);
                drawMath(g2, "ε_{i}", 61, 80, mathFont, Color.WHITE);
                drawMath(g2, "ε_{j}", 226, 80, mathFont, Color.WHITE);

                g2.setColor(new Color(241, 196, 15));
                g2.drawLine(96, 75, 206, 75);
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                g2.drawString("Colisión Elástica", 104, 67);

                drawMath(g2, "• Conservación de energía:  ε_{i} + ε_{j} = ε'_{i} + ε'_{j}", 24, 122, textFont, new Color(226, 232, 240));
                drawMath(g2, "• Temperatura absoluta:  ⟨ε⟩ = k_{B}T", 24, 146, textFont, new Color(226, 232, 240));

                // Derecha: Econofísica
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.setColor(new Color(52, 211, 153));
                g2.drawString("2. ECONOFÍSICA: Mercado Cerrado", mid + 24, 28);

                g2.setColor(new Color(16, 185, 129));
                g2.fillRoundRect(mid + 50, 56, 42, 38, 10, 10);
                g2.fillRoundRect(mid + 215, 56, 42, 38, 10, 10);
                drawMath(g2, "m_{i}", mid + 60, 80, mathFont, Color.WHITE);
                drawMath(g2, "m_{j}", mid + 225, 80, mathFont, Color.WHITE);

                g2.setColor(new Color(241, 196, 15));
                g2.drawLine(mid + 100, 75, mid + 206, 75);
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                g2.drawString("Transacción Bilateral", mid + 102, 67);

                drawMath(g2, "• Conservación monetaria:  m_{i} + m_{j} = m'_{i} + m'_{j}", mid + 24, 122, textFont, new Color(226, 232, 240));
                drawMath(g2, "• Temperatura económica:  ⟨m⟩ = T_{e} = M / N", mid + 24, 146, textFont, new Color(226, 232, 240));
            }
        };
        diagram.setPreferredSize(new Dimension(900, 168));
        diagram.setMaximumSize(new Dimension(1150, 168));
        diagram.setOpaque(false);
        diagram.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(diagram);
        col.add(Box.createVerticalStrut(12));

        col.add(createPdfFormulaBox(
                "ECUACIÓN DE INTERCAMBIO MICROSCÓPICO (1 Paso de Monte Carlo = N colisiones)",
                new Color(59, 130, 246),
                66,
                (g2, w) -> {
                    Font f = new Font("Serif", Font.ITALIC | Font.BOLD, 17);
                    drawMath(g2, "m'_{i} = ε (m_{i} + m_{j}),          m'_{j} = (1 − ε)(m_{i} + m_{j}),          ε ~ U(0, 1)", 95, 48, f, Color.WHITE);
                }
        ));
        return col;
    }

    // PASO 2: ENSAMBLES ESTADÍSTICOS CON FRACCIONES Y RAÍCES TIPO PDF
    private JPanel buildStep2Ensembles() {
        JPanel col = createPageColumn();

        col.add(createCard(
                "¿Qué cambia al alternar entre Ensambles en el Laboratorio?",
                new Color(96, 165, 250),
                "En Mecánica Estadística un mismo sistema puede describirse desde dos enfoques: "
                        + "<b>(1) observando el universo completo aislado</b> (Ensamble Microcanónico <i>M</i>(<i>N</i>, <i>M</i>)) o "
                        + "<b>(2) observando un sub-sistema abierto de <i>n</i> agentes</b> acoplado a un baño térmico de tamaño <i>N</i> − <i>n</i> (Ensamble Canónico <i>C</i>(<i>n</i>, <i>T</i><sub>e</sub>))."
        ));
        col.add(Box.createVerticalStrut(12));

        JPanel ensDiagram = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(22, 30, 44));
                g2.fillRoundRect(0, 0, w, h, 14, 14);

                int mid = w / 2;
                Font eqF = new Font("Serif", Font.ITALIC | Font.BOLD, 15);
                Color gold = new Color(241, 196, 15);

                // Izquierda: Microcanónico
                g2.setColor(new Color(59, 130, 246));
                g2.setStroke(new BasicStroke(2.6f));
                g2.drawRoundRect(18, 14, mid - 32, h - 28, 12, 12);
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.drawString("ENSAMBLE MICROCANÓNICO  M(N, M)", 32, 36);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g2.setColor(new Color(226, 232, 240));
                g2.drawString("• Frontera aislante: ΔM = 0 (masa monetaria constante)", 32, 60);
                g2.drawString("• Equiprobabilidad en el símplex Σ mᵢ = M:", 32, 82);

                int cx = 34;
                cx += drawMath(g2, "Ω(M, N) = ", cx, 124, eqF, gold);
                cx += drawFraction(g2, "M^{N−1}", "(N − 1)!", cx, 124, eqF, gold);
                cx += drawMath(g2, "   ,    P(m) = ", cx, 124, eqF, gold);
                drawFraction(g2, "Ω(M − m, N − 1)", "Ω(M, N)", cx, 124, eqF, gold);

                // Derecha: Canónico
                g2.setColor(new Color(148, 163, 184));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(mid + 14, 14, mid - 32, h - 28, 12, 12);
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.setColor(new Color(52, 211, 153));
                g2.drawString("ENSAMBLE CANÓNICO  C(n, Tₑ)", mid + 28, 36);

                Stroke old = g2.getStroke();
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6, 4}, 0));
                g2.drawRoundRect(mid + 28, 46, 260, 46, 10, 10);
                g2.setStroke(old);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2.setColor(Color.WHITE);
                g2.drawString("Sub-sistema abierto (n agentes) ↔ Baño (N − n)", mid + 38, 66);
                drawMath(g2, "β = 1 / T_{e} ,    Z_{1}(β) = ∫_{0}^{∞} e^{−βm} dm = T_{e}", mid + 38, 84, new Font("Serif", Font.ITALIC, 12), new Color(167, 243, 208));

                int rx = mid + 28;
                rx += drawMath(g2, "Fluctuación relativa:   ", rx, 132, eqF, gold);
                rx += drawFraction(g2, "σ_{M_{n}}", "⟨M_{n}⟩", rx, 132, eqF, gold);
                rx += drawMath(g2, " = ", rx, 132, eqF, gold);
                // Fracción 1 / √n
                Font fSmall = eqF.deriveFont(13f);
                g2.drawLine(rx, 127, rx + 36, 127);
                drawMath(g2, "1", rx + 14, 122, fSmall, gold);
                drawSqrt(g2, "n", rx + 4, 144, fSmall, gold);
            }
        };
        ensDiagram.setPreferredSize(new Dimension(900, 174));
        ensDiagram.setMaximumSize(new Dimension(1150, 174));
        ensDiagram.setOpaque(false);
        ensDiagram.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(ensDiagram);
        col.add(Box.createVerticalStrut(12));

        col.add(createCard(
                "Equivalencia de Ensambles en el Límite Termodinámico (M ≡ C)",
                new Color(16, 185, 129),
                "Cuando el reservorio es grande frente al sub-sistema (<i>N</i> ≫ <i>n</i>), la proyección geométrica microcanónica y la distribución canónica convergen a la misma densidad de probabilidad."
        ));
        return col;
    }

    // PASO 3: BOLTZMANN-GIBBS CON ECUACIÓN TIPO PDF
    private JPanel buildStep3Boltzmann() {
        JPanel col = createPageColumn();

        col.add(createPdfFormulaBox(
                "DISTRIBUCIÓN ESTACIONARIA DE BOLTZMANN-GIBBS (Régimen sin ahorro: λ = 0)",
                new Color(241, 196, 15),
                82,
                (g2, w) -> {
                    Font f = new Font("Serif", Font.ITALIC | Font.BOLD, 17);
                    Color c = Color.WHITE;
                    int x = 70;
                    x += drawMath(g2, "P(m) = ", x, 54, f, c);
                    x += drawFraction(g2, "1", "T_{e}", x, 54, f, c);
                    x += drawMath(g2, " exp( − ", x, 54, f, c);
                    x += drawFraction(g2, "m", "T_{e}", x, 54, f, c);
                    x += drawMath(g2, " )     ⇔     ln P(m) = −ln(T_{e}) − ", x, 54, f, c);
                    x += drawFraction(g2, "1", "T_{e}", x, 54, f, c);
                    drawMath(g2, " m", x, 54, f, c);
                }
        ));
        col.add(Box.createVerticalStrut(12));

        col.add(createCard(
                "Vía 1: Maximización de la Entropía (Multiplicadores de Lagrange)",
                new Color(59, 130, 246),
                "Al extremizar el funcional de entropía <i>S</i>[<i>P</i>] = −∫ <i>P</i>(<i>m</i>) ln <i>P</i>(<i>m</i>) <i>dm</i> bajo las ligaduras ∫ <i>P</i>(<i>m</i>) <i>dm</i> = 1 y ∫ <i>m</i> <i>P</i>(<i>m</i>) <i>dm</i> = <i>T</i><sub>e</sub>, "
                        + "se obtiene <i>P</i>(<i>m</i>) = <i>β</i> <i>e</i><sup>−<i>βm</i></sup> con <i>β</i> = 1 / <i>T</i><sub>e</sub>."
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createCard(
                "Vía 2: Proyección Microcanónica en el Límite Termodinámico",
                new Color(16, 185, 129),
                "El cociente de volúmenes del símplex <i>Ω</i>(<i>M</i> − <i>m</i>, <i>N</i> − 1) / <i>Ω</i>(<i>M</i>, <i>N</i>) = ((<i>N</i> − 1)/<i>M</i>)(1 − <i>m</i>/<i>M</i>)<sup><i>N</i>−2</sup> "
                        + "converge exactamente a (1 / <i>T</i><sub>e</sub>) <i>e</i><sup>−<i>m</i>/<i>T</i><sub>e</sub></sup> cuando <i>N</i> → ∞ con <i>M</i> = <i>N</i> <i>T</i><sub>e</sub>."
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createCard(
                "Vía 3: Balance Detallado en la Ecuación Maestra de Boltzmann",
                new Color(168, 85, 247),
                "En equilibrio estacionario, <i>P</i>(<i>m</i><sub><i>i</i></sub>)<i>P</i>(<i>m</i><sub><i>j</i></sub>) = <i>P</i>(<i>m'</i><sub><i>i</i></sub>)<i>P</i>(<i>m'</i><sub><i>j</i></sub>) implica ln <i>P</i>(<i>m</i><sub><i>i</i></sub>) + ln <i>P</i>(<i>m</i><sub><i>j</i></sub>) = ln <i>P</i>(<i>m'</i><sub><i>i</i></sub>) + ln <i>P</i>(<i>m'</i><sub><i>j</i></sub>). "
                        + "Por conservación aditiva de <i>m</i><sub><i>i</i></sub> + <i>m</i><sub><i>j</i></sub>, necesariamente ln <i>P</i>(<i>m</i>) = <i>c</i> − <i>βm</i>."
        ));
        return col;
    }

    // PASO 4: ENTROPÍA DE SHANNON Y TEOREMA H CON SUMATORIA APILADA TIPO PDF
    private JPanel buildStep4Entropy() {
        JPanel col = createPageColumn();

        col.add(createCard(
                "Irreversibilidad Macroscópica y Teorema H de Boltzmann",
                new Color(16, 185, 129),
                "Aunque cada transacción bilateral es reversible, el sistema macroscópico evoluciona irreversiblemente hacia el estado de máxima probabilidad. "
                        + "La entropía discreta de Shannon sobre los <i>K</i> = 60 intervalos crece monotónicamente hasta saturar en el equilibrio:"
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createPdfFormulaBox(
                "ENTROPÍA DE SHANNON DISCRETA Y SEGUNDA LEY ESTADÍSTICA (TEOREMA H)",
                new Color(16, 185, 129),
                96,
                (g2, w) -> {
                    Font f = new Font("Serif", Font.ITALIC | Font.BOLD, 17);
                    Font limF = new Font("Serif", Font.PLAIN, 11);
                    Font sigmaF = new Font("Serif", Font.PLAIN, 28);
                    Color c = Color.WHITE;

                    int x = 110;
                    x += drawMath(g2, "S(t) = − ", x, 60, f, c);

                    // Símbolo Sigma grande con límites arriba (60) y abajo (k=1)
                    g2.setFont(sigmaF);
                    g2.drawString("∑", x, 64);
                    g2.setFont(limF);
                    g2.drawString("60", x + 5, 38);
                    g2.drawString("k = 1", x - 2, 78);
                    x += 30;

                    x += drawMath(g2, "p_{k}(t) ln p_{k}(t) ,          ", x, 60, f, c);
                    x += drawFraction(g2, "dS", "dt", x, 60, f, c);
                    drawMath(g2, " ≥ 0   (Teorema H)", x + 6, 60, f, c);
                }
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createCard(
                "¿Por qué S(t) satura en ≈ 3.28 y no en ln(60) ≈ 4.09?",
                new Color(241, 196, 15),
                "• <b>En <i>t</i> = 0 (Estado Uniforme <i>m</i><sub><i>i</i></sub> = 1):</b> Todos los agentes caen en 1 solo bin (<i>p</i> = 1), luego <i>S</i>(0) = −1 ln(1) = 0.<br>"
                        + "• <b>¿Por qué no llega a ln(60) = 4.09?</b> Porque ln(60) corresponde a una distribución uniforme (temperatura infinita). "
                        + "Con temperatura fija <i>T</i><sub>e</sub> = 1 y ancho de bin <i>Δm</i> = 0.1, la entropía discreta de equilibrio es <i>S</i><sub>eq</sub> = 1 + ln(<i>T</i><sub>e</sub>) − ln(<i>Δm</i>) − cola = 1 + ln(10) − 0.023 ≈ <b>3.28</b>."
        ));
        return col;
    }

    // PASO 5: DISTRIBUCIÓN GAMMA CON FRACCIONES TIPO PDF
    private JPanel buildStep5Gamma() {
        JPanel col = createPageColumn();

        col.add(createCard(
                "Modelo de Chakraborti–Chakrabarti: Propensión Marginal al Ahorro (λ > 0)",
                new Color(59, 130, 246),
                "Cuando cada agente conserva una fracción fija <i>λ</i> ∈ [0, 1) de su riqueza antes de comerciar el resto: "
                        + "<i>m'</i><sub><i>i</i></sub> = <i>λm</i><sub><i>i</i></sub> + <i>ϵ</i>(1 − <i>λ</i>)(<i>m</i><sub><i>i</i></sub> + <i>m</i><sub><i>j</i></sub>), "
                        + "la distribución estacionaria adopta la forma <b>Gamma</b> de un gas ideal en <i>ν</i> grados de libertad efectivos:"
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createPdfFormulaBox(
                "DISTRIBUCIÓN GAMMA Y GRADOS DE LIBERTAD EFECTIVOS ν(λ)",
                new Color(59, 130, 246),
                86,
                (g2, w) -> {
                    Font f = new Font("Serif", Font.ITALIC | Font.BOLD, 16);
                    Color c = Color.WHITE;
                    int x = 50;
                    x += drawMath(g2, "P_{λ}(m) = ", x, 56, f, c);
                    x += drawFraction(g2, "1", "Γ(ν)", x, 56, f, c);
                    x += drawMath(g2, " ( ", x, 56, f, c);
                    x += drawFraction(g2, "ν", "T_{e}", x, 56, f, c);
                    x += drawMath(g2, " )^{ν} m^{ν−1} exp( − ", x, 56, f, c);
                    x += drawFraction(g2, "ν m", "T_{e}", x, 56, f, c);
                    x += drawMath(g2, " ) ,      ν(λ) = ", x, 56, f, c);
                    drawFraction(g2, "1 + 2λ", "1 − λ", x, 56, f, c);
                }
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createCard(
                "Tres Consecuencias Físicas Verificables con el Deslizador λ",
                new Color(16, 185, 129),
                "1. <b>Repulsión entrópica en <i>m</i> = 0:</b> Para todo <i>λ</i> > 0 se cumple <i>ν</i> > 1, por lo que <i>P</i><sub><i>λ</i></sub>(0) = 0 (desaparece la pobreza extrema).<br>"
                        + "2. <b>Surgimiento de clase media (Moda no nula):</b> Aparece un máximo en <i>m</i><sub>moda</sub> = [3<i>λ</i> / (1 + 2<i>λ</i>)] <i>T</i><sub>e</sub>.<br>"
                        + "3. <b>Caída de la desigualdad:</b> El índice de Gini desciende desde <i>G</i> = 0.50 (<i>λ</i> = 0) hacia <i>G</i> → 0 cuando <i>λ</i> → 1."
        ));
        return col;
    }

    // PASO 6: PARETO CON INTEGRAL APILADA TIPO PDF + DEFENSA
    private JPanel buildStep6ParetoAndDefense() {
        JPanel col = createPageColumn();

        col.add(createPdfFormulaBox(
                "SUPERESTADÍSTICA DE DESORDEN CONGELADO (λᵢ) Y LEY DE POTENCIAS DE PARETO",
                new Color(239, 68, 68),
                94,
                (g2, w) -> {
                    Font f = new Font("Serif", Font.ITALIC | Font.BOLD, 17);
                    Font limF = new Font("Serif", Font.PLAIN, 11);
                    Font intF = new Font("Serif", Font.PLAIN, 30);
                    Color c = Color.WHITE;

                    int x = 75;
                    x += drawMath(g2, "P(m) = ", x, 58, f, c);

                    g2.setFont(intF);
                    g2.drawString("∫", x, 64);
                    g2.setFont(limF);
                    g2.drawString("1", x + 10, 36);
                    g2.drawString("0", x + 4, 78);
                    x += 22;

                    x += drawMath(g2, "ρ(λ) P_{λ}(m) dλ  ~  m^{−(1+α)}      (α = 1  ⇒  P(m) ~ m^{−2})", x, 58, f, c);
                }
        ));
        col.add(Box.createVerticalStrut(12));

        col.add(createCard(
                "Preguntas Clave de Sustentación",
                new Color(241, 196, 15),
                "• <b>¿Por qué emerge desigualdad (<i>G</i> = 0.50) si las reglas son justas?</b> Por combinatoria pura: en el símplex Σ<i>m</i><sub><i>i</i></sub> = <i>M</i> existen exponencialmente más microestados con muchos agentes cerca de <i>m</i> = 0 y pocos muy ricos que microestados cercanos a la igualdad.<br>"
                        + "• <b>¿El equilibrio depende de la condición inicial?</b> No. Por <i>ergodicidad</i>, iniciar con igualdad absoluta (<i>G</i> = 0) o con el 1% concentrando toda la riqueza (<i>G</i> = 0.99) converge al mismo equilibrio de Boltzmann-Gibbs.<br>"
                        + "• <b>¿Se cumple la Ley Cero de la Termodinámica?</b> Sí: al poner en contacto dos mercados con distinta temperatura económica <i>T</i><sub>e,1</sub> ≠ <i>T</i><sub>e,2</sub>, el dinero fluye hasta igualar <i>T</i><sub>e</sub> y maximizar <i>S</i><sub>1</sub> + <i>S</i><sub>2</sub>."
        ));
        return col;
    }
}