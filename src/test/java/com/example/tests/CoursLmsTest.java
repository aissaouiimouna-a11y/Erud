package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * LMS > Cours.
 * Vérifie la liste et les actions disponibles sans modifier les cours existants.
 */
class CoursLmsTest extends BaseTest {

    private static final String PAGE_COURS = "/lms/cours";

    private final By titreListe = By.xpath(
            "//*[normalize-space(.)='Liste des cours']");
    private final By recherche = By.xpath(
            "//input[contains(translate(@placeholder,"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'recherch')]");
    private final By enteteNomCours = By.xpath(
            "//table//th[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'nom du cours')]");
    private final By enteteModules = By.xpath(
            "//table//th[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'modules')]");
    private final By enteteAction = By.xpath(
            "//table//th[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'action')]");
    private final By lignesCours = By.xpath("//table//tbody//tr");
    private final By actionsCours = By.xpath(
            "//table//tbody//tr[.//td]//*["
                    + "@id='view-enterprise-page' or @id='edit-enterprise-page' "
                    + "or @id='delete-enterprise' or @aria-label='Consulter' "
                    + "or @aria-label='Modifier' or @aria-label='Supprimer' "
                    + "or @data-testid='VisibilityIcon' or @data-testid='EditIcon' "
                    + "or @data-testid='DeleteIcon']");

    @Test
    void listeAfficheLesCoursLaRechercheEtLesActions() {
        openPage(PAGE_COURS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreListe));
        wait.until(ExpectedConditions.presenceOfElementLocated(lignesCours));

        assertTrue(isVisible(enteteNomCours, 5), "Colonne « Nom du cours » absente");
        assertTrue(isVisible(enteteModules, 5), "Colonne « Modules » absente");
        assertTrue(isVisible(enteteAction, 5), "Colonne « Action » absente");
        assertTrue(isVisible(recherche, 5), "Champ de recherche des cours absent");
        assertTrue(driver.findElements(lignesCours).stream()
                .anyMatch(ligne -> ligne.isDisplayed() && !ligne.getText().isBlank()),
                "Aucun cours visible dans la liste");
        assertTrue(driver.findElements(actionsCours).size() >= 3,
                "Les actions consulter, modifier et supprimer ne sont pas présentes");
    }
}
