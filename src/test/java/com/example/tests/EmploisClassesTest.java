package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Gestion scolaire > Emplois > Emplois des classes.
 * Vérifie le formulaire d'ajout de séance sans enregistrer de modification au planning.
 */
class EmploisClassesTest extends BaseTest {

    private static final String PAGE_EMPLOIS_CLASSES = "/planning/emploisClasse";

    private final By titreListeClasses = By.xpath(
            "//*[normalize-space(.)='Liste des classes']");
    private final By boutonAjouterSeance = By.xpath(
            "//*[self::button or @role='button'][contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'ajouter une session')]");
    private final By titreDialog = By.xpath(
            "//*[@role='dialog']//*[normalize-space(.)='Ajouter séance']");
    private final By dialog = By.xpath(DIALOG);
    private final By boutonAnnuler = By.xpath(
            "//*[@role='dialog']//button[normalize-space(.)='ANNULER'"
                    + " or normalize-space(.)='Annuler']");

    @Test
    void ouvrirEtVerifierLeFormulaireAjouterSeance() {
        openPage(PAGE_EMPLOIS_CLASSES);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreListeClasses));

        assertTrue(isPresent(By.xpath("//input[contains(translate(@placeholder,"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                + "'rechercher une classe')]"), 5),
                "Champ de recherche des classes absent");
        assertTrue(isPresent(textLocatorIgnoreCase("Planning"), 5),
                "Titre « Planning » absent");
        assertTrue(isPresent(textLocatorIgnoreCase("Télécharger"), 5),
                "Action « Télécharger » absente");
        for (String vue : new String[] {"Semaine", "Jour", "Mois"}) {
            assertTrue(isPresent(textLocatorIgnoreCase(vue), 5),
                    "Vue « " + vue + " » absente");
        }

        assertTrue(isPresent(boutonAjouterSeance, 5),
                "Bouton « Ajouter une session » absent");
        WebElement ajouterSeance = wait.until(
                ExpectedConditions.elementToBeClickable(boutonAjouterSeance));
        assertTrue(ajouterSeance.isEnabled(),
                "Le bouton « Ajouter une session » doit être actif");
        safeClick(ajouterSeance);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreDialog));

        assertTrue(isPresent(By.xpath(DIALOG + "//input[@type='number']"), 5),
                "Champ « Durée » absent");
        assertTrue(isPresent(By.xpath(DIALOG + "//input[@type='time']"), 5),
                "Champs horaires absents");
        assertTrue(isPresent(By.xpath(DIALOG + "//*[contains(normalize-space(.),'Jour')]"), 5),
                "Champ « Jour » absent");
        assertTrue(driver.findElements(By.xpath(
                DIALOG + "//*[@role='combobox'] | " + DIALOG + "//select")).size() >= 4,
                "Les sélections Bloc, Salle, Matière et Enseignant ne sont pas toutes présentes");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAnnuler)));
        assertTrue(isAbsent(dialog, 5), "Le formulaire d'ajout de séance ne s'est pas fermé");
    }
}
