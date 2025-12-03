package br.senai.sp.zyra_ecommerce.controller;

import br.senai.sp.zyra_ecommerce.model.Produto;
import br.senai.sp.zyra_ecommerce.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/produto")
public class ProdutoController {

    @Autowired
    private ProdutoRepository produtoRepository;

    // ProdutoController.java
    @GetMapping("/produto/cadastrar-se")
    public String registrarProduto() {
        // lógica para registrar produto

        return "produto/cadastro";
    }

    // AdminProdutoController.java
    @GetMapping("/admin/produto/cadastrar-se")
    public String registrarAdminProduto() {
        // lógica para registrar produto como admin

        return "admin/produto/cadastro";
    }

    @GetMapping("/roupas")
    public String listarRoupas(Model model) {
        List<Produto> roupas = produtoRepository.findByCategoriaId("roupas");
        model.addAttribute("produtos", roupas);
        return "pages/roupas";
    }

    @GetMapping("/{id}")
    public String detalheProduto(@PathVariable Long id, Model model) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + id));
        model.addAttribute("produto", produto);
        return "pages/produto"; // página produto.html
    }

    @GetMapping("/home/roupas")
    public String listarRoupasHome(Model model) {
        List<Produto> roupas = produtoRepository.findBySubCategoria("roupas");
        model.addAttribute("produtos", roupas);
        return "pages/roupas";
    }





}