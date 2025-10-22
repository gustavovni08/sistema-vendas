package view;

import dao.ProdutoVendaDAO;
import dao.VendaDAO;
import model.ProdutoVenda;
import model.Venda;
import model.Produto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DetalheVendaView extends JFrame {
    private JTable tabelaProdutos;
    private DefaultTableModel modelo;
    private JLabel lblTotal;
    private Venda venda;
    private ProdutoVendaDAO produtoVendaDAO;
    private VendaDAO vendaDAO;

    public DetalheVendaView(int idVenda) {
        super("Detalhes da Venda");
        produtoVendaDAO = new ProdutoVendaDAO();
        vendaDAO = new VendaDAO();

        venda = vendaDAO.buscarPorId(idVenda);

        setLayout(new BorderLayout());
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        modelo = new DefaultTableModel(new String[]{"Produto", "Preço", "Qtd", "Subtotal"}, 0);
        tabelaProdutos = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabelaProdutos);

        lblTotal = new JLabel("Total: R$ 0.00", SwingConstants.RIGHT);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 14));
        lblTotal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(scroll, BorderLayout.CENTER);
        add(lblTotal, BorderLayout.SOUTH);

        carregarProdutosVenda(idVenda);

        JButton btnImprimir = new JButton("🖨️ Imprimir Comprovante");
        btnImprimir.addActionListener(e -> {
            util.ComprovanteVendaUtil.gerarComprovante(venda);
        });

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(lblTotal, BorderLayout.CENTER);
        bottomPanel.add(btnImprimir, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

    }

    private void carregarProdutosVenda(int idVenda) {
        modelo.setRowCount(0);
        List<ProdutoVenda> produtosVenda = produtoVendaDAO.listarPorVenda(idVenda);

        double total = 0;

        for (ProdutoVenda pv : produtosVenda) {
            Produto p = pv.getProduto();
            double subtotal = p.getPreco();
            modelo.addRow(new Object[]{
                    p.getNome(),
                    String.format("R$ %.2f", p.getPreco()),
                    String.format("R$ %.2f", subtotal)
            });
            total += subtotal;
        }

        lblTotal.setText(String.format("Total: R$ %.2f", total));
    }
}
