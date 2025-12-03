
package br.senai.sp.zyra_ecommerce.service;

import br.senai.sp.zyra_ecommerce.model.Carrinho;
import br.senai.sp.zyra_ecommerce.model.ItemCarrinho;
import br.senai.sp.zyra_ecommerce.model.Produto;
import br.senai.sp.zyra_ecommerce.model.User;
import br.senai.sp.zyra_ecommerce.repository.CarrinhoRepository;
import br.senai.sp.zyra_ecommerce.repository.ItemCarrinhoRepository;
import br.senai.sp.zyra_ecommerce.repository.ProdutoRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class CarrinhoService {

    @Autowired
    private CarrinhoRepository carrinhoRepository;

    @Autowired
    private ItemCarrinhoRepository itemCarrinhoRepository;

    @Autowired
    private ProdutoRepository produtoRepository; // Para buscar o produto

    @Transactional
    public Carrinho getOrCreateCarrinho(User user) {
        return carrinhoRepository.findByUser(user).orElseGet(() -> {
            Carrinho novoCarrinho = new Carrinho();
            novoCarrinho.setUser(user);
            return carrinhoRepository.save(novoCarrinho);
        });
    }

    // ======================= DTOs AJAX =======================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlterarQuantidadeDTO {
        private Long produtoId;
        private int delta;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DefinirQuantidadeDTO {
        private Long produtoId;
        private int quantidade;
    }

// ======================= AJAX - ALTERAR =======================

    @Transactional
    public Map<String, Object> alterarQuantidadeAjax(User user, Long produtoId, int delta) {
        Carrinho carrinho = getOrCreateCarrinho(user);

        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));

        ItemCarrinho item = itemCarrinhoRepository.findByCarrinhoAndProduto(carrinho, produto)
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado no carrinho"));

        int novaQtd = item.getQuantidade() + delta;
        if (novaQtd < 1) novaQtd = 1;

        item.setQuantidade(novaQtd);
        itemCarrinhoRepository.save(item);

        carrinho.setDataAtualizacao(LocalDateTime.now());
        carrinhoRepository.save(carrinho);

        return montarResposta(item, carrinho);
    }

// ======================= AJAX - DEFINIR =======================

    @Transactional
    public Map<String, Object> definirQuantidadeAjax(User user, Long produtoId, int quantidade) {
        Carrinho carrinho = getOrCreateCarrinho(user);

        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));

        ItemCarrinho item = itemCarrinhoRepository.findByCarrinhoAndProduto(carrinho, produto)
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado no carrinho"));

        if (quantidade < 1) quantidade = 1;

        item.setQuantidade(quantidade);
        itemCarrinhoRepository.save(item);

        carrinho.setDataAtualizacao(LocalDateTime.now());
        carrinhoRepository.save(carrinho);

        return montarResposta(item, carrinho);
    }

// ======================= RESPOSTA PADRÃO =======================

    private Map<String, Object> montarResposta(ItemCarrinho item, Carrinho carrinho) {
        Map<String, Object> map = new HashMap<>();
        map.put("produtoId", item.getProduto().getId());
        map.put("quantidade", item.getQuantidade());
        map.put("subtotal", item.getSubtotal());
        map.put("totalCarrinho", carrinho.getTotal());
        map.put("totalItens", carrinho.getTotalItensQuantidade());
        return map;
    }


    @Transactional
    public void adicionarProduto(User user, Long produtoId, int quantidade) {
        Produto produto = produtoRepository.findById(produtoId).orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + produtoId));

        Carrinho carrinho = getOrCreateCarrinho(user);
        Optional<ItemCarrinho> optionalItem = itemCarrinhoRepository.findByCarrinhoAndProduto(carrinho, produto);

        if (optionalItem.isPresent()) {
            // Produto já está no carrinho, atualiza a quantidade
            ItemCarrinho item = optionalItem.get();
            item.setQuantidade(item.getQuantidade() + quantidade);
            itemCarrinhoRepository.save(item);
        } else {
            // Adiciona um novo item ao carrinho
            ItemCarrinho novoItem = new ItemCarrinho(produto, quantidade);
            carrinho.adicionarItem(novoItem);
            itemCarrinhoRepository.save(novoItem); // Salva o item individualmente também
        }
        carrinho.setDataAtualizacao(LocalDateTime.now());
        carrinhoRepository.save(carrinho);
    }

    @Transactional
    public void removerProduto(User user, Long produtoId) {
        Carrinho carrinho = getOrCreateCarrinho(user);
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + produtoId));

        itemCarrinhoRepository.findByCarrinhoAndProduto(carrinho, produto).ifPresent(item -> {
            carrinho.removerItem(item); // Remove da lista do carrinho
            itemCarrinhoRepository.delete(item); // Remove do banco
            carrinho.setDataAtualizacao(LocalDateTime.now());
            carrinhoRepository.save(carrinho);
        });
    }

    @Transactional
    public void atualizarQuantidade(User user, Long produtoId, int novaQuantidade) {
        if (novaQuantidade <= 0) {
            removerProduto(user, produtoId);
            return;
        }

        Carrinho carrinho = getOrCreateCarrinho(user);
        Produto produto = produtoRepository.findById(produtoId).orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + produtoId));

        itemCarrinhoRepository.findByCarrinhoAndProduto(carrinho, produto).ifPresentOrElse(item -> {
            item.setQuantidade(novaQuantidade);
            itemCarrinhoRepository.save(item);
            carrinho.setDataAtualizacao(LocalDateTime.now());
            carrinhoRepository.save(carrinho);
        }, () -> {
            // Se o item não estiver no carrinho e for uma atualização, adicionar
            adicionarProduto(user, produtoId, novaQuantidade);
        });
    }

    @Transactional(readOnly = true)
    public Carrinho getCarrinhoDoUsuario(User user) {
        return carrinhoRepository.findByUserWithItemsAndProducts(user).orElse(null);
    }

    public static class ItemCarrinhoDTO {
        private Long itemId;
        private Long id;
        private String nome;
        private String imagemUrl;
        private BigDecimal preco;
        private Integer quantidade;
        private BigDecimal subtotal;

        public ItemCarrinhoDTO(ItemCarrinho item) {
            this.itemId = item.getId();
            this.id = item.getProduto().getId();
            this.nome = item.getProduto().getNome();
            this.imagemUrl = item.getProduto().getImagemUrl();
            this.preco = item.getPrecoUnitario() != null ? item.getPrecoUnitario() : item.getProduto().getPrecoVenda();
            this.quantidade = item.getQuantidade();
            this.subtotal = item.getSubtotal();
        }




        public Long getItemId() { return itemId; }
        public void setItemId(Long itemId) { this.itemId = itemId; }



        // Getters e Setters (agora em português para convenção Thymeleaf)
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getNome() {
            return nome;
        }  // Mudança chave: getNome() em vez de getName()

        public void setNome(String nome) {
            this.nome = nome;
        }

        public String getImagemUrl() {
            return imagemUrl;
        }  // getImagemUrl()

        public void setImagemUrl(String imagemUrl) {
            this.imagemUrl = imagemUrl;
        }

        public BigDecimal getPreco() {
            return preco;
        }  // getPreco()

        public void setPreco(BigDecimal preco) {
            this.preco = preco;
        }

        public Integer getQuantidade() {
            return quantidade;
        }  // getQuantidade()

        public void setQuantidade(Integer quantidade) {
            this.quantidade = quantidade;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }

        public void setSubtotal(BigDecimal subtotal) {
            this.subtotal = subtotal;
        }
    }

    public static class CarrinhoSummaryDTO {
        private int totalItens;  // Mudança: 'totalItens' em português
        private BigDecimal subtotal;
        private BigDecimal total;  // Agora inicializado

        public CarrinhoSummaryDTO(Carrinho carrinho) {
            this.totalItens = carrinho.getTotalItensQuantidade();  // Assumindo método em Carrinho
            this.subtotal = carrinho.getTotal();  // Subtotal = total (frete grátis)
            this.total = this.subtotal;  // Correção: seta total explicitamente
        }

        // Getters e Setters
        public int getTotalItens() {
            return totalItens;
        }  // getTotalItens()

        public void setTotalItens(int totalItens) {
            this.totalItens = totalItens;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }

        public void setSubtotal(BigDecimal subtotal) {
            this.subtotal = subtotal;
        }

        public BigDecimal getTotal() {
            return total;
        }

        public void setTotal(BigDecimal total) {
            this.total = total;
        }
    }

    @Transactional
    public void removerItemDoCarrinho(User user, Long itemId) {
        ItemCarrinho item = itemCarrinhoRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado: " + itemId));
        Carrinho carrinho = getOrCreateCarrinho(user);
        carrinho.removerItem(item);
        itemCarrinhoRepository.delete(item);
        carrinho.setDataAtualizacao(LocalDateTime.now());
        carrinhoRepository.save(carrinho);
    }

    @Transactional
    public void corrigirPrecosNulos() {
        var itens = itemCarrinhoRepository.findAll();

        for (ItemCarrinho item : itens) {
            if (item.getPrecoUnitario() == null || item.getPrecoUnitario().compareTo(BigDecimal.ZERO) == 0) {
                item.setPrecoUnitario(item.getProduto().getPrecoVenda());
                itemCarrinhoRepository.save(item);
            }
        }
    }

}