package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Assiduité > Gestion du pointage.
 * Vérifie les vues des enseignants et des collaborateurs sans modifier les pointages.
 */
class PresencePointageTest extends BaseTest {

    private static final String PAGE_ENSEIGNANTS = "/Assiduite/verification-pointages";
    private static final String PAGE_COLLABORATEURS = "/Assiduite/presence-collab";

    @Test
    void afficherLePointageDesEnseignants() {
        openPage(PAGE_ENSEIGNANTS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                texteExact("Pointage des enseignants")));

        assertTrue(isPresent(By.xpath("//input[@placeholder='Matière, classe, enseignant']"), 5),
                "Recherche par matière, classe ou enseignant absente");
        for (String statut : new String[] {
                "Toutes", "Présent", "En cours", "À justifier", "Absent",
                "Absent justifié", "À venir"}) {
            assertTrue(isPresent(texteExact(statut), 5),
                    "Statut « " + statut + " » absent");
        }
        assertTrue(isPresent(texteExact("Séances"), 5), "Tableau « Séances » absent");
    }

    @Test
    void afficherLePointageDesCollaborateurs() {
        openPage(PAGE_COLLABORATEURS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                texteExact("Pointage des collaborateurs")));

        assertTrue(isPresent(By.xpath("//input[@placeholder='Rechercher un collaborateur']"), 5),
                "Recherche de collaborateur absente");
        for (String statut : new String[] {
                "Toutes", "Présent", "Absent", "Absent justifié",
                "À valider", "À justifier", "Anomalies"}) {
            assertTrue(isPresent(texteExact(statut), 5),
                    "Statut « " + statut + " » absent");
        }
        assertTrue(isPresent(texteExact("Journées"), 5), "Tableau « Journées » absent");
    }

    private By texteExact(String texte) {
        return By.xpath("//*[normalize-space(.)=" + xpathLiteral(texte) + "]");
    }
}
