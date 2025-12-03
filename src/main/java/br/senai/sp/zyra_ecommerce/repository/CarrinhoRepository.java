package br.senai.sp.zyra_ecommerce.repository;

import br.senai.sp.zyra_ecommerce.model.Carrinho;
import br.senai.sp.zyra_ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CarrinhoRepository extends JpaRepository<Carrinho, Long> {
    @Query("select c from Carrinho c " +
            "left join fetch c.itens i " +
            "left join fetch i.produto p " +
            "where c.user = :user")
    Optional<Carrinho> findByUserWithItemsAndProducts(@Param("user") User user);

    Optional<Carrinho> findByUser(User user);
}