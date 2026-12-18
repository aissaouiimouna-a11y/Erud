package com.example.tests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ModificationResponsableB2BTest extends ResponsableB2BTestSupport {

    private String emailResponsable;

    @Test
    void modifierUnResponsableB2B() {
        emailResponsable = creerResponsableB2B();
        modifierResponsableB2B(emailResponsable);
        System.out.println("MODIFICATION RESPONSABLE B2B OK : " + emailResponsable);
    }

    @AfterEach
    void nettoyerResponsableDeTest() {
        if (emailResponsable != null && isPresent(textLocator(emailResponsable), 2)) {
            supprimerResponsableB2B(emailResponsable);
            System.out.println("NETTOYAGE RESPONSABLE B2B APRÈS MODIFICATION : " + emailResponsable);
        }
    }
}
