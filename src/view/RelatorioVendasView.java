package view;

import dao.ProdutoVendaDAO;
import dao.VendaDAO;
import util.RelatorioVendasUtil;

import javax.swing.*;
import java.awt.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class RelatorioVendasView extends JFrame {
    private JSpinner dataInicialSpinner;
    private JSpinner dataFinalSpinner;
    private JButton gerarBtn;

    private VendaDAO vendaDAO;
    private ProdutoVendaDAO produtoVendaDAO;

    public RelatorioVendasView() {
        super("Relatório de Vendas");

        vendaDAO = new VendaDAO();
        produtoVendaDAO = new ProdutoVendaDAO();

        setLayout(new GridBagLayout());
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Data inicial
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Data Inicial:"), gbc);
        dataInicialSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editorInicial = new JSpinner.DateEditor(dataInicialSpinner, "dd/MM/yyyy");
        dataInicialSpinner.setEditor(editorInicial);
        gbc.gridx = 1;
        add(dataInicialSpinner, gbc);

        // Data final
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Data Final:"), gbc);
        dataFinalSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editorFinal = new JSpinner.DateEditor(dataFinalSpinner, "dd/MM/yyyy");
        dataFinalSpinner.setEditor(editorFinal);
        gbc.gridx = 1;
        add(dataFinalSpinner, gbc);

        // Botão gerar
        gerarBtn = new JButton("Gerar Relatório");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        add(gerarBtn, gbc);

        gerarBtn.addActionListener(e -> gerarRelatorio());
    }

    private void gerarRelatorio() {
        try {
            Date dataInicialDate = (Date) dataInicialSpinner.getValue();
            Date dataFinalDate = (Date) dataFinalSpinner.getValue();

            // Converte Date para LocalDate
            LocalDate dataInicial = Instant.ofEpochMilli(dataInicialDate.getTime())
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate dataFinal = Instant.ofEpochMilli(dataFinalDate.getTime())
                    .atZone(ZoneId.systemDefault()).toLocalDate();

            RelatorioVendasUtil.gerarRelatorioPDF(dataInicial, dataFinal);

            JOptionPane.showMessageDialog(this,
                    "Relatório gerado com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao gerar relatório: " + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}
