package util;

import dao.ProdutoVendaDAO;
import model.ProdutoVenda;
import model.Venda;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RelatorioVendasUtil {

    public static void gerarRelatorioPDF(LocalDate dataInicial, LocalDate dataFinal) {
        try {
            String nomeArquivo = "relatorio_vendas_" + dataInicial + "_a_" + dataFinal + ".pdf";
            Document doc = new Document(PageSize.A4);
            PdfWriter.getInstance(doc, new FileOutputStream(nomeArquivo));
            doc.open();

            // ===== Título =====
            Font fonteTitulo = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
            Paragraph titulo = new Paragraph("Relatório de Vendas", fonteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            doc.add(titulo);

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            doc.add(new Paragraph("Período: " + dataInicial.format(dtf) + " a " + dataFinal.format(dtf)));
            doc.add(new Paragraph("--------------------------------------------------------"));

            // ===== Tabela de itens vendidos =====
            PdfPTable tabela = new PdfPTable(5);
            tabela.setWidthPercentage(100);
            tabela.setWidths(new float[]{2f, 4f, 2f, 2f, 2f}); // id, produto, qtd, unitario, subtotal
            tabela.addCell("ID Venda");
            tabela.addCell("Produto");
            tabela.addCell("Qtd");
            tabela.addCell("Preço Unit.");
            tabela.addCell("Subtotal");

            ProdutoVendaDAO pvDAO = new ProdutoVendaDAO();
            double totalGeral = 0;

            List<ProdutoVenda> produtosVendidos = pvDAO.listarPorPeriodo(dataInicial, dataFinal);

            // Extrai vendas únicas
            Set<Venda> vendasSet = new HashSet<>();
            for (ProdutoVenda pv : produtosVendidos) {
                vendasSet.add(pv.getVenda());
            }
            List<Venda> vendas = new ArrayList<>(vendasSet);

            for (Venda v : vendas) {
                List<ProdutoVenda> itens = pvDAO.listarPorVenda(v.getId());
                for (ProdutoVenda pv : itens) {
                    double subtotal = pv.getProduto().getPreco(); // quantidade fixa
                    totalGeral += subtotal;
                    tabela.addCell(String.valueOf(v.getId()));
                    tabela.addCell(pv.getProduto().getNome());
                    tabela.addCell("1");
                    tabela.addCell(String.format("R$ %.2f", pv.getProduto().getPreco()));
                    tabela.addCell(String.format("R$ %.2f", subtotal));
                }
            }

            doc.add(tabela);
            doc.add(new Paragraph("--------------------------------------------------------"));
            Font fonteTotal = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
            doc.add(new Paragraph(String.format("TOTAL LÍQUIDO: R$ %.2f", totalGeral), fonteTotal));

            doc.add(new Paragraph("\nCoastware Technologies © " + java.time.Year.now().getValue()));

            doc.close();

            // ===== ABRIR PDF NO NAVEGADOR =====
            java.awt.Desktop.getDesktop().browse(new java.io.File(nomeArquivo).toURI());

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao gerar relatório: " + e.getMessage());
        }
    }

}
