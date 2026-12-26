package tn.iit.stages;

import static org.junit.jupiter.api.Assertions.*;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.jdbc.JdbcDaoImpl;

@SpringBootTest
class AuthentificationTest {
    @Autowired DataSource dataSource;
    @Autowired PasswordEncoder encoder;

    @Test
    void requetesJdbcEtRoles() {
        JdbcDaoImpl jdbc = new JdbcDaoImpl();
        jdbc.setDataSource(dataSource);
        jdbc.setUsersByUsernameQuery("select username, password, actived from users where username = ?");
        jdbc.setAuthoritiesByUsernameQuery("select user_username, roles_role from users_roles where user_username = ?");
        jdbc.setRolePrefix("ROLE_");
        UserDetails utilisateur = jdbc.loadUserByUsername("etudiant1");
        assertTrue(encoder.matches("Etud@2027", utilisateur.getPassword()));
        assertTrue(utilisateur.getAuthorities().stream().anyMatch(a -> "ROLE_ETUDIANT".equals(a.getAuthority())));
    }
}
