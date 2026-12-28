package tn.iit.stages;

import static org.junit.jupiter.api.Assertions.*;
import javax.sql.DataSource;
import tn.iit.stages.config.SecurityConfig;
import tn.iit.stages.repository.UtilisateurRepository;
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
    @Autowired UtilisateurRepository utilisateurs;

    @Test
    void requetesJdbcEtRoles() {
        JdbcDaoImpl jdbc = new JdbcDaoImpl();
        jdbc.setDataSource(dataSource);
        jdbc.setUsersByUsernameQuery(SecurityConfig.USERS_BY_EMAIL);
        jdbc.setAuthoritiesByUsernameQuery(SecurityConfig.AUTHORITIES_BY_ID);
        jdbc.setRolePrefix("ROLE_");
        UserDetails utilisateur = jdbc.loadUserByUsername("lina.kacem@gmail.com");
        assertEquals(utilisateurs.findByEmailIgnoreCase("lina.kacem@gmail.com").orElseThrow().getId().toString(), utilisateur.getUsername());
        assertTrue(encoder.matches("test.2027", utilisateur.getPassword()));
        assertEquals(1, utilisateur.getAuthorities().size());
        assertEquals("ROLE_ETUDIANT", utilisateur.getAuthorities().iterator().next().getAuthority());
        assertEquals("ROLE_ADMIN", jdbc.loadUserByUsername("admin.pedagogique@gmail.com").getAuthorities().iterator().next().getAuthority());
        assertEquals("ROLE_ENSEIGNANT", jdbc.loadUserByUsername("amine.mansour@gmail.com").getAuthorities().iterator().next().getAuthority());
    }
}
