package model;

import jakarta.persistence.*;

@Entity
@Table(name = "produtos_vendas")
public class ProdutoVenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "id_produto")
    private Produto produto;

    @ManyToOne
    @JoinColumn(name = "id_venda")
    private Venda venda;

    public ProdutoVenda() {}

    public ProdutoVenda(Produto produto, Venda venda) {
        this.produto = produto;
        this.venda = venda;
    }

    public int getId() { return id; }
    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }
    public Venda getVenda() { return venda; }
    public void setVenda(Venda venda) { this.venda = venda; }


}
