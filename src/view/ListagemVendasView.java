package view;

import dao.VendaDAO;
import model.Venda;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ListagemVendasView extends JFrame {
    private JTable tabelaVendas;
    private DefaultTableModel modelo;
    private VendaDAO vendaDAO;

    public ListagemVendasView() {
        super("Listagem de Vendas");
        vendaDAO = new VendaDAO();

        setLayout(new BorderLayout());
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        modelo = new DefaultTableModel(new String[]{"ID", "Data", "Total"}, 0);
        tabelaVendas = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabelaVendas);

        add(scroll, BorderLayout.CENTER);
        carregarVendas();

        tabelaVendas.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int linha = tabelaVendas.getSelectedRow();
                if (linha != -1) {
                    int idVenda = (int) modelo.getValueAt(linha, 0);
                    abrirDetalheVenda(idVenda);
                }
            }
        });
    }

    private void carregarVendas() {
        modelo.setRowCount(0);
        List<Venda> vendas = vendaDAO.listarTodas();
        for (Venda v : vendas) {
            modelo.addRow(new Object[]{
                    v.getId(),
                    v.getDataHora(),
                    String.format("R$ %.2f", v.getValorTotal())
            });
        }
    }

    private void abrirDetalheVenda(int idVenda) {
        new DetalheVendaView(idVenda).setVisible(true);
    }
}
