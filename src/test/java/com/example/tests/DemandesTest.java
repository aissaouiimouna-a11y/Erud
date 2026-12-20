package com.example.tests;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DemandesTest extends BaseTest {

    private static final String PAGE_KANBAN = "/schooling/demandes/kanban";
    private static final String PAGE_LISTE = "/schooling/demandes/listesDemandes";

    private static final By RECHERCHE = By.xpath(
            "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ',"
                    + "'abcdefghijklmnopqrstuvwxyzéè'),'recherch')]");
    private static final By BOUTON_AJOUT = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ',"
                    + "'abcdefghijklmnopqrstuvwxyzéè'),'ajouter une demande')]");
    private static final By OPTIONS_TYPE = By.xpath(
            "//*[@role='listbox']//*[@role='option' and (normalize-space(.)='Document officiel'"
                    + " or normalize-space(.)='Service administratif')]");
    private static final By TITRE_FORMULAIRE = By.xpath(
            "//*[@role='dialog']//*[contains(normalize-space(.),'Ajouter Demande')]");

    @Test
    void verifierLeKanbanDesDemandes() {
        openPage(PAGE_KANBAN);

        assertTrue(isVisible(textLocator("Kanban des documents demandés"), 15),
                "Le titre du Kanban des demandes devrait être visible");
        assertTrue(isVisible(RECHERCHE, 10), "La recherche devrait être visible sur le Kanban");
        assertTrue(isVisible(textLocator("Afficher Filtres"), 10),
                "Les filtres devraient être accessibles sur le Kanban");
        for (String colonne : new String[] {"A faire", "En cours", "Terminer"}) {
            assertTrue(isVisible(By.xpath("//*[normalize-space(.)="
                            + xpathLiteral(colonne) + "]"), 10),
                    "Colonne absente du Kanban : " + colonne);
        }
        assertTrue(isVisible(BOUTON_AJOUT, 10), "Le bouton d'ajout de demande devrait être visible");

        screenshot("demandes-kanban");
        dumpPage("Demandes > Kanban");
    }

    @Test
    void verifierLeFormulaireDepuisLeKanbanSansAjouter() {
        openPage(PAGE_KANBAN);
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(BOUTON_AJOUT)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(TITRE_FORMULAIRE));

        verifierChampsDuFormulaire(false);
        screenshot("demandes-kanban-formulaire");
        dumpDialog();
        closeDialog();
    }

    @Test
    void verifierLeFormulaireDepuisLaListeSansAjouter() {
        openPage(PAGE_LISTE);
        assertTrue(isVisible(textLocator("Liste des documents demandés"), 15),
                "Le titre de la liste des demandes devrait être visible");
        assertTrue(isVisible(By.xpath("//input[@placeholder='Recherche...']"), 10),
                "La recherche devrait être visible dans la liste");
        assertTrue(isVisible(textLocatorIgnoreCase("Export"), 5),
                "Le bouton d'export devrait être visible dans la liste");
        assertTrue(isVisible(By.xpath("//table//thead//th"), 10),
                "Les colonnes de la liste des demandes devraient être visibles");
        for (String entete : new String[] {"TYPE", "DESCRIPTION", "STATUT",
                "DATE CRÉATION", "ÉVALUATION", "RÉPONSE", "ACTION"}) {
            assertTrue(isVisible(By.xpath("//table//thead//th[contains(translate(normalize-space(.),"
                            + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈÀ','abcdefghijklmnopqrstuvwxyzéèà'),"
                            + xpathLiteral(entete.toLowerCase()) + ")]"), 5),
                    "La colonne '" + entete + "' devrait être visible");
        }
        assertTrue(isVisible(BOUTON_AJOUT, 10), "Le bouton d'ajout de demande devrait être visible");

        screenshot("demandes-liste");
        dumpPage("Demandes > Liste");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(BOUTON_AJOUT)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(TITRE_FORMULAIRE));

        verifierChampsDuFormulaire(true);
        screenshot("demandes-liste-formulaire");
        dumpDialog();
        closeDialog();
    }

    private void verifierChampsDuFormulaire(boolean liste) {
        List<WebElement> types = driver.findElements(By.xpath(DIALOG + "//*[@role='combobox']"));
        assertTrue(types.size() >= (liste ? 2 : 1),
                "Le formulaire devrait proposer le type de demande");
        assertTrue(isPresent(By.xpath(DIALOG + "//textarea"), 5),
                "Le formulaire devrait proposer une description");
        assertTrue(isPresent(By.xpath(DIALOG + "//input[@type='file']"), 5)
                        || isPresent(By.xpath(DIALOG + "//button[contains(translate(normalize-space(.),"
                                + "'TÉLÉCHARGERDESFICHIERS','téléchargerdesfichiers'),"
                                + "'télécharger des fichiers')]"), 5),
                "Le formulaire devrait proposer le téléchargement de fichiers");
        assertTrue(isPresent(By.xpath(DIALOG + "//button[@type='submit' and "
                        + "translate(normalize-space(.),'AJOUTER','ajouter')='ajouter']"), 5),
                "Le bouton de validation du formulaire devrait être visible");

        safeClick(types.get(0));
        assertTrue(isVisible(OPTIONS_TYPE, 5),
                "Les types « Document officiel » et « Service administratif » devraient être proposés");
        assertTrue(isVisible(By.xpath("//*[@role='listbox']//*[@role='option' "
                        + "and normalize-space(.)='Document officiel']"), 5),
                "Le type « Document officiel » devrait être proposé");
        assertTrue(isVisible(By.xpath("//*[@role='listbox']//*[@role='option' "
                        + "and normalize-space(.)='Service administratif']"), 5),
                "Le type « Service administratif » devrait être proposé");
        types.get(0).sendKeys(Keys.ESCAPE);
    }
}
