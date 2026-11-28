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
    private int mcsPerFrame = 2;

    public KineticWealthApp() {
        super("Econofísica: Intercambio Cinético Conservativo (Dragulescu-Yakovenko / CC)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setLocationRelativeTo(null);

        model = new WealthModel(10000);
        distPanel = new DistributionPanel(model);
        entropyPanel = new EntropyChartPanel(model);

        JPanel charts = new JPanel(new GridLayout(2, 1, 0, 6));
        charts.setBackground(new Color(12, 15, 20));
        charts.setBorder(new EmptyBorder(8, 8, 8, 8));
        charts.add(distPanel);
        charts.add(entropyPanel);

        setLayout(new BorderLayout());
        add(charts, BorderLayout.CENTER);
        add(buildControlPanel(), BorderLayout.EAST);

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

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(320, 720));
        panel.setBackground(new Color(26, 31, 42));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel execBox = createBox("Control de Simulación");
        execBox.setLayout(new GridLayout(2, 2, 8, 8));
        JButton btnPause = new JButton("Pausar");
        JButton btnStep = new JButton("+1 MCS");
        JButton btnReset = new JButton("Reiniciar");
        JButton btnExport = new JButton("Exportar CSV");

        btnPause.addActionListener(e -> {
            running = !running;
            btnPause.setText(running ? "Pausar" : "Reanudar");
        });
        btnStep.addActionListener(e -> {
            if (!running) {
                model.stepMCS();
                distPanel.repaint();
                entropyPanel.repaint();
            }
        });
        btnReset.addActionListener(e -> {
            model.reset();
            distPanel.repaint();
            entropyPanel.repaint();
        });
        btnExport.addActionListener(e -> exportCSV());

        execBox.add(btnPause); execBox.add(btnStep);
        execBox.add(btnReset); execBox.add(btnExport);
        panel.add(execBox);
        panel.add(Box.createVerticalStrut(12));

        JPanel regimeBox = createBox("Modelo y Parámetros");
        regimeBox.setLayout(new GridLayout(7, 1, 4, 6));

        JComboBox<WealthModel.Regime> cmbRegime = new JComboBox<>(WealthModel.Regime.values());
        JLabel lblLambda = new JLabel("Propensión ahorro (λ): 0.40");
        lblLambda.setForeground(Color.WHITE);
        JSlider sldLambda = new JSlider(0, 90, 40);
        sldLambda.setEnabled(false);

        cmbRegime.addActionListener(e -> {
            WealthModel.Regime selected = (WealthModel.Regime) cmbRegime.getSelectedItem();
            model.setRegime(selected);
            sldLambda.setEnabled(selected == WealthModel.Regime.CHAKRABORTI_CHAKRABARTI);
        });

        sldLambda.addChangeListener(e -> {
            double val = sldLambda.getValue() / 100.0;
            model.setUniformLambda(val);
            lblLambda.setText(String.format("Propensión ahorro (λ): %.2f", val));
        });

        JCheckBox chkSemiLog = new JCheckBox("Escala Semi-Log: ln P(m) vs m");
        chkSemiLog.setBackground(new Color(32, 38, 52));
        chkSemiLog.setForeground(Color.WHITE);
        chkSemiLog.addActionListener(e -> distPanel.setSemiLogScale(chkSemiLog.isSelected()));

        JLabel lblSpeed = new JLabel("Velocidad (MCS / frame): " + mcsPerFrame);
        lblSpeed.setForeground(Color.WHITE);
        JSlider sldSpeed = new JSlider(1, 20, mcsPerFrame);
        sldSpeed.addChangeListener(e -> {
            mcsPerFrame = sldSpeed.getValue();
            lblSpeed.setText("Velocidad (MCS / frame): " + mcsPerFrame);
        });

        regimeBox.add(cmbRegime);
        regimeBox.add(lblLambda);
        regimeBox.add(sldLambda);
        regimeBox.add(chkSemiLog);
        regimeBox.add(lblSpeed);
        regimeBox.add(sldSpeed);
        panel.add(regimeBox);
        panel.add(Box.createVerticalStrut(12));

        JTextArea notes = new JTextArea(
                "Guía de Verificación:\n" +
                "• Línea amarilla: Predicción analítica exacta (Boltzmann-Gibbs o Gamma).\n" +
                "• Activa Semi-Log con λ = 0: la exponencial se vuelve una recta de pendiente -1/T_e.\n" +
                "• Con λ = 0, el índice de Gini converge a 0.500."
        );
        notes.setEditable(false);
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);
        notes.setBackground(new Color(20, 24, 34));
        notes.setForeground(new Color(190, 200, 215));
        notes.setFont(new Font("SansSerif", Font.PLAIN, 11));
        notes.setBorder(new EmptyBorder(8, 8, 8, 8));
        panel.add(notes);

        return panel;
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
        fc.setSelectedFile(new File("distribucion_boltzmann_cc.csv"));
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