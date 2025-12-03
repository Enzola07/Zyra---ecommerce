package br.senai.sp.zyra_ecommerce.repository;

import br.senai.sp.zyra_ecommerce.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {
}
