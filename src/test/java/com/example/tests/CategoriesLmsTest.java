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
 * LMS > Catégories.
 * La catégorie créée est modifiée puis supprimée pour nettoyer le staging.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CategoriesLmsTest extends BaseTest {

    private static final String PAGE_CATEGORIES = "/lms/categories";
    private static final String PLACEHOLDER_NOM = "nom du categorie";

    private static String categorieCreee;

    private final By titreListe = By.xpath(
            "//*[normalize-space(.)='Liste des categories']");
    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'ajouter categorie')]");
    private final By dialog = By.xpath(DIALOG);
    private final By champNom = By.xpath(
            "//input[@placeholder='nom du categorie' or @name='name']");
    private final By champNomDialog = By.xpath(
            DIALOG + "//input[@placeholder='nom du categorie' or @name='name']");
    private final By boutonAjouterPlus = By.xpath(DIALOG
            + "//*[self::button or @role='button'][contains(translate(normalize-space(.),"
            + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'ajouter plus')]");
    private final By boutonAnnuler = By.xpath(DIALOG
            + "//button[contains(translate(normalize-space(.),'ANNULER','annuler'),'annuler')]");

    @Test
    @Order(1)
    void listeAfficheLesActionsPrincipales() {
        ouvrirListe();

        assertTrue(isVisible(titreListe, 5), "Titre « Liste des categories » absent");
        assertTrue(isVisible(boutonAjouter, 5), "Bouton « Ajouter catégorie » absent");
        assertTrue(isPresent(By.xpath("//table//th"), 5), "Table des catégories absente");
        assertTrue(isPresent(champRecherche(), 5), "Recherche par catégorie absente");
        assertTrue(isPresent(By.xpath(
                "//table//tbody//tr//*[(@id='edit-enterprise-page' or @id='delete-enterprise')]"),
                5), "Actions de modification/suppression absentes");
    }

    @Test
    @Order(2)
    void formulaireAjouterCategoriePermetPlusieursNoms() {
        ouvrirListe();
        ouvrirFormulaireAjout();

        assertTrue(isVisible(champNomDialog, 5), "Champ « nom du categorie » absent");
        assertTrue(isVisible(boutonAjouterPlus, 5), "Bouton « + AJOUTER PLUS » absent");
        int champsAvant = driver.findElements(champNomDialog).size();
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAjouterPlus)));
        wait.until(ExpectedConditions.numberOfElementsToBe(champNomDialog, champsAvant + 1));

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAnnuler)));
        assertTrue(isAbsent(dialog, 5), "Le formulaire d'ajout ne s'est pas fermé");
    }

    @Test
    @Order(3)
    void formulaireVideNeSEnregistrePas() {
        ouvrirListe();
        ouvrirFormulaireAjout();

        submitDialog();
        assertTrue(isVisible(dialog, 5),
                "Le formulaire ne doit pas se fermer sans nom de catégorie");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAnnuler)));
    }

    @Test
    @Order(4)
    void creerUneCategorie() {
        String nom = "CategorieAuto" + String.valueOf(System.currentTimeMillis()).substring(6);

        ouvrirListe();
        ouvrirFormulaireAjout();
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNomDialog)), nom);
        submitDialog();
        confirmSwal(2);

        categorieCreee = nom;
        assertTrue(chercherCategorie(nom),
                "La catégorie créée est absente de la liste : " + nom);
        System.out.println("CRÉATION CATÉGORIE LMS OK : " + categorieCreee);
    }

    @Test
    @Order(5)
    void modifierLaCategorieCreee() {
        Assumptions.assumeTrue(categorieCreee != null,
                "Aucune catégorie créée : modification ignorée");
        assertTrue(chercherCategorie(categorieCreee),
                "Catégorie introuvable avant modification : " + categorieCreee);

        cliquerAction(categorieCreee, "edit-enterprise-page", "EditIcon", 1);
        wait.until(ExpectedConditions.visibilityOfElementLocated(champNom));

        String nomModifie = categorieCreee + "Modifie";
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nomModifie);
        soumettreFormulaire();
        confirmSwal(2);

        categorieCreee = nomModifie;
        assertTrue(chercherCategorie(categorieCreee),
                "La catégorie modifiée est absente de la liste : " + categorieCreee);
        System.out.println("MODIFICATION CATÉGORIE LMS OK : " + categorieCreee);
    }

    @Test
    @Order(6)
    void supprimerLaCategorieCreee() {
        Assumptions.assumeTrue(categorieCreee != null,
                "Aucune catégorie créée : suppression ignorée");
        assertTrue(chercherCategorie(categorieCreee),
                "Catégorie introuvable avant suppression : " + categorieCreee);

        cliquerAction(categorieCreee, "delete-enterprise", "DeleteIcon", 2);
        confirmSwal(3);

        ouvrirListe();
        saisirRecherche(categorieCreee);
        assertTrue(isAbsent(textLocator(categorieCreee), 10),
                "La catégorie est toujours présente après suppression : " + categorieCreee);
        System.out.println("SUPPRESSION CATÉGORIE LMS OK : " + categorieCreee);
    }

    private void ouvrirListe() {
        openPage(PAGE_CATEGORIES);
        wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouter));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table//tbody//tr")));
    }

    private void ouvrirFormulaireAjout() {
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAjouter)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(dialog));
    }

    private boolean chercherCategorie(String nom) {
        ouvrirListe();
        saisirRecherche(nom);
        return isPresent(By.xpath(rowXpath(nom)), 10);
    }

    private void saisirRecherche(String texte) {
        WebElement champ = wait.until(ExpectedConditions.elementToBeClickable(champRecherche()));
        replaceText(champ, texte);
        champ.sendKeys(Keys.ENTER);
        pause(800);
    }

    private By champRecherche() {
        return By.xpath("//input[contains(translate(@placeholder,"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'recherch')]");
    }

    private void soumettreFormulaire() {
        if (isVisible(dialog, 2)) {
            submitDialog();
            return;
        }

        By boutonValidation = By.xpath("//button[normalize-space(.)='AJOUTER'"
                + " or normalize-space(.)='MODIFIER'"
                + " or normalize-space(.)='ENREGISTRER']");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonValidation)));
    }

    private void cliquerAction(String nom, String id, String testId, int index) {
        String ligne = rowXpath(nom);
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(ligne)));
        By actionParId = By.xpath(".//*[@id=" + xpathLiteral(id) + "]");
        By actionParTestId = By.xpath(".//*[local-name()='svg' and @data-testid="
                + xpathLiteral(testId) + "]");
        WebElement cible;
        if (!row.findElements(actionParId).isEmpty()) {
            cible = row.findElement(actionParId);
        } else if (!row.findElements(actionParTestId).isEmpty()) {
            cible = row.findElement(actionParTestId);
        } else {
            List<WebElement> actions = row.findElements(By.xpath(
                    ".//td[last()]//*[self::button or @role='button' or local-name()='svg']"));
            if (actions.size() < index) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "Action introuvable sur la ligne de la catégorie : " + nom);
            }
            cible = actions.get(index - 1);
        }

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
