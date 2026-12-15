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

    // Estado do Tema (false = Modo Claro, true = Modo Escuro)
    private boolean modoEscuro = false;

    // Cores Fixas de Destaque
    private static final Color COR_PRIMARIA = new Color(37, 99, 235);         // #2563eb
    private static final Color COR_PRIMARIA_DARK = new Color(96, 165, 250);   // #60a5fa
    private static final Color COR_PERIGO = new Color(220, 38, 38);           // #dc2626

    // Paleta Modo Claro
    private static final Color LIGHT_HEADER = new Color(15, 23, 42);          // #0f172a
    private static final Color LIGHT_FUNDO = new Color(248, 250, 252);        // #f8fafc
    private static final Color LIGHT_CARD = Color.WHITE;
    private static final Color LIGHT_BORDA = new Color(226, 232, 240);        // #e2e8f0
    private static final Color LIGHT_BORDA_INPUT = new Color(203, 213, 225);  // #cbd5e1
    private static final Color LIGHT_TEXTO_ESCURO = new Color(15, 23, 42);
    private static final Color LIGHT_TEXTO_MEDIO = new Color(51, 65, 85);
    private static final Color LIGHT_TEXTO_SUAVE = new Color(100, 116, 139);
    private static final Color LIGHT_TABELA_HEADER = new Color(248, 250, 252);
    private static final Color LIGHT_TABELA_GRID = new Color(241, 245, 249);

    // Paleta Modo Escuro
    private static final Color DARK_HEADER = new Color(2, 6, 23);             // #020617
    private static final Color DARK_FUNDO = new Color(15, 23, 42);            // #0f172a
    private static final Color DARK_CARD = new Color(30, 41, 59);             // #1e293b
    private static final Color DARK_INPUT = new Color(15, 23, 42);            // #0f172a
    private static final Color DARK_BORDA = new Color(51, 65, 85);            // #334155
    private static final Color DARK_TEXTO_CLARO = new Color(248, 250, 252);
    private static final Color DARK_TEXTO_MEDIO = new Color(203, 213, 225);
    private static final Color DARK_TEXTO_SUAVE = new Color(148, 163, 184);
    private static final Color DARK_TABELA_HEADER = new Color(15, 23, 42);
    private static final Color DARK_TABELA_GRID = new Color(51, 65, 85);

    // Base de dados das classes reais Produto e Fornecedor
    private final List<Produto> listaProdutos = new ArrayList<>();
    private final List<Produto> produtosExibidos = new ArrayList<>();

    // Referências dos painéis e componentes para troca dinâmica de tema
    private JPanel headerPanel;
    private JPanel painelCentral;
    private JPanel footerPanel;
    private JScrollPane scrollPrincipal;
    private JScrollPane scrollTabela;
    private JButton btnAlternarTema;

    private final List<JPanel> cards = new ArrayList<>();
    private final List<JLabel> labelsTituloSecao = new ArrayList<>();
    private final List<JLabel> labelsSubtituloSecao = new ArrayList<>();
    private final List<JLabel> labelsCampo = new ArrayList<>();
    private final List<JTextField> camposTexto = new ArrayList<>();

    // Componentes funcionais
    private JLabel lblTotalProdutos;
    private JLabel lblTotalItens;
    private JLabel lblValorTotal;
    private JLabel lblContagemRegistros;
    private JLabel lblFooterEsq;
    private JLabel lblFooterDir;

    private JTextField txtNomeProduto;
    private JTextField txtPrecoProduto;
    private JTextField txtQuantidadeProduto;
    private JTextField txtNomeFornecedor;
    private JTextField txtTelefoneFornecedor;

    private JTextField txtBusca;
    private JComboBox<String> cmbFiltroStatus;
    private JButton btnLimpar;
    private JButton btnConsole;
    private DefaultTableModel modeloTabela;
    private JTable tabelaProdutos;

    private final NumberFormat moedaBR = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public InterfaceEstoque() {
        carregarDadosIniciais();
        configurarJanela();
        inicializarComponentes();
        aplicarTema();
        atualizarTabelaEMetricas();
    }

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
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        // 1. Cabeçalho Corporativo
        add(criarHeader(), BorderLayout.NORTH);

        // 2. Área Central com Scroll
        painelCentral = new JPanel();
        painelCentral.setLayout(new BoxLayout(painelCentral, BoxLayout.Y_AXIS));
        painelCentral.setBorder(new EmptyBorder(20, 24, 20, 24));

        painelCentral.add(criarPainelMetricas());
        painelCentral.add(Box.createVerticalStrut(18));
        painelCentral.add(criarPainelFormulario());
        painelCentral.add(Box.createVerticalStrut(18));
        painelCentral.add(criarPainelTabela());

        scrollPrincipal = new JScrollPane(painelCentral);
        scrollPrincipal.setBorder(null);
        scrollPrincipal.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPrincipal, BorderLayout.CENTER);

        // 3. Rodapé
        add(criarFooter(), BorderLayout.SOUTH);
    }

    private JPanel criarHeader() {
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(18, 28, 18, 28));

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

        // Direita: Botão de alternar tema + indicador de status
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        direita.setOpaque(false);

        btnAlternarTema = new JButton("Modo Escuro");
        btnAlternarTema.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnAlternarTema.setFocusPainted(false);
        btnAlternarTema.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAlternarTema.addActionListener(e -> alternarTema());

        JLabel status = new JLabel("● Sistema Operacional");
        status.setFont(new Font("SansSerif", Font.BOLD, 12));
        status.setForeground(new Color(52, 211, 153));

        direita.add(btnAlternarTema);
        direita.add(status);

        headerPanel.add(esquerda, BorderLayout.WEST);
        headerPanel.add(direita, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel criarPainelMetricas() {
        JPanel grid = new JPanel(new GridLayout(1, 3, 18, 0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        lblTotalProdutos = new JLabel("0");
        lblTotalItens = new JLabel("0");
        lblValorTotal = new JLabel("R$ 0,00");

        grid.add(criarCardMetrica("TOTAL DE PRODUTOS", lblTotalProdutos, "Produtos cadastrados no catálogo", false));
        grid.add(criarCardMetrica("ITENS EM ESTOQUE", lblTotalItens, "Unidades físicas armazenadas", false));
        grid.add(criarCardMetrica("VALOR TOTAL DO ESTOQUE", lblValorTotal, "Patrimônio acumulado em mercadorias", true));

        return grid;
    }

    private JPanel criarCardMetrica(String titulo, JLabel lblValor, String legenda, boolean destaque) {
        JPanel card = criarCardBase();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 11));
        labelsSubtituloSecao.add(lblTitulo);

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 24));
        if (!destaque) {
            labelsTituloSecao.add(lblValor);
        }

        JLabel lblLegenda = new JLabel(legenda);
        lblLegenda.setFont(new Font("SansSerif", Font.PLAIN, 11));
        labelsSubtituloSecao.add(lblLegenda);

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

        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);

        JLabel titulo = new JLabel("Cadastrar Novo Produto");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        labelsTituloSecao.add(titulo);

        JLabel subtitulo = new JLabel("Informe os dados cadastrais do item e informações do fornecedor");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labelsSubtituloSecao.add(subtitulo);

        topo.add(titulo);
        topo.add(Box.createVerticalStrut(2));
        topo.add(subtitulo);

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
        campos.add(new JLabel());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoes.setOpaque(false);

        JButton btnCadastrar = new JButton("Cadastrar Produto");
        estilizarBotao(btnCadastrar, COR_PRIMARIA, Color.WHITE);
        btnCadastrar.addActionListener(e -> cadastrarProduto());

        btnLimpar = new JButton("Limpar Formulário");
        estilizarBotao(btnLimpar, Color.WHITE, LIGHT_TEXTO_ESCURO);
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

        JPanel cabecalhoTabela = new JPanel(new BorderLayout(12, 0));
        cabecalhoTabela.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        JLabel titulo = new JLabel("Produtos em Estoque");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        labelsTituloSecao.add(titulo);

        JLabel subtitulo = new JLabel("Acompanhe a disponibilidade, preços e fornecedores");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labelsSubtituloSecao.add(subtitulo);

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(subtitulo);

        JPanel barraBusca = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barraBusca.setOpaque(false);

        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(new Font("SansSerif", Font.BOLD, 12));
        labelsCampo.add(lblBuscar);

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
        cmbFiltroStatus.addActionListener(e -> atualizarTabelaEMetricas());

        barraBusca.add(lblBuscar);
        barraBusca.add(txtBusca);
        barraBusca.add(cmbFiltroStatus);

        cabecalhoTabela.add(textos, BorderLayout.WEST);
        cabecalhoTabela.add(barraBusca, BorderLayout.EAST);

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
        tabelaProdutos.setShowVerticalLines(false);

        JTableHeader headerTabela = tabelaProdutos.getTableHeader();
        headerTabela.setFont(new Font("SansSerif", Font.BOLD, 12));
        headerTabela.setPreferredSize(new Dimension(0, 36));

        // Renderizador customizado para Status colorido adaptado aos dois temas
        tabelaProdutos.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                String status = value != null ? value.toString() : "";

                if (!isSelected) {
                    lbl.setBackground(modoEscuro ? DARK_CARD : LIGHT_CARD);
                }

                if ("Esgotado".equals(status)) {
                    lbl.setForeground(modoEscuro ? new Color(248, 113, 113) : new Color(153, 27, 27));
                } else if ("Estoque Baixo".equals(status)) {
                    lbl.setForeground(modoEscuro ? new Color(251, 191, 36) : new Color(146, 64, 14));
                } else {
                    lbl.setForeground(modoEscuro ? new Color(52, 211, 153) : new Color(6, 95, 70));
                }
                return lbl;
            }
        });

        scrollTabela = new JScrollPane(tabelaProdutos);
        scrollTabela.setPreferredSize(new Dimension(0, 220));

        JPanel rodapeTabela = new JPanel(new BorderLayout());
        rodapeTabela.setOpaque(false);

        lblContagemRegistros = new JLabel("Exibindo todos os produtos");
        lblContagemRegistros.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labelsSubtituloSecao.add(lblContagemRegistros);

        JPanel acoesTabela = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoesTabela.setOpaque(false);

        btnConsole = new JButton("Imprimir no Console");
        estilizarBotao(btnConsole, Color.WHITE, LIGHT_TEXTO_ESCURO);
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
        footerPanel = new JPanel(new BorderLayout());

        lblFooterEsq = new JLabel("Controle de Estoque © 2026 • Painel Corporativo");
        lblFooterEsq.setFont(new Font("SansSerif", Font.PLAIN, 12));

        lblFooterDir = new JLabel("Programação Orientada a Objetos");
        lblFooterDir.setFont(new Font("SansSerif", Font.PLAIN, 12));

        footerPanel.add(lblFooterEsq, BorderLayout.WEST);
        footerPanel.add(lblFooterDir, BorderLayout.EAST);
        return footerPanel;
    }

    // ================= ALTERNÂNCIA DE TEMA (CLARO / ESCURO) =================

    private void alternarTema() {
        modoEscuro = !modoEscuro;
        aplicarTema();
    }

    private void aplicarTema() {
        Color bgHeader = modoEscuro ? DARK_HEADER : LIGHT_HEADER;
        Color bgFundo = modoEscuro ? DARK_FUNDO : LIGHT_FUNDO;
        Color bgCard = modoEscuro ? DARK_CARD : LIGHT_CARD;
        Color bgInput = modoEscuro ? DARK_INPUT : Color.WHITE;
        Color corBorda = modoEscuro ? DARK_BORDA : LIGHT_BORDA;
        Color corBordaInput = modoEscuro ? DARK_BORDA : LIGHT_BORDA_INPUT;
        Color textoPrincipal = modoEscuro ? DARK_TEXTO_CLARO : LIGHT_TEXTO_ESCURO;
        Color textoMedio = modoEscuro ? DARK_TEXTO_MEDIO : LIGHT_TEXTO_MEDIO;
        Color textoSuave = modoEscuro ? DARK_TEXTO_SUAVE : LIGHT_TEXTO_SUAVE;

        // Janela e fundos principais
        getContentPane().setBackground(bgFundo);
        headerPanel.setBackground(bgHeader);
        painelCentral.setBackground(bgFundo);
        scrollPrincipal.getViewport().setBackground(bgFundo);

        // Botão de alternância no cabeçalho
        if (modoEscuro) {
            btnAlternarTema.setText("☀ Modo Claro");
            btnAlternarTema.setBackground(new Color(30, 41, 59));
            btnAlternarTema.setForeground(new Color(250, 204, 21));
            btnAlternarTema.setBorder(new CompoundBorder(
                    new LineBorder(new Color(71, 85, 105), 1, true),
                    new EmptyBorder(6, 14, 6, 14)
            ));
        } else {
            btnAlternarTema.setText("☾ Modo Escuro");
            btnAlternarTema.setBackground(new Color(30, 41, 59));
            btnAlternarTema.setForeground(Color.WHITE);
            btnAlternarTema.setBorder(new CompoundBorder(
                    new LineBorder(new Color(51, 65, 85), 1, true),
                    new EmptyBorder(6, 14, 6, 14)
            ));
        }

        // Cartões
        for (JPanel card : cards) {
            card.setBackground(bgCard);
            card.setBorder(new CompoundBorder(
                    new LineBorder(corBorda, 1, true),
                    new EmptyBorder(18, 20, 18, 20)
            ));
        }

        // Títulos, subtítulos e labels
        for (JLabel lbl : labelsTituloSecao) {
            lbl.setForeground(textoPrincipal);
        }
        for (JLabel lbl : labelsSubtituloSecao) {
            lbl.setForeground(textoSuave);
        }
        for (JLabel lbl : labelsCampo) {
            lbl.setForeground(textoMedio);
        }

        // Destaque do valor total
        lblValorTotal.setForeground(modoEscuro ? COR_PRIMARIA_DARK : COR_PRIMARIA);

        // Campos de texto
        for (JTextField campo : camposTexto) {
            campo.setBackground(bgInput);
            campo.setForeground(textoPrincipal);
            campo.setCaretColor(textoPrincipal);
            campo.setBorder(new CompoundBorder(
                    new LineBorder(corBordaInput, 1, true),
                    new EmptyBorder(6, 10, 6, 10)
            ));
        }

        
        cmbFiltroStatus.setBackground(bgInput);
        cmbFiltroStatus.setForeground(textoPrincipal);

        // Botões secundários
        btnLimpar.setBackground(bgInput);
        btnLimpar.setForeground(textoPrincipal);
        btnLimpar.setBorder(new CompoundBorder(
                new LineBorder(corBordaInput, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));

        btnConsole.setBackground(bgInput);
        btnConsole.setForeground(textoPrincipal);
        btnConsole.setBorder(new CompoundBorder(
                new LineBorder(corBordaInput, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));

        // Tabela
        tabelaProdutos.setBackground(bgCard);
        tabelaProdutos.setForeground(textoPrincipal);
        tabelaProdutos.setGridColor(modoEscuro ? DARK_TABELA_GRID : LIGHT_TABELA_GRID);
        tabelaProdutos.setSelectionBackground(modoEscuro ? new Color(30, 58, 138) : new Color(219, 234, 254));
        tabelaProdutos.setSelectionForeground(modoEscuro ? Color.WHITE : LIGHT_TEXTO_ESCURO);

        JTableHeader headerTabela = tabelaProdutos.getTableHeader();
        headerTabela.setBackground(modoEscuro ? DARK_TABELA_HEADER : LIGHT_TABELA_HEADER);
        headerTabela.setForeground(textoSuave);

        scrollTabela.getViewport().setBackground(bgCard);
        scrollTabela.setBorder(new LineBorder(corBorda));

        // Rodapé
        footerPanel.setBackground(bgCard);
        footerPanel.setBorder(new CompoundBorder(
                new LineBorder(corBorda, 1),
                new EmptyBorder(12, 28, 12, 28)
        ));
        lblFooterEsq.setForeground(textoSuave);
        lblFooterDir.setForeground(textoSuave);

        repaint();
    }

    //  LÓGICA DE NEGÓCIO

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

    //  MÉTODOS AUXILIARES DE ESTILO

    private JPanel criarCardBase() {
        JPanel card = new JPanel();
        cards.add(card);
        return card;
    }

    private JPanel criarGrupoCampo(String rotulo, JTextField campo) {
        JPanel grupo = new JPanel(new BorderLayout(0, 5));
        grupo.setOpaque(false);

        JLabel lbl = new JLabel(rotulo);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        labelsCampo.add(lbl);

        grupo.add(lbl, BorderLayout.NORTH);
        grupo.add(campo, BorderLayout.CENTER);
        return grupo;
    }

    private JTextField criarCampoTexto() {
        JTextField campo = new JTextField();
        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        camposTexto.add(campo);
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
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            InterfaceEstoque app = new InterfaceEstoque();
            app.setVisible(true);
        });
    }
}
