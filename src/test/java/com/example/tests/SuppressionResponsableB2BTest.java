package com.example.tests;

import org.junit.jupiter.api.Test;

class SuppressionResponsableB2BTest extends ResponsableB2BTestSupport {

    @Test
    void supprimerUnResponsableB2B() {
        String email = creerResponsableB2B();
        supprimerResponsableB2B(email);
        System.out.println("SUPPRESSION RESPONSABLE B2B OK : " + email);
    }
}
