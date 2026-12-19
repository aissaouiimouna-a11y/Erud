package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Historique > Historique des classes.
 * Consulte la liste et un détail archivé sans modifier les archives.
 */
class HistoriqueClassesTest extends BaseTest {

    private static final String PAGE_ARCHIVES = "/archives-classes";

    private final By titrePage = By.xpath(
            "//*[normalize-space(.)='Historique des classes']");
    private final By cartesArchives = By.xpath(
            "//*[self::button or self::a or @role='button'][.//*[normalize-space(.)='ARCHIVE']]");
    private final By rechercheArchive = By.xpath(
            "//input[@placeholder='Rechercher...']");
    private final By boutonFiltres = By.xpath(
            "//*[self::button or @role='button'][contains(normalize-space(.),'Afficher Filtres')]");
    private final By boutonRetour = By.xpath(
            "//*[self::button or @role='button'][contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'retour')]");

    @Test
    void listeEtDetailDesClassesArchiveesSontConsultables() {
        openPage(PAGE_ARCHIVES);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titrePage));

        assertTrue(isPresent(cartesArchives, 5), "Aucune classe archivée n'est affichée");
        WebElement premiereCarte = driver.findElements(cartesArchives).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Aucune carte d'archive visible"));
        String nomClasse = premiereCarte.getText().trim().split("\\R")[0];
        safeClick(premiereCarte);

        wait.until(ExpectedConditions.visibilityOfElementLocated(boutonRetour));
        assertTrue(isVisible(By.xpath(
                "//*[normalize-space(.)='Archive historique']"), 5),
                "Bandeau « Archive historique » absent du détail");
        assertTrue(isVisible(rechercheArchive, 5), "Recherche du détail d'archive absente");
        assertTrue(isVisible(boutonFiltres, 5), "Bouton des filtres d'archive absent");
        assertTrue(isPresent(By.xpath("//*[contains(normalize-space(.),"
                + xpathLiteral(nomClasse) + ")]"), 5),
                "Le nom de la classe archivée n'apparaît pas dans son détail");
    }
}
