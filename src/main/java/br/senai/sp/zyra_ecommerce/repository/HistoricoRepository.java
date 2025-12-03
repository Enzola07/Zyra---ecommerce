package br.senai.sp.zyra_ecommerce.repository;

import br.senai.sp.zyra_ecommerce.model.Historico;
import br.senai.sp.zyra_ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface HistoricoRepository extends JpaRepository<Historico, Integer> {
    Optional<Historico> findByUser(User user);
}
