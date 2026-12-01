import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class TheoryPanel extends JPanel {
    private final JEditorPane contentPane;
    private final JScrollPane contentScroll;

    private static final String[] TOPICS = {
            "0. Vista Completa (Todos los capítulos)",
            "1. Diccionario de Analogía Física",
            "2. Ensambles: Microcanónico y Canónico",
            "3. Tres Derivaciones de Boltzmann-Gibbs (λ = 0)",
            "4. Irreversibilidad, Teorema H y Entropía S(t)",
            "5. Ahorro Uniforme y Distribución Gamma (λ > 0)",
            "6. Desorden Congelado y Cola de Pareto (λ_i)",
            "7. Desigualdad: Curva de Lorenz y Gini",
            "8. Preguntas Clave de Sustentación"
    };

    public TheoryPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(18, 22, 30));

        // Panel izquierdo: Índice interactivo de capítulos
        JPanel sidebar = new JPanel(new BorderLayout(0, 8));
        sidebar.setPreferredSize(new Dimension(295, 600));
        sidebar.setBackground(new Color(22, 28, 40));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(51, 65, 85)),
                new EmptyBorder(12, 10, 12, 10)
        ));

        JLabel lblIndex = new JLabel("ÍNDICE DEL MARCO TEÓRICO");
        lblIndex.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblIndex.setForeground(new Color(241, 196, 15));
        lblIndex.setBorder(new EmptyBorder(0, 4, 4, 4));
        sidebar.add(lblIndex, BorderLayout.NORTH);

        JList<String> topicList = new JList<>(TOPICS);
        topicList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        topicList.setSelectedIndex(0);
        topicList.setBackground(new Color(28, 36, 50));
        topicList.setForeground(new Color(226, 232, 240));
        topicList.setSelectionBackground(new Color(37, 99, 235));
        topicList.setSelectionForeground(Color.WHITE);
        topicList.setFont(new Font("SansSerif", Font.PLAIN, 12));
        topicList.setFixedCellHeight(34);
        topicList.setBorder(new EmptyBorder(4, 4, 4, 4));

        JScrollPane listScroll = new JScrollPane(topicList);
        listScroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        sidebar.add(listScroll, BorderLayout.CENTER);

        JLabel lblTip = new JLabel("<html><body style='color:#94a3b8; font-size:10px;'>"
                + "Seleccione un capítulo para enfocarlo en pantalla durante la exposición o explore el documento continuo."
                + "</body></html>");
        lblTip.setBorder(new EmptyBorder(4, 4, 0, 4));
        sidebar.add(lblTip, BorderLayout.SOUTH);

        // Panel derecho: Visor enriquecido de teoría
        contentPane = new JEditorPane();
        contentPane.setContentType("text/html");
        contentPane.setEditable(false);
        contentPane.setBackground(new Color(18, 22, 30));

        contentScroll = new JScrollPane(contentPane);
        contentScroll.setBorder(null);
        contentScroll.getVerticalScrollBar().setUnitIncrement(18);

        topicList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                renderSection(topicList.getSelectedIndex());
            }
        });

        add(sidebar, BorderLayout.WEST);
        add(contentScroll, BorderLayout.CENTER);

        renderSection(0);
    }

    private void renderSection(int index) {
        String bodyContent;
        switch (index) {
            case 1: bodyContent = getSection1(); break;
            case 2: bodyContent = getSection2(); break;
            case 3: bodyContent = getSection3(); break;
            case 4: bodyContent = getSection4(); break;
            case 5: bodyContent = getSection5(); break;
            case 6: bodyContent = getSection6(); break;
            case 7: bodyContent = getSection7(); break;
            case 8: bodyContent = getSection8(); break;
            default:
                bodyContent = getSection1() + getSection2() + getSection3() + getSection4()
                        + getSection5() + getSection6() + getSection7() + getSection8();
                break;
        }

        String html = "<html><head><style>"
                + "body { background-color:#12161e; color:#e2e8f0; font-family:SansSerif; font-size:12px; padding:22px 28px; line-height:1.55; }"
                + "h1 { color:#f1c40f; font-size:18px; border-bottom:2px solid #334155; padding-bottom:8px; margin-bottom:14px; }"
                + "h2 { color:#60a5fa; font-size:15px; border-left:4px solid #3b82f6; padding-left:10px; margin-top:22px; margin-bottom:10px; }"
                + "h3 { color:#34d399; font-size:13px; margin-top:14px; margin-bottom:6px; }"
                + "p { margin-top:6px; margin-bottom:10px; text-align:justify; }"
                + "table { border-collapse:collapse; width:100%; margin:12px 0; background-color:#1a2232; }"
                + "th { background-color:#0f172a; color:#f1c40f; text-align:left; padding:8px; border:1px solid #475569; font-size:12px; }"
                + "td { padding:7px 8px; border:1px solid #334155; font-size:11.5px; }"
                + ".eq-box { background-color:#192234; border:1px solid #3b82f6; padding:10px 14px; margin:10px 0; text-align:center; color:#f8fafc; font-size:13px; }"
                + ".card-blue { background-color:#192234; border-left:4px solid #3b82f6; padding:10px 14px; margin:10px 0; }"
                + ".card-green { background-color:#162624; border-left:4px solid #10b981; padding:10px 14px; margin:10px 0; }"
                + ".card-gold { background-color:#262118; border-left:4px solid #f59e0b; padding:10px 14px; margin:10px 0; }"
                + ".badge { background-color:#1e3a8a; color:#93c5fd; padding:2px 6px; font-weight:bold; font-size:11px; }"
                + "li { margin-bottom:6px; }"
                + "</style></head><body>"
                + "<h1>Marco Teórico: Mecánica Estadística de Intercambios Conservativos</h1>"
                + "<p style='color:#94a3b8; font-size:11.5px;'>Formulación analítica y computacional de modelos cinéticos de intercambio de riqueza (Drăgulescu–Yakovenko y Chakraborti–Chakrabarti) mediante dinámica estocástica de Monte Carlo.</p>"
                + bodyContent
                + "</body></html>";

        contentPane.setText(html);
        SwingUtilities.invokeLater(() -> contentScroll.getVerticalScrollBar().setValue(0));
    }

    private String getSection1() {
        return "<h2>1. Diccionario de Analogía Física: Gas Ideal Clásico vs. Sistema Económico</h2>"
                + "<p>El principio rector de la <b>econofísica estadística</b> consiste en establecer un isomorfismo matemático entre un sistema socioeconómico cerrado de <b>N</b> agentes que realizan transacciones bilaterales y un gas ideal clásico de <b>N</b> moléculas en equilibrio térmico sometidas a colisiones elásticas binarias.</p>"
                + "<table>"
                + "<tr><th>Magnitud / Concepto en Mecánica Estadística</th><th>Equivalente en el Sistema Económico</th><th>Símbolo y Ecuación</th><th>Implementación en Java</th></tr>"
                + "<tr><td>Número total de partículas</td><td>Número total de agentes económicos</td><td><b>N</b> (constante)</td><td><code>numAgents</code> (1000 – 30000)</td></tr>"
                + "<tr><td>Energía cinética individual</td><td>Riqueza o liquidez individual (sin deuda)</td><td><b>ε<sub>i</sub> ↔ m<sub>i</sub> ≥ 0</b></td><td>Arreglo <code>wealth[i]</code></td></tr>"
                + "<tr><td>Energía interna total conservada</td><td>Masa monetaria total conservada</td><td><b>E = Σε<sub>i</sub> ↔ M = Σm<sub>i</sub></b></td><td><code>initialTotalWealth</code></td></tr>"
                + "<tr><td>Colisión elástica binaria</td><td>Transacción comercial bilateral</td><td><b>(m<sub>i</sub>, m<sub>j</sub>) → (m'<sub>i</sub>, m'<sub>j</sub>)</b></td><td>Pares aleatorios <code>(i, j)</code></td></tr>"
                + "<tr><td>Temperatura absoluta (k<sub>B</sub>T)</td><td>Temperatura económica (riqueza media)</td><td><b>T<sub>e</sub> = ⟨m⟩ = M / N</b></td><td><code>getEconomicTemperature()</code></td></tr>"
                + "<tr><td>Tiempo libre medio entre colisiones</td><td>Paso de Monte Carlo (MCS)</td><td><b>1 MCS = N colisiones</b></td><td><code>stepMCS()</code></td></tr>"
                + "<tr><td>Grados de libertad cuadráticos</td><td>Factor ligado a la propensión al ahorro</td><td><b>ν = (1 + 2λ) / (1 − λ)</b></td><td><code>uniformLambda</code> (λ)</td></tr>"
                + "</table>"
                + "<div class='card-blue'>"
                + "<span class='badge'>FUNDAMENTO FÍSICO</span> <b>¿Por qué el dinero equivale a energía y no a partículas?</b><br>"
                + "En una economía cerrada sin emisión monetaria ni crédito bancario, el dinero no se crea ni se destruye durante una compra-venta: simplemente se transfiere de un agente a otro (<b>m<sub>i</sub> + m<sub>j</sub> = m'<sub>i</sub> + m'<sub>j</sub></b>), exactamente igual que la energía cinética en una colisión elástica molecular."
                + "</div>";
    }

    private String getSection2() {
        return "<h2>2. Formalismo de Ensambles Estadísticos: Microcanónico y Canónico</h2>"
                + "<p>La simulación permite verificar simultáneamente dos descripciones fundamentales de la física estadística en el límite termodinámico (<b>N → ∞</b>, <b>M → ∞</b> con <b>M/N = T<sub>e</sub></b> constante):</p>"

                + "<div class='card-blue'>"
                + "<h3>A. El Sistema Global como Ensamble Microcanónico (N, M)</h3>"
                + "<p>El universo completo de <b>N</b> agentes está completamente aislado del exterior (<b>ΔM = 0</b>). Las restricciones <b>Σ<sub>i=1..N</sub> m<sub>i</sub> = M</b> y <b>m<sub>i</sub> ≥ 0</b> confinan la trayectoria del sistema a un <b>símplex regular de dimensión N − 1</b> en el espacio de fases. El hipervolumen accesible (número de microestados <b>Ω</b>) se obtiene integrando sobre la hipersuperficie:</p>"
                + "<div class='eq-box'><b>Ω(M, N) = ∫<sub>0</sub><sup>∞</sup> &cdots; ∫<sub>0</sub><sup>∞</sup> δ&Big(Σ<sub>i=1</sub><sup>N</sup> m<sub>i</sub> − M&Big) dm<sub>1</sub> &cdots; dm<sub>N</sub> = M<sup>N−1</sup> / (N − 1)!</b></div>"
                + "<p>Por el <b>postulado de equiprobabilidad a priori</b>, dado que la regla de intercambio con ε ~ U(0,1) es simétrica y ergódica, en el equilibrio estacionario todos los microestados sobre el símplex tienen idéntica densidad de probabilidad. Numéricamente, el error relativo <b>ΔM = |M(t) − M(0)| / M(0) ~ 10<sup>−16</sup></b> demuestra que la dinámica nunca abandona la superficie microcanónica.</p>"
                + "</div>"

                + "<div class='card-green'>"
                + "<h3>B. Un Sub-sistema Abierto como Ensamble Canónico (n, T<sub>e</sub>)</h3>"
                + "<p>Si aislamos conceptualmente un sub-grupo pequeño de <b>n « N</b> agentes (por ejemplo, <b>n = 100</b> frente a <b>N − n = 9900</b>), dicho sub-grupo intercambia riqueza libremente con el resto del sistema, que actúa como un <b>reservorio o baño monetario</b> a temperatura <b>T<sub>e</sub></b>. Su función de partición canónica para 1 agente (con β = 1/T<sub>e</sub>) es:</p>"
                + "<div class='eq-box'><b>Z<sub>1</sub>(β) = ∫<sub>0</sub><sup>∞</sup> e<sup>−β m</sup> dm = 1 / β = T<sub>e</sub>   ⇒   Z<sub>n</sub>(β) = [Z<sub>1</sub>(β)]<sup>n</sup> = β<sup>−n</sup></b></div>"
                + "<p>A partir de <b>ln Z<sub>n</sub>(β) = −n ln β</b>, derivamos directamente el valor esperado y las fluctuaciones térmicas/monetarias de la riqueza total del sub-ensamble <b>M<sub>sub</sub> = Σ<sub>i=1..n</sub> m<sub>i</sub></b>:</p>"
                + "<div class='eq-box'>"
                + "<b>⟨M<sub>sub</sub>⟩ = −∂(ln Z<sub>n</sub>)/∂β = n / β = n T<sub>e</sub></b><br><br>"
                + "<b>σ<sup>2</sup><sub>M<sub>sub</sub></sub> = ∂<sup>2</sup>(ln Z<sub>n</sub>)/∂β<sup>2</sup> = n / β<sup>2</sup> = n T<sub>e</sub><sup>2</sup>   ⇒   σ<sub>M<sub>sub</sub></sub> / ⟨M<sub>sub</sub>⟩ = (√n · T<sub>e</sub>) / (n · T<sub>e</sub>) = 1 / √n</b>"
                + "</div>"
                + "<p><b>Verificación experimental en el simulador:</b> Para <b>n = 100</b>, la ley estadística predice exactamente <b>1 / √100 = 0.100</b>, coincidiendo con la desviación relativa medida en tiempo real en el panel inferior.</p>"
                + "</div>";
    }

    private String getSection3() {
        return "<h2>3. Régimen de Drăgulescu–Yakovenko (λ = 0): Tres Derivaciones de Boltzmann-Gibbs</h2>"
                + "<p>En el modelo cinético básico sin ahorro (<b>λ = 0</b>), dos agentes elegidos al azar <b>(i, j)</b> combinan su dinero y lo reparten según una fracción aleatoria uniforme <b>ε ~ U(0, 1)</b>:</p>"
                + "<div class='eq-box'><b>m'<sub>i</sub> = ε(m<sub>i</sub> + m<sub>j</sub>), &qquad; m'<sub>j</sub> = (1 − ε)(m<sub>i</sub> + m<sub>j</sub>)</b></div>"
                + "<p>Esta regla microscópica conduce de forma universal a la <b>distribución exponencial de Boltzmann-Gibbs</b>:</p>"
                + "<div class='eq-box'><b>P(m) = (1 / T<sub>e</sub>) exp(−m / T<sub>e</sub>)   ⇔   ln P(m) = −ln T<sub>e</sub> − (1 / T<sub>e</sub>) m</b></div>"

                + "<h3>Vía 1: Maximización de la Entropía (Método de Multiplicadores de Lagrange)</h3>"
                + "<p>Buscamos la densidad de probabilidad estacionaria <b>P(m)</b> que maximiza el funcional de entropía de Shannon-Gibbs sujeta a las dos ligaduras macroscópicas del sistema (normalización y conservación de riqueza media <b>T<sub>e</sub></b>):</p>"
                + "<div class='eq-box'><b>&mathcal;L}[P] = −∫<sub>0</sub><sup>∞</sup> P(m) ln P(m) dm − α&Big(∫<sub>0</sub><sup>∞</sup> P(m) dm − 1&Big) − β&Big(∫<sub>0</sub><sup>∞</sup> m P(m) dm − T<sub>e</sub>&Big)</b></div>"
                + "<p>Anulando la derivada funcional <b>δ&mathcal{L}/δP(m) = −ln P(m) − 1 − α − βm = 0</b> se obtiene <b>P(m) = e<sup>−(1+α)</sup> e<sup>−βm</sup></b>. Al imponer ambas restricciones se fijan los multiplicadores: <b>e<sup>−(1+α)</sup> = β</b> y <b>β = 1/T<sub>e</sub></b>.</p>"

                + "<h3>Vía 2: Proyección Geométrica Microcanónica en el Límite Termodinámico</h3>"
                + "<p>La probabilidad marginal de que un agente posea riqueza <b>m</b> mientras los <b>N − 1</b> agentes restantes comparten <b>M − m</b> es el cociente exacto de volúmenes de símplex:</p>"
                + "<div class='eq-box'><b>P(m) = Ω(M − m, N − 1) / Ω(M, N) = [(M − m)<sup>N−2</sup> / (N − 2)!] / [M<sup>N−1</sup> / (N − 1)!] = ((N − 1) / M) (1 − m / M)<sup>N−2</sup></b></div>"
                + "<p>Sustituyendo <b>M = N T<sub>e</sub></b> y tomando el límite termodinámico <b>N → ∞</b> mediante la identidad <b>lim<sub>N→∞</sub>(1 − x/N)<sup>N</sup> = e<sup>−x</sup></b>, se recupera exactamente <b>P(m) = (1/T<sub>e</sub>)e<sup>−m/T<sub>e</sub></sup></b>.</p>"

                + "<h3>Vía 3: Ecuación Maestra de Boltzmann y Balance Detallado</h3>"
                + "<p>La probabilidad de transición <b>W(m<sub>i</sub>, m<sub>j</sub> → m'<sub>i</sub>, m'<sub>j</sub>) = (1 / (m<sub>i</sub> + m<sub>j</sub>)) δ(m<sub>i</sub> + m<sub>j</sub> − m'<sub>i</sub> − m'<sub>j</sub>)</b> es simétrica frente a la inversión temporal. En equilibrio estacionario, la tasa de colisiones directas iguala la de colisiones inversas (<b>balance detallado</b>):</p>"
                + "<div class='eq-box'><b>P(m<sub>i</sub>) P(m<sub>j</sub>) = P(m'<sub>i</sub>) P(m'<sub>j</sub>)   ⇒   ln P(m<sub>i</sub>) + ln P(m<sub>j</sub>) = ln P(m'<sub>i</sub>) + ln P(m'<sub>j</sub>)</b></div>"
                + "<p>Dado que <b>ln P(m)</b> es un invariante aditivo de la colisión (al igual que la riqueza <b>m</b>), la única solución continua de esta ecuación funcional de Cauchy es lineal: <b>ln P(m) = c − βm</b>.</p>";
    }

    private String getSection4() {
        return "<h2>4. Irreversibilidad, Entropía de Shannon S(t) y Teorema H de Boltzmann</h2>"
                + "<p>Aunque cada transacción microscópica es estocásticamente reversible, el sistema macroscópico exhibe una <b>flecha del tiempo termodinámica</b>: evoluciona de forma irreversible desde cualquier configuración inicial de baja probabilidad hacia el macroestado estacionario de máxima multiplicidad.</p>"
                + "<div class='eq-box'><b>S(t) = −Σ<sub>k=1</sub><sup>K</sup> p<sub>k</sub>(t) ln p<sub>k</sub>(t), &qquad; dS / dt ≥ 0   (Teorema H: dH / dt ≤ 0)</b></div>"
                + "<div class='card-gold'>"
                + "<h3>¿Por qué S(t) satura en ≈ 3.28 y no en ln(60) ≈ 4.0943?</h3>"
                + "<ul>"
                + "<li><b>Estado inicial ordenado (t = 0):</b> Con distribución uniforme <b>m<sub>i</sub>(0) = 1.0</b>, el 100% de los agentes cae en un único bin (<b>p<sub>k<sub>0</sub></sub> = 1</b>), por lo que <b>S(0) = −1 ln(1) = 0</b>.</li>"
                + "<li><b>Límite de energía infinita:</b> El valor <b>S<sub>max</sub> = ln(60) ≈ 4.0943</b> correspondería a una distribución plana sobre los 60 intervalos, lo cual violaría la conservación de la riqueza media <b>T<sub>e</sub> = 1</b>.</li>"
                + "<li><b>Relación exacta entre entropía diferencial y discreta:</b> Para una exponencial con <b>T<sub>e</sub> = 1</b>, la entropía continua es <b>S<sub>cont</sub> = −∫ P(m) ln P(m) dm = 1 + ln T<sub>e</sub> = 1</b>. Al discretizar en bines de ancho <b>Δm = 0.1</b> sobre <b>[0, 6.0]</b>, se cumple:<br>"
                + "<b>S<sub>disc</sub> ≈ S<sub>cont</sub> − ln(Δm) − corrección de cola(m > 6) = 1 + ln(10) − 0.023 ≈ 3.2795</b>, valor que coincide con precisión de tres cifras con el simulador.</li>"
                + "</ul>"
                + "</div>";
    }

    private String getSection5() {
        return "<h2>5. Modelo de Chakraborti–Chakrabarti (λ > 0): Distribución Gamma</h2>"
                + "<p>Al introducir una <b>propensión marginal al ahorro</b> homogénea <b>λ ∈ [0, 1)</b>, cada agente resguarda una fracción <b>λ</b> de su riqueza antes de negociar el capital restante en el mercado:</p>"
                + "<div class='eq-box'><b>m'<sub>i</sub> = λ m<sub>i</sub> + ε(1 − λ)(m<sub>i</sub> + m<sub>j</sub>), &qquad; m'<sub>j</sub> = λ m<sub>j</sub> + (1 − ε)(1 − λ)(m<sub>i</sub> + m<sub>j</sub>)</b></div>"
                + "<p>Patriarca, Chakraborti y Kaski (2004) demostraron que el estado estacionario corresponde exactamente a una <b>distribución Gamma</b>, isomorfa a la distribución de energía cinética de un gas ideal con <b>ν</b> grados de libertad cuadráticos efectivos:</p>"
                + "<div class='eq-box'><b>P<sub>λ</sub>(m) = [1 / Γ(ν)] (ν / T<sub>e</sub>)<sup>ν</sup> m<sup>ν−1</sup> exp(−ν m / T<sub>e</sub>), &qquad; ν(λ) = (1 + 2λ) / (1 − λ)</b></div>"
                + "<div class='card-green'>"
                + "<h3>Tres Consecuencias Físicas Verificables en la Simulación</h3>"
                + "<ol>"
                + "<li><b>Repulsión entrópica en el origen (P<sub>λ</sub>(0) = 0):</b> Para todo <b>λ > 0</b> se tiene <b>ν > 1</b>, por lo que el factor geométrico del espacio de fases <b>m<sup>ν−1</sup> → 0</b> cuando <b>m → 0</b>. El ahorro evita que los agentes queden en la ruina absoluta.</li>"
                + "<li><b>Emergencia de una clase media (moda no nula):</b> Igualando <b>d ln P<sub>λ</sub>(m)/dm = 0</b> se obtiene el valor más probable de riqueza, marcado con una línea verde punteada en el histograma:<br>"
                + "<b>m<sub>moda</sub> = [(ν − 1) / ν] T<sub>e</sub> = [3λ / (1 + 2λ)] T<sub>e</sub></b></li>"
                + "<li><b>Límites asintóticos:</b> Cuando <b>λ → 0</b>, <b>ν → 1</b> (Boltzmann-Gibbs); cuando <b>λ → 1</b>, <b>ν → ∞</b> y <b>P<sub>λ</sub>(m) → δ(m − T<sub>e</sub>)</b> (economía rígida sin fluctuaciones).</li>"
                + "</ol>"
                + "</div>";
    }

    private String getSection6() {
        return "<h2>6. Desorden Congelado (λ<sub>i</sub> Heterogéneo) y Cola de Pareto</h2>"
                + "<p>En una sociedad real, los agentes no comparten idéntica propensión al ahorro. Si asignamos a cada agente una propensión propia fija en el tiempo <b>λ<sub>i</sub> ~ U(0, 1)</b> (conocido en mecánica estadística como <b>desorden congelado</b> o <i>quenched disorder</i>), la regla de interacción pasa a ser:</p>"
                + "<div class='eq-box'><b>m'<sub>i</sub> = λ<sub>i</sub> m<sub>i</sub> + ε&big[(1 − λ<sub>i</sub>) m<sub>i</sub> + (1 − λ<sub>j</sub>) m<sub>j</sub>&big]</b></div>"
                + "<div class='card-blue'>"
                + "<h3>Mecanismo de Superestadística y Ley de Potencias</h3>"
                + "<p>Cada sub-población con ahorro <b>λ</b> posee un tiempo característico de relajación <b>τ(λ) ∝ (1 − λ)<sup>−1</sup></b>. Los agentes con <b>λ<sub>i</sub> → 1</b> actúan como <i>sumideros de capital</i> que absorben riqueza y la retienen durante miles de ciclos. La distribución global resultante es la integral ponderada (<b>superestadística</b>) de distribuciones Gamma locales:</p>"
                + "<div class='eq-box'><b>P(m) = ∫<sub>0</sub><sup>1</sup> ρ(λ) P<sub>λ</sub>(m) dλ ∼ m<sup>−(1+α)</sup>   (con exponente de Pareto α = 1 ⇒ P(m) ∼ m<sup>−2</sup>)</b></div>"
                + "<p>Al activar la <b>Escala Semi-Log</b> en este régimen, se observa cómo la cola superior deja de caer como una línea recta exponencial y desarrolla una <b>cola pesada</b> característica de la distribución real de las grandes fortunas (ley 80/20 de Pareto).</p>"
                + "</div>";
    }

    private String getSection7() {
        return "<h2>7. Cuantificación de la Desigualdad: Curva de Lorenz y Coeficiente de Gini</h2>"
                + "<p>Para medir macroscópicamente la concentración de riqueza en cada paso de tiempo, el simulador ordena las riquezas <b>m<sub>(1)</sub> ≤ m<sub>(2)</sub> ≤ &cdots; ≤ m<sub>(N)</sub></b> y evalúa el <b>índice de Gini</b> exacto (<b>G = 0</b> igualdad perfecta, <b>G = 1</b> desigualdad máxima):</p>"
                + "<div class='eq-box'><b>G = [1 / (2 N<sup>2</sup> T<sub>e</sub>)] Σ<sub>i=1</sub><sup>N</sup> Σ<sub>j=1</sub><sup>N</sup> |m<sub>i</sub> − m<sub>j</sub>| = [Σ<sub>i=1</sub><sup>N</sup> (2i − N − 1) m<sub>(i)</sub>] / [N Σ<sub>i=1</sub><sup>N</sup> m<sub>(i)</sub>]</b></div>"
                + "<table>"
                + "<tr><th>Régimen Estadístico</th><th>Distribución P(m)</th><th>Fórmula Analítica del Índice de Gini</th><th>Valor Numérico</th></tr>"
                + "<tr><td>Boltzmann-Gibbs (λ = 0)</td><td>(1/T<sub>e</sub>) e<sup>−m/T<sub>e</sub></sup></td><td><b>G<sub>BG</sub> = (1 / 2T<sub>e</sub><sup>3</sup>) ∫∫ |x − y| e<sup>−(x+y)/T<sub>e</sub></sup> dx dy = 1/2</b></td><td><b>0.5000</b></td></tr>"
                + "<tr><td>Ahorro Uniforme (λ > 0)</td><td>Gamma(ν, ν/T<sub>e</sub>)</td><td><b>G(ν) = Γ(ν + 1/2) / [√π · ν · Γ(ν)]</b></td><td>Decrece hacia <b>0.000</b></td></tr>"
                + "<tr><td>Ahorro Heterogéneo (λ<sub>i</sub>)</td><td>Cola de Pareto (~ m<sup>−2</sup>)</td><td>Dominado por el decil superior con λ<sub>i</sub> → 1</td><td><b>> 0.600</b></td></tr>"
                + "</table>";
    }

    private String getSection8() {
        return "<h2>8. Guía de Preguntas Clave de Sustentación</h2>"
                + "<div class='card-blue'>"
                + "<b>1. ¿Por qué emerge una desigualdad de G = 0.50 si todos los agentes empezaron iguales y las reglas son justas?</b><br>"
                + "Porque la desigualdad exponencial no requiere asimetría ni fraude: es una consecuencia puramente combinatoria de la <b>maximización de la entropía</b>. En el símplex Σm<sub>i</sub> = M, existen exponencialmente más microestados con muchos agentes cerca de m = 0 y pocos con gran riqueza que microestados cercanos a la equipartición."
                + "</div>"
                + "<div class='card-green'>"
                + "<b>2. ¿Se cumple la Ley Cero de la Termodinámica en este sistema económico?</b><br>"
                + "Sí. Si se ponen en contacto dos mercados cerrados con distintas temperaturas económicas T<sub>e,1</sub> ≠ T<sub>e,2</sub>, el flujo neto de dinero va del mercado más caliente al más frío hasta alcanzar el equilibrio térmico común <b>T<sub>e,eq</sub> = (N<sub>1</sub>T<sub>e,1</sub> + N<sub>2</sub>T<sub>e,2</sub>) / (N<sub>1</sub> + N<sub>2</sub>)</b>, maximizando la entropía total S<sub>1</sub> + S<sub>2</sub>."
                + "</div>"
                + "<div class='card-gold'>"
                + "<b>3. ¿Cómo se comprueba la equivalencia de ensambles en el laboratorio virtual?</b><br>"
                + "Observando simultáneamente el sistema global (ensamble microcanónico aislado con ΔM ≈ 0) y el sub-ensamble de n agentes (ensamble canónico abierto), verificando que la distribución individual sigue el factor de Boltzmann e<sup>−βm</sup> y las fluctuaciones escalan como σ/⟨M<sub>sub</sub>⟩ = 1/√n."
                + "</div>"
                + "<div class='card-blue'>"
                + "<b>4. ¿Qué ocurre si cambiamos la condición inicial (Élite 1% vs. Uniforme) en el régimen λ = 0?</b><br>"
                + "Como la dinámica es <b>ergódica</b>, el estado estacionario final es completamente independiente de la condición inicial: tanto si se parte de igualdad absoluta (G(0) = 0, S(0) = 0) como de concentración extrema en el 1% (G(0) = 0.99), ambos convergen al mismo equilibrio de Boltzmann-Gibbs con G = 0.500 y S ≈ 3.28."
                + "</div>";
    }
}