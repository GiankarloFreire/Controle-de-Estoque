import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InterfaceEstoque extends JFrame {

    // Paleta de cores inspirada no seu style.css
    private static final Color COR_HEADER = new Color(15, 23, 42);      // #0f172a
    private static final Color COR_FUNDO = new Color(248, 250, 252);    // #f8fafc
    private static final Color COR_CARD = Color.WHITE;
    private static final Color COR_BORDA = new Color(226, 232, 240);    // #e2e8f0
    private static final Color COR_PRIMARIA = new Color(37, 99, 235);   // #2563eb
    private static final Color COR_PERIGO = new Color(220, 38, 38);     // #dc2626
    private static final Color COR_TEXTO_ESCURO = new Color(15, 23, 42);
    private static final Color COR_TEXTO_SUAVE = new Color(100, 116, 139);

    // Base de dados utilizando suas classes reais Produto e Fornecedor
    private final List<Produto> listaProdutos = new ArrayList<>();
    private final List<Produto> produtosExibidos = new ArrayList<>();

    // Componentes da interface
    private JLabel lblTotalProdutos;
    private JLabel lblTotalItens;
    private JLabel lblValorTotal;
    private JLabel lblContagemRegistros;

    private JTextField txtNomeProduto;
    private JTextField txtPrecoProduto;
    private JTextField txtQuantidadeProduto;
    private JTextField txtNomeFornecedor;
    private JTextField txtTelefoneFornecedor;

    private JTextField txtBusca;
    private JComboBox<String> cmbFiltroStatus;
    private DefaultTableModel modeloTabela;
    private JTable tabelaProdutos;

    private final NumberFormat moedaBR = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public InterfaceEstoque() {
        carregarDadosIniciais();
        configurarJanela();
        inicializarComponentes();
        atualizarTabelaEMetricas();
    }

    // Carga inicial idêntica ao seu Main.java
    private void carregarDadosIniciais() {
        Fornecedor f1 = new Fornecedor("Distribuidora Silva", "(00) 00000-0000");

        Produto p1 = new Produto("Caderno 10 matérias", 22.50, 40, f1);

        Produto p2 = new Produto();
        p2.setNome("Caneta Esferográfica");
        p2.setPreco(2.00);
        p2.setQuantidade(150);
        p2.setFornecedor(f1);

        listaProdutos.add(p1);
        listaProdutos.add(p2);
    }

    private void configurarJanela() {
        setTitle("Controle de Estoque | Gestão Empresarial");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 760);
        setMinimumSize(new Dimension(960, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COR_FUNDO);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        // 1. Cabeçalho Corporativo
        add(criarHeader(), BorderLayout.NORTH);

        // 2. Área Central com Scroll
        JPanel painelCentral = new JPanel();
        painelCentral.setLayout(new BoxLayout(painelCentral, BoxLayout.Y_AXIS));
        painelCentral.setBackground(COR_FUNDO);
        painelCentral.setBorder(new EmptyBorder(20, 24, 20, 24));

        painelCentral.add(criarPainelMetricas());
        painelCentral.add(Box.createVerticalStrut(18));
        painelCentral.add(criarPainelFormulario());
        painelCentral.add(Box.createVerticalStrut(18));
        painelCentral.add(criarPainelTabela());

        JScrollPane scrollPane = new JScrollPane(painelCentral);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // 3. Rodapé
        add(criarFooter(), BorderLayout.SOUTH);
    }

    private JPanel criarHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COR_HEADER);
        header.setBorder(new EmptyBorder(18, 28, 18, 28));

        JPanel esquerda = new JPanel();
        esquerda.setLayout(new BoxLayout(esquerda, BoxLayout.Y_AXIS));
        esquerda.setOpaque(false);

        JLabel titulo = new JLabel("Controle de Estoque");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Painel Integrado de Gestão de Inventário e Fornecedores");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitulo.setForeground(new Color(148, 163, 184));

        esquerda.add(titulo);
        esquerda.add(Box.createVerticalStrut(3));
        esquerda.add(subtitulo);

        JLabel status = new JLabel("● Sistema Operacional (Java Swing)");
        status.setFont(new Font("SansSerif", Font.BOLD, 12));
        status.setForeground(new Color(52, 211, 153));

        header.add(esquerda, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);

        return header;
    }

    private JPanel criarPainelMetricas() {
        JPanel grid = new JPanel(new GridLayout(1, 3, 18, 0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        lblTotalProdutos = new JLabel("0");
        lblTotalItens = new JLabel("0");
        lblValorTotal = new JLabel("R$ 0,00");

        grid.add(criarCardMetrica("TOTAL DE PRODUTOS", lblTotalProdutos, "Produtos cadastrados no catálogo", COR_TEXTO_ESCURO));
        grid.add(criarCardMetrica("ITENS EM ESTOQUE", lblTotalItens, "Unidades físicas armazenadas", COR_TEXTO_ESCURO));
        grid.add(criarCardMetrica("VALOR TOTAL DO ESTOQUE", lblValorTotal, "Patrimônio acumulado em mercadorias", COR_PRIMARIA));

        return grid;
    }

    private JPanel criarCardMetrica(String titulo, JLabel lblValor, String legenda, Color corValor) {
        JPanel card = criarCardBase();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTitulo.setForeground(COR_TEXTO_SUAVE);

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblValor.setForeground(corValor);

        JLabel lblLegenda = new JLabel(legenda);
        lblLegenda.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblLegenda.setForeground(new Color(148, 163, 184));

        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(6));
        card.add(lblValor);
        card.add(Box.createVerticalStrut(4));
        card.add(lblLegenda);

        return card;
    }

    private JPanel criarPainelFormulario() {
        JPanel card = criarCardBase();
        card.setLayout(new BorderLayout(0, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 235));

        // Título da seção
        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);

        JLabel titulo = new JLabel("Cadastrar Novo Produto");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        titulo.setForeground(COR_TEXTO_ESCURO);

        JLabel subtitulo = new JLabel("Informe os dados cadastrais do item e informações do fornecedor");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitulo.setForeground(COR_TEXTO_SUAVE);

        topo.add(titulo);
        topo.add(Box.createVerticalStrut(2));
        topo.add(subtitulo);

        // Campos em Grid
        JPanel campos = new JPanel(new GridLayout(2, 3, 14, 12));
        campos.setOpaque(false);

        txtNomeProduto = criarCampoTexto();
        txtPrecoProduto = criarCampoTexto();
        txtQuantidadeProduto = criarCampoTexto();
        txtNomeFornecedor = criarCampoTexto();
        txtTelefoneFornecedor = criarCampoTexto();

        campos.add(criarGrupoCampo("Nome do Produto *", txtNomeProduto));
        campos.add(criarGrupoCampo("Preço Unitário (R$) *", txtPrecoProduto));
        campos.add(criarGrupoCampo("Quantidade em Estoque *", txtQuantidadeProduto));
        campos.add(criarGrupoCampo("Nome do Fornecedor", txtNomeFornecedor));
        campos.add(criarGrupoCampo("Telefone do Fornecedor", txtTelefoneFornecedor));
        campos.add(new JLabel()); // Espaço reservado no grid

        // Botões de ação
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoes.setOpaque(false);

        JButton btnCadastrar = new JButton("Cadastrar Produto");
        estilizarBotao(btnCadastrar, COR_PRIMARIA, Color.WHITE);
        btnCadastrar.addActionListener(e -> cadastrarProduto());

        JButton btnLimpar = new JButton("Limpar Formulário");
        estilizarBotao(btnLimpar, Color.WHITE, COR_TEXTO_ESCURO);
        btnLimpar.setBorder(new CompoundBorder(new LineBorder(new Color(203, 213, 225)), new EmptyBorder(8, 16, 8, 16)));
        btnLimpar.addActionListener(e -> limparFormulario());

        botoes.add(btnCadastrar);
        botoes.add(btnLimpar);

        card.add(topo, BorderLayout.NORTH);
        card.add(campos, BorderLayout.CENTER);
        card.add(botoes, BorderLayout.SOUTH);

        return card;
    }

    private JPanel criarPainelTabela() {
        JPanel card = criarCardBase();
        card.setLayout(new BorderLayout(0, 14));

        // Cabeçalho da Tabela + Barra de Busca
        JPanel cabecalhoTabela = new JPanel(new BorderLayout(12, 0));
        cabecalhoTabela.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        JLabel titulo = new JLabel("Produtos em Estoque");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        titulo.setForeground(COR_TEXTO_ESCURO);

        JLabel subtitulo = new JLabel("Acompanhe a disponibilidade, preços e fornecedores");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitulo.setForeground(COR_TEXTO_SUAVE);

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(subtitulo);

        // Filtros
        JPanel barraBusca = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barraBusca.setOpaque(false);

        txtBusca = criarCampoTexto();
        txtBusca.setPreferredSize(new Dimension(240, 34));
        txtBusca.setToolTipText("Buscar por produto ou fornecedor...");
        txtBusca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { atualizarTabelaEMetricas(); }
            public void removeUpdate(DocumentEvent e) { atualizarTabelaEMetricas(); }
            public void changedUpdate(DocumentEvent e) { atualizarTabelaEMetricas(); }
        });

        cmbFiltroStatus = new JComboBox<>(new String[]{
                "Todos os Status", "Em Estoque", "Estoque Baixo", "Esgotado"
        });
        cmbFiltroStatus.setPreferredSize(new Dimension(160, 34));
        cmbFiltroStatus.setBackground(Color.WHITE);
        cmbFiltroStatus.addActionListener(e -> atualizarTabelaEMetricas());

        barraBusca.add(new JLabel("Buscar:"));
        barraBusca.add(txtBusca);
        barraBusca.add(cmbFiltroStatus);

        cabecalhoTabela.add(textos, BorderLayout.WEST);
        cabecalhoTabela.add(barraBusca, BorderLayout.EAST);

        // Modelo da Tabela
        String[] colunas = {"Produto", "Preço Unitário", "Quantidade", "Status", "Fornecedor", "Contato"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaProdutos = new JTable(modeloTabela);
        tabelaProdutos.setRowHeight(36);
        tabelaProdutos.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabelaProdutos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaProdutos.setGridColor(new Color(241, 245, 249));
        tabelaProdutos.setShowVerticalLines(false);

        JTableHeader headerTabela = tabelaProdutos.getTableHeader();
        headerTabela.setFont(new Font("SansSerif", Font.BOLD, 12));
        headerTabela.setBackground(new Color(248, 250, 252));
        headerTabela.setForeground(COR_TEXTO_SUAVE);
        headerTabela.setPreferredSize(new Dimension(0, 36));

        // Renderizador customizado para Status colorido
        tabelaProdutos.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                String status = value != null ? value.toString() : "";

                if ("Esgotado".equals(status)) {
                    lbl.setForeground(new Color(153, 27, 27));
                } else if ("Estoque Baixo".equals(status)) {
                    lbl.setForeground(new Color(146, 64, 14));
                } else {
                    lbl.setForeground(new Color(6, 95, 70));
                }
                return lbl;
            }
        });

        JScrollPane scrollTabela = new JScrollPane(tabelaProdutos);
        scrollTabela.setPreferredSize(new Dimension(0, 220));
        scrollTabela.setBorder(new LineBorder(COR_BORDA));

        // Rodapé da tabela com contagem e botão Excluir
        JPanel rodapeTabela = new JPanel(new BorderLayout());
        rodapeTabela.setOpaque(false);

        lblContagemRegistros = new JLabel("Exibindo todos os produtos");
        lblContagemRegistros.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblContagemRegistros.setForeground(COR_TEXTO_SUAVE);

        JPanel acoesTabela = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoesTabela.setOpaque(false);

        JButton btnConsole = new JButton("Imprimir no Console");
        estilizarBotao(btnConsole, Color.WHITE, COR_TEXTO_ESCURO);
        btnConsole.setBorder(new CompoundBorder(new LineBorder(new Color(203, 213, 225)), new EmptyBorder(6, 12, 6, 12)));
        btnConsole.addActionListener(e -> imprimirSelecionadoNoConsole());

        JButton btnExcluir = new JButton("Excluir Selecionado");
        estilizarBotao(btnExcluir, COR_PERIGO, Color.WHITE);
        btnExcluir.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnExcluir.addActionListener(e -> excluirProdutoSelecionado());

        acoesTabela.add(btnConsole);
        acoesTabela.add(btnExcluir);

        rodapeTabela.add(lblContagemRegistros, BorderLayout.WEST);
        rodapeTabela.add(acoesTabela, BorderLayout.EAST);

        card.add(cabecalhoTabela, BorderLayout.NORTH);
        card.add(scrollTabela, BorderLayout.CENTER);
        card.add(rodapeTabela, BorderLayout.SOUTH);

        return card;
    }

    private JPanel criarFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(new CompoundBorder(
                new LineBorder(COR_BORDA, 1),
                new EmptyBorder(12, 28, 12, 28)
        ));

        JLabel esq = new JLabel("Controle de Estoque © 2026 • Painel Corporativo");
        esq.setFont(new Font("SansSerif", Font.PLAIN, 12));
        esq.setForeground(COR_TEXTO_SUAVE);

        JLabel dir = new JLabel("Programação Orientada a Objetos");
        dir.setFont(new Font("SansSerif", Font.PLAIN, 12));
        dir.setForeground(new Color(148, 163, 184));

        footer.add(esq, BorderLayout.WEST);
        footer.add(dir, BorderLayout.EAST);
        return footer;
    }

    // ================= LÓGICA DE NEGÓCIO INTEGRADA =================

    private void cadastrarProduto() {
        String nome = txtNomeProduto.getText().trim();
        String precoStr = txtPrecoProduto.getText().trim().replace(",", ".");
        String qtdStr = txtQuantidadeProduto.getText().trim();
        String nomeForn = txtNomeFornecedor.getText().trim();
        String telForn = txtTelefoneFornecedor.getText().trim();

        if (nome.isEmpty() || precoStr.isEmpty() || qtdStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, preencha todos os campos obrigatórios (*).",
                    "Campos Obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double preco = Double.parseDouble(precoStr);
            int quantidade = Integer.parseInt(qtdStr);

            if (preco < 0 || quantidade < 0) {
                JOptionPane.showMessageDialog(this,
                        "Preço e quantidade devem conter valores positivos.",
                        "Valor Inválido", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Fornecedor fornecedor = null;
            if (!nomeForn.isEmpty() || !telForn.isEmpty()) {
                fornecedor = new Fornecedor(
                        nomeForn.isEmpty() ? "Não informado" : nomeForn,
                        telForn.isEmpty() ? "-" : telForn
                );
            }

            Produto novoProduto = new Produto(nome, preco, quantidade, fornecedor);
            listaProdutos.add(0, novoProduto);

            // Também chama o método original da sua classe Produto
            novoProduto.exibirInformacoes();

            limparFormulario();
            atualizarTabelaEMetricas();

            JOptionPane.showMessageDialog(this,
                    "Produto \"" + nome + "\" cadastrado com sucesso!",
                    "Cadastro Concluído", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Informe valores numéricos válidos para Preço e Quantidade.",
                    "Erro de Formatação", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirProdutoSelecionado() {
        int linha = tabelaProdutos.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um produto na tabela para excluir.",
                    "Nenhum Item Selecionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Produto produtoAlvo = produtosExibidos.get(linha);
        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Deseja realmente remover o produto \"" + produtoAlvo.getNome() + "\"?",
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);

        if (confirmacao == JOptionPane.YES_OPTION) {
            listaProdutos.remove(produtoAlvo);
            atualizarTabelaEMetricas();
        }
    }

    private void imprimirSelecionadoNoConsole() {
        int linha = tabelaProdutos.getSelectedRow();
        if (linha == -1) {
            System.out.println("=== RELATÓRIO COMPLETO DO ESTOQUE ===");
            for (Produto p : produtosExibidos) {
                p.exibirInformacoes();
            }
        } else {
            produtosExibidos.get(linha).exibirInformacoes();
        }
        JOptionPane.showMessageDialog(this,
                "Informações enviadas para o console usando exibirInformacoes().",
                "Saída no Console", JOptionPane.INFORMATION_MESSAGE);
    }

    private void atualizarTabelaEMetricas() {
        modeloTabela.setRowCount(0);
        produtosExibidos.clear();

        String termo = txtBusca != null ? txtBusca.getText().toLowerCase().trim() : "";
        String filtro = cmbFiltroStatus != null ? (String) cmbFiltroStatus.getSelectedItem() : "Todos os Status";

        for (Produto p : listaProdutos) {
            String nomeProd = p.getNome() != null ? p.getNome() : "";
            String nomeForn = (p.getFornecedor() != null && p.getFornecedor().getNome() != null)
                    ? p.getFornecedor().getNome() : "Não informado";
            String telForn = (p.getFornecedor() != null && p.getFornecedor().getTelefone() != null)
                    ? p.getFornecedor().getTelefone() : "-";

            boolean bateBusca = nomeProd.toLowerCase().contains(termo) || nomeForn.toLowerCase().contains(termo);
            if (!bateBusca) continue;

            String status = obterTextoStatus(p.getQuantidade());
            if (!"Todos os Status".equals(filtro) && !filtro.equals(status)) {
                continue;
            }

            produtosExibidos.add(p);
            modeloTabela.addRow(new Object[]{
                    nomeProd,
                    moedaBR.format(p.getPreco()),
                    p.getQuantidade() + " un.",
                    status,
                    nomeForn,
                    telForn
            });
        }

        // Atualiza métricas globais
        int totalProdutos = listaProdutos.size();
        int totalItens = 0;
        double valorTotal = 0.0;

        for (Produto p : listaProdutos) {
            totalItens += p.getQuantidade();
            valorTotal += p.getQuantidade() * p.getPreco();
        }

        lblTotalProdutos.setText(String.valueOf(totalProdutos));
        lblTotalItens.setText(String.format(new Locale("pt", "BR"), "%,d", totalItens));
        lblValorTotal.setText(moedaBR.format(valorTotal));

        if (totalProdutos == 0) {
            lblContagemRegistros.setText("Nenhum produto cadastrado no catálogo.");
        } else if (produtosExibidos.size() == totalProdutos) {
            lblContagemRegistros.setText("Exibindo todos os " + totalProdutos + " produtos cadastrados");
        } else {
            lblContagemRegistros.setText("Exibindo " + produtosExibidos.size() + " de " + totalProdutos + " produtos");
        }
    }

    private String obterTextoStatus(int quantidade) {
        if (quantidade == 0) return "Esgotado";
        if (quantidade < 50) return "Estoque Baixo";
        return "Em Estoque";
    }

    private void limparFormulario() {
        txtNomeProduto.setText("");
        txtPrecoProduto.setText("");
        txtQuantidadeProduto.setText("");
        txtNomeFornecedor.setText("");
        txtTelefoneFornecedor.setText("");
        txtNomeProduto.requestFocus();
    }

    // ================= MÉTODOS AUXILIARES DE ESTILO =================

    private JPanel criarCardBase() {
        JPanel card = new JPanel();
        card.setBackground(COR_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(COR_BORDA, 1, true),
                new EmptyBorder(18, 20, 18, 20)
        ));
        return card;
    }

    private JPanel criarGrupoCampo(String rotulo, JTextField campo) {
        JPanel grupo = new JPanel(new BorderLayout(0, 5));
        grupo.setOpaque(false);

        JLabel lbl = new JLabel(rotulo);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(new Color(51, 65, 85));

        grupo.add(lbl, BorderLayout.NORTH);
        grupo.add(campo, BorderLayout.CENTER);
        return grupo;
    }

    private JTextField criarCampoTexto() {
        JTextField campo = new JTextField();
        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        campo.setBorder(new CompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return campo;
    }

    private void estilizarBotao(JButton botao, Color fundo, Color texto) {
        botao.setBackground(fundo);
        botao.setForeground(texto);
        botao.setFont(new Font("SansSerif", Font.BOLD, 12));
        botao.setFocusPainted(false);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setBorder(new EmptyBorder(8, 16, 8, 16));
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            InterfaceEstoque app = new InterfaceEstoque();
            app.setVisible(true);
        });
    }
}
