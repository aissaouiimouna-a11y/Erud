package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Mon pointage.
 * Vérifie le résumé et l'historique sans déclencher d'action de pointage.
 */
class MonPointageTest extends BaseTest {

    private static final String PAGE_POINTAGE = "/mon-pointage";

    private final By titreAujourdhui = By.xpath(
            "//*[normalize-space(.)=\"Aujourd'hui\"]");
    private final By sectionMonPointage = By.xpath(
            "//*[normalize-space(.)='Mon pointage']");
    private final By rechercheHistorique = By.xpath(
            "//input[contains(@placeholder,'Rechercher une date')]");
    private final By boutonArrivee = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'pointer mon arrivée')]");
    private final By boutonDepart = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'pointer mon départ')]");
    private final By boutonPause = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'commencer une pause')]");
    private final By boutonReprise = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'reprendre le travail')]");

    @Test
    void resumeEtHistoriqueSontAffichesSansModifierLePointage() {
        openPage(PAGE_POINTAGE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreAujourdhui));

        assertTrue(isVisible(sectionMonPointage, 5), "Section « Mon pointage » absente");
        for (String indicateur : new String[] {
                "Jours pointés", "Heures enregistrées", "Retards", "Pointages à vérifier"}) {
            assertTrue(isPresent(By.xpath("//*[contains(normalize-space(.),"
                    + xpathLiteral(indicateur) + ")]"), 5),
                    "Indicateur « " + indicateur + " » absent");
        }

        assertTrue(isPresent(By.xpath(
                "//*[normalize-space(.)='Historique de pointage']"), 5),
                "Section « Historique de pointage » absente");
        assertTrue(isVisible(rechercheHistorique, 5),
                "Recherche de l'historique de pointage absente");

        boolean commandePointageDisponible = isPresent(boutonArrivee, 2)
                || isPresent(boutonDepart, 2)
                || isPresent(boutonPause, 2)
                || isPresent(boutonReprise, 2);
        assertTrue(commandePointageDisponible,
                "Aucune commande correspondant à l'état actuel du pointage n'est affichée");
    }
}
