package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Historique > Historique des accès.
 * Vérifie les onglets utilisateurs et historique ainsi que leurs filtres sans changer de données.
 */
class HistoriqueAccesTest extends BaseTest {

    private static final String PAGE_HISTORIQUE = "/history";

    private final By ongletUtilisateurs = By.xpath(
            "//*[self::button or @role='tab'][normalize-space(.)='Utilisateurs']");
    private final By ongletHistorique = By.xpath(
            "//*[self::button or @role='tab'][normalize-space(.)='Historique']");
    private final By rechercheUtilisateur = By.xpath(
            "//input[@placeholder='Rechercher un utilisateur...']");
    private final By selectRoles = By.xpath(
            "//input[@placeholder='Tous les rôles']");
    private final By tableauUtilisateurs = By.xpath(
            "//table[.//th[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'utilisateur')]]");
    private final By rechercheHistorique = By.xpath(
            "//input[@placeholder='Rechercher...']");
    private final By filtreEntites = By.xpath(
            "//input[@placeholder='Entité']");
    private final By filtreActions = By.xpath(
            "//input[@placeholder='Action']");
    private final By tableauHistorique = By.xpath(
            "//table[.//th[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'date')]]");

    @Test
    void ongletUtilisateursAfficheLaRechercheLesRolesEtLeTableau() {
        openPage(PAGE_HISTORIQUE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(ongletUtilisateurs));

        assertTrue(isVisible(rechercheUtilisateur, 5),
                "Recherche d'utilisateur absente");
        assertTrue(isPresent(selectRoles, 5), "Filtre par rôle absent");
        assertTrue(isVisible(tableauUtilisateurs, 5), "Tableau des utilisateurs absent");
        for (String entete : new String[] {"Utilisateur", "Email", "Rôle", "Statut"}) {
            assertTrue(isPresent(By.xpath("//table//th[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + xpathLiteral(entete.toLowerCase()) + ")]"), 5),
                    "Colonne « " + entete + " » absente");
        }
    }

    @Test
    void ongletHistoriqueAfficheLesFiltresEtLesActions() {
        openPage(PAGE_HISTORIQUE);
        wait.until(ExpectedConditions.elementToBeClickable(ongletHistorique));
        safeClick(driver.findElement(ongletHistorique));

        assertTrue(isVisible(rechercheHistorique, 5), "Recherche de l'historique absente");
        assertTrue(isPresent(filtreEntites, 5), "Filtre « Toutes les entités » absent");
        assertTrue(isPresent(filtreActions, 5), "Filtre « Toutes les actions » absent");
        assertTrue(isVisible(tableauHistorique, 5), "Tableau de l'historique absent");
        for (String entete : new String[] {"Date", "Utilisateur", "Action", "Entité", "Détails"}) {
            assertTrue(isPresent(By.xpath("//table//th[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÉ','abcdefghijklmnopqrstuvwxyzéé'),"
                    + xpathLiteral(entete.toLowerCase()) + ")]"), 5),
                    "Colonne « " + entete + " » absente");
        }
    }
}
