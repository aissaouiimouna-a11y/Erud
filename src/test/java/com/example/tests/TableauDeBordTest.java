package com.example.tests;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TableauDeBordTest extends BaseTest {

    @Test
    void afficherLesIndicateursDuTableauDeBordFormation() {
        openPage(cfg("dashboard.path"));

        assertTrue(isPresent(textLocator("Bienvenue chez formation"), 15),
                "Le tableau de bord de l'établissement formation devrait s'afficher");
        assertTrue(isPresent(textLocator("Mon tableau de bord"), 10),
                "L'onglet « Mon tableau de bord » devrait être visible");
        assertTrue(isPresent(textLocator("Direction IA"), 10),
                "L'onglet « Direction IA » devrait être visible");
        assertTrue(isPresent(By.xpath("//*[contains(normalize-space(.),"
                        + xpathLiteral("Aujourd'hui") + ")]"), 10),
                "Le suivi du pointage du jour devrait être visible");
        assertTrue(isPresent(textLocator("Temps de travail"), 10),
                "Le temps de travail devrait être affiché");
        assertTrue(isPresent(textLocator("À traiter"), 10),
                "Les éléments nécessitant un traitement devraient être visibles");
        assertTrue(isPresent(By.xpath("//*[contains(normalize-space(.),"
                        + xpathLiteral("collaborateurs pas encore pointés aujourd'hui") + ")]"), 10),
                "L'indicateur des collaborateurs non pointés devrait être visible");

        screenshot("tableau-de-bord-formation");
        dumpPage("Tableau de bord > Mon tableau de bord");
        System.out.println("INDICATEURS DU TABLEAU DE BORD OK");
    }

    @Test
    void afficherLeResumeDesCollaborateursPointes() {
        openPage(cfg("dashboard.path"));
        By boutonPointages = By.xpath(
                "//*[self::button or @role='button']["
                        + "contains(translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ',"
                        + "'abcdefghijklmnopqrstuvwxyzéè'),'point')"
                        + " or contains(translate(@title,'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ',"
                        + "'abcdefghijklmnopqrstuvwxyzéè'),'point')"
                        + " or .//*[local-name()='svg' and (contains(@data-testid,'People')"
                        + " or contains(@data-testid,'Group'))]]");

        WebElement bouton = wait.until(ExpectedConditions.elementToBeClickable(boutonPointages));
        safeClick(bouton);

        assertTrue(isPresent(textLocator("Collaborateurs pointés"), 10),
                "Le résumé des collaborateurs pointés devrait s'ouvrir");
        assertTrue(isPresent(textLocator("Aucun collaborateur en cours de pointage"), 5)
                        || isPresent(textLocator("collaborateur en cours de pointage"), 5),
                "Le résumé devrait indiquer l'état des collaborateurs en cours de pointage");
        assertTrue(isPresent(textLocator("Voir le suivi des pointages"), 5),
                "Le lien vers le suivi des pointages devrait être présent");
        screenshot("tableau-de-bord-collaborateurs-pointes");
        clickByExactText("Voir le suivi des pointages");
        wait.until(ExpectedConditions.urlContains("suiviPointage"));
        assertTrue(isPresent(textLocator("Suivi total"), 10),
                "Le lien devrait ouvrir la page « Suivi total »");
        System.out.println("RÉSUMÉ DES COLLABORATEURS POINTÉS OK");
    }
}
