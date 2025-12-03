package br.senai.sp.zyra_ecommerce.model;

import br.senai.sp.zyra_ecommerce.repository.ProdutoRepository;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String descricao;
    @DecimalMin("0.1")
    private BigDecimal precoCusto;
    @DecimalMin("0.1")
    private BigDecimal precoVenda;
    private int estoque;
    private String peso;
    private String codigo;
    private String imagemUrl;


    //    Categoria
    private String categoriaId;
    private String subCategoria;
    private String subSubCategoria;
    private String genero;

    private Boolean destaque = false;

    public BigDecimal getPrecoVenda() {
        return precoVenda == null ? new BigDecimal("0.00") : precoVenda;
    }
}

