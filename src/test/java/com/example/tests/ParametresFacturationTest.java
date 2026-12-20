package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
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

    private static final String[][] SECTIONS = {
            {"Configuration générale", "Paramètre général"},
            {"TVA", "TABLEAU"},
            {"Droit de timbre", "TABLEAU"},
            {"Retenue à la source", "TABLEAU"},
            {"Conditions de règlement", "TABLEAU"},
            {"Modes de règlement", "TABLEAU"},
            {"Intérêts de retard", "TABLEAU"},
            {"Types de quantité", "TABLEAU"},
            {"Types d'article", "TABLEAU"},
            {"Comptes bancaires", "TABLEAU"},
            {"Numérotation", "Compteurs"},
            {"Thèmes des documents", "Aperçu de la facture"},
            {"Préférences devis", "Devis en français"},
            {"Préférences facture", "Factures en français"},
            {"Préférences inscriptions", "Inscription en français"}
    };

    private static By titreSection(String texte) {
        return By.xpath("//*[self::h1 or self::h2 or self::h3 or self::h4 or self::h5 or self::h6]"
                + "[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈÀ',"
                + "'abcdefghijklmnopqrstuvwxyzéèà')," + xpathLiteral(texte.toLowerCase()) + ")]");
    }

    @Test
    @Order(1)
    void naviguerVersParametres() {
        clickByText("Gestion Administration");
        clickByText("Gestion financière");
        clickByExactText("Facturation");
        clickByExactText("Paramètres");

        wait.until(ExpectedConditions.urlContains("settings"));
        assertTrue(isVisible(textLocator("Configuration générale"), 15),
                "La page 'Configuration générale' devrait s'afficher");
        System.out.println("NAVIGATION OK : Facturation > Paramètres");
    }

    @Test
    @Order(2)
    void afficherConfigurationGenerale() {
        openPage(PAGE);
        assertTrue(isVisible(textLocator("Configuration générale"), 15));
        String[] attendus = {"Pays", "Devise par défaut", "Modalité de paiement par défaut",
                "Conditions de règlement par défaut", "Mode de règlement par défaut",
                "de retard par défaut", "Enregistrer"};
        List<String> manquants = new ArrayList<>();
        for (String texte : attendus) {
            if (!isVisible(textLocatorIgnoreCase(texte), 3)) {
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
        assertTrue(isVisible(textLocator("Configuration générale"), 15));

        for (String[] section : SECTIONS) {
            String nom = section[0];
            String contenuAttendu = section[1];
            clickByExactText(nom);
            assertNoServerErrorPage("section " + nom);
            By contenu = contenuAttendu.equals("TABLEAU")
                    ? By.xpath("//table//thead//th")
                    : titreSection(contenuAttendu);
            assertTrue(isVisible(contenu, 10),
                    "Le contenu attendu devrait s'afficher dans la section '" + nom + "'");
            screenshot("parametres-" + nom.replaceAll("[^A-Za-z0-9]", "_"));
            System.out.println("SECTION OK : " + nom + " -> " + contenuAttendu);
        }
    }
}