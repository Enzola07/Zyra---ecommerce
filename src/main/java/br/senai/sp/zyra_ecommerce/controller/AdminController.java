package br.senai.sp.zyra_ecommerce.controller;

import br.senai.sp.zyra_ecommerce.model.Admin;
import br.senai.sp.zyra_ecommerce.model.Role;
import br.senai.sp.zyra_ecommerce.repository.AdminRepository;
import br.senai.sp.zyra_ecommerce.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        model.addAttribute("admin", new Admin());
        return "admin/cadastro";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Admin admin) {
        
        if (admin.getSenha() != null && !admin.getSenha().isEmpty()) {
            admin.getUser().setPassword(bCryptPasswordEncoder.encode(admin.getSenha()));
        }

        admin.getUser().setFirstName(admin.getNome());
        admin.getUser().setEmail(admin.getEmail());
        admin.getUser().setUsername(admin.getEmail());

        Role role = roleRepository.findByName(Admin.ROLE_ADMIN);
        if (role == null) {
            throw new RuntimeException("Role 'ROLE_ADMIN' não encontrada no banco!");
        }
        admin.getUser().getRoles().add(role);

        adminRepository.save(admin);

        return "redirect:/admin/listagem";
    }

    @GetMapping("/listagem")
    public String listagem(Model model) {
        model.addAttribute("admins", adminRepository.findAll());
        return "admin/listagem";
    }

    @GetMapping("/alterar/{id}")
    public String alterar(@PathVariable Long id, Model model) {
        Admin admin = adminRepository.findById(id).orElse(null);
        model.addAttribute("admin", admin);
        return "admin/alterar";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id) {

        Admin admin = adminRepository.findById(id).orElse(null);

        if (admin != null) {

            // Remover vínculo do user com as roles
            admin.getUser().getRoles().clear();

            // Salvar user sem roles
            adminRepository.save(admin);

            // Agora pode deletar admin (não tenta deletar role)
            adminRepository.delete(admin);
        }

        return "redirect:/admin/listagem";
    }
}
