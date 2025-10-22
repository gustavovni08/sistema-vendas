package view;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;

public class MainView extends JFrame {
    private JLabel lblDataHora;

    public MainView() {
        super("Sistema de Vendas");

        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // =====================
        // Barra de menu
        // =====================
        JMenuBar menuBar = new JMenuBar();

// Menu Produtos
        JMenu menuProdutos = new JMenu("Produtos");
        JMenuItem menuProdutoCadastro = new JMenuItem("Cadastro de Produtos");
        menuProdutos.add(menuProdutoCadastro);
        menuBar.add(menuProdutos);

// Menu Vendas
        JMenu menuVendas = new JMenu("Vendas");
        JMenuItem menuVendaCadastro = new JMenuItem("Cadastrar Venda");
        JMenuItem menuVendaListagem = new JMenuItem("Listar Vendas");
        menuVendas.add(menuVendaCadastro);
        menuVendas.add(menuVendaListagem);
        menuBar.add(menuVendas);

        setJMenuBar(menuBar);

        JMenu menuRelatorios = new JMenu("Relatórios");
        JMenuItem menuRelatorioVendas = new JMenuItem("Vendas por Período");
        menuRelatorios.add(menuRelatorioVendas);
        menuBar.add(menuRelatorios);

// =====================
// Ações dos menus
// =====================
        menuProdutoCadastro.addActionListener(e -> {
            ProdutoView produtoView = new ProdutoView();
            produtoView.setVisible(true);
        });

        menuVendaCadastro.addActionListener(e -> {
            CadastroVendaView cadastroVendaView = new CadastroVendaView();
            cadastroVendaView.setVisible(true);
        });

        menuVendaListagem.addActionListener(e -> {
            ListagemVendasView listagemVendasView = new ListagemVendasView();
            listagemVendasView.setVisible(true);
        });


        menuRelatorioVendas.addActionListener(e -> {
            RelatorioVendasView relatorioView = new RelatorioVendasView();
            relatorioView.setVisible(true);
        });
        // =====================
        // Centro - Logo
        // =====================
        JPanel centroPanel = new JPanel(new BorderLayout());
        JLabel lblLogo;

        // 🖼️ Se tiver uma imagem de logo, coloque no caminho abaixo
        // Ex: "src/main/resources/logo.png" ou no mesmo pacote da view
        ImageIcon logoIcon = null;
        try {
            logoIcon = new ImageIcon(getClass().getResource("/logo.png"));
        } catch (Exception e) {
            // Se não encontrar imagem, usa texto estilizado
            logoIcon = null;
        }

        if (logoIcon != null) {
            lblLogo = new JLabel(logoIcon, SwingConstants.CENTER);
        } else {
            lblLogo = new JLabel("SISTEMA VENDAS", SwingConstants.CENTER);
            lblLogo.setFont(new Font("Arial", Font.BOLD, 28));
            lblLogo.setForeground(new Color(30, 30, 30));
        }

        centroPanel.add(lblLogo, BorderLayout.CENTER);
        add(centroPanel, BorderLayout.CENTER);

        // =====================
        // Rodapé
        // =====================
        JPanel rodapePanel = new JPanel(new BorderLayout());
        rodapePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Label da data e hora em tempo real
        lblDataHora = new JLabel("", SwingConstants.LEFT);
        lblDataHora.setFont(new Font("Arial", Font.PLAIN, 12));
        atualizarDataHora();
        iniciarAtualizacaoDataHora();

        // Label de direitos autorais
        int anoAtual = Calendar.getInstance().get(Calendar.YEAR);
        JLabel lblDireitos = new JLabel("© Coastware Technologies " + anoAtual + " - Todos os direitos reservados.", SwingConstants.RIGHT);
        lblDireitos.setFont(new Font("Arial", Font.ITALIC, 12));
        lblDireitos.setForeground(new Color(90, 90, 90));

        rodapePanel.add(lblDataHora, BorderLayout.WEST);
        rodapePanel.add(lblDireitos, BorderLayout.EAST);

        add(rodapePanel, BorderLayout.SOUTH);

        // =====================
        // Ações dos menus
        // =====================

    }

    // =====================
    // Atualização da data/hora
    // =====================
    private void atualizarDataHora() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        lblDataHora.setText("Data/Hora: " + sdf.format(new Date()));
    }

    private void iniciarAtualizacaoDataHora() {
        Timer timer = new Timer(1000, e -> atualizarDataHora());
        timer.start();
    }

    // =====================
    // Main para teste
    // =====================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainView().setVisible(true);
        });
    }
}
