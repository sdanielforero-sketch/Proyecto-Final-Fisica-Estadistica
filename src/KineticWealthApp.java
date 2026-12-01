import java.awt.*;
import java.io.File;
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
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        model = new WealthModel(10000);
        distPanel = new DistributionPanel(model);
        entropyPanel = new EntropyChartPanel(model);

        setLayout(new BorderLayout());
        add(buildInstitutionalHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("1. Laboratorio Virtual Interactivo", buildSimulationWorkspace());
        tabs.addTab("2. Marco Teórico (Mecánica Estadística)", new TheoryPanel());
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
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(14, 22, 36));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 2, 0, new Color(212, 175, 55)),
                new EmptyBorder(10, 18, 10, 18)
        ));

        JPanel textBlock = new JPanel(new GridLayout(3, 1, 0, 2));
        textBlock.setOpaque(false);

        JLabel lblUniv = new JLabel("UNIVERSIDAD DISTRITAL FRANCISCO JOSÉ DE CALDAS");
        lblUniv.setFont(new Font("SansSerif", Font.BOLD, 16));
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