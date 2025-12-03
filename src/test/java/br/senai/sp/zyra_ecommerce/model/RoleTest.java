package br.senai.sp.zyra_ecommerce.model;

import br.senai.sp.zyra_ecommerce.repository.RoleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RoleTest {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    public void inserirRole() {
        Role role = new Role();
        role.setName("Ximenes");
        roleRepository.save(role);
    }

    @Test
    public void alterarRole() {
        Role role = roleRepository.findById(2L).orElse(null);
        assertNotNull(role,"Não encontrado");
        role.setName("Lucas");
        roleRepository.save(role);
    }

    @Test
    public void excluirRole() {
        Role role = roleRepository.findById(2L).orElse(null);
        roleRepository.delete(role);
    }
    @Test
    void getId() {
    }

    @Test
    void setId() {
    }

    @Test
    void getName() {
    }

    @Test
    void setName() {
    }
}