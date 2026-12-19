package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * LMS > Leçons.
 * Vérifie la liste et le formulaire de création sans enregistrer de leçon.
 */
class LeconsLmsTest extends BaseTest {

    private static final String PAGE_LECONS = "/lms/lessons";

    private final By titreListe = By.xpath(
            "//*[normalize-space(.)='Liste des leçons' or normalize-space(.)='Liste des lecons']");
    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ','abcdefghijklmnopqrstuvwxyzéè'),"
                    + "'ajouter leçon') or contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ','abcdefghijklmnopqrstuvwxyzéè'),"
                    + "'ajouter lecon')]");
    private final By dialog = By.xpath(DIALOG);
    private final By champNomLecon = By.xpath(
            DIALOG + "//input[@placeholder='Ex: Leçon 1' or @placeholder='Ex: Lecon 1']");
    private final By coursAssocies = By.xpath(
            DIALOG + "//*[contains(normalize-space(.),'Cours associés')"
                    + " or contains(normalize-space(.),'Cours associes')]");
    private final By enseignantsAssignes = By.xpath(
            DIALOG + "//*[contains(normalize-space(.),'Enseignants assignés')"
                    + " or contains(normalize-space(.),'Enseignants assignes')]");
    private final By boutonAnnuler = By.xpath(DIALOG
            + "//button[contains(translate(normalize-space(.),'ANNULER','annuler'),'annuler')]");

    @Test
    void listeEtFormulaireDeCreationSontDisponibles() {
        openPage(PAGE_LECONS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreListe));

        assertTrue(isVisible(boutonAjouter, 5), "Bouton « Ajouter leçon » absent");
        assertTrue(isPresent(By.xpath("//input[contains(translate(@placeholder,"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ','abcdefghijklmnopqrstuvwxyzéè'),'recherch')]"), 5),
                "Champ de recherche des leçons absent");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAjouter)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(dialog));

        assertTrue(isVisible(champNomLecon, 5), "Champ du nom de la leçon absent");
        assertTrue(isPresent(coursAssocies, 5), "Section « Cours associés » absente");
        assertTrue(isPresent(enseignantsAssignes, 5),
                "Section « Enseignants assignés » absente");
        assertTrue(isPresent(By.xpath(DIALOG + "//input[@type='checkbox' or @role='switch']"), 5),
                "Option « Leçon gratuite » absente");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAnnuler)));
        assertTrue(isAbsent(dialog, 5), "Le formulaire de création de leçon ne s'est pas fermé");
    }
}
