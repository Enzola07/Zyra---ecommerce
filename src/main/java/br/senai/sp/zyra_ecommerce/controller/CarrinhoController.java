package br.senai.sp.zyra_ecommerce.controller;

import br.senai.sp.zyra_ecommerce.model.Carrinho;
import br.senai.sp.zyra_ecommerce.model.User;
import br.senai.sp.zyra_ecommerce.service.CarrinhoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/cart")
public class CarrinhoController {

    @Autowired
    private CarrinhoService carrinhoService;

    // Classe interna para representar a requisição de atualização de quantidade
    static class UpdateQuantityRequest {
        private Long productId;
        private Integer quantity;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }

    @GetMapping
    public String viewCart(@AuthenticationPrincipal User loggedUser, Model model) {
        if (loggedUser == null) return "redirect:/login";

        Carrinho carrinho = carrinhoService.getCarrinhoDoUsuario(loggedUser);

        if (carrinho == null || carrinho.getItens().isEmpty()) {
            model.addAttribute("items", java.util.Collections.emptyList());
            model.addAttribute("totalItens", 0);
            model.addAttribute("subtotal", BigDecimal.ZERO);
            model.addAttribute("total", BigDecimal.ZERO);
        } else {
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


    @PostMapping("/add")
    public String adicionarAoCarrinho(@AuthenticationPrincipal User loggedUser,
                                      @RequestParam("productId") Long productId,
                                      @RequestParam(value = "quantity", defaultValue = "1") int quantity,
                                      RedirectAttributes ra) {
        try {
            carrinhoService.adicionarProduto(loggedUser, productId, quantity);
            ra.addFlashAttribute("message", "Produto adicionado ao carrinho!");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/produto/" + productId; // Redireciona de volta para a página do produto pelo Id que esta aberto na URL

    }

    @PostMapping("/update")
    @ResponseBody // Para requisições AJAX
    public String updateQuantity(@AuthenticationPrincipal User loggedUser,
                                 @RequestBody UpdateQuantityRequest request) {
        try {
            carrinhoService.atualizarQuantidade(loggedUser, request.getProductId(), request.getQuantity());
            return "success";
        } catch (IllegalArgumentException e) {
            return "error: " + e.getMessage();
        }
    }

    @PostMapping("/remove/{itemId}")
    public String removerItem(@PathVariable Long itemId, @AuthenticationPrincipal User loggedUser, RedirectAttributes ra) {
        try {
            carrinhoService.removerItemDoCarrinho(loggedUser, itemId);
            ra.addFlashAttribute("message", "Item removido do carrinho!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }
}


