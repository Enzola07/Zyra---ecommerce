package br.senai.sp.zyra_ecommerce.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Endereco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique=true)

    private Long id;
    private String cidade;
    private String estado;
    private String cep;
    private String rua;
    private String bairro;
    private String uf;

    private int numero;
    private String complemento;
}
