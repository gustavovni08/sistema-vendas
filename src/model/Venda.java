package model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "vendas")
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private double valorTotal;
    private LocalDateTime dataHora = LocalDateTime.now();

    public Venda() {}
    public Venda(double valorTotal) {
        this.valorTotal = valorTotal;
        this.dataHora = LocalDateTime.now();
    }

    public int getId() { return id; }
    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double valorTotal) { this.valorTotal = valorTotal; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}
