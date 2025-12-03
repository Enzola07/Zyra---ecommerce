package br.senai.sp.zyra_ecommerce.repository;

import br.senai.sp.zyra_ecommerce.model.Carrinho;
import br.senai.sp.zyra_ecommerce.model.ItemCarrinho;
import br.senai.sp.zyra_ecommerce.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ItemCarrinhoRepository extends JpaRepository<ItemCarrinho, Long> {

    Optional<ItemCarrinho> findByCarrinhoAndProduto(Carrinho carrinho, Produto produto);
}