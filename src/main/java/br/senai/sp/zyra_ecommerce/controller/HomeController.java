package br.senai.sp.zyra_ecommerce.controller;

import br.senai.sp.zyra_ecommerce.model.*;
import br.senai.sp.zyra_ecommerce.repository.CarrinhoRepository;
import br.senai.sp.zyra_ecommerce.repository.HistoricoRepository;
import br.senai.sp.zyra_ecommerce.repository.ItemCarrinhoRepository;
import br.senai.sp.zyra_ecommerce.repository.ProdutoRepository;
import br.senai.sp.zyra_ecommerce.service.CarrinhoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/home")
public class HomeController {

    @Autowired
    private CarrinhoRepository carrinhoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CarrinhoService carrinhoService;


    @Autowired
    private HistoricoRepository historicoRepository;
    @Autowired
    private ItemCarrinhoRepository itemCarrinhoRepository;

    @GetMapping
    public String home(Model model) {
        List<Produto> destaques = produtoRepository.findByDestaqueTrue();
        model.addAttribute("produtos", destaques);
        return "index";
    }

    @GetMapping("/roupas")
    public String listarRoupasHome(
            @RequestParam(value = "genero", required = false) String genero,
            @RequestParam(value = "categoria", required = false) String categoria,
            @RequestParam(value = "q", required = false) String termoBusca,
            Model model) {

        System.out.println("Categoria recebida: " + categoria);  // <-- Aqui, no início do método

        List<Produto> roupas;

        if (termoBusca != null && !termoBusca.isEmpty()) {
            roupas = produtoRepository.findByNomeContainingIgnoreCaseOrDescricaoContainingIgnoreCase(termoBusca, termoBusca);
        } else {
            if (categoria != null && !categoria.isEmpty()) {
                if (genero != null && !genero.isEmpty()) {
                    // Filtra pelo subCategoria E gênero
                    roupas = produtoRepository.findBySubCategoriaAndGenero(categoria, genero);
                } else {
                    // Filtra apenas pelo subCategoria
                    roupas = produtoRepository.findBySubCategoria(categoria);
                }
            } else {
                // Se nenhuma categoria for selecionada
                if (genero != null && !genero.isEmpty()) {
                    roupas = produtoRepository.findByCategoriaIdAndGenero("roupas", genero);
                } else {
                    roupas = produtoRepository.findByCategoriaId("roupas");
                }
            }
        }

        model.addAttribute("produtos", roupas);
        model.addAttribute("generoSelecionado", genero);
        model.addAttribute("categoriaSelecionada", categoria);
        model.addAttribute("termoBusca", termoBusca);

        return "pages/roupas";
    }


    @GetMapping("/contato")
    public String contato() {
        return "pages/contato";
    }


    @GetMapping("/acessorios")
    public String acessorio(Model model) {
        List<Produto> produtos = produtoRepository.findByCategoriaIdIgnoreCase("acessorio");
        model.addAttribute("produtos", produtos);
        return "pages/acessorios";
    }





    //Carrinho
    @GetMapping("/carrinho")
    public String carrinho(@AuthenticationPrincipal User loggedUser, Model model) {
        if (loggedUser == null) return "redirect:/login";

        Carrinho carrinho = carrinhoService.getCarrinhoDoUsuario(loggedUser);

        if (carrinho == null || carrinho.getItens().isEmpty()) {
            model.addAttribute("items", java.util.Collections.emptyList());
            model.addAttribute("totalItens", 0);
            model.addAttribute("subtotal", BigDecimal.ZERO);
            model.addAttribute("total", BigDecimal.ZERO);
        }  else {
            // map => DTO (agora seguro porque usamos fetch join)
            model.addAttribute("items", carrinho.getItens().stream()
                    .map(CarrinhoService.ItemCarrinhoDTO::new)
                    .collect(Collectors.toList()));

            model.addAttribute("totalItens", carrinho.getTotalItensQuantidade());
            model.addAttribute("subtotal", carrinho.getTotal());
            model.addAttribute("total", carrinho.getTotal());
        }

        // DEBUG (temporário — remova em produção)
        System.out.println("CARRINHO totalItens=" + model.getAttribute("totalItens")
                + " subtotal=" + model.getAttribute("subtotal"));

        return "pages/carrinho";
    }


    @PostMapping("/alterar-quantidade")
    @ResponseBody
    public Map<String, Object> alterar(
            @AuthenticationPrincipal User user,
            @RequestBody CarrinhoService.AlterarQuantidadeDTO dto
    ) {
        return carrinhoService.alterarQuantidadeAjax(
                user,
                dto.getProdutoId(),
                dto.getDelta()
        );
    }

    @PostMapping("/definir-quantidade")
    @ResponseBody
    public Map<String, Object> definir(
            @AuthenticationPrincipal User user,
            @RequestBody CarrinhoService.DefinirQuantidadeDTO dto
    ) {
        return carrinhoService.definirQuantidadeAjax(
                user,
                dto.getProdutoId(),
                dto.getQuantidade()
        );
    }





    @GetMapping("/popup")
    public String popup() { return "fragments/popup";
    }

    @GetMapping("/produtos/buscar")
    @ResponseBody
    public List<Produto> buscarProdutos(@RequestParam String termo) {
        return produtoRepository.findByNomeContainingIgnoreCase(termo);
    }

    @GetMapping("/compra-realizada")
    public String compraRealizada(Model model, @AuthenticationPrincipal User loggedUser){

        // ✅ Busca o carrinho REAL do usuário
        Carrinho carrinho = carrinhoService.getCarrinhoDoUsuario(loggedUser);

        if (carrinho == null || carrinho.getItens().isEmpty()) {
            model.addAttribute("total", BigDecimal.ZERO);
            return "pages/compra-realizada";
        }

        // ✅ Total REAL — exatamente o mesmo da tela do carrinho
        BigDecimal total = carrinho.getTotal();
        model.addAttribute("total", total);


        // ✅ LIMPAR CORRETAMENTE O CARRINHO (PASSO CRÍTICO)
        for (ItemCarrinho item : carrinho.getItens()) {
            itemCarrinhoRepository.delete(item);
        }

        // ✅ ESVAZIA A LISTA EM MEMÓRIA TAMBÉM
        carrinho.getItens().clear();

        // ✅ SALVA O CARRINHO LIMPO
        carrinhoRepository.save(carrinho);

        return "pages/compra-realizada";
    }


    @GetMapping("central-de-ajuda")
    public String centralDeAjuda(){
        return "pages/central-de-ajuda";
    }
    @GetMapping("politica-de-troca")
    public String politicaDeTroca(){ return "pages/politica-de-troca";
    }
    @GetMapping("termos-de-uso")
    public String termosDeUso(){
        return "pages/termos-de-uso";
    }
    @GetMapping("politica-de-dados")
    public String politicaDeDados(){
        return "pages/politica-de-dados";
    }



}