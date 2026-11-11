import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Random;

/** Interface gráfica (Swing) do simulador de substituição de páginas. */
public class SimuladorGUI extends JFrame {

    private static final Color[] CORES = {
        new Color(0x4E79A7), new Color(0xF28E2B), new Color(0x59A14F), new Color(0xE15759)
    };

    private final JTextField campoSequencia =
        new JTextField("7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1", 38);
    private final JSpinner campoQuadros = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
    private final JTabbedPane abas = new JTabbedPane();

    public SimuladorGUI() {
        super("Simulador de Algoritmos de Substituição de Páginas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton btSimular = new JButton("Simular");
        JButton btAleatorio = new JButton("Gerar aleatória");
        JButton btSalvar = new JButton("Salvar aba como PNG");
        topo.add(new JLabel("Páginas:"));
        topo.add(campoSequencia);
        topo.add(new JLabel("Quadros:"));
        topo.add(campoQuadros);
        topo.add(btSimular);
        topo.add(btAleatorio);
        topo.add(btSalvar);

        btSimular.addActionListener(e -> simular());
        campoSequencia.addActionListener(e -> simular());
        btAleatorio.addActionListener(e -> {
            Random rnd = new Random();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 20; i++) sb.append(rnd.nextInt(10)).append(' ');
            campoSequencia.setText(sb.toString().trim());
            simular();
        });
        btSalvar.addActionListener(e -> salvarPng());

        add(topo, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);
        setSize(1100, 620);
        setLocationRelativeTo(null);
        simular();
    }

    private void simular() {
        int[] refs;
        try {
            refs = Algoritmos.lerSequencia(campoSequencia.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Entrada inválida", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int n = (Integer) campoQuadros.getValue();

        Algoritmos.Resultado[] r = new Algoritmos.Resultado[Algoritmos.NOMES.length];
        for (int i = 0; i < r.length; i++) r[i] = Algoritmos.simular(i, refs, n);

        abas.removeAll();
        abas.addTab("Comparativo", painelComparativo(r));
        for (Algoritmos.Resultado res : r) abas.addTab(res.nome, painelPassoAPasso(res, n));
        abas.addTab("Faltas × Quadros", new GraficoLinhas(refs));
    }

    // ---------- abas ----------

    private JPanel painelComparativo(Algoritmos.Resultado[] r) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < r.length; i++)
            sb.append("Método ").append(i + 1).append(" - ").append(r[i].nome)
              .append(" - ").append(r[i].faltas).append(" faltas de página\n");

        JTextArea texto = new JTextArea(sb.toString());
        texto.setEditable(false);
        texto.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
        texto.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JPanel p = new JPanel(new BorderLayout());
        p.add(texto, BorderLayout.NORTH);
        p.add(new GraficoBarras(r), BorderLayout.CENTER);
        return p;
    }

    private JPanel painelPassoAPasso(Algoritmos.Resultado res, int n) {
        int passos = res.refs.length;
        String[] colunas = new String[passos + 1];
        colunas[0] = "";
        for (int i = 0; i < passos; i++) colunas[i + 1] = String.valueOf(res.refs[i]);

        Object[][] dados = new Object[n + 1][passos + 1];
        for (int linha = 0; linha < n; linha++) {
            dados[linha][0] = "Quadro " + (linha + 1);
            for (int i = 0; i < passos; i++) {
                int v = res.quadros[i][linha];
                dados[linha][i + 1] = (v < 0) ? "" : String.valueOf(v);
            }
        }
        dados[n][0] = "Falta?";
        for (int i = 0; i < passos; i++) dados[n][i + 1] = res.falta[i] ? "F" : "";

        JTable tabela = new JTable(new DefaultTableModel(dados, colunas) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        tabela.setRowHeight(26);
        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(80);
        for (int c = 1; c <= passos; c++) tabela.getColumnModel().getColumn(c).setPreferredWidth(36);

        DefaultTableCellRenderer render = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int row, int col) {
                super.getTableCellRendererComponent(t, v, false, false, row, col);
                setHorizontalAlignment(col == 0 ? LEFT : CENTER);
                setFont(getFont().deriveFont(col == 0 || row == t.getRowCount() - 1 ? Font.BOLD : Font.PLAIN));
                boolean colunaComFalta = col > 0 && res.falta[col - 1];
                setBackground(colunaComFalta ? new Color(255, 224, 224) : Color.WHITE);
                setForeground(Color.BLACK);
                return this;
            }
        };
        for (int c = 0; c <= passos; c++) tabela.getColumnModel().getColumn(c).setCellRenderer(render);
        tabela.getTableHeader().setReorderingAllowed(false);

        double taxa = passos == 0 ? 0 : 100.0 * res.faltas / passos;
        JLabel resumo = new JLabel(String.format("  %s: %d faltas de página em %d referências (%.1f%%)  —  colunas em vermelho = falta",
                res.nome, res.faltas, passos, taxa));
        resumo.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
        resumo.setFont(resumo.getFont().deriveFont(Font.BOLD, 14f));

