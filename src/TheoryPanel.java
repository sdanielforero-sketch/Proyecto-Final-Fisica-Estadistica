import java.awt.*;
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
            "1. Idea Básica",
            "2. Ensambles (M vs C)",
            "3. Boltzmann-Gibbs",
            "4. Entropía y Teorema H",
            "5. Ahorro (Gamma)",
            "6. Pareto y Defensa"
    };

    public TheoryPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(15, 20, 30));

        // Barra superior de pasos interactivos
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
            btn.setFont(new Font("SansSerif", Font.BOLD, 11));
            btn.addActionListener(e -> showStep(idx));
            stepButtonsPanel.add(btn);
        }
        topNav.add(stepButtonsPanel, BorderLayout.CENTER);
        add(topNav, BorderLayout.NORTH);

        // Contenedor central con scroll suave
        contentContainer = new JPanel(new BorderLayout());
        contentContainer.setBackground(new Color(15, 20, 30));
        JScrollPane scroll = new JScrollPane(contentContainer);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        // Barra inferior de navegación (Anterior / Siguiente)
        JPanel bottomNav = new JPanel(new BorderLayout());
        bottomNav.setBackground(new Color(20, 27, 40));
        bottomNav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(51, 65, 85)),
                new EmptyBorder(8, 18, 8, 18)
        ));

        btnPrev = new JButton("← Paso Anterior");
        btnNext = new JButton("Siguiente Paso →");
        lblStepCounter = new JLabel("Paso 1 de 6", SwingConstants.CENTER);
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
        lblStepCounter.setText("Paso " + (currentStep + 1) + " de " + STEP_TITLES.length + "  —  " + STEP_TITLES[currentStep]);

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

    private JPanel createCard(String title, Color accent, String bodyText) {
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

        JLabel lblBody = new JLabel("<html><body style='width:860px; color:#e2e8f0; font-family:SansSerif; font-size:12px; line-height:1.45;'>"
                + bodyText + "</body></html>");

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblBody, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFormulaBanner(String label, String formula, Color borderCol) {
        JPanel banner = new JPanel(new BorderLayout(0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(18, 25, 38));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(borderCol);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(10, 16, 10, 16));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTop = new JLabel(label);
        lblTop.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTop.setForeground(new Color(148, 163, 184));

        JLabel lblEq = new JLabel(formula, SwingConstants.CENTER);
        lblEq.setFont(new Font("Monospaced", Font.BOLD, 15));
        lblEq.setForeground(new Color(248, 250, 252));

        banner.add(lblTop, BorderLayout.NORTH);
        banner.add(lblEq, BorderLayout.CENTER);
        return banner;
    }

    // PASO 1: LA IDEA BÁSICA + DIAGRAMA DE COLISIÓN VS TRANSACCIÓN
    private JPanel buildStep1Basics() {
        JPanel col = createPageColumn();

        col.add(createCard(
                "¿De qué trata este laboratorio? (La intuición física desde cero)",
                new Color(241, 196, 15),
                "Imagina una habitación cerrada con <b>N = 10 000 personas</b>. Cada persona empieza con exactamente <b>1 moneda</b> (riqueza m<sub>i</sub> = 1). "
                        + "Cada segundo, dos personas elegidas al azar hacen un trato comercial justo: juntan su dinero y lo reparten en una proporción aleatoria ε ∈ (0, 1). "
                        + "<b>Pregunta física:</b> Después de millones de intercambios justos, ¿todos siguen teniendo cerca de 1 moneda, o emerge espontáneamente una pirámide de desigualdad?"
        ));
        col.add(Box.createVerticalStrut(12));

        // Diagrama visual dibujado en Graphics2D
        JPanel diagram = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(22, 30, 44));
                g2.fillRoundRect(0, 0, w, h, 14, 14);
                g2.setColor(new Color(59, 130, 246));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

                int mid = w / 2;
                g2.setColor(new Color(51, 65, 85));
                g2.drawLine(mid, 16, mid, h - 16);

                // Lado Izquierdo: Gas Ideal
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.setColor(new Color(96, 165, 250));
                g2.drawString("1. FÍSICA: Gas Ideal en Equilibrio", 24, 28);

                g2.setColor(new Color(59, 130, 246));
                g2.fillOval(50, 58, 36, 36);
                g2.fillOval(210, 58, 36, 36);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2.drawString("ε_i", 58, 80);
                g2.drawString("ε_j", 218, 80);

                g2.setColor(new Color(241, 196, 15));
                g2.drawLine(95, 76, 200, 76);
                g2.drawString("Colisión Elástica", 102, 68);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g2.setColor(new Color(203, 213, 225));
                g2.drawString("• Energía se conserva: ε_i + ε_j = ε'_i + ε'_j", 24, 122);
                g2.drawString("• Energía media = Temperatura: <ε> = k_B T", 24, 144);

                // Lado Derecho: Sistema Económico
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.setColor(new Color(52, 211, 153));
                g2.drawString("2. ECONOFÍSICA: Mercado Cerrado", mid + 24, 28);

                g2.setColor(new Color(16, 185, 129));
                g2.fillRoundRect(mid + 50, 58, 42, 36, 10, 10);
                g2.fillRoundRect(mid + 210, 58, 42, 36, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2.drawString("m_i", mid + 60, 80);
                g2.drawString("m_j", mid + 220, 80);

                g2.setColor(new Color(241, 196, 15));
                g2.drawLine(mid + 100, 76, mid + 202, 76);
                g2.drawString("Transacción Bilateral", mid + 102, 68);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g2.setColor(new Color(203, 213, 225));
                g2.drawString("• Dinero se conserva: m_i + m_j = m'_i + m'_j", mid + 24, 122);
                g2.drawString("• Riqueza media = Temp. Económica: <m> = T_e = M/N", mid + 24, 144);
            }
        };
        diagram.setPreferredSize(new Dimension(900, 168));
        diagram.setMaximumSize(new Dimension(1100, 168));
        diagram.setOpaque(false);
        diagram.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(diagram);
        col.add(Box.createVerticalStrut(12));

        col.add(createFormulaBanner(
                "REGLA MICROSCÓPICA DE INTERCAMBIO (1 Paso de Monte Carlo = N transacciones)",
                "m'_i = ε · (m_i + m_j)        y        m'_j = (1 - ε) · (m_i + m_j),      con ε ~ U(0, 1)",
                new Color(59, 130, 246)
        ));
        return col;
    }

    // PASO 2: ENSAMBLES ESTADÍSTICOS + DIAGRAMA VISUAL M vs C
    private JPanel buildStep2Ensembles() {
        JPanel col = createPageColumn();

        col.add(createCard(
                "¿Qué significa cambiar de Ensamble en la simulación?",
                new Color(96, 165, 250),
                "En Mecánica Estadística, un mismo sistema físico puede estudiarse desde dos puntos de vista según cómo tracemos sus fronteras: "
                        + "<b>(1) mirando todo el universo aislado</b> (Ensamble Microcanónico) o <b>(2) mirando una pequeña muestra abierta</b> que intercambia dinero con el resto (Ensamble Canónico)."
        ));
        col.add(Box.createVerticalStrut(12));

        // Diagrama visual comparando Caja Cerrada M(N,M) vs Sub-caja Abierta C(n, T_e)
        JPanel ensDiagram = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(22, 30, 44));
                g2.fillRoundRect(0, 0, w, h, 14, 14);

                int mid = w / 2;

                // Izquierda: Microcanónico M(N, M)
                g2.setColor(new Color(59, 130, 246));
                g2.setStroke(new BasicStroke(3.0f));
                g2.drawRoundRect(20, 16, mid - 36, h - 32, 12, 12);
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.drawString("ENSAMBLE MICROCANÓNICO  M(N, M)", 34, 38);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g2.setColor(new Color(226, 232, 240));
                g2.drawString("• Paredes rígidas aislantes: ΔM = 0 (no entra ni sale dinero)", 34, 64);
                g2.drawString("• Todo microestado en el símplex Σ m_i = M es equiprobable", 34, 86);
                g2.setColor(new Color(241, 196, 15));
                g2.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2.drawString("Ω(M, N) = M^(N-1) / (N - 1)!", 34, 116);
                g2.drawString("P(m) = Ω(M - m, N - 1) / Ω(M, N)", 34, 138);

                // Derecha: Canónico C(n, T_e)
                g2.setColor(new Color(148, 163, 184));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(mid + 16, 16, mid - 36, h - 32, 12, 12);
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.setColor(new Color(52, 211, 153));
                g2.drawString("ENSAMBLE CANÓNICO  C(n, T_e)", mid + 30, 38);

                // Sub-caja punteada permeable
                Stroke old = g2.getStroke();
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6, 4}, 0));
                g2.drawRoundRect(mid + 30, 48, 220, 52, 10, 10);
                g2.setStroke(old);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2.setColor(Color.WHITE);
                g2.drawString("Sub-sistema abierto (n agentes)", mid + 40, 68);
                g2.drawString("↔ Intercambia con Baño (N - n)", mid + 40, 88);

                g2.setColor(new Color(241, 196, 15));
                g2.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2.drawString("Z_1(β) = ∫ e^(-βm) dm = T_e  (β = 1/T_e)", mid + 30, 122);
                g2.drawString("Fluctuación: σ_Mn / <M_n> = 1 / √n", mid + 30, 144);
            }
        };
        ensDiagram.setPreferredSize(new Dimension(900, 172));
        ensDiagram.setMaximumSize(new Dimension(1100, 172));
        ensDiagram.setOpaque(false);
        ensDiagram.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(ensDiagram);
        col.add(Box.createVerticalStrut(12));

        col.add(createCard(
                "Equivalencia de Ensambles (M ≡ C)",
                new Color(16, 185, 129),
                "Cuando el baño térmico es muy grande respecto al sub-sistema (<b>N ≫ n</b>, por ejemplo N = 10 000 y n = 150), "
                        + "la proyección geométrica microcanónica y la distribución canónica de Boltzmann-Gibbs producen <b>exactamente la misma curva</b>. "
                        + "Puedes comprobarlo seleccionando <i>'Equivalencia M(N, M) ≡ C(n, T_e)'</i> en el panel de control."
        ));
        return col;
    }

    // PASO 3: BOLTZMANN-GIBBS (3 DERIVACIONES CLARAS)
    private JPanel buildStep3Boltzmann() {
        JPanel col = createPageColumn();

        col.add(createFormulaBanner(
                "DISTRIBUCIÓN ESTACIONARIA DE BOLTZMANN-GIBBS (Régimen sin ahorro: λ = 0)",
                "P(m) = (1 / T_e) · exp(-m / T_e)       ⇔       ln P(m) = -ln(T_e) - (1 / T_e) · m",
                new Color(241, 196, 15)
        ));
        col.add(Box.createVerticalStrut(12));

        col.add(createCard(
                "Vía 1: Maximización de la Entropía (Multiplicadores de Lagrange)",
                new Color(59, 130, 246),
                "El sistema busca la distribución P(m) más desordenada posible (máxima entropía S = −∫ P ln P dm) respetando dos ligaduras: "
                        + "probabilidad total ∫ P(m) dm = 1 y riqueza media ∫ m P(m) dm = T<sub>e</sub>. "
                        + "Al aplicar multiplicadores (α, β), se obtiene <b>P(m) = β e<sup>−βm</sup></b> con <b>β = 1/T<sub>e</sub></b>."
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createCard(
                "Vía 2: Proyección Microcanónica en el Límite Termodinámico",
                new Color(16, 185, 129),
                "Si un agente toma riqueza <b>m</b>, los otros <b>N − 1</b> agentes se reparten <b>M − m</b>. El cociente de volúmenes del símplex es:<br>"
                        + "<b>P(m) = Ω(M − m, N − 1) / Ω(M, N) = ((N − 1)/M) (1 − m/M)<sup>N−2</sup></b>. "
                        + "Al hacer N → ∞ con M = N T<sub>e</sub>, el límite notable (1 − m/(N T<sub>e</sub>))<sup>N</sup> converge a <b>e<sup>−m/T<sub>e</sub></sup></b>."
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createCard(
                "Vía 3: Balance Detallado en la Ecuación Maestra de Boltzmann",
                new Color(168, 85, 247),
                "En equilibrio estacionario, la tasa de colisiones directas iguala la de colisiones inversas: <b>P(m<sub>i</sub>)P(m<sub>j</sub>) = P(m'<sub>i</sub>)P(m'<sub>j</sub>)</b>. "
                        + "Tomando logaritmos, <b>ln P(m<sub>i</sub>) + ln P(m<sub>j</sub>) = ln P(m'<sub>i</sub>) + ln P(m'<sub>j</sub>)</b>. "
                        + "Como la única cantidad aditiva conservada es m<sub>i</sub> + m<sub>j</sub>, necesariamente <b>ln P(m) = c − βm</b>."
        ));
        return col;
    }

    // PASO 4: ENTROPÍA DE SHANNON Y TEOREMA H
    private JPanel buildStep4Entropy() {
        JPanel col = createPageColumn();

        col.add(createCard(
                "Irreversibilidad Macroscópica y Teorema H de Boltzmann",
                new Color(16, 185, 129),
                "Aunque cada intercambio entre dos agentes es reversible, el conjunto de 10 000 agentes jamás regresa espontáneamente al estado de igualdad inicial. "
                        + "La entropía discreta de Shannon medida sobre los K = 60 bines crece monotónicamente hasta alcanzar el equilibrio termodinámico:"
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createFormulaBanner(
                "ENTROPÍA DE SHANNON DISCRETA Y SEGUNDA LEY ESTADÍSTICA",
                "S(t) = - Σ_{k=1}^{60} p_k(t) · ln p_k(t),          con    dS / dt ≥ 0   (Teorema H)",
                new Color(16, 185, 129)
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createCard(
                "¿Por qué S(t) satura en ≈ 3.28 y no en ln(60) ≈ 4.09?",
                new Color(241, 196, 15),
                "• <b>En t = 0 (Estado Uniforme m<sub>i</sub> = 1):</b> Todos los agentes están en 1 solo bin (p = 1), así que <b>S(0) = −1 ln(1) = 0</b>.<br>"
                        + "• <b>¿Por qué no llega a ln(60) = 4.09?</b> Porque ln(60) corresponde a una distribución plana (temperatura infinita). "
                        + "Con temperatura fija T<sub>e</sub> = 1 y ancho de bin Δm = 0.1, la entropía teórica es <b>S<sub>eq</sub> = 1 + ln(T<sub>e</sub>) − ln(Δm) − cola = 1 + ln(10) − 0.023 ≈ 3.28</b>."
        ));
        return col;
    }

    // PASO 5: AHORRO UNIFORME (GAMMA)
    private JPanel buildStep5Gamma() {
        JPanel col = createPageColumn();

        col.add(createCard(
                "Modelo de Chakraborti–Chakrabarti: ¿Qué pasa si los agentes ahorran?",
                new Color(59, 130, 246),
                "Supongamos que cada agente guarda una fracción fija <b>λ ∈ [0, 1)</b> de su dinero antes de negociar el resto: "
                        + "<b>m'<sub>i</sub> = λ m<sub>i</sub> + ε(1 − λ)(m<sub>i</sub> + m<sub>j</sub>)</b>. "
                        + "El sistema deja de seguir una exponencial y adopta una <b>Distribución Gamma</b> idéntica a un gas ideal con <b>ν</b> grados de libertad efectivos:"
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createFormulaBanner(
                "DISTRIBUCIÓN GAMMA Y GRADOS DE LIBERTAD EFECTIVOS ν(λ)",
                "P_λ(m) = [1 / Γ(ν)] · (ν / T_e)^ν · m^(ν - 1) · exp(-ν m / T_e),       ν(λ) = (1 + 2λ) / (1 - λ)",
                new Color(59, 130, 246)
        ));
        col.add(Box.createVerticalStrut(10));

        col.add(createCard(
                "Tres fenómenos físicos que puedes mostrar en vivo con el slider λ",
                new Color(16, 185, 129),
                "1. <b>Repulsión entrópica en m = 0:</b> Para cualquier λ > 0 se cumple ν > 1, por lo que <b>P<sub>λ</sub>(0) = 0</b>. Nadie cae en la ruina absoluta.<br>"
                        + "2. <b>Surgimiento de clase media (Moda no nula):</b> Aparece un pico máximo en <b>m<sub>moda</sub> = [3λ / (1 + 2λ)] T<sub>e</sub></b>.<br>"
                        + "3. <b>Reducción de la desigualdad:</b> El índice de Gini cae desde <b>G = 0.50</b> (λ = 0) hacia <b>G → 0</b> cuando λ → 1."
        ));
        return col;
    }

    // PASO 6: PARETO Y GUÍA DE SUSTENTACIÓN
    private JPanel buildStep6ParetoAndDefense() {
        JPanel col = createPageColumn();

        col.add(createCard(
                "Desorden Congelado (λ_i Heterogéneo) y Cola de Pareto (Ley 80/20)",
                new Color(239, 68, 68),
                "Si cada agente tiene su propia propensión al ahorro fija <b>λ<sub>i</sub> ~ U(0, 1)</b> (<i>quenched disorder</i>), "
                        + "quienes tienen λ<sub>i</sub> cercano a 1 retienen riqueza durante miles de ciclos. La suma ponderada de distribuciones Gamma (<b>superestadística</b>) "
                        + "genera una <b>ley de potencias de Pareto</b> en la cola superior: <b>P(m) ~ m<sup>−(1+α)</sup></b> con exponente <b>α = 1</b> (P(m) ~ m<sup>−2</sup>)."
        ));
        col.add(Box.createVerticalStrut(12));

        col.add(createCard(
                "Respuestas Rápidas para Preguntas del Profesor",
                new Color(241, 196, 15),
                "• <b>¿Por qué surge desigualdad (G = 0.50) si las reglas son justas?</b> Por combinatoria pura: en el símplex Σm<sub>i</sub> = M hay exponencialmente más microestados con muchos pobres y pocos ricos que microestados uniformes.<br>"
                        + "• <b>¿El equilibrio depende de cómo empiezan los agentes?</b> No. Por <i>ergodicidad</i>, empezar todos iguales (G=0) o con el 1% concentrando todo (G=0.99) lleva exactamente al mismo equilibrio de Boltzmann-Gibbs.<br>"
                        + "• <b>¿Se cumple la Ley Cero de la Termodinámica?</b> Sí: al acoplar dos mercados con distinta temperatura económica T<sub>e,1</sub> ≠ T<sub>e,2</sub>, el dinero fluye hasta igualar T<sub>e</sub> y maximizar S<sub>1</sub> + S<sub>2</sub>."
        ));
        return col;
    }
}