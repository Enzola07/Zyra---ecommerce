package br.senai.sp.zyra_ecommerce.repository;

import br.senai.sp.zyra_ecommerce.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByName(String roleCliente);
}
