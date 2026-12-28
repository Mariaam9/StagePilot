package tn.iit.stages;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import tn.iit.stages.entity.Entreprise;
import static org.junit.jupiter.api.Assertions.*;

class TelephoneEntrepriseTest {
    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();

    @AfterAll static void fermer() { FACTORY.close(); }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"98123456","22123456","55123456","36123456","42123456",
        "+21698123456","+21622123456","+21655123456","+21636123456","+21642123456"})
    void numerosValides(String numero) {
        Entreprise e = new Entreprise();
        e.setTelephone(numero);
        assertTrue(FACTORY.getValidator().validateProperty(e, "telephone").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"33123456","06123456","71123456","9812345","981234567","+33612345678",
        "+2169812345","21698123456","+216 98123456","98 123 456","36","abcdef12","9812345a"," "})
    void numerosInvalides(String numero) {
        Entreprise e = new Entreprise();
        e.setTelephone(numero);
        assertFalse(FACTORY.getValidator().validateProperty(e, "telephone").isEmpty());
    }
}
