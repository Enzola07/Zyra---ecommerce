package br.senai.sp.zyra_ecommerce.controller;

import br.senai.sp.zyra_ecommerce.model.Produto;
import br.senai.sp.zyra_ecommerce.repository.ProdutoRepository;
import br.senai.sp.zyra_ecommerce.util.FileUploadUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;

@Controller
@RequestMapping("/admin/produtos")
public class AdminProdutoController {

    @Autowired
    private ProdutoRepository produtoRepository;


    @GetMapping
    public String listarProdutos(Model model) {
        model.addAttribute("produtos", produtoRepository.findAll());
        return "produtos/listagem";
    }


    @GetMapping("/cadastro")
    public String cadastroProduto(Model model) {
        model.addAttribute("produto", new Produto());
        return "produtos/cadastro";
    }


    @PostMapping("/salvar")
    public String salvar(
            @Valid Produto produto,
            BindingResult result,
            RedirectAttributes attributes,
            @RequestParam(value = "product-image", required = false) MultipartFile multipartFile,
            @RequestParam(value = "imagemAtual", required = false) String imagemAtual,
            @RequestParam(value = "precoVenda", required = false) String precoVenda,
            @RequestParam(value = "precoCusto", required = false) String precoCusto,
            @RequestParam(value = "destaque", required = false) String destaque
    ) throws IOException {

        // Preços
        produto.setPrecoVenda(new BigDecimal(precoVenda.replace(",", ".").trim()));
        produto.setPrecoCusto(new BigDecimal(precoCusto.replace(",", ".").trim()));

        // Checkbox destaque
        produto.setDestaque(destaque != null);

        boolean isUpdate = produto.getId() != null;

        // Trata subCategoria
        if (produto.getSubCategoria() != null) {
            produto.setSubCategoria(produto.getSubCategoria().replace(",", "").trim());
            produto.setSubSubCategoria(produto.getSubSubCategoria().replace(",", "").trim());
        }

        Produto produtoSalvo = produtoRepository.save(produto);

        // ----------- LÓGICA DE IMAGEM -------------
        if (!multipartFile.isEmpty()) {
            // Nova imagem enviada
            String ext = StringUtils.getFilenameExtension(multipartFile.getOriginalFilename());
            String fileName = produtoSalvo.getId() + "." + ext;

            // Atualiza URL da imagem
            produtoSalvo.setImagemUrl("/assets/img/fotos-produtos/" + fileName);
            produtoRepository.save(produtoSalvo);

            // Salva arquivo na pasta
            String uploadPasta = "src/main/resources/static/assets/img/fotos-produtos";
            FileUploadUtil.saveFile(uploadPasta, fileName, multipartFile);

        } else {
            // Nenhuma imagem nova → mantém a antiga
            produtoSalvo.setImagemUrl(imagemAtual);
            produtoRepository.save(produtoSalvo);
        }
        // ----------- FIM LÓGICA DE IMAGEM -----------

        attributes.addFlashAttribute("mensagem",
                produto.getNome() + (isUpdate ? "\" atualizado com sucesso!" : "\" salvo com sucesso!"));

        return "redirect:/admin/produtos";
    }


    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable("id") Long id, RedirectAttributes attributes, ModelMap modelMap) {
        if (produtoRepository.existsById(id)) {
            Produto produto = produtoRepository.findById(id).get();

            // Remove arquivo da imagem
            if (produto.getImagemUrl() != null && !produto.getImagemUrl().isEmpty()) {
                String caminhoImagem = "src/main/resources/static" + produto.getImagemUrl();
                java.io.File imagem = new java.io.File(caminhoImagem);
                if (imagem.exists()) {
                    imagem.delete();
                }
            }

            produtoRepository.deleteById(id);
            attributes.addFlashAttribute("mensagem", "Produto excluído com sucesso!");

        } else {
            attributes.addFlashAttribute("mensagem", "Produto não encontrado!");
        }

        return "redirect:/admin/produtos";
    }


    @GetMapping("/alterar/{id}")
    public String alterar(@PathVariable("id") Long id, Model model) {
        model.addAttribute("produto", produtoRepository.findById(id).get());
        return "produtos/alterar";
    }
}
