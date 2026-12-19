package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Assiduité > Gestion du pointage > Suivi total.
 * Vérifie les éléments principaux de la page sans modifier le suivi.
 */
class SuiviTotalPointageTest extends BaseTest {

    private static final String PAGE_SUIVI_TOTAL = "/Assiduite/suiviPointage";

    private final By titrePage = By.xpath(
            "//*[normalize-space(.)='Suivi total']");
    private final By ongletAJustifier = By.xpath(
            "//*[starts-with(normalize-space(.),'À justifier')]");
    private final By ongletBilanPeriode = By.xpath(
            "//*[starts-with(normalize-space(.),'Bilan de la période')]");
    private final By champRecherche = By.xpath(
            "//input[@placeholder='Rechercher une personne']");
    private final By filtreTous = By.xpath(
            "//*[starts-with(normalize-space(.),'Tout')]");
    private final By filtreCollaborateurs = By.xpath(
            "//*[starts-with(normalize-space(.),'Collaborateurs')]");
    private final By filtreEnseignants = By.xpath(
            "//*[starts-with(normalize-space(.),'Enseignants')]");

    @Test
    void afficherLesElementsPrincipauxDuSuiviTotal() {
        openPage(PAGE_SUIVI_TOTAL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titrePage));
        wait.until(ExpectedConditions.visibilityOfElementLocated(titrePage));
        assertTrue(isVisible(ongletAJustifier, 5), "Onglet « À justifier » absent");
        assertTrue(isVisible(ongletBilanPeriode, 5), "Onglet « Bilan de la période » absent");
        assertTrue(isVisible(filtreTous, 5), "Filtre « Tous » absent");
        assertTrue(isVisible(filtreCollaborateurs, 5), "Filtre « Collaborateurs » absent");
        assertTrue(isVisible(filtreEnseignants, 5), "Filtre « Enseignants » absent");
        assertTrue(isVisible(champRecherche, 5), "Recherche de personne absente");
    }
}
