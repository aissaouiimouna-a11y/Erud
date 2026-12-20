package com.example.tests;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Gestion de projet > Liste des projets : navigation, liste, recherche et formulaire sans création. */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProjetsTest extends BaseTest {

    private static final String PAGE = "/suiviTache/ListeProjet";
    private static final By LIGNES = By.xpath("//table//tbody//tr");
    private static final By RECHERCHE = By.xpath(
            "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ',"
                    + "'abcdefghijklmnopqrstuvwxyzéè'),'titre de projet')]");
    private static final By BOUTON_AJOUT = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ',"
                    + "'abcdefghijklmnopqrstuvwxyzéè'),'ajouter projet')]");

    @Test
    @Order(1)
    void naviguerVersListeDesProjets() {
        clickByText("Gestion Administration");
        clickByText("Gestion de projet");
        clickByExactText("Liste des projets");

        wait.until(ExpectedConditions.urlContains("ListeProjet"));
        assertTrue(isVisible(textLocatorIgnoreCase("Liste des Projects"), 15),
                "La liste des projets devrait s'afficher après la navigation");
    }

    @Test
    @Order(2)
    void afficherEtRechercherDansLaListe() {
        openPage(PAGE);

        assertTrue(isVisible(textLocatorIgnoreCase("Liste des Projects"), 15),
                "Le titre de la liste devrait être visible");
        assertTrue(isVisible(RECHERCHE, 10), "La recherche par titre de projet devrait être visible");
        assertTrue(isVisible(textLocatorIgnoreCase("Export"), 5), "Le bouton Export devrait être visible");
        assertTrue(isVisible(BOUTON_AJOUT, 5), "Le bouton Ajouter projet devrait être visible");
        assertTrue(isVisible(textLocatorIgnoreCase("Afficher Filtres"), 5),
                "Le contrôle Afficher Filtres devrait être visible");
        assertTrue(isVisible(LIGNES, 15), "Le tableau devrait afficher au moins une ligne");

        for (String entete : new String[] {"Titre de projet", "Description", "Responsable",
                "Nombre collaborateurs", "Action"}) {
            assertTrue(isVisible(By.xpath("//table//thead//th[contains(translate(normalize-space(.),"
                            + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈÀ','abcdefghijklmnopqrstuvwxyzéèà'),"
                            + xpathLiteral(entete.toLowerCase()) + ")]"), 5),
                    "La colonne '" + entete + "' devrait être visible");
        }

        String titre = null;
        for (WebElement ligne : driver.findElements(LIGNES)) {
            List<WebElement> cellules = ligne.findElements(By.xpath("./td"));
            if (!cellules.isEmpty() && !cellules.get(0).getText().trim().isEmpty()) {
                titre = cellules.get(0).getText().trim();
                break;
            }
        }
        assertTrue(titre != null, "Au moins un projet devrait avoir un titre non vide");

        searchByPlaceholder("titre de projet", titre);
        assertTrue(isVisible(By.xpath("//table//tbody//tr[contains(.,"
                        + xpathLiteral(titre) + ")]"), 10),
                "Le projet '" + titre + "' devrait rester affiché après la recherche");

        screenshot("projets-liste");
        System.out.println("LISTE PROJETS OK ; recherche vérifiée : " + titre);
    }

    @Test
    @Order(3)
    void ouvrirFormulaireAjoutSansCreer() {
        openPage(PAGE);
        openAddForm("Ajouter projet", "projets-ajout-formulaire");

        assertTrue(isVisible(By.xpath(DIALOG
                        + "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ',"
                        + "'abcdefghijklmnopqrstuvwxyzéè'),'titre')]"), 5),
                "Le formulaire devrait proposer le titre du projet");
        assertTrue(driver.findElements(By.xpath(DIALOG + "//input[@role='combobox']")).size() >= 2,
                "Le formulaire devrait proposer les collaborateurs et le chef de projet");
        assertTrue(isVisible(By.xpath(DIALOG + "//textarea"), 5),
                "Le formulaire devrait proposer une description");
        assertTrue(isVisible(By.xpath(DIALOG + "//button[@type='submit' and "
                        + "translate(normalize-space(.),'AJOUTER','ajouter')='ajouter']"), 5),
                "Le bouton d'ajout devrait être visible");

        closeDialog();
    }
}
