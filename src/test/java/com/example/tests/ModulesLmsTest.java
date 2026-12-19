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
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/**
 * LMS > Modules.
 * Le module créé est modifié puis supprimé pour nettoyer le staging.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ModulesLmsTest extends BaseTest {

    private static final String PAGE_MODULES = "/lms/modules";
    private static final String PLACEHOLDER_NOM = "Nom du module";
    private static final String PLACEHOLDER_CATEGORIE = "Sélectionnez une catégorie";

    private static String moduleCree;

    private final By titreListe = By.xpath(
            "//*[normalize-space(.)='Liste des modules']");
    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'ajouter module')]");
    private final By dialog = By.xpath(DIALOG);
    private final By champNomDialog = By.xpath(
            DIALOG + "//input[@placeholder='" + PLACEHOLDER_NOM + "' or @name='name']");
    private final By champNom = By.xpath(
            "//input[@placeholder='" + PLACEHOLDER_NOM + "' or @name='name']");
    private final By categoriesDialog = By.xpath(
            DIALOG + "//select | " + DIALOG + "//*[@role='combobox'] | "
                    + DIALOG + "//input[@placeholder='" + PLACEHOLDER_CATEGORIE + "']");
    private final By boutonAjouterPlus = By.xpath(DIALOG
            + "//*[self::button or @role='button'][contains(translate(normalize-space(.),"
            + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'ajouter plus')]");
    private final By boutonAnnuler = By.xpath(DIALOG
            + "//button[contains(translate(normalize-space(.),'ANNULER','annuler'),'annuler')]");

    @Test
    @Order(1)
    void listeAfficheLesActionsPrincipales() {
        ouvrirListe();

        assertTrue(isVisible(titreListe, 5), "Titre « Liste des modules » absent");
        assertTrue(isVisible(boutonAjouter, 5), "Bouton « Ajouter Module » absent");
        assertTrue(isPresent(champRecherche(), 5), "Recherche par module absente");
        assertTrue(isPresent(By.xpath("//table//th"), 5), "Table des modules absente");
        assertTrue(isPresent(By.xpath(
                "//table//tbody//tr//*[(@id='edit-enterprise-page' or @id='delete-enterprise')]"),
                5), "Actions de modification/suppression absentes");
    }

    @Test
    @Order(2)
    void formulaireAjouterModuleProposeNomCategorieEtPlusieursLignes() {
        ouvrirListe();
        ouvrirFormulaireAjout();

        assertTrue(isVisible(champNomDialog, 5), "Champ « Nom du module » absent");
        assertTrue(isPresent(categoriesDialog, 5), "Champ « Catégorie » absent");
        assertTrue(isVisible(boutonAjouterPlus, 5), "Bouton « + Ajouter plus » absent");
        int nomsAvant = driver.findElements(champNomDialog).size();
        int categoriesAvant = driver.findElements(categoriesDialog).size();
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAjouterPlus)));
        wait.until(ExpectedConditions.numberOfElementsToBe(champNomDialog, nomsAvant + 1));
        wait.until(ExpectedConditions.numberOfElementsToBe(categoriesDialog, categoriesAvant + 1));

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
                "Le formulaire ne doit pas se fermer sans nom et catégorie");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAnnuler)));
    }

    @Test
    @Order(4)
    void creerUnModuleDansUneCategorieExistante() {
        String nom = "ModuleAuto" + String.valueOf(System.currentTimeMillis()).substring(6);

        ouvrirListe();
        ouvrirFormulaireAjout();
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNomDialog)), nom);
        choisirPremiereCategorie();
        submitDialog();
        confirmSwal(2);

        moduleCree = nom;
        assertTrue(chercherModule(nom), "Le module créé est absent de la liste : " + nom);
        System.out.println("CRÉATION MODULE LMS OK : " + moduleCree);
    }

    @Test
    @Order(5)
    void modifierLeModuleCree() {
        Assumptions.assumeTrue(moduleCree != null,
                "Aucun module créé : modification ignorée");
        assertTrue(chercherModule(moduleCree),
                "Module introuvable avant modification : " + moduleCree);

        cliquerAction(moduleCree, "edit-enterprise-page", "EditIcon", 1);
        wait.until(ExpectedConditions.visibilityOfElementLocated(champNom));

        String nomModifie = moduleCree + "Modifie";
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nomModifie);
        soumettreFormulaire();
        confirmSwal(2);

        moduleCree = nomModifie;
        assertTrue(chercherModule(moduleCree),
                "Le module modifié est absent de la liste : " + moduleCree);
        System.out.println("MODIFICATION MODULE LMS OK : " + moduleCree);
    }

    @Test
    @Order(6)
    void supprimerLeModuleCree() {
        Assumptions.assumeTrue(moduleCree != null,
                "Aucun module créé : suppression ignorée");
        assertTrue(chercherModule(moduleCree),
                "Module introuvable avant suppression : " + moduleCree);

        cliquerAction(moduleCree, "delete-enterprise", "DeleteIcon", 2);
        confirmSwal(3);

        ouvrirListe();
        saisirRecherche(moduleCree);
        assertTrue(isAbsent(textLocator(moduleCree), 10),
                "Le module est toujours présent après suppression : " + moduleCree);
        System.out.println("SUPPRESSION MODULE LMS OK : " + moduleCree);
    }

    private void ouvrirListe() {
        openPage(PAGE_MODULES);
        wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouter));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table//tbody//tr")));
    }

    private void ouvrirFormulaireAjout() {
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAjouter)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(dialog));
    }

    private void choisirPremiereCategorie() {
        WebElement champ = wait.until(
                ExpectedConditions.elementToBeClickable(categoriesDialog));
        if ("select".equalsIgnoreCase(champ.getTagName())) {
            Select select = new Select(champ);
            List<WebElement> options = select.getOptions();
            for (int i = 0; i < options.size(); i++) {
                WebElement option = options.get(i);
                if (option.isEnabled() && !option.getAttribute("value").isBlank()
                        && !option.getText().toLowerCase().contains("sélectionnez")) {
                    select.selectByIndex(i);
                    return;
                }
            }
            throw new NoSuchElementException("Aucune catégorie sélectionnable dans le formulaire.");
        }

        safeClick(champ);
        By options = By.xpath("//*[@role='option']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(options));
        for (WebElement option : driver.findElements(options)) {
            if (option.isDisplayed() && option.isEnabled()) {
                safeClick(option);
                return;
            }
        }
        dumpDialog();
        throw new NoSuchElementException("Aucune catégorie visible et sélectionnable.");
    }

    private boolean chercherModule(String nom) {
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
                throw new NoSuchElementException(
                        "Action introuvable sur la ligne du module : " + nom);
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
