package view;

import dao.ProdutoDAO;
import model.Produto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class ProdutoView extends JFrame {
    private JTextField nomeField, precoField, quantidadeField;
    private JButton salvarBtn, atualizarBtn, excluirBtn;
    private JTable tabelaProdutos;
    private DefaultTableModel modelo;
    private ProdutoDAO produtoDAO;

    public ProdutoView() {
        super("Gerenciamento de Produtos");
        produtoDAO = new ProdutoDAO();

        setLayout(new BorderLayout());
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Painel de formulário
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        formPanel.add(new JLabel("Nome:"));
        nomeField = new JTextField();
        formPanel.add(nomeField);

        formPanel.add(new JLabel("Preço:"));
        precoField = new JTextField();
        formPanel.add(precoField);

        formPanel.add(new JLabel("Quantidade:"));
        quantidadeField = new JTextField();
        formPanel.add(quantidadeField);

        salvarBtn = new JButton("Salvar");
        atualizarBtn = new JButton("Atualizar");
        excluirBtn = new JButton("Excluir");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(salvarBtn);
        buttonPanel.add(atualizarBtn);
        buttonPanel.add(excluirBtn);

        // Tabela
        modelo = new DefaultTableModel(new String[]{"ID", "Nome", "Preço", "Quantidade"}, 0);
        tabelaProdutos = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabelaProdutos);

        add(formPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        carregarProdutos();

        salvarBtn.addActionListener(e -> salvarProduto());
        atualizarBtn.addActionListener(e -> atualizarProduto());
        excluirBtn.addActionListener(e -> excluirProduto());

        tabelaProdutos.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int linha = tabelaProdutos.getSelectedRow();
                nomeField.setText(modelo.getValueAt(linha, 1).toString());
                precoField.setText(modelo.getValueAt(linha, 2).toString());
                quantidadeField.setText(modelo.getValueAt(linha, 3).toString());
            }
        });
    }

    private void carregarProdutos() {
        modelo.setRowCount(0);
        List<Produto> produtos = produtoDAO.listarTodos();
        for (Produto p : produtos) {
            modelo.addRow(new Object[]{p.getId(), p.getNome(), p.getPreco(), p.getQuantidade()});
        }
    }

    private void salvarProduto() {
        try {
            Produto p = new Produto();
            p.setNome(nomeField.getText());
            p.setPreco(Double.parseDouble(precoField.getText()));
            p.setQuantidade(Integer.parseInt(quantidadeField.getText()));

            produtoDAO.salvar(p);
            carregarProdutos();
            limparCampos();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valores numéricos inválidos!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarProduto() {
        int linha = tabelaProdutos.getSelectedRow();
        if (linha != -1) {
            try {
                int id = (int) modelo.getValueAt(linha, 0);
                Produto p = produtoDAO.buscarPorId(id);

                p.setNome(nomeField.getText());
                p.setPreco(Double.parseDouble(precoField.getText()));
                p.setQuantidade(Integer.parseInt(quantidadeField.getText()));

                produtoDAO.atualizar(p);
                carregarProdutos();
                limparCampos();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Valores numéricos inválidos!", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void excluirProduto() {
        int linha = tabelaProdutos.getSelectedRow();
        if (linha != -1) {
            int id = (int) modelo.getValueAt(linha, 0);
            Produto p = produtoDAO.buscarPorId(id);
            if (p != null) {
                produtoDAO.deletar(p);
                carregarProdutos();
                limparCampos();
            }
        }
    }

    private void limparCampos() {
        nomeField.setText("");
        precoField.setText("");
        quantidadeField.setText("");
        tabelaProdutos.clearSelection();
    }
}
