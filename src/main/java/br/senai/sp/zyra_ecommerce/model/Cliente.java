package br.senai.sp.zyra_ecommerce.model;


import br.senai.sp.zyra_ecommerce.repository.RoleRepository;
import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String email;
    private String telefone;
    private Date dataNascimento;
    private String cpf;

    @OneToOne(cascade = CascadeType.ALL)
    public Endereco endereco;

    private String senha;

    @OneToOne(cascade = CascadeType.ALL)
    public User user = new User();

    public static final String ROLE_CLIENTE = "ROLE_CLIENTE";
        public void addRole(RoleRepository roleRepository) {
            Role role = roleRepository.findByName(ROLE_CLIENTE);
            this.getUser().getRoles().add(role);
        }
}