        JPanel p = new JPanel(new BorderLayout());
        p.add(resumo, BorderLayout.NORTH);
        p.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return p;
    }

    private void salvarPng() {
        Component c = abas.getSelectedComponent();
        if (c == null) return;
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("grafico.png"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        BufferedImage img = new BufferedImage(c.getWidth(), c.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        c.paint(g);
        g.dispose();
        try {
            ImageIO.write(img, "png", fc.getSelectedFile());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível salvar: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- gráficos ----------

    /** Gráfico de barras: faltas de página por algoritmo. */
    static class GraficoBarras extends JPanel {
        private final Algoritmos.Resultado[] r;

        GraficoBarras(Algoritmos.Resultado[] r) {
            this.r = r;
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int esq = 60, dir = 30, topo = 40, base = 50;
            int w = getWidth() - esq - dir, h = getHeight() - topo - base;
            if (w <= 0 || h <= 0) return;

            int max = 1;
            for (Algoritmos.Resultado x : r) max = Math.max(max, x.faltas);
            max = (int) Math.ceil(max * 1.1 / 5) * 5;           // folga no topo; 5 linhas de grade inteiras

            g.setColor(Color.DARK_GRAY);
            g.setFont(getFont().deriveFont(Font.BOLD, 14f));
            g.drawString("Faltas de página por algoritmo", esq, 24);
            g.setFont(getFont().deriveFont(12f));
            FontMetrics fm = g.getFontMetrics();

            for (int i = 0; i <= 5; i++) {                       // grade e eixo Y
                int y = topo + h - h * i / 5;
                g.setColor(new Color(0, 0, 0, 30));
                g.drawLine(esq, y, esq + w, y);
                g.setColor(Color.DARK_GRAY);
                String s = String.valueOf(Math.round(max * i / 5.0));
                g.drawString(s, esq - 8 - fm.stringWidth(s), y + 4);
            }
            g.drawLine(esq, topo, esq, topo + h);
            g.drawLine(esq, topo + h, esq + w, topo + h);

            int faixa = w / r.length, larg = faixa * 6 / 10;
            for (int i = 0; i < r.length; i++) {
                int alt = (int) ((double) r[i].faltas / max * h);
                int x = esq + i * faixa + (faixa - larg) / 2;
                g.setColor(CORES[i % CORES.length]);
                g.fillRect(x, topo + h - alt, larg, alt);
                g.setColor(Color.DARK_GRAY);
                String valor = String.valueOf(r[i].faltas);
                g.drawString(valor, x + (larg - fm.stringWidth(valor)) / 2, topo + h - alt - 6);
                g.drawString(r[i].nome, x + (larg - fm.stringWidth(r[i].nome)) / 2, topo + h + 20);
            }
        }
    }

    /** Gráfico de linhas: faltas de página x número de quadros, para cada algoritmo. */
    static class GraficoLinhas extends JPanel {
        private final int[][] dados;   // dados[algoritmo][quadros - 1]
        private final int maxQuadros;

        GraficoLinhas(int[] refs) {
            setBackground(Color.WHITE);
            HashSet<Integer> distintas = new HashSet<>();
            for (int p : refs) distintas.add(p);
            maxQuadros = Math.max(2, Math.min(12, distintas.size()));
            dados = new int[Algoritmos.NOMES.length][maxQuadros];
            for (int a = 0; a < dados.length; a++)
                for (int q = 1; q <= maxQuadros; q++)
                    dados[a][q - 1] = Algoritmos.simular(a, refs, q).faltas;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int esq = 60, dir = 40, topo = 50, base = 55;
            int w = getWidth() - esq - dir, h = getHeight() - topo - base;
            if (w <= 0 || h <= 0) return;

            int max = 1;
            for (int[] linha : dados) for (int v : linha) max = Math.max(max, v);
            max = (int) Math.ceil(max * 1.1 / 5) * 5;

            g.setColor(Color.DARK_GRAY);
            g.setFont(getFont().deriveFont(Font.BOLD, 14f));
            g.drawString("Faltas de página × número de quadros", esq, 24);
            g.setFont(getFont().deriveFont(12f));
            FontMetrics fm = g.getFontMetrics();

            for (int i = 0; i <= 5; i++) {
                int y = topo + h - h * i / 5;
                g.setColor(new Color(0, 0, 0, 30));
                g.drawLine(esq, y, esq + w, y);
                g.setColor(Color.DARK_GRAY);
                String s = String.valueOf(Math.round(max * i / 5.0));
                g.drawString(s, esq - 8 - fm.stringWidth(s), y + 4);
            }
            g.drawLine(esq, topo, esq, topo + h);
            g.drawLine(esq, topo + h, esq + w, topo + h);

            for (int q = 0; q < maxQuadros; q++) {               // eixo X
                int x = esq + (maxQuadros == 1 ? 0 : w * q / (maxQuadros - 1));
                String s = String.valueOf(q + 1);
                g.drawString(s, x - fm.stringWidth(s) / 2, topo + h + 18);
            }
            String eixoX = "Quadros";
            g.drawString(eixoX, esq + (w - fm.stringWidth(eixoX)) / 2, topo + h + 40);

            for (int a = 0; a < dados.length; a++) {
                // quanto antes o algoritmo, mais grossa a linha: se duas curvas coincidem, as duas continuam visíveis
                int marca = 14 - 3 * a;
                g.setStroke(new BasicStroke(6f - 1.3f * a, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(CORES[a % CORES.length]);
                int xAnt = 0, yAnt = 0;
                for (int q = 0; q < maxQuadros; q++) {
                    int x = esq + w * q / (maxQuadros - 1);
                    int y = topo + h - (int) ((double) dados[a][q] / max * h);
                    if (q > 0) g.drawLine(xAnt, yAnt, x, y);
                    g.fillOval(x - marca / 2, y - marca / 2, marca, marca);
                    xAnt = x;
                    yAnt = y;
                }
                int lx = esq + w - 90 * (dados.length - a);       // legenda
                g.fillRect(lx, 34, 12, 12);
                g.setColor(Color.DARK_GRAY);
                g.drawString(Algoritmos.NOMES[a], lx + 16, 45);
            }
        }
    }
}
