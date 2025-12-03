package br.senai.sp.zyra_ecommerce.controller;

import br.senai.sp.zyra_ecommerce.model.Cliente;
import br.senai.sp.zyra_ecommerce.model.User;
import br.senai.sp.zyra_ecommerce.repository.ClienteRepository;
import br.senai.sp.zyra_ecommerce.repository.RoleRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/admin/clientes")
public class AdminClienteController {

    @Autowired
    private ClienteRepository clientRepository;

     @Autowired
     private BCryptPasswordEncoder bCryptPasswordEncoder;

     @Autowired
     private RoleRepository roleRepository;


    @GetMapping
    public String listagem(Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();

        model.addAttribute("clientes", clientRepository.findAll());
        return "cliente/listagem";
    }

    // cadastrar cliente
    @PostMapping("/salvar")
    public String salvar(@Valid Cliente cliente, BindingResult result, RedirectAttributes attributes) throws IOException {
        if (result.hasErrors()) {
            return "redirect:/login";
        }

        boolean isUpdate = cliente.getId() != null && clientRepository.existsById(cliente.getId());

        if(!cliente.getSenha().isEmpty()){
            cliente.getUser().setFirstName(cliente.getNome());
            cliente.getUser().setEmail(cliente.getEmail());
            cliente.getUser().setUsername(cliente.getEmail());
            cliente.getUser().setPassword(bCryptPasswordEncoder.encode(cliente.getSenha()));
            cliente.addRole(roleRepository);
        }

         cliente.setSenha(bCryptPasswordEncoder.encode(cliente.getSenha()));
        clientRepository.save(cliente);

        if (isUpdate) {
            attributes.addFlashAttribute("mensagem", "Usuário atualizado com sucesso!");
            return "redirect:/admin/clientes";
        } else {
            attributes.addFlashAttribute("mensagem", "Usuário salvo com sucesso!");
            return "redirect:/login";
        }

    }

    //excluir cliente por id
    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable("id") Long id, RedirectAttributes attributes, ModelMap modelMap) {
        if (clientRepository.existsById(id)) {
            clientRepository.deleteById(id);
            attributes.addFlashAttribute("mensagem", "Usuário excluído com sucesso!");
        } else {
            attributes.addFlashAttribute("mensagem", "Usuário não encontrado!");
        }
        return "redirect:/admin/clientes";
    }

    //alterar cliente por id
    @GetMapping("/alterar/{id}")
    public String Alterar(@PathVariable("id") Long id, Model model) {
        model.addAttribute("cliente", clientRepository.findById(id).get());
        return "cliente/alterar";
    }
}
