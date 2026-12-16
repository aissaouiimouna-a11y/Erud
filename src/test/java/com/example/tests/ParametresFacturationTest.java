package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Gestion financière > Facturation > Paramètres : navigation, page "Configuration générale",
 * parcours de toutes les sections du menu de gauche (TVA, Droit de timbre, Numérotation, ...).
 * Le bouton ENREGISTRER n'est volontairement pas cliqué (il modifierait la configuration du staging).
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ParametresFacturationTest extends BaseTest {

    private static final String PAGE = "/administration/billing/settings";

    private static final String[] SECTIONS = {
            "Configuration générale", "TVA", "Droit de timbre", "Retenue à la source",
            "Conditions de règlement", "Modes de règlement", "Intérêts de retard",
            "Types de quantité", "Types d'article", "Comptes bancaires",
            "Numérotation", "Thèmes des documents",
            "Préférences devis", "Préférences facture", "Préférences inscriptions"
    };

    @Test
    @Order(1)
    void naviguerVersParametres() {
        clickByText("Gestion Administration");
        clickByText("Gestion financière");
        clickByExactText("Facturation");
        clickByExactText("Paramètres");

        wait.until(ExpectedConditions.urlContains("settings"));
        assertTrue(isPresent(textLocator("Configuration générale"), 15),
                "La page 'Configuration générale' devrait s'afficher");
        System.out.println("NAVIGATION OK : Facturation > Paramètres");
    }

    @Test
    @Order(2)
    void afficherConfigurationGenerale() {
        openPage(PAGE);
        assertTrue(isPresent(textLocator("Configuration générale"), 15));
        String[] attendus = {"Pays", "Devise par défaut", "Modalité de paiement par défaut",
                "Conditions de règlement par défaut", "Mode de règlement par défaut",
                "de retard par défaut", "Enregistrer"};
        List<String> manquants = new ArrayList<>();
        for (String texte : attendus) {
            if (!isPresent(textLocatorIgnoreCase(texte), 3)) {
                manquants.add(texte);
            }
        }
        assertTrue(manquants.isEmpty(), "Éléments absents de la configuration générale : " + manquants);
        System.out.println("CONFIGURATION GÉNÉRALE OK");
    }

    @Test
    @Order(3)
    void parcourirLesSections() {
        openPage(PAGE);
        assertTrue(isPresent(textLocator("Configuration générale"), 15));

        List<String> enEchec = new ArrayList<>();
        for (String section : SECTIONS) {
            try {
                clickByExactText(section);
                pause(1200);
                assertNoServerErrorPage("section " + section);
                screenshot("parametres-" + section.replaceAll("[^A-Za-z0-9]", "_"));

                StringBuilder titres = new StringBuilder();
                for (WebElement h : driver.findElements(By.cssSelector("h1,h2,h3,h4,h5,h6"))) {
                    if (h.isDisplayed() && !h.getText().trim().isEmpty()) {
                        titres.append("[").append(h.getText().trim()).append("] ");
                    }
                }
                System.out.println("SECTION OK : " + section + " -> titres : " + titres);
            } catch (Throwable e) {
                enEchec.add(section);
                System.out.println("SECTION EN ÉCHEC : " + section + " -> " + e.getClass().getSimpleName());
            }
        }
        assertTrue(enEchec.isEmpty(), "Sections impossibles à ouvrir : " + enEchec);
    }
}