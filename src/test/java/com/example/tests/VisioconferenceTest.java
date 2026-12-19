package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Visioconférence.
 * Vérifie la confirmation de lancement puis l'annule pour ne notifier aucun participant.
 */
class VisioconferenceTest extends BaseTest {

    private static final String PAGE_DASHBOARD = "/dashboards/default";

    private final By titreConfirmation = By.xpath(
            "//*[contains(normalize-space(.),'Lancement de la conférence')]");
    private final By boutonLancer = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'lancer la conférence')]");
    private final By boutonAnnuler = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'annuler')]");

    @Test
    void confirmationDeLancementPeutEtreAnnuleeSansDemarrerLaConference() {
        openPage(PAGE_DASHBOARD);
        clickByExactText("Visioconférence");

        wait.until(ExpectedConditions.visibilityOfElementLocated(titreConfirmation));
        assertTrue(isVisible(boutonLancer, 5),
                "Bouton « Lancer la conférence » absent");
        assertTrue(isVisible(boutonAnnuler, 5), "Bouton « Annuler » absent");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAnnuler)));
        assertTrue(isAbsent(titreConfirmation, 5),
                "La confirmation n'a pas disparu après annulation");
    }
}
