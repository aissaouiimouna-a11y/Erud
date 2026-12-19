package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Gestion scolaire > Sections.
 * La page visible ne propose pas de suppression ; le test restaure le nom initial après modification.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SectionsTest extends BaseTest {

    private static final String PAGE_SECTIONS = "/plan/sections";

    private static String sectionCreee;

    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzé'),'ajouter section')]");
    private final By dialog = By.xpath(DIALOG);
    private final By champNom = By.xpath(DIALOG + "//input[@placeholder='Nom de la section']");
    private final By champsNom = By.xpath(DIALOG + "//input[@placeholder='Nom de la section']");
    private final By champParcours = By.xpath(DIALOG + "//input[@placeholder='Sélectionner un parcours']");
    private final By champNiveaux = By.xpath(DIALOG + "//input[@placeholder='Sélectionner des niveaux']");
    private final By boutonAjouterPlus = By.xpath(DIALOG
            + "//*[self::button or @role='button'][contains(translate(normalize-space(.),"
            + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'ajouter plus')]");

    @Test
    @Order(1)
    void listeAfficheLesActionsPrincipales() {
        ouvrirListe();

        assertTrue(isVisible(boutonAjouter, 5), "Bouton « +Ajouter Section » absent");
        assertTrue(isPresent(textLocatorIgnoreCase("Export"), 5), "Action « Export » absente");
        assertTrue(isPresent(champRecherche(), 5), "Champ de recherche absent");
        assertTrue(isPresent(By.xpath("//th[contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'actions')]"), 5),
                "Colonne « Actions » absente");
    }

    @Test
    @Order(2)
    void formulaireAjouterSectionProposeLesChamps() {
        ouvrirListe();
        openAddForm("ajouter section", "sections-ajout");

        assertTrue(isVisible(champNom, 5), "Champ « Nom de la section » absent");
        assertTrue(isVisible(champParcours, 5), "Sélection « Parcours » absente");
        assertTrue(isVisible(champNiveaux, 5), "Sélection « Niveaux » absente");
        assertTrue(isVisible(boutonAjouterPlus, 5), "Bouton « +Ajouter Plus » absent");

        int champsAvant = driver.findElements(champsNom).size();
        safeClick(driver.findElement(boutonAjouterPlus));
        wait.until(ExpectedConditions.numberOfElementsToBe(champsNom, champsAvant + 1));
        closeDialog();
    }

    @Test
    @Order(3)
    void formulaireVideNeSEnregistrePas() {
        ouvrirListe();
        openAddForm("ajouter section", "sections-ajout-vide");

        submitDialog();
        assertTrue(isVisible(dialog, 5), "Le formulaire ne doit pas se fermer sans nom de section");
        closeDialog();
    }

    @Test
    @Order(4)
    void creerUneSection() {
        String nom = "SectionAuto" + String.valueOf(System.currentTimeMillis()).substring(6);

        ouvrirListe();
        openAddForm("ajouter section", "sections-ajout");
        remplirSection(nom);
        submitDialog();
        confirmSwal(2);

        sectionCreee = nom;
        assertTrue(chercherSection(nom), "La section créée est absente de la liste : " + nom);
        System.out.println("CRÉATION SECTION OK : " + sectionCreee);
    }

    @Test
    @Order(5)
    void modifierPuisRestaurerLaSectionCreee() {
        Assumptions.assumeTrue(sectionCreee != null,
                "Aucune section créée : modification ignorée");
        assertTrue(chercherSection(sectionCreee),
                "Section introuvable avant modification : " + sectionCreee);

        cliquerAction(sectionCreee);
        wait.until(ExpectedConditions.visibilityOfElementLocated(champNom));

        String nomInitial = sectionCreee;
        String nomModifie = nomInitial + "Modifie";
        modifierNom(nomModifie);
        assertTrue(chercherSection(nomModifie),
                "La section modifiée est absente de la liste : " + nomModifie);
        System.out.println("MODIFICATION SECTION OK : " + nomModifie);

        cliquerAction(nomModifie);
        wait.until(ExpectedConditions.visibilityOfElementLocated(champNom));
        modifierNom(nomInitial);
        assertTrue(chercherSection(nomInitial),
                "La section n'a pas retrouvé son nom initial : " + nomInitial);
        sectionCreee = nomInitial;
        System.out.println("RESTAURATION NOM SECTION OK : " + sectionCreee);
    }

    private void remplirSection(String nom) {
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nom);
        selectComboboxByPlaceholder("Sélectionner un parcours", null);
        selectComboboxByPlaceholder("Sélectionner des niveaux", null);
    }

    private void modifierNom(String nom) {
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nom);
        submitDialog();
        confirmSwal(2);
    }

    private void ouvrirListe() {
        openPage(PAGE_SECTIONS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouter));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table//tbody//tr")));
    }

    private boolean chercherSection(String nom) {
        ouvrirListe();
        WebElement recherche = wait.until(
                ExpectedConditions.elementToBeClickable(champRecherche()));
        replaceText(recherche, nom);
        recherche.sendKeys(Keys.ENTER);
        pause(800);
        return isPresent(By.xpath(rowXpath(nom)), 10);
    }

    private By champRecherche() {
        return By.xpath("//input[contains(translate(@placeholder,"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'recherch')]");
    }

    private void cliquerAction(String nom) {
        String ligne = rowXpath(nom);
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(ligne)));
        List<WebElement> actions = row.findElements(By.xpath(
                ".//*[@id='edit-enterprise-page' or @aria-label='Modifier' or @title='Modifier']"));
        if (actions.isEmpty()) {
            actions = row.findElements(By.xpath(
                    ".//*[local-name()='svg' and @data-testid='EditIcon']"));
        }
        if (actions.isEmpty()) {
            List<WebElement> candidates = row.findElements(By.xpath(
                    ".//td[last()]//*[self::button or @role='button' or local-name()='svg']"));
            if (candidates.size() < 2) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "Action Modifier introuvable sur la ligne de la section : " + nom);
            }
            actions = List.of(candidates.get(1));
        }

        WebElement cible = actions.get(0);
        List<WebElement> boutons = cible.findElements(By.xpath(
                "./ancestor::*[self::button or @role='button' or self::a][1]"));
        if (!boutons.isEmpty()) {
            cible = boutons.get(0);
        }
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", cible);
        safeClick(cible);
    }
}
