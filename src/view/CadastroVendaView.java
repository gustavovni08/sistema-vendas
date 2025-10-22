package view;

import dao.ProdutoDAO;
import dao.VendaDAO;
import dao.ProdutoVendaDAO;
import model.Produto;
import model.Venda;
import model.ProdutoVenda;
import util.ComprovanteVendaUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CadastroVendaView extends JFrame {
    private JComboBox<Produto> produtoCombo;
    private JTextField quantidadeField;
    private JButton adicionarBtn, finalizarBtn;
    private JTextArea resumoArea;
    private Map<Produto, Integer> itensVenda; // Mapa produto -> quantidade
    private ProdutoDAO produtoDAO;
    private VendaDAO vendaDAO;

    public CadastroVendaView() {
        super("Cadastro de Venda");
        produtoDAO = new ProdutoDAO();
        vendaDAO = new VendaDAO();
        itensVenda = new HashMap<>();

        setLayout(new BorderLayout());
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        produtoCombo = new JComboBox<>();
        for (Produto p : produtoDAO.listarTodos()) {
            produtoCombo.addItem(p);
        }

        quantidadeField = new JTextField(5);
        adicionarBtn = new JButton("Adicionar");
        finalizarBtn = new JButton("Finalizar Venda");
        resumoArea = new JTextArea();
        resumoArea.setEditable(false);

        JPanel formPanel = new JPanel();
        formPanel.add(new JLabel("Produto:"));
        formPanel.add(produtoCombo);
        formPanel.add(new JLabel("Qtd:"));
        formPanel.add(quantidadeField);
        formPanel.add(adicionarBtn);

        add(formPanel, BorderLayout.NORTH);
        add(new JScrollPane(resumoArea), BorderLayout.CENTER);
        add(finalizarBtn, BorderLayout.SOUTH);

        adicionarBtn.addActionListener(e -> adicionarProduto());
        finalizarBtn.addActionListener(e -> finalizarVenda());
    }

    private void adicionarProduto() {
        try {
            Produto produto = (Produto) produtoCombo.getSelectedItem();
            int qtd = Integer.parseInt(quantidadeField.getText());

            if (produto == null) {
                JOptionPane.showMessageDialog(this, "Selecione um produto válido!");
                return;
            }

            if (produto.getQuantidade() < qtd) {
                JOptionPane.showMessageDialog(this,
                        "Estoque insuficiente! Disponível: " + produto.getQuantidade(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            itensVenda.put(produto, itensVenda.getOrDefault(produto, 0) + qtd);
            atualizarResumo();
            quantidadeField.setText("");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Quantidade inválida!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarResumo() {
        resumoArea.setText("");
        double total = 0;

        for (Map.Entry<Produto, Integer> entry : itensVenda.entrySet()) {
            Produto produto = entry.getKey();
            int quantidade = entry.getValue();
            double subtotal = quantidade * produto.getPreco();

            resumoArea.append(produto.getNome() +
                    " - " + quantidade +
                    " x R$ " + produto.getPreco() +
                    " = R$ " + subtotal + "\n");
            total += subtotal;
        }
        resumoArea.append("\nTotal: R$ " + total);
    }

    private void finalizarVenda() {
        if (itensVenda.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Adicione pelo menos um item à venda!",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Venda venda = new Venda();
            venda.setDataHora(LocalDateTime.now());

            double total = 0;
            for (Map.Entry<Produto, Integer> entry : itensVenda.entrySet()) {
                Produto produto = entry.getKey();
                int quantidade = entry.getValue();
                total += quantidade * produto.getPreco();
            }
            venda.setValorTotal(total);

            // Salva a venda
            vendaDAO.salvar(venda);

            // Salva os itens e atualiza estoque
            ProdutoVendaDAO pvDAO = new ProdutoVendaDAO();

            for (Map.Entry<Produto, Integer> entry : itensVenda.entrySet()) {
                Produto produto = entry.getKey();
                int quantidade = entry.getValue();

                ProdutoVenda pv = new ProdutoVenda(produto, venda);
                pvDAO.salvar(pv);

                // Atualiza estoque
                produto.setQuantidade(produto.getQuantidade() - quantidade);
                produtoDAO.atualizar(produto);
            }

            JOptionPane.showMessageDialog(this, "Venda registrada com sucesso!");

            // Pergunta se o usuário deseja imprimir o comprovante
            int opcao = JOptionPane.showConfirmDialog(this,
                    "Deseja imprimir o comprovante da venda?",
                    "Impressão de Comprovante",
                    JOptionPane.YES_NO_OPTION);

            if (opcao == JOptionPane.YES_OPTION) {
                ComprovanteVendaUtil.gerarComprovante(venda);
            }

            itensVenda.clear();
            atualizarResumo();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao finalizar venda: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
