package util;

import dao.ProdutoVendaDAO;
import model.Produto;
import model.ProdutoVenda;
import model.Venda;

import javax.print.*;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ComprovanteVendaUtil {

    public static void gerarComprovante(Venda venda) {
        try {
            // Monta o texto do recibo
            StringBuilder sb = new StringBuilder();
            sb.append("COASTWARE TECHNOLOGIES\n");
            sb.append("COMPROVANTE DE VENDA\n");
            sb.append("-------------------------------\n");

            String data = venda.getDataHora() != null
                    ? venda.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
                    : "-";
            sb.append("Data: ").append(data).append("\n");
            sb.append("Venda nº: ").append(venda.getId()).append("\n");
            sb.append("-------------------------------\n");

            // Itens da venda
            ProdutoVendaDAO pvDAO = new ProdutoVendaDAO();
            List<ProdutoVenda> itens = pvDAO.listarPorVenda(venda.getId());

            double total = 0;
            for (ProdutoVenda pv : itens) {
                Produto p = pv.getProduto();
                int qtd = 1; // quantidade fixa
                double subtotal = p.getPreco() * qtd;
                total += subtotal;

                // Limita o tamanho do nome do produto
                String nome = p.getNome();
                if (nome.length() > 20) nome = nome.substring(0, 20);

                sb.append(String.format("%-20s %2dx R$%.2f\n", nome, qtd, subtotal));
            }


            sb.append("-------------------------------\n");
            sb.append(String.format("TOTAL: R$ %.2f\n", total));
            sb.append("\nObrigado por comprar conosco!\n");
            sb.append("Coastware Technologies © ").append(java.time.Year.now().getValue()).append("\n\n\n");

            // Converte para bytes
            byte[] dados = sb.toString().getBytes();

            // Busca impressora padrão
            PrintService impressora = PrintServiceLookup.lookupDefaultPrintService();
            if (impressora == null) {
                System.err.println("Nenhuma impressora encontrada!");
                return;
            }

            DocPrintJob job = impressora.createPrintJob();
            Doc doc = new SimpleDoc(dados, DocFlavor.BYTE_ARRAY.AUTOSENSE, null);

            PrintRequestAttributeSet attr = new HashPrintRequestAttributeSet();
            job.print(doc, attr);

            System.out.println("Comprovante enviado para impressão.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
