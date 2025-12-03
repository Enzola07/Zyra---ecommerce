package br.senai.sp.zyra_ecommerce.repository;

import java.util.List;

import br.senai.sp.zyra_ecommerce.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findByCategoriaId(String categoriaId);

    List<Produto> findByCategoriaIdAndGenero(String categoriaId, String genero);

    List<Produto> findBySubCategoria(String subCategoria);

    List<Produto> findBySubCategoriaAndGenero(String subCategoria, String genero);

    List<Produto> findByNomeContainingIgnoreCaseOrDescricaoContainingIgnoreCase(String nome, String descricao);

    List<Produto> findByNomeContainingIgnoreCase(String nome);

    List<Produto> findByDestaqueTrue();

    List<Produto> findByCategoriaIdIgnoreCase(String categoriaId);
}