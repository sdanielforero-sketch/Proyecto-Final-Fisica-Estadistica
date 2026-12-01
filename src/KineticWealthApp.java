import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class KineticWealthApp extends JFrame {
    private final WealthModel model;
    private final DistributionPanel distPanel;
    private final EntropyChartPanel entropyPanel;
    private boolean running = true;
    private int mcsPerFrame = 3;

    private JComboBox<WealthModel.Regime> cmbRegime;
    private JComboBox<WealthModel.InitialCondition> cmbInitCond;
    private JSlider sldLambda;
    private JLabel lblLambda;
    private JSlider sldAgents;
    private JLabel lblAgents;
    private JSlider sldSubN;
    private JLabel lblSubN;
    private JSlider sldSpeed;
    private JLabel lblSpeed;
    private JCheckBox chkSemiLog;

    public KineticWealthApp() {
        super("Laboratorio Virtual de Mecánica Estadística — Universidad Distrital Francisco José de Caldas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 780);
        setLocationRelativeTo(null);

        model = new WealthModel(10000);
        distPanel = new DistributionPanel(model);
        entropyPanel = new EntropyChartPanel(model);

        setLayout(new BorderLayout());
        add(buildInstitutionalHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("1. Laboratorio Virtual Interactivo", buildSimulationWorkspace());
        tabs.addTab("2. Marco Teórico (Mecánica Estadística)", buildTheoryTab());
        tabs.addTab("3. Bibliografía y Referencias", buildBibliographyTab());
        add(tabs, BorderLayout.CENTER);

        new Timer(33, e -> {
            if (running) {
                for (int i = 0; i < mcsPerFrame; i++) {
                    model.stepMCS();
                }
                distPanel.repaint();
                entropyPanel.repaint();
            }
        }).start();
    }

    private JPanel buildInstitutionalHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(new Color(14, 22, 36));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(212, 175, 55)),
                new EmptyBorder(8, 16, 8, 16)
        ));

        // Panel del Escudo Universitario (carga escudo_ud.png si existe, o dibuja escudo vectorial UD)
        JPanel crestPanel = new JPanel() {
            private BufferedImage logoImg = loadCrest();

            private BufferedImage loadCrest() {
                try {
                    File f = new File("escudo_ud.png");
                    if (f.exists()) return ImageIO.read(f);
                } catch (Exception ignored) {}
                return null;
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                if (logoImg != null) {
                    g2.drawImage(logoImg, 4, 2, 56, 56, null);
                } else {
                    // Escudo heráldico vectorial institucional
                    int[] xPts = {10, 54, 54, 32, 10};
                    int[] yPts = {4, 4, 34, 56, 34};
                    g2.setColor(new Color(22, 56, 115));
                    g2.fillPolygon(xPts, yPts, 5);
                    g2.setColor(new Color(212, 175, 55));
                    g2.setStroke(new BasicStroke(2.2f));
                    g2.drawPolygon(xPts, yPts, 5);

                    g2.setColor(new Color(185, 28, 28));
                    g2.fillRect(14, 10, 36, 6);

                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Serif", Font.BOLD, 16));
                    g2.drawString("UD", 20, 34);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 7));
                    g2.setColor(new Color(241, 196, 15));
                    g2.drawString("FJC", 25, 44);
                }
            }
        };
        crestPanel.setOpaque(false);
        crestPanel.setPreferredSize(new Dimension(64, 60));

        JPanel textBlock = new JPanel(new GridLayout(3, 1, 0, 1));
        textBlock.setOpaque(false);

        JLabel lblUniv = new JLabel("UNIVERSIDAD DISTRITAL FRANCISCO JOSÉ DE CALDAS");
        lblUniv.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblUniv.setForeground(new Color(241, 196, 15));

        JLabel lblProg = new JLabel("Facultad de Ciencias Matemáticas y Naturales  |  Programa Académico de Física  ·  Mecánica Estadística");
        lblProg.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblProg.setForeground(new Color(215, 225, 240));

        JLabel lblAuthor = new JLabel("Estudiante: Daniel Alejandro Forero Saboya  ·  Laboratorio Virtual de Econofísica Estadística");
        lblAuthor.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblAuthor.setForeground(new Color(130, 195, 255));

        textBlock.add(lblUniv);
        textBlock.add(lblProg);
        textBlock.add(lblAuthor);

        header.add(crestPanel, BorderLayout.WEST);
        header.add(textBlock, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildSimulationWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());

        JPanel charts = new JPanel(new GridLayout(2, 1, 0, 6));
        charts.setBackground(new Color(12, 15, 20));
        charts.setBorder(new EmptyBorder(6, 6, 6, 6));
        charts.add(distPanel);
        charts.add(entropyPanel);

        JScrollPane controlScroll = new JScrollPane(buildControlPanel());
        controlScroll.setPreferredSize(new Dimension(350, 700));
        controlScroll.setBorder(null);
        controlScroll.getVerticalScrollBar().setUnitIncrement(16);

        workspace.add(charts, BorderLayout.CENTER);
        workspace.add(controlScroll, BorderLayout.EAST);
        return workspace;
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(24, 29, 40));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. Control de Ejecución
        JPanel execBox = createBox("Control de Ejecución");
        execBox.setLayout(new GridLayout(3, 2, 6, 6));
        JButton btnPause = new JButton("Pausar");
        JButton btnStep = new JButton("+1 MCS");
        JButton btnJump = new JButton("+100 MCS");
        JButton btnReset = new JButton("Reiniciar");
        JButton btnExport = new JButton("Exportar CSV");

        btnPause.addActionListener(e -> {
            running = !running;
            btnPause.setText(running ? "Pausar" : "Reanudar");
        });
        btnStep.addActionListener(e -> {
            running = false;
            btnPause.setText("Reanudar");
            model.stepMCS();
            distPanel.repaint();
            entropyPanel.repaint();
        });
        btnJump.addActionListener(e -> {
            model.stepMultipleMCS(100);
            distPanel.repaint();
            entropyPanel.repaint();
        });
        btnReset.addActionListener(e -> {
            model.reset();
            distPanel.repaint();
            entropyPanel.repaint();
        });
        btnExport.addActionListener(e -> exportCSV());

        execBox.add(btnPause);
        execBox.add(btnStep);
        execBox.add(btnJump);
        execBox.add(btnReset);
        execBox.add(btnExport);
        panel.add(execBox);
        panel.add(Box.createVerticalStrut(10));

        // 2. Parámetros Físicos y Ensambles
        JPanel paramBox = createBox("Parámetros Termodinámicos");
        paramBox.setLayout(new GridLayout(12, 1, 3, 4));

        cmbRegime = new JComboBox<>(WealthModel.Regime.values());
        cmbInitCond = new JComboBox<>(WealthModel.InitialCondition.values());

        lblLambda = new JLabel("Propensión al ahorro (λ): 0.40");
        lblLambda.setForeground(Color.WHITE);
        sldLambda = new JSlider(0, 90, 40);
        sldLambda.setEnabled(false);

        lblAgents = new JLabel("Número de agentes (N): 10000");
        lblAgents.setForeground(Color.WHITE);
        sldAgents = new JSlider(1000, 30000, 10000);
        sldAgents.setMajorTickSpacing(10000);

        lblSubN = new JLabel("Sub-ensamble canónico (n): 100");
        lblSubN.setForeground(Color.WHITE);
        sldSubN = new JSlider(25, 400, 100);

        lblSpeed = new JLabel("Velocidad (MCS / frame): " + mcsPerFrame);
        lblSpeed.setForeground(Color.WHITE);
        sldSpeed = new JSlider(1, 30, mcsPerFrame);

        chkSemiLog = new JCheckBox("Escala Semi-Log: ln P(m) vs m");
        chkSemiLog.setBackground(new Color(32, 38, 52));
        chkSemiLog.setForeground(Color.WHITE);

        JCheckBox chkGini = new JCheckBox("Mostrar curva de Gini G(t)", true);
        chkGini.setBackground(new Color(32, 38, 52));
        chkGini.setForeground(Color.WHITE);

        cmbRegime.addActionListener(e -> {
            WealthModel.Regime selected = (WealthModel.Regime) cmbRegime.getSelectedItem();
            model.setRegime(selected);
            sldLambda.setEnabled(selected == WealthModel.Regime.CHAKRABORTI_CHAKRABARTI);
            distPanel.repaint();
            entropyPanel.repaint();
        });

        cmbInitCond.addActionListener(e -> {
            model.setInitialCondition((WealthModel.InitialCondition) cmbInitCond.getSelectedItem());
            distPanel.repaint();
            entropyPanel.repaint();
        });

        sldLambda.addChangeListener(e -> {
            double val = sldLambda.getValue() / 100.0;
            model.setUniformLambda(val);
            lblLambda.setText(String.format("Propensión al ahorro (λ): %.2f", val));
            distPanel.repaint();
        });

        sldAgents.addChangeListener(e -> {
            int n = (sldAgents.getValue() / 500) * 500;
            lblAgents.setText("Número de agentes (N): " + n);
            if (!sldAgents.getValueIsAdjusting()) {
                model.setNumAgents(n);
                distPanel.repaint();
                entropyPanel.repaint();
            }
        });

        sldSubN.addChangeListener(e -> {
            int sn = sldSubN.getValue();
            lblSubN.setText("Sub-ensamble canónico (n): " + sn);
            if (!sldSubN.getValueIsAdjusting()) {
                model.setSubEnsembleSize(sn);
                entropyPanel.repaint();
            }
        });

        sldSpeed.addChangeListener(e -> {
            mcsPerFrame = sldSpeed.getValue();
            lblSpeed.setText("Velocidad (MCS / frame): " + mcsPerFrame);
        });

        chkSemiLog.addActionListener(e -> distPanel.setSemiLogScale(chkSemiLog.isSelected()));
        chkGini.addActionListener(e -> {
            entropyPanel.setShowGiniCurve(chkGini.isSelected());
            entropyPanel.repaint();
        });

        paramBox.add(cmbRegime);
        paramBox.add(cmbInitCond);
        paramBox.add(lblLambda);
        paramBox.add(sldLambda);
        paramBox.add(lblAgents);
        paramBox.add(sldAgents);
        paramBox.add(lblSubN);
        paramBox.add(sldSubN);
        paramBox.add(lblSpeed);
        paramBox.add(sldSpeed);
        paramBox.add(chkSemiLog);
        paramBox.add(chkGini);
        panel.add(paramBox);
        panel.add(Box.createVerticalStrut(10));

        // 3. Guías de Laboratorio (Presets Interactivos)
        JPanel presetBox = createBox("Experimentos Guiados (1 Clic)");
        presetBox.setLayout(new GridLayout(4, 1, 4, 5));

        JButton exp1 = new JButton("Exp 1: Boltzmann-Gibbs & Semi-Log");
        JButton exp2 = new JButton("Exp 2: Irreversibilidad (Teorema H)");
        JButton exp3 = new JButton("Exp 3: Repulsión Entrópica (λ=0.60)");
        JButton exp4 = new JButton("Exp 4: Desorden Congelado (Pareto)");

        exp1.addActionListener(e -> {
            cmbRegime.setSelectedItem(WealthModel.Regime.DRAGULESCU_YAKOVENKO);
            cmbInitCond.setSelectedItem(WealthModel.InitialCondition.UNIFORM);
            chkSemiLog.setSelected(true);
            distPanel.setSemiLogScale(true);
            model.stepMultipleMCS(150);
            running = true;
            btnPause.setText("Pausar");
        });

        exp2.addActionListener(e -> {
            cmbRegime.setSelectedItem(WealthModel.Regime.DRAGULESCU_YAKOVENKO);
            cmbInitCond.setSelectedItem(WealthModel.InitialCondition.UNIFORM);
            chkSemiLog.setSelected(false);
            distPanel.setSemiLogScale(false);
            sldSpeed.setValue(1);
            model.reset();
            running = true;
            btnPause.setText("Pausar");
        });

        exp3.addActionListener(e -> {
            cmbRegime.setSelectedItem(WealthModel.Regime.CHAKRABORTI_CHAKRABARTI);
            sldLambda.setValue(60);
            chkSemiLog.setSelected(false);
            distPanel.setSemiLogScale(false);
            model.stepMultipleMCS(150);
            running = true;
            btnPause.setText("Pausar");
        });

        exp4.addActionListener(e -> {
            cmbRegime.setSelectedItem(WealthModel.Regime.HETEROGENEOUS_PARETO);
            chkSemiLog.setSelected(true);
            distPanel.setSemiLogScale(true);
            model.stepMultipleMCS(200);
            running = true;
            btnPause.setText("Pausar");
        });

        presetBox.add(exp1);
        presetBox.add(exp2);
        presetBox.add(exp3);
        presetBox.add(exp4);
        panel.add(presetBox);

        return panel;
    }

    private JScrollPane buildTheoryTab() {
        String html = "<html><body style='background-color:#12161e; color:#e2e8f0; font-family:SansSerif; padding:20px; line-height:1.5;'>"
                + "<h1 style='color:#f1c40f; border-bottom:1px solid #334155; padding-bottom:6px;'>Marco Teórico: Mecánica Estadística de Intercambios Conservativos</h1>"

                + "<h2 style='color:#60a5fa;'>1. Analogía Formal: Gas Ideal Clásico vs. Sistema Económico Cerrado</h2>"
                + "<p>La econofísica estadística modela un conjunto cerrado de <b>N</b> agentes económicos que intercambian riqueza mediante reglas estocásticas conservativas como un gas ideal clásico de <b>N</b> partículas en equilibrio térmico:</p>"
                + "<table border='1' cellpadding='6' cellspacing='0' style='border-collapse:collapse; border-color:#475569; width:100%; background-color:#1e293b;'>"
                + "<tr style='background-color:#0f172a; color:#f1c40f;'><th>Magnitud en Mecánica Estadística</th><th>Equivalente en el Modelo Cinético</th><th>Representación Matemática</th></tr>"
                + "<tr><td>Número de partículas (N)</td><td>Número total de agentes económicos</td><td>N = const.</td></tr>"
                + "<tr><td>Energía individual (ε<sub>i</sub> ≥ 0)</td><td>Riqueza individual sin deuda (m<sub>i</sub> ≥ 0)</td><td>m<sub>i</sub> ∈ [0, ∞)</td></tr>"
                + "<tr><td>Energía total conservada (E)</td><td>Masa monetaria total conservada (M)</td><td>Σ<sub>i=1..N</sub> m<sub>i</sub> = M = const.</td></tr>"
                + "<tr><td>Temperatura absoluta (k<sub>B</sub>T = ⟨ε⟩)</td><td>Temperatura económica (T<sub>e</sub>)</td><td>T<sub>e</sub> = M / N</td></tr>"
                + "<tr><td>Colisión elástica binaria</td><td>Transacción comercial bilateral</td><td>(m<sub>i</sub>, m<sub>j</sub>) → (m'<sub>i</sub>, m'<sub>j</sub>)</td></tr>"
                + "<tr><td>Grados de libertad cuadráticos (ν)</td><td>Factor de propensión al ahorro (λ)</td><td>ν(λ) = (1 + 2λ) / (1 − λ)</td></tr>"
                + "</table>"

                + "<h2 style='color:#60a5fa;'>2. Formalismo de Ensambles: Microcanónico y Canónico</h2>"
                + "<div style='background-color:#1e293b; border-left:4px solid #3b82f6; padding:10px; margin:8px 0;'>"
                + "<b>A. Ensamble Microcanónico Global (N, M):</b> El sistema completo es aislado (ΔM = 0). La restricción Σ m<sub>i</sub> = M con m<sub>i</sub> ≥ 0 confina el espacio de fases accesible a un <b>símplex regular de dimensión N − 1</b> con hipervolumen:<br>"
                + "<center style='font-size:13px; color:#f8fafc; margin:6px;'><b>Ω(M, N) = ∫ δ(Σ m<sub>i</sub> − M) dm<sub>1</sub>&cdots;dm<sub>N</sub> = M<sup>N−1</sup> / (N − 1)!</b></center>"
                + "Por el <i>postulado de equiprobabilidad a priori</i>, la dinámica ergódica visita uniformemente toda la hipersuperficie microcanónica."
                + "</div>"
                + "<div style='background-color:#1e293b; border-left:4px solid #10b981; padding:10px; margin:8px 0;'>"
                + "<b>B. Sub-ensamble Canónico Local (n, T<sub>e</sub>):</b> Un sub-grupo de <b>n « N</b> agentes actúa como un sistema abierto en contacto con un baño monetario de tamaño N − n a temperatura T<sub>e</sub>. La riqueza del sub-ensamble M<sub>sub</sub> = Σ<sub>i=1..n</sub> m<sub>i</sub> fluctúa alrededor de ⟨M<sub>sub</sub>⟩ = nT<sub>e</sub> con desviación relativa:<br>"
                + "<center style='font-size:13px; color:#f8fafc; margin:6px;'><b>σ<sub>M<sub>sub</sub></sub> / ⟨M<sub>sub</sub>⟩ = (√n · T<sub>e</sub>) / (n · T<sub>e</sub>) = 1 / √n</b></center>"
                + "</div>"

                + "<h2 style='color:#60a5fa;'>3. Régimen de Drăgulescu–Yakovenko (λ = 0): Ley de Boltzmann-Gibbs</h2>"
                + "<p>Cuando dos agentes elegidos al azar reparten aleatoriamente su riqueza combinada: <b>m'<sub>i</sub> = ε(m<sub>i</sub> + m<sub>j</sub>)</b> y <b>m'<sub>j</sub> = (1 − ε)(m<sub>i</sub> + m<sub>j</sub>)</b> con ε ~ U(0,1), la distribución estacionaria es la exponencial de Boltzmann-Gibbs:</p>"
                + "<center style='font-size:14px; color:#f1c40f; margin:8px;'><b>P(m) = (1 / T<sub>e</sub>) exp(−m / T<sub>e</sub>)   ⇔   ln P(m) = −ln T<sub>e</sub> − (1 / T<sub>e</sub>) m</b></center>"
                + "<ul>"
                + "<li><b>Maximización de la Entropía:</b> Extremizando S[P] = −∫ P(m) ln P(m) dm sujeta a ∫ P(m) dm = 1 y ∫ m P(m) dm = T<sub>e</sub> mediante multiplicadores de Lagrange (α, β) se obtiene β = 1/T<sub>e</sub>.</li>"
                + "<li><b>Proyección Microcanónica:</b> En el límite termodinámico (N → ∞, M/N = T<sub>e</sub>), el cociente Ω(M−m, N−1)/Ω(M, N) = ((N−1)/M)(1 − m/M)<sup>N−2</sup> converge exactamente a (1/T<sub>e</sub>)e<sup>−m/T<sub>e</sub></sup>.</li>"
                + "<li><b>Balance Detallado:</b> La condición de estacionariedad P(m<sub>i</sub>)P(m<sub>j</sub>) = P(m'<sub>i</sub>)P(m'<sub>j</sub>) bajo m<sub>i</sub> + m<sub>j</sub> = m'<sub>i</sub> + m'<sub>j</sub> implica la ecuación funcional de Cauchy para ln P(m).</li>"
                + "</ul>"

                + "<h2 style='color:#60a5fa;'>4. Irreversibilidad, Entropía de Shannon S(t) y Teorema H</h2>"
                + "<p>Partiendo del estado ordenado m<sub>i</sub>(0) = T<sub>e</sub> (S(0) = 0), el sistema evoluciona irreversiblemente maximizando la entropía discreta de Shannon sobre K = 60 bines de ancho Δm = 0.1:</p>"
                + "<center style='font-size:13px; color:#f8fafc; margin:6px;'><b>S(t) = −Σ<sub>k=1..K</sub> p<sub>k</sub>(t) ln p<sub>k</sub>(t), &qquad; dS/dt ≥ 0</b></center>"
                + "<p>Para T<sub>e</sub> = 1, la entropía diferencial continua es S<sub>cont</sub> = 1 + ln T<sub>e</sub> = 1, y su contraparte discreta satura en <b>S<sub>disc</sub> ≈ 1 − ln(Δm) ≈ 3.28</b>.</p>"

                + "<h2 style='color:#60a5fa;'>5. Modelo de Chakraborti–Chakrabarti (λ > 0): Distribución Gamma</h2>"
                + "<p>Si cada agente retiene una fracción fija λ ∈ [0, 1) de su capital antes de comerciar el excedente, la distribución estacionaria adquiere la forma Gamma de un gas ideal en ν dimensiones efectivas:</p>"
                + "<center style='font-size:13px; color:#f1c40f; margin:6px;'><b>P<sub>λ</sub>(m) = [1 / Γ(ν)] (ν / T<sub>e</sub>)<sup>ν</sup> m<sup>ν−1</sup> exp(−ν m / T<sub>e</sub>), &qquad; ν = (1 + 2λ) / (1 − λ)</b></center>"
                + "<ul>"
                + "<li><b>Repulsión entrópica:</b> Para todo λ > 0 (ν > 1), se cumple P<sub>λ</sub>(0) = 0, eliminando la acumulación en m = 0.</li>"
                + "<li><b>Emergencia de clase media:</b> Aparece una moda no nula en <b>m<sub>moda</sub> = [3λ / (1 + 2λ)] T<sub>e</sub></b>.</li>"
                + "</ul>"

                + "<h2 style='color:#60a5fa;'>6. Desorden Congelado (λ<sub>i</sub> Heterogéneo) y Cola de Pareto</h2>"
                + "<p>Cuando cada agente posee una propensión propia fija λ<sub>i</sub> ~ U(0, 1) (<i>quenched disorder</i>), la superposición de distribuciones Gamma locales con tiempos de relajación τ<sub>i</sub> ∝ (1 − λ<sub>i</sub>)<sup>−1</sup> genera una ley de potencias en la cola alta: <b>P(m) ~ m<sup>−(1+α)</sup></b> con exponente de Pareto <b>α = 1</b>.</p>"

                + "<h2 style='color:#60a5fa;'>7. Cuantificación de la Desigualdad: Coeficiente de Gini</h2>"
                + "<p>El índice de Gini mide la dispersión relativa de riqueza y converge analíticamente a <b>G = 0.500</b> en el régimen de Boltzmann-Gibbs (λ = 0), disminuyendo monotónicamente conforme aumenta λ:</p>"
                + "<center style='font-size:13px; color:#f8fafc; margin:6px;'><b>G = [Σ<sub>i=1..N</sub> (2i − N − 1) m<sub>(i)</sub>] / [N Σ<sub>i=1..N</sub> m<sub>(i)</sub>]</b></center>"
                + "</body></html>";

        JEditorPane editor = new JEditorPane("text/html", html);
        editor.setEditable(false);
        editor.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(editor);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JScrollPane buildBibliographyTab() {
        String html = "<html><body style='background-color:#12161e; color:#e2e8f0; font-family:SansSerif; padding:22px; line-height:1.6;'>"
                + "<h1 style='color:#f1c40f; border-bottom:1px solid #334155; padding-bottom:6px;'>Bibliografía y Referencias Académicas</h1>"

                + "<h2 style='color:#60a5fa;'>I. Artículos Fundacionales de Econofísica Estadística</h2>"
                + "<ol>"
                + "<li><b>Drăgulescu, A., & Yakovenko, V. M. (2000).</b> <i>Statistical mechanics of money.</i> The European Physical Journal B, 17(4), 723–729. <span style='color:#94a3b8;'>[Derivación original de la distribución exponencial de Boltzmann-Gibbs para intercambios monetarios conservativos].</span></li>"
                + "<li><b>Chakraborti, A., & Chakrabarti, B. K. (2000).</b> <i>Statistical mechanics of money: how saving propensity affects its distribution.</i> The European Physical Journal B, 17(1), 167–170. <span style='color:#94a3b8;'>[Introducción de la propensión marginal al ahorro λ y transición hacia distribuciones tipo Gamma].</span></li>"
                + "<li><b>Patriarca, M., Chakraborti, A., & Kaski, K. (2004).</b> <i>Statistical model with a standard Γ distribution.</i> Physical Review E, 70(1), 016104. <span style='color:#94a3b8;'>[Solución analítica exacta de la distribución Gamma y relación con grados de libertad efectivos ν(λ)].</span></li>"
                + "<li><b>Chatterjee, A., Chakrabarti, B. K., & Manna, S. S. (2004).</b> <i>Pareto law in a kinetic model of market with random saving propensity.</i> Physica A: Statistical Mechanics and its Applications, 335(1-2), 155–163. <span style='color:#94a3b8;'>[Emergencia de leyes de potencias de Pareto bajo propensiones al ahorro heterogéneas λ<sub>i</sub>].</span></li>"
                + "<li><b>Yakovenko, V. M., & Rosser Jr, J. B. (2009).</b> <i>Colloquium: Statistical mechanics of money, wealth, and income.</i> Reviews of Modern Physics, 81(4), 1703–1725. <span style='color:#94a3b8;'>[Revisión integral de modelos cinéticos, datos empíricos y termodinámica económica].</span></li>"
                + "</ol>"

                + "<h2 style='color:#60a5fa;'>II. Textos Base de Mecánica Estadística y Termodinámica</h2>"
                + "<ol>"
                + "<li><b>Pathria, R. K., & Beale, P. D. (2011).</b> <i>Statistical Mechanics</i> (3rd ed.). Academic Press / Elsevier. <span style='color:#94a3b8;'>[Capítulos 1–3: Ensambles microcanónico y canónico, volumen del espacio de fases y teorema de equipartición].</span></li>"
                + "<li><b>Huang, K. (1987).</b> <i>Statistical Mechanics</i> (2nd ed.). John Wiley & Sons. <span style='color:#94a3b8;'>[Capítulo 3–4: Ecuación de transporte de Boltzmann, Teorema H y aproximación al equilibrio].</span></li>"
                + "<li><b>Reif, F. (2009).</b> <i>Fundamentals of Statistical and Thermal Physics.</i> Waveland Press. <span style='color:#94a3b8;'>[Fluctuaciones estadísticas en sub-sistemas macroscópicos y escala 1/√N].</span></li>"
                + "<li><b>Landau, L. D., & Lifshitz, E. M. (1980).</b> <i>Statistical Physics, Part 1</i> (Vol. 5, 3rd ed.). Butterworth-Heinemann. <span style='color:#94a3b8;'>[Principios fundamentales de distribución de Gibbs y entropía estadística].</span></li>"
                + "<li><b>Callen, H. B. (1985).</b> <i>Thermodynamics and an Introduction to Thermostatistics</i> (2nd ed.). John Wiley & Sons. <span style='color:#94a3b8;'>[Postulados termodinámicos, Ley Cero y formalismo entrópico].</span></li>"
                + "</ol>"
                + "</body></html>";

        JEditorPane editor = new JEditorPane("text/html", html);
        editor.setEditable(false);
        editor.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(editor);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel createBox(String title) {
        JPanel p = new JPanel();
        p.setBackground(new Color(32, 38, 52));
        TitledBorder b = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 82, 105)), title);
        b.setTitleColor(new Color(130, 180, 255));
        p.setBorder(b);
        return p;
    }

    private void exportCSV() {
        boolean wasRunning = running;
        running = false;
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("laboratorio_econofisica_ud.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                model.exportToCSV(fc.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Datos exportados correctamente.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
        running = wasRunning;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KineticWealthApp().setVisible(true));
    }
}