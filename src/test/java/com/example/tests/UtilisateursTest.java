package com.example.tests;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UtilisateursTest extends BaseTest {

    private static final String PAGE_COLLABORATEURS = "/administration/collaborator";
    private static final String PAGE_RESPONSABLES = "/administration/responsables";
    private static final String PAGE_INSTRUCTEURS = "/administration/instructor";
    private static final String PAGE_ETUDIANTS = "/administration/students";
    private static final By RECHERCHE_UTILISATEUR = By.xpath(
            "//input[contains(translate(@placeholder,"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ','abcdefghijklmnopqrstuvwxyzéè'),"
                    + "'nom ou email')]");

    @Test
    void verifierListeDesCollaborateurs() {
        openPage(PAGE_COLLABORATEURS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(RECHERCHE_UTILISATEUR));

        assertTrue(isPresent(textLocator("Afficher Filtres"), 10),
                "Les filtres des collaborateurs devraient être accessibles");
        assertTrue(isPresent(textLocator("Ajouter collaborateur"), 10),
                "L'action d'ajout de collaborateur devrait être visible");
        assertTrue(isPresent(textLocator("Informations détaillées"), 5),
                "Les cartes des collaborateurs devraient proposer l'accès aux détails");
        screenshot("utilisateurs-collaborateurs");
        dumpPage("Gestion Administration > Utilisateurs > Collaborateurs");
    }

    @Test
    void verifierResponsablesB2CEtB2B() {
        openPage(PAGE_RESPONSABLES);
        wait.until(ExpectedConditions.visibilityOfElementLocated(RECHERCHE_UTILISATEUR));

        By ongletB2C = By.xpath("//*[@role='tab' and normalize-space(.)='B2C']");
        By ongletB2B = By.xpath("//*[@role='tab' and normalize-space(.)='B2B']");
        assertTrue(isPresent(ongletB2C, 10), "L'onglet responsables B2C devrait être visible");
        assertTrue(isPresent(ongletB2B, 10), "L'onglet responsables B2B devrait être visible");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(ongletB2C)));
        pause(800);
        screenshot("utilisateurs-responsables-b2c");
        dumpPage("Gestion Administration > Utilisateurs > Responsables B2C");
        assertTrue(isPresent(textLocator("Informations détaillées"), 5),
                "Les cartes B2C devraient proposer l'accès aux détails");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(ongletB2B)));
        pause(800);
        screenshot("utilisateurs-responsables-b2b");
        dumpPage("Gestion Administration > Utilisateurs > Responsables B2B");
        assertTrue(isPresent(textLocator("Informations détaillées"), 5),
                "Les cartes B2B devraient proposer l'accès aux détails");
    }

    @Test
    void verifierInstructeursPermanentsEtVacataires() {
        openPage(PAGE_INSTRUCTEURS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(RECHERCHE_UTILISATEUR));
        screenshot("utilisateurs-instructeurs");
        dumpPage("Gestion Administration > Utilisateurs > Instructeurs");

        By ongletPermanents = By.xpath("//*[@role='tab' and normalize-space(.)='Permanents']");
        By ongletVacataires = By.xpath("//*[@role='tab' and normalize-space(.)='Vacataires']");
        WebElement permanents = wait.until(ExpectedConditions.elementToBeClickable(ongletPermanents));
        safeClick(permanents);
        assertEquals("true", wait.until(d -> d.findElement(ongletPermanents).getAttribute("aria-selected")),
                "L'onglet « Permanents » devrait être sélectionné");
        assertTrue(isPresent(textLocator("Informations détaillées"), 5),
                "Les cartes des instructeurs permanents devraient proposer les détails");
        screenshot("utilisateurs-instructeurs-permanents");

        WebElement vacataires = wait.until(ExpectedConditions.elementToBeClickable(ongletVacataires));
        safeClick(vacataires);
        assertEquals("true", wait.until(d -> d.findElement(ongletVacataires).getAttribute("aria-selected")),
                "L'onglet « Vacataires » devrait être sélectionné");
        assertTrue(isPresent(RECHERCHE_UTILISATEUR, 5),
                "La recherche devrait rester accessible dans la vue des vacataires");
        assertTrue(isPresent(textLocator("Informations détaillées"), 5),
                "Les cartes des instructeurs vacataires devraient proposer les détails");
        screenshot("utilisateurs-instructeurs-vacataires");
        dumpPage("Gestion Administration > Utilisateurs > Instructeurs vacataires");
    }

    @Test
    void verifierEtudiantsToutEtSansClasse() {
        openPage(PAGE_ETUDIANTS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(RECHERCHE_UTILISATEUR));
        screenshot("utilisateurs-etudiants-tout");
        dumpPage("Gestion Administration > Utilisateurs > Étudiants");

        By ongletTout = By.xpath("//*[@role='tab' and normalize-space(.)='Tout']");
        By ongletSansClasse = By.xpath("//*[@role='tab' and normalize-space(.)='Sans classe']");
        assertTrue(isPresent(ongletTout, 10), "La vue « Tout » des étudiants devrait être visible");
        assertTrue(isPresent(ongletSansClasse, 10),
                "La vue « Sans classe » des étudiants devrait être visible");
        assertEquals("true", driver.findElement(ongletTout).getAttribute("aria-selected"),
                "La vue « Tout » devrait être sélectionnée par défaut");
        assertTrue(isPresent(textLocator("Afficher Filtres"), 10),
                "Les filtres des étudiants devraient être accessibles");

        clickByExactText("Afficher Filtres");
        screenshot("utilisateurs-etudiants-filtres");
        dumpPage("Gestion Administration > Utilisateurs > Étudiants > Filtres");
        assertTrue(isPresent(By.xpath("//input[@type='date']"), 5),
                "Les filtres étudiants devraient inclure les dates");
        assertTrue(isPresent(By.xpath("//input[@role='combobox']"), 5),
                "Les filtres étudiants devraient inclure la classe");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(ongletSansClasse)));
        assertEquals("true", wait.until(d -> d.findElement(ongletSansClasse).getAttribute("aria-selected")),
                "La vue « Sans classe » devrait être sélectionnée");
        assertTrue(isPresent(textLocator("Informations détaillées"), 5),
                "Les cartes des étudiants sans classe devraient proposer les détails");
        screenshot("utilisateurs-etudiants-sans-classe");
        dumpPage("Gestion Administration > Utilisateurs > Étudiants > Sans classe");
    }
}
