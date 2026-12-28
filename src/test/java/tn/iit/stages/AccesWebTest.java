package tn.iit.stages;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.csrf.CsrfToken;
import tn.iit.stages.repository.UtilisateurRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import org.springframework.transaction.annotation.Transactional;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AccesWebTest {
    @Autowired MockMvc mvc;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired StageRepository stages;

    @Test
    void apiSansSessionRenvoie401() throws Exception {
        mvc.perform(get("/api/session")).andExpect(status().isUnauthorized());
    }

    @Test
    void pageSsrSansSessionRedirigeVersLogin() throws Exception {
        mvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }
    @Test
    void connexionEmailEtSessionAvecId() throws Exception {
        MvcResult resultat = connexion("lina.kacem@gmail.com", "test.2027");
        MockHttpSession session = (MockHttpSession) resultat.getRequest().getSession(false);
        assertNotNull(session);
        Long id = utilisateurs.findByEmailIgnoreCase("lina.kacem@gmail.com").orElseThrow().getId();
        mvc.perform(get("/api/session").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.intValue()))
                .andExpect(jsonPath("$.email").value("lina.kacem@gmail.com"))
                .andExpect(jsonPath("$.role").value("etudiant"))
                .andExpect(jsonPath("$.username").doesNotExist());
        mvc.perform(get("/api/etudiant/stages").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/stages").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void ancienIdentifiantEtMotDePasseIncorrectRefuses() throws Exception {
        org.junit.jupiter.api.Assertions.assertTrue(
                connexion("etudiant1", "test.2027").getResponse().getRedirectedUrl().endsWith("/login?error"));
        org.junit.jupiter.api.Assertions.assertTrue(
                connexion("lina.kacem@gmail.com", "incorrect").getResponse().getRedirectedUrl().endsWith("/login?error"));
    }

    @Test
    void dashboardEtFormulaireTelephone() throws Exception {
        MockHttpSession session = (MockHttpSession) connexion("admin.pedagogique@gmail.com", "test.2027")
                .getRequest().getSession(false);
        mvc.perform(get("/admin").session(session)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Approuvés")));
        MvcResult page = mvc.perform(get("/admin/entreprises/nouvelle").session(session))
                .andExpect(status().isOk()).andReturn();
        CsrfToken csrf = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());
        mvc.perform(post("/admin/entreprises/enregistrer").session(session)
                .param(csrf.getParameterName(), csrf.getToken())
                .param("nom", "Atlas Services").param("adresse", "Sfax")
                .param("email", "contact@entreprise.tn").param("telephone", "33123456"))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("entreprise", "telephone"));
    }

    @Test
    void rechercheEtPaginationDesListesAdministratives() throws Exception {
        MockHttpSession session = (MockHttpSession) connexion("admin.pedagogique@gmail.com", "test.2027")
                .getRequest().getSession(false);
        MvcResult etudiants = mvc.perform(get("/admin/comptes/etudiants").session(session)
                .param("mc", "KACEM")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("6 éléments par page")))
                .andReturn();
        org.springframework.data.domain.Page<?> comptes = (org.springframework.data.domain.Page<?>)
                etudiants.getModelAndView().getModel().get("pageComptes");
        org.junit.jupiter.api.Assertions.assertEquals(1, comptes.getTotalElements());
        mvc.perform(get("/admin/comptes/enseignants").session(session).param("mc", "amine"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("6 éléments par page")));
        mvc.perform(get("/admin/comptes/etudiants").session(session).param("mc", "inexistant"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Aucun compte trouvé")));
        mvc.perform(get("/admin/stages").session(session).param("statut", "EN_COURS"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("6 éléments par page")));
        mvc.perform(get("/admin/stages").session(session).param("statut", ""))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/stages").session(session).param("statut", "EN_COURS")
                        .param("enseignantId", utilisateurs.findByEmailIgnoreCase("amine.mansour@gmail.com")
                                .orElseThrow().getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.size").value(6))
                .andExpect(jsonPath("$.content[0].statut").value("EN_COURS"));
    }

    @Test
    @Transactional
    void actionsStagesVisiblesEtNavigationExclusive() throws Exception {
        MockHttpSession session = (MockHttpSession) connexion("admin.pedagogique@gmail.com", "test.2027")
                .getRequest().getSession(false);
        Stage stage = stages.findByStatut(StatutStage.PLANIFIE).get(0);
        stage.setDateDebut(java.sql.Date.valueOf(java.time.LocalDate.now().plusDays(1)));
        stage.setDateFin(java.sql.Date.valueOf(java.time.LocalDate.now().plusMonths(1)));
        for (StatutStage statut : StatutStage.values()) {
            stage.setStatut(statut);
            stages.saveAndFlush(stage);
            String html = mvc.perform(get("/admin/stages").session(session)
                    .param("mc", stage.getSujet()))
                    .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            assertFalse(html.contains("aria-label=\"Nouveau statut\""));
            assertTrue(Pattern.compile("<a(?=[^>]*href=\"/admin/stages\")(?=[^>]*class=\"[^\"]*active)[^>]*>")
                    .matcher(html).find());
            assertFalse(Pattern.compile("<a(?=[^>]*href=\"/admin/entreprises\")(?=[^>]*class=\"[^\"]*active)[^>]*>")
                    .matcher(html).find());
            verifierBoutonStatut(html, StatutStage.APPROUVE, statut == StatutStage.PLANIFIE);
            verifierBoutonStatut(html, StatutStage.EN_COURS, false);
            verifierBoutonStatut(html, StatutStage.TERMINE, statut == StatutStage.EN_COURS);
            verifierBoutonStatut(html, StatutStage.ANNULE, statut.estActif());
            assertTrue(Pattern.compile("<a[^>]*aria-label=\"Modifier / affecter\"").matcher(html).find());
        }
        stage.setStatut(StatutStage.APPROUVE);
        stage.setDateDebut(java.sql.Date.valueOf(java.time.LocalDate.now()));
        stages.saveAndFlush(stage);
        String html = mvc.perform(get("/admin/stages").session(session).param("mc", stage.getSujet()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        verifierBoutonStatut(html, StatutStage.EN_COURS, true);
    }

    private void verifierBoutonStatut(String html, StatutStage statut, boolean actif) {
        var bouton = Pattern.compile("<button\\b[^>]*value=\"" + statut.name() + "\"[^>]*>")
                .matcher(html);
        assertTrue(bouton.find(), statut.name());
        assertEquals(!actif, Pattern.compile("\\sdisabled(?:\\s|=|>)")
                .matcher(bouton.group()).find(), statut.name());
    }

    private MvcResult connexion(String email, String password) throws Exception {
        MvcResult page = mvc.perform(get("/login")).andExpect(status().isOk()).andReturn();
        CsrfToken csrf = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());
        assertNotNull(csrf);
        String token = csrf.getToken();
        MockHttpSession session = (MockHttpSession) page.getRequest().getSession(false);
        assertNotNull(session);
        return mvc.perform(post("/login").session(session)
                .param(csrf.getParameterName(), token)
                .param("email", email).param("password", password))
                .andExpect(status().is3xxRedirection()).andReturn();
    }
}
