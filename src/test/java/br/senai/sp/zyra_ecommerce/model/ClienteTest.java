package br.senai.sp.zyra_ecommerce.model;


import br.senai.sp.zyra_ecommerce.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.sql.Date;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ClienteTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @Test
    public void inserirCliente() {
        Cliente cliente = new Cliente();
        cliente.setNome("Ximenes");
        cliente.setEmail("ximenes@gmail.com");
        cliente.setTelefone("123456789");
        cliente.setDataNascimento(Date.valueOf("2000-01-01"));
        cliente.setCpf("491.591.128-40");
        clienteRepository.save(cliente);
    }

    @Test
    public void alterarCliente() {
        Cliente cliente = clienteRepository.findById(2L).orElse(null);
        assertNotNull(cliente,"Não encontrado");
        cliente.setNome("Lucas");
        clienteRepository.save(cliente);
    }

    @Test
    public void excluirCliente() {
        Cliente cliente = clienteRepository.findById(2L).orElse(null);
        clienteRepository.delete(cliente);
    }
    
    @Test
    void getId() {
    }

    @Test
    void getNome() {
    }

    @Test
    void getEmail() {
    }

    @Test
    void getTelefone() {
    }

    @Test
    void getDataNascimento() {
    }

    @Test
    void getCpf() {
    }

    @Test
    void getEndereco() {
    }

    @Test
    void getSenha() {
    }

    @Test
    void setId() {
    }

    @Test
    void setNome() {
    }

    @Test
    void setEmail() {
    }

    @Test
    void setTelefone() {
    }

    @Test
    void setDataNascimento() {
    }

    @Test
    void setCpf() {
    }

    @Test
    void setEndereco() {
    }

    @Test
    void setSenha() {
    }

    @Test
    void testEquals() {
    }

    @Test
    void canEqual() {
    }

    @Test
    void testHashCode() {
    }

    @Test
    void testToString() {
    }
}