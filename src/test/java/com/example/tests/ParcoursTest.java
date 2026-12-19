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
 * Gestion scolaire > Parcours.
 * La page visible ne propose pas de suppression ; le test restaure le nom initial après modification.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ParcoursTest extends BaseTest {

    private static final String PAGE_PARCOURS = "/plan/parcours";

    private static String parcoursCree;

    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzé'),'ajouter parcours')]");
    private final By dialog = By.xpath(DIALOG);
    private final By champNom = By.xpath(DIALOG + "//input[@placeholder='Nom de la parcours']");
    private final By champsNom = By.xpath(DIALOG + "//input[@placeholder='Nom de la parcours']");
    private final By champNiveau = By.xpath(DIALOG + "//input[@placeholder='Tous les niveaux']");
    private final By boutonAjouterPlus = By.xpath(DIALOG
            + "//*[self::button or @role='button'][contains(translate(normalize-space(.),"
            + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'ajouter plus')]");

    @Test
    @Order(1)
    void listeAfficheLesActionsPrincipales() {
        ouvrirListe();

        assertTrue(isVisible(boutonAjouter, 5), "Bouton « +Ajouter Parcours » absent");
        assertTrue(isPresent(textLocatorIgnoreCase("Export"), 5), "Action « Export » absente");
        assertTrue(isPresent(By.xpath("//th[contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'code')]"), 5),
                "Colonne « Code » absente");
        assertTrue(isPresent(By.xpath("//th[contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'action')]"), 5),
                "Colonne « Action » absente");
        assertTrue(isPresent(champRecherche(), 5), "Champ de recherche absent");
    }

    @Test
    @Order(2)
    void formulaireAjouterParcoursProposeLeNomEtLesNiveaux() {
        ouvrirListe();
        openAddForm("ajouter parcours", "parcours-ajout");

        assertTrue(isVisible(champNom, 5), "Champ « Nom de la parcours » absent");
        assertTrue(isVisible(champNiveau, 5), "Sélection des niveaux absente");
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
        openAddForm("ajouter parcours", "parcours-ajout-vide");

        submitDialog();
        assertTrue(isVisible(dialog, 5), "Le formulaire ne doit pas se fermer sans nom de parcours");
        closeDialog();
    }

    @Test
    @Order(4)
    void creerUnParcours() {
        String nom = "ParcoursAuto" + String.valueOf(System.currentTimeMillis()).substring(6);

        ouvrirListe();
        openAddForm("ajouter parcours", "parcours-ajout");
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nom);
        selectComboboxByPlaceholder("Tous les niveaux", null);
        submitDialog();
        confirmSwal(2);

        parcoursCree = nom;
        assertTrue(chercherParcours(nom), "Le parcours créé est absent de la liste : " + nom);
        System.out.println("CRÉATION PARCOURS OK : " + parcoursCree);
    }

    @Test
    @Order(5)
    void modifierPuisRestaurerLeParcoursCree() {
        Assumptions.assumeTrue(parcoursCree != null,
                "Aucun parcours créé : modification ignorée");
        assertTrue(chercherParcours(parcoursCree),
                "Parcours introuvable avant modification : " + parcoursCree);

        cliquerAction(parcoursCree, "EditIcon", 2);
        wait.until(ExpectedConditions.visibilityOfElementLocated(champNom));

        String nomInitial = parcoursCree;
        String nomModifie = nomInitial + "Modifie";
        modifierNom(nomModifie);
        assertTrue(chercherParcours(nomModifie),
                "Le parcours modifié est absent de la liste : " + nomModifie);
        System.out.println("MODIFICATION PARCOURS OK : " + nomModifie);

        cliquerAction(nomModifie, "EditIcon", 2);
        wait.until(ExpectedConditions.visibilityOfElementLocated(champNom));
        modifierNom(nomInitial);
        assertTrue(chercherParcours(nomInitial),
                "Le parcours n'a pas retrouvé son nom initial : " + nomInitial);
        parcoursCree = nomInitial;
        System.out.println("RESTAURATION NOM PARCOURS OK : " + parcoursCree);
    }

    private void modifierNom(String nom) {
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nom);
        submitDialog();
        confirmSwal(2);
    }

    private void ouvrirListe() {
        openPage(PAGE_PARCOURS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouter));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table//tbody//tr")));
    }

    private boolean chercherParcours(String nom) {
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

    private void cliquerAction(String nom, String testId, int index) {
        String ligne = rowXpath(nom);
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(ligne)));
        List<WebElement> actions = row.findElements(By.xpath(
                ".//*[local-name()='svg' and @data-testid=" + xpathLiteral(testId) + "]"));
        if (actions.isEmpty()) {
            actions = row.findElements(By.xpath(
                    ".//*[@aria-label='Modifier' or @title='Modifier']"));
        }
        if (actions.isEmpty()) {
            List<WebElement> candidates = row.findElements(By.xpath(
                    ".//td[last()]//*[self::button or @role='button' or local-name()='svg']"));
            if (candidates.size() < index) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "Action Modifier introuvable sur la ligne du parcours : " + nom);
            }
            actions = List.of(candidates.get(index - 1));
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
