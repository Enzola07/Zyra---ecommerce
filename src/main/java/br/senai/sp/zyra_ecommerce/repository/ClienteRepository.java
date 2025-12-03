package br.senai.sp.zyra_ecommerce.repository;

import br.senai.sp.zyra_ecommerce.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
