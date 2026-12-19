package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Transport > Gestion des trajets.
 * Vérifie le formulaire d'ajout sans créer de trajet sur le staging.
 */
class GestionTrajetsTest extends BaseTest {

    private static final String PAGE_TRAJETS = "/gestion-bus/trajet";

    private final By titrePage = By.xpath(
            "//*[contains(normalize-space(.),'Gestion des trajets')]");
    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'ajouter un trajet')]");
    private final By titreDialog = By.xpath(
            "//*[@role='dialog']//*[normalize-space(.)='Ajouter un nouveau trajet']");
    private final By dialog = By.xpath(DIALOG);
    private final By champDate = By.xpath(DIALOG + "//input[@type='date']");
    private final By champHeure = By.xpath(DIALOG + "//input[@type='time']");
    private final By pointDepart = By.xpath(DIALOG + "//input[@placeholder='Ex : Gare centrale'"
            + " or @placeholder='Ex: Gare centrale']");
    private final By destination = By.xpath(DIALOG
            + "//input[@placeholder='Ex : Campus universitaire'"
            + " or @placeholder='Ex: Campus universitaire']");
    private final By selectionBus = By.xpath(DIALOG + "//input[@role='combobox']");
    private final By capaciteTrajet = By.xpath(DIALOG
            + "//*[contains(normalize-space(.),'Capacité du trajet')]");
    private final By boutonAnnuler = By.xpath(
            "//*[@role='dialog']//button[normalize-space(.)='Annuler']");

    @Test
    void formulaireAjouterTrajetAfficheLesChamps() {
        openPage(PAGE_TRAJETS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titrePage));

        assertTrue(isVisible(boutonAjouter, 5), "Bouton « Ajouter un trajet » absent");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAjouter)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreDialog));

        assertTrue(isVisible(champDate, 5), "Champ « Date du trajet » absent");
        assertTrue(isVisible(champHeure, 5), "Champ « Heure de départ » absent");
        assertTrue(isVisible(pointDepart, 5), "Champ « Point de départ » absent");
        assertTrue(isVisible(destination, 5), "Champ « Destination » absent");
        assertTrue(isPresent(selectionBus, 5), "Sélecteur de bus absent");
        assertTrue(isPresent(capaciteTrajet, 5), "Zone « Capacité du trajet » absente");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAnnuler)));
        assertTrue(isAbsent(dialog, 5), "Le formulaire d'ajout de trajet ne s'est pas fermé");
    }
}
