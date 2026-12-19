package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Assiduité > Configuration.
 * Vérifie le formulaire de création d'une règle sans enregistrer de modification.
 */
class ConfigurationPointageTest extends BaseTest {

    private static final String PAGE_CONFIGURATION = "/Assiduite/ConfigurationPointage";

    private final By titrePage = By.xpath(
            "//*[normalize-space(.)='Règles de pointage']");
    private final By boutonNouvelleRegle = By.xpath(
            "//*[self::button or @role='button'][contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'nouvelle règle')]");
    private final By titreDialog = By.xpath(
            "//*[@role='dialog']//*[normalize-space(.)='Nouvelle règle de pointage']");
    private final By dialog = By.xpath(DIALOG);
    private final By boutonAnnuler = By.xpath(
            "//*[@role='dialog']//button[normalize-space(.)='ANNULER'"
                    + " or normalize-space(.)='Annuler']");

    @Test
    void ouvrirEtVerifierLeFormulaireNouvelleRegle() {
        openPage(PAGE_CONFIGURATION);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titrePage));

        assertTrue(isPresent(boutonNouvelleRegle, 5),
                "Bouton « Nouvelle règle » absent");
        WebElement nouvelleRegle = wait.until(
                ExpectedConditions.elementToBeClickable(boutonNouvelleRegle));
        assertTrue(nouvelleRegle.isEnabled(),
                "Le bouton « Nouvelle règle » doit être actif");
        safeClick(nouvelleRegle);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreDialog));

        assertTrue(driver.findElements(By.xpath(DIALOG + "//input[@type='time']")).size() == 3,
                "Le formulaire doit contenir les trois champs horaires");
        assertTrue(isPresent(By.xpath(DIALOG
                + "//*[contains(normalize-space(.),\"Durée max d'une pause\")]"), 5),
                "Libellé « Durée max d'une pause » absent");
        assertTrue(isPresent(By.xpath(DIALOG
                + "//*[contains(normalize-space(.),'Durée de pause max par jour')]"), 5),
                "Libellé « Durée de pause max par jour » absent");
        assertTrue(isPresent(By.xpath(DIALOG
                + "//*[contains(normalize-space(.),'Durée de travail par jour')]"), 5),
                "Libellé « Durée de travail par jour » absent");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAnnuler)));
        assertTrue(isAbsent(dialog, 5), "Le formulaire de règle de pointage ne s'est pas fermé");
    }
}
