import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

// ── MODELOS ──────────────────────────────────────────────────

class Funcionario {
    int matricula;
    String nome;
    double salarioBase = 2000.00;

    Funcionario(int matricula, String nome) {
        this.matricula = matricula;
        this.nome = nome;
    }
    double calcularExtras() { return 0; }
    double calcularSalarioFinal() { return salarioBase + calcularExtras(); }
    String getTipo() { return "Padrao"; }
}

class FuncionarioComissionado extends Funcionario {
    double totalVendas, percentual;
    FuncionarioComissionado(int m, String n, double v, double p) {
        super(m, n); totalVendas = v; percentual = p;
    }
    double calcularExtras() { return totalVendas * percentual / 100.0; }
    String getTipo() { return "Comissionado"; }
}

class FuncionarioProducao extends Funcionario {
    int qtdePecas;
    double valorPeca;
    FuncionarioProducao(int m, String n, int q, double v) {
        super(m, n); qtdePecas = q; valorPeca = v;
    }
    double calcularExtras() { return qtdePecas * valorPeca; }
    String getTipo() { return "Producao"; }
}

// ── BOTAO PERSONALIZADO (ignora Look and Feel) ────────────────

class BotaoCustom extends JButton {
    private Color corFundo;
    private Color corHover;git

    BotaoCustom(String texto, Color fundo) {
        super(texto);
        this.corFundo = fundo;
        this.corHover = fundo.darker();
        setUI(new javax.swing.plaf.basic.BasicButtonUI());
        setBackground(fundo);
        setForeground(Color.BLACK);
        setFont(new Font("Arial", Font.BOLD, 13));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                setBackground(corHover);
                repaint();
            }
            public void mouseExited(MouseEvent e) {
                setBackground(corFundo);
                repaint();
            }
        });
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
        g2.dispose();
        super.paintComponent(g);
    }
}

// ── JANELA PRINCIPAL ─────────────────────────────────────────

public class FolhaPagamentoGUI extends JFrame {

    static final Color PRETO       = new Color(18, 18, 18);
    static final Color CINZA_ESC   = new Color(30, 30, 30);
    static final Color CINZA_MED   = new Color(45, 45, 45);
    static final Color CINZA_BORDA = new Color(65, 65, 65);
    static final Color BRANCO      = new Color(230, 230, 230);
    static final Color CINZA_LABEL = new Color(160, 160, 160);
    static final Color AMARELO     = new Color(250, 200, 20);
    static final Color AZUL        = new Color(40, 160, 240);
    static final Color VERMELHO    = new Color(230, 60, 60);
    static final Color VERDE       = new Color(40, 200, 120);

    ArrayList<Funcionario> lista = new ArrayList<>();
    DefaultTableModel modeloTabela;
    JTable tabela;
    JLabel lblTotal;

    public FolhaPagamentoGUI() {
        setTitle("Folha de Pagamento");
        setSize(1000, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PRETO);
        setContentPane(root);

        root.add(cabecalho(), BorderLayout.NORTH);
        root.add(corpo(),     BorderLayout.CENTER);
        root.add(rodape(),    BorderLayout.SOUTH);
    }

    // ── Cabeçalho ──
    JPanel cabecalho() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CINZA_ESC);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0, CINZA_BORDA),
                BorderFactory.createEmptyBorder(16,24,16,24)));

        JLabel t1 = new JLabel("FOLHA DE PAGAMENTO");
        t1.setFont(new Font("Arial", Font.BOLD, 22));
        t1.setForeground(AMARELO);

        JLabel t2 = new JLabel("Sistema de Gestao de Colaboradores");
        t2.setFont(new Font("Arial", Font.PLAIN, 13));
        t2.setForeground(CINZA_LABEL);

        JPanel col = new JPanel(new GridLayout(2,1,0,4));
        col.setOpaque(false);
        col.add(t1); col.add(t2);
        p.add(col, BorderLayout.WEST);
        return p;
    }

    // ── Corpo: esquerda = abas de cadastro | direita = tabela ──
    JSplitPane corpo() {
        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, painelCadastro(), painelTabela());
        sp.setDividerLocation(350);
        sp.setDividerSize(3);
        sp.setBorder(null);
        sp.setBackground(CINZA_BORDA);
        return sp;
    }

    // ── Painel esquerdo com abas ──
    JPanel painelCadastro() {
        JTabbedPane abas = new JTabbedPane();
        abas.setBackground(CINZA_ESC);
        abas.setForeground(BRANCO);
        abas.setFont(new Font("Arial", Font.BOLD, 12));
        abas.addTab("Padrao",       abaPadrao());
        abas.addTab("Comissionado", abaComissionado());
        abas.addTab("Producao",     abaProducao());

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PRETO);
        p.add(abas);
        return p;
    }

    // ── Aba Padrão ──
    JPanel abaPadrao() {
        JPanel p = painelForm();
        JTextField fNome = campo(p, "Nome completo");
        JTextField fMat  = campo(p, "Matricula");
        BotaoCustom btn  = new BotaoCustom("Cadastrar Funcionario Padrao", AMARELO);
        espacoBotao(p, btn);

        btn.addActionListener(e -> {
            try {
                String nome = validaNome(fNome);
                int mat = validaInt(fMat, "Matricula");
                lista.add(new Funcionario(mat, nome));
                fNome.setText(""); fMat.setText("");
                atualizarTabela();
                ok("Funcionario \"" + nome + "\" cadastrado!");
            } catch (Exception ex) { erro(ex.getMessage()); }
        });
        return p;
    }

    // ── Aba Comissionado ──
    JPanel abaComissionado() {
        JPanel p = painelForm();
        JTextField fNome   = campo(p, "Nome completo");
        JTextField fMat    = campo(p, "Matricula");
        JTextField fVendas = campo(p, "Total de vendas (R$)");
        JTextField fPerc   = campo(p, "Comissao (%)");
        BotaoCustom btn    = new BotaoCustom("Cadastrar Comissionado", AMARELO);
        espacoBotao(p, btn);

        btn.addActionListener(e -> {
            try {
                String nome  = validaNome(fNome);
                int mat      = validaInt(fMat, "Matricula");
                double vend  = validaDouble(fVendas, "Vendas");
                double perc  = validaDouble(fPerc, "Comissao");
                lista.add(new FuncionarioComissionado(mat, nome, vend, perc));
                fNome.setText(""); fMat.setText(""); fVendas.setText(""); fPerc.setText("");
                atualizarTabela();
                ok("Comissionado \"" + nome + "\" cadastrado!");
            } catch (Exception ex) { erro(ex.getMessage()); }
        });
        return p;
    }

    // ── Aba Produção ──
    JPanel abaProducao() {
        JPanel p = painelForm();
        JTextField fNome  = campo(p, "Nome completo");
        JTextField fMat   = campo(p, "Matricula");
        JTextField fQtde  = campo(p, "Qtde de pecas");
        JTextField fValor = campo(p, "Valor por peca (R$)");
        BotaoCustom btn   = new BotaoCustom("Cadastrar Producao", AMARELO);
        espacoBotao(p, btn);

        btn.addActionListener(e -> {
            try {
                String nome  = validaNome(fNome);
                int mat      = validaInt(fMat, "Matricula");
                int qtde     = validaInt(fQtde, "Qtde de pecas");
                double valor = validaDouble(fValor, "Valor por peca");
                lista.add(new FuncionarioProducao(mat, nome, qtde, valor));
                fNome.setText(""); fMat.setText(""); fQtde.setText(""); fValor.setText("");
                atualizarTabela();
                ok("Funcionario de producao \"" + nome + "\" cadastrado!");
            } catch (Exception ex) { erro(ex.getMessage()); }
        });
        return p;
    }

    // ── Painel direito: tabela + botoes ──
    JPanel painelTabela() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(PRETO);
        p.setBorder(BorderFactory.createEmptyBorder(12, 8, 10, 12));

        String[] cols = {"Mat.", "Nome", "Tipo", "Sal. Base", "Extras", "Sal. Final"};
        modeloTabela = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tabela = new JTable(modeloTabela);
        tabela.setBackground(CINZA_MED);
        tabela.setForeground(BRANCO);
        tabela.setFont(new Font("Arial", Font.PLAIN, 13));
        tabela.setRowHeight(30);
        tabela.setShowGrid(false);
        tabela.setIntercellSpacing(new Dimension(0, 0));
        tabela.setSelectionBackground(CINZA_BORDA);
        tabela.setSelectionForeground(Color.WHITE);

        JTableHeader h = tabela.getTableHeader();
        h.setBackground(CINZA_ESC);
        h.setForeground(AMARELO);
        h.setFont(new Font("Arial", Font.BOLD, 12));
        h.setPreferredSize(new Dimension(0, 34));
        h.setReorderingAllowed(false);

        // Renderizador de linhas alternadas
        DefaultTableCellRenderer rend = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                                                           boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) {
                    setBackground(CINZA_BORDA);
                } else {
                    setBackground(row % 2 == 0 ? CINZA_MED : new Color(38, 38, 38));
                }
                setForeground(BRANCO);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
        for (int i = 0; i < cols.length; i++)
            tabela.getColumnModel().getColumn(i).setCellRenderer(rend);

        tabela.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(75);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(85);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(CINZA_BORDA));
        scroll.getViewport().setBackground(CINZA_MED);

        // ── Botões EDITAR e EXCLUIR ──
        BotaoCustom btnEditar  = new BotaoCustom("  EDITAR  ", AZUL);
        BotaoCustom btnExcluir = new BotaoCustom("  EXCLUIR  ", VERMELHO);
        BotaoCustom btnTotal   = new BotaoCustom("  Atualizar Total  ", VERDE);

        lblTotal = new JLabel("Total: R$ 0,00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 15));
        lblTotal.setForeground(VERDE);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painelBotoes.setBackground(PRETO);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnTotal);

        JPanel painelSul = new JPanel(new BorderLayout());
        painelSul.setBackground(PRETO);
        painelSul.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        painelSul.add(painelBotoes, BorderLayout.WEST);
        painelSul.add(lblTotal,     BorderLayout.EAST);

        p.add(scroll,    BorderLayout.CENTER);
        p.add(painelSul, BorderLayout.SOUTH);

        // ── Ações ──
        btnEditar.addActionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row < 0) { erro("Clique em uma linha da tabela antes de editar."); return; }
            abrirEdicao(lista.get(row));
        });

        btnExcluir.addActionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row < 0) { erro("Clique em uma linha da tabela antes de excluir."); return; }
            Funcionario f = lista.get(row);
            int r = JOptionPane.showConfirmDialog(this,
                    "Excluir \"" + f.nome + "\"?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                lista.remove(row);
                atualizarTabela();
                ok("Colaborador removido com sucesso.");
            }
        });

        btnTotal.addActionListener(e -> atualizarTabela());
        return p;
    }

    // ── Janela de edição ──
    void abrirEdicao(Funcionario f) {
        JDialog dlg = new JDialog(this, "Editar: " + f.nome, true);
        dlg.setSize(420, 440);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(CINZA_ESC);
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        dlg.setContentPane(p);

        JTextField fNome  = campoEdicao("Nome", f.nome, p);
        JTextField fMat   = campoEdicao("Matricula", String.valueOf(f.matricula), p);
        JTextField fSal   = campoEdicao("Salario Base (R$)", String.format("%.2f", f.salarioBase), p);

        JTextField fExtra1 = null, fExtra2 = null;
        if (f instanceof FuncionarioComissionado fc) {
            fExtra1 = campoEdicao("Total de vendas (R$)", String.format("%.2f", fc.totalVendas), p);
            fExtra2 = campoEdicao("Comissao (%)", String.format("%.2f", fc.percentual), p);
        } else if (f instanceof FuncionarioProducao fp) {
            fExtra1 = campoEdicao("Qtde de pecas", String.valueOf(fp.qtdePecas), p);
            fExtra2 = campoEdicao("Valor por peca (R$)", String.format("%.2f", fp.valorPeca), p);
        }

        p.add(Box.createVerticalStrut(16));
        BotaoCustom btnSalvar = new BotaoCustom("Salvar alteracoes", AMARELO);
        btnSalvar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSalvar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        p.add(btnSalvar);

        final JTextField fe1 = fExtra1, fe2 = fExtra2;
        btnSalvar.addActionListener(e -> {
            try {
                f.nome = validaNomeCampo(fNome);
                f.matricula = validaIntCampo(fMat, "Matricula");
                f.salarioBase = validaDoubleCampo(fSal, "Salario Base");
                if (f instanceof FuncionarioComissionado fc && fe1 != null && fe2 != null) {
                    fc.totalVendas = validaDoubleCampo(fe1, "Vendas");
                    fc.percentual  = validaDoubleCampo(fe2, "Comissao");
                } else if (f instanceof FuncionarioProducao fp && fe1 != null && fe2 != null) {
                    fp.qtdePecas  = validaIntCampo(fe1, "Qtde de pecas");
                    fp.valorPeca  = validaDoubleCampo(fe2, "Valor por peca");
                }
                atualizarTabela();
                dlg.dispose();
                ok("Dados atualizados com sucesso!");
            } catch (Exception ex) { erro(ex.getMessage()); }
        });

        dlg.setVisible(true);
    }

    // ── Rodapé ──
    JPanel rodape() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setBackground(CINZA_ESC);
        p.setBorder(BorderFactory.createMatteBorder(1,0,0,0,CINZA_BORDA));
        JLabel l = new JLabel("Salario Base padrao: R$ 2.000,00  |  Selecione uma linha para usar Editar ou Excluir");
        l.setFont(new Font("Arial", Font.PLAIN, 12));
        l.setForeground(CINZA_LABEL);
        p.add(l);
        return p;
    }

    // ── Helpers de layout ──
    JPanel painelForm() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(PRETO);
        p.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        return p;
    }

    JTextField campo(JPanel p, String rotulo) {
        JLabel lbl = new JLabel(rotulo);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        lbl.setForeground(CINZA_LABEL);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));

        JTextField f = new JTextField();
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setBackground(CINZA_MED);
        f.setForeground(BRANCO);
        f.setCaretColor(AMARELO);
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CINZA_BORDA),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(f);
        p.add(Box.createVerticalStrut(10));
        return f;
    }

    JTextField campoEdicao(String rotulo, String valor, JPanel p) {
        JLabel lbl = new JLabel(rotulo);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        lbl.setForeground(CINZA_LABEL);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(3));

        JTextField f = new JTextField(valor);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setBackground(CINZA_MED);
        f.setForeground(BRANCO);
        f.setCaretColor(AMARELO);
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CINZA_BORDA),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(f);
        p.add(Box.createVerticalStrut(10));
        return f;
    }

    void espacoBotao(JPanel p, BotaoCustom btn) {
        p.add(Box.createVerticalStrut(8));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(btn);
    }

    void atualizarTabela() {
        modeloTabela.setRowCount(0);
        double total = 0;
        for (Funcionario f : lista) {
            modeloTabela.addRow(new Object[]{
                    f.matricula, f.nome, f.getTipo(),
                    String.format("R$ %.2f", f.salarioBase),
                    String.format("R$ %.2f", f.calcularExtras()),
                    String.format("R$ %.2f", f.calcularSalarioFinal())
            });
            total += f.calcularSalarioFinal();
        }
        lblTotal.setText(String.format("Total: R$ %.2f", total));
    }

    // ── Validação ──
    String validaNome(JTextField f) throws Exception {
        String v = f.getText().trim();
        if (v.isEmpty()) throw new Exception("O campo Nome nao pode estar vazio.");
        return v;
    }
    String validaNomeCampo(JTextField f) throws Exception { return validaNome(f); }
    int validaInt(JTextField f, String campo) throws Exception {
        try { return Integer.parseInt(f.getText().trim()); }
        catch (NumberFormatException e) { throw new Exception(campo + " deve ser um numero inteiro."); }
    }
    int validaIntCampo(JTextField f, String campo) throws Exception { return validaInt(f, campo); }
    double validaDouble(JTextField f, String campo) throws Exception {
        try { return Double.parseDouble(f.getText().replace(",",".").trim()); }
        catch (NumberFormatException e) { throw new Exception(campo + " deve ser um numero valido."); }
    }
    double validaDoubleCampo(JTextField f, String campo) throws Exception { return validaDouble(f, campo); }

    void ok(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }
    void erro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        // NÃO usa UIManager do sistema — mantém controle total das cores
        SwingUtilities.invokeLater(() -> new FolhaPagamentoGUI().setVisible(true));
    }
}