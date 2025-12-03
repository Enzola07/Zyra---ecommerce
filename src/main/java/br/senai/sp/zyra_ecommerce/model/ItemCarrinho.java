package br.senai.sp.zyra_ecommerce.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class ItemCarrinho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carrinho_id", nullable = false)
    private Carrinho carrinho;

    private Integer quantidade;
    private BigDecimal precoUnitario;

    public ItemCarrinho() {
    }

    public ItemCarrinho(Produto produto, Integer quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
        try {
            this.precoUnitario = produto.getPrecoVenda();
        } catch (Exception e) {
            this.precoUnitario = BigDecimal.ZERO;
        }
    }

        // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public Carrinho getCarrinho() {
        return carrinho;
    }

    public void setCarrinho(Carrinho carrinho) {
        this.carrinho = carrinho;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public BigDecimal getSubtotal() {
        if (quantidade == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal precoFinal;

        if (precoUnitario != null && precoUnitario.compareTo(BigDecimal.ZERO) > 0) {
            precoFinal = precoUnitario;
        } else if (produto != null && produto.getPrecoVenda() != null) {
            precoFinal = produto.getPrecoVenda();
        } else {
            precoFinal = BigDecimal.ZERO;
        }

        return precoFinal.multiply(BigDecimal.valueOf(quantidade));
    }

}