package br.senai.sp.zyra_ecommerce.model;

import br.senai.sp.zyra_ecommerce.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    public void inserirUser() {
        User user = new User();
        user.setFirstName("Ximenes");
        user.setEmail("ximenes@gmail.com");
        user.setPassword("123456");
        user.setUsername("Ximenes");
        userRepository.save(user);
    }

    @Test
    public void alterarUser() {
        User user = userRepository.findById(2L).orElse(null);
        assertNotNull(user,"Não encontrado");
        user.setLastName("Lucas");
        userRepository.save(user);
    }

    @Test
    public void excluirUser() {
        User user = userRepository.findById(2L).orElse(null);
        userRepository.delete(user);
    }

    @Test
    void isAccountNonExpired() {
    }

    @Test
    void isAccountNonLocked() {
    }

    @Test
    void isCredentialsNonExpired() {
    }

    @Test
    void isEnabled() {
    }

    @Test
    void getAuthorities() {
    }

    @Test
    void getPassword() {
    }

    @Test
    void getUsername() {
    }

    @Test
    void testIsAccountNonExpired() {
    }

    @Test
    void testIsAccountNonLocked() {
    }

    @Test
    void testIsCredentialsNonExpired() {
    }

    @Test
    void testIsEnabled() {
    }

    @Test
    void getId() {
    }

    @Test
    void getFirstName() {
    }

    @Test
    void getLastName() {
    }

    @Test
    void getEmail() {
    }

    @Test
    void getImage() {
    }

    @Test
    void getusers() {
    }

    @Test
    void setId() {
    }

    @Test
    void setFirstName() {
    }

    @Test
    void setLastName() {
    }

    @Test
    void setEmail() {
    }

    @Test
    void setUsername() {
    }

    @Test
    void setPassword() {
    }

    @Test
    void setImage() {
    }

    @Test
    void setusers() {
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