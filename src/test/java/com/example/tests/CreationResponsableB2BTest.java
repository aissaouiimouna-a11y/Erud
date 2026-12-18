package com.example.tests;

import org.junit.jupiter.api.Test;

class CreationResponsableB2BTest extends ResponsableB2BTestSupport {

    @Test
    void creerUnResponsableB2B() {
        String email = creerResponsableB2B();
        System.out.println("CREATION RESPONSABLE B2B OK : " + email);
    }
}
