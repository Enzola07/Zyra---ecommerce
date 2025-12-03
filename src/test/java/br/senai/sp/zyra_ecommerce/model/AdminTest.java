// inserir um administrador com senha criptografada e inserir a role 'ROLE_ADMIN' na tabela 'users_roles'
package br.senai.sp.zyra_ecommerce.model;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootTest
@Transactional
class AdminTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void inserirAdministradorComSenhaCriptografadaERole() {
        String username = "admin@admin.com";
        String rawPassword = "senha123";
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String encoded = encoder.encode(rawPassword);

        // garante que a role exista
        Integer roleCount = jdbc.queryForObject("select count(*) from roles where name = ?", Integer.class, "ROLE_ADMIN");
        if (roleCount == null || roleCount == 0) {
            jdbc.update("insert into roles (name) values (?)", "ROLE_ADMIN");
        }

        // insere o usuário com senha criptografada
        jdbc.update("insert into users (username, password) values (?, ?)", username, encoded);

        // associa a role ao usuário na tabela users_roles usando subselects para ids
        jdbc.update(
                "insert into users_roles (user_id, role_id) values ((select id from users where username = ?), (select id from roles where name = ?))",
                username, "ROLE_ADMIN"
        );

        Integer userCount = jdbc.queryForObject("select count(*) from users where username = ?", Integer.class, username);
        assertEquals(1, userCount);
    }

}