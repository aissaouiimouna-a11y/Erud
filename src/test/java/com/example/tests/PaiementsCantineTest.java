package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Cantine > Synthèse des paiements.
 * Vérifie le portail et la sélection d'étudiant sans lancer de recherche ni créer de facture.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PaiementsCantineTest extends BaseTest {

    private static final String PAGE_PAIEMENTS = "/cantine/paiements";

    private final By titrePage = By.xpath(
            "//*[normalize-space(.)='Portail de Gestion des Paiements']");
    private final By rechercheEtudiant = By.xpath(
            "//input[@placeholder='Sélectionner un étudiant...']");
    private final By dates = By.xpath("//input[@type='date']");
    private final By boutonRechercher = By.xpath(
            "//button[contains(@class,'MuiButton-contained') and contains(translate("
                    + "normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
                    + "'rechercher')]");
    private final By boutonReinitialiser = By.xpath(
            "//button[contains(@class,'MuiButton-outlined') and contains(translate("
                    + "normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
                    + "'initialiser')]");
    private final By apercuFacture = By.xpath(
            "//*[normalize-space(.)='Aperçu de la Facture']");
    private final By optionsEtudiant = By.xpath("//*[@role='option']");

    @Test
    @Order(1)
    void lePortailAfficheLesFiltresEtLApercu() {
        ouvrirPortail();

        assertTrue(isVisible(rechercheEtudiant, 5),
                "Sélecteur « Étudiant » absent");
        assertTrue(driver.findElements(dates).stream().filter(WebElement::isDisplayed).count() == 2,
                "Les champs « Début » et « Fin » ne sont pas tous les deux affichés");
        assertTrue(isVisible(boutonRechercher, 5), "Bouton « Rechercher » absent");
        assertTrue(isVisible(boutonReinitialiser, 5), "Bouton « Réinitialiser » absent");
        assertTrue(isVisible(apercuFacture, 5), "Zone « Aperçu de la Facture » absente");
    }

    @Test
    @Order(2)
    void leSelecteurEtudiantProposeDesOptionsSansLancerDeRecherche() {
        ouvrirPortail();

        WebElement etudiant = wait.until(
                ExpectedConditions.elementToBeClickable(rechercheEtudiant));
        safeClick(etudiant);

        assertTrue(isPresent(optionsEtudiant, 5),
                "Aucun étudiant n'est proposé dans le sélecteur");
        assertTrue(driver.findElements(optionsEtudiant).stream()
                .anyMatch(option -> option.isDisplayed() && !option.getText().isBlank()),
                "La liste des étudiants ne contient aucune option visible");

        etudiant.sendKeys(Keys.ESCAPE);
    }

    private void ouvrirPortail() {
        openPage(PAGE_PAIEMENTS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titrePage));
    }
}
