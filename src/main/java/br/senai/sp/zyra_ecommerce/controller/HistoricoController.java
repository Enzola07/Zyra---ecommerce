package br.senai.sp.zyra_ecommerce.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import br.senai.sp.zyra_ecommerce.model.User;

@Controller
@RequestMapping("/historicoCompras")
public class HistoricoController {

    @GetMapping
    public String viewHistorico(@AuthenticationPrincipal User loggedUser, Model model) {
        model.addAttribute("user", loggedUser);
        return "pages/historicoCompras";
    }

}
