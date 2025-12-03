package br.senai.sp.zyra_ecommerce.model;

import br.senai.sp.zyra_ecommerce.repository.RoleRepository;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String email;
    private String senha;

    @OneToOne(cascade = CascadeType.ALL)
    public User user = new User();

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public void addRole(RoleRepository roleRepository) {
        Role role = roleRepository.findByName(ROLE_ADMIN);
        this.getUser().getRoles().add(role);

    }
}
