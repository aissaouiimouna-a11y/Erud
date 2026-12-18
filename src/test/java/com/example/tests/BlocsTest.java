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
 * Paramètres des salles > Blocs.
 * Le bloc créé par le test est modifié puis supprimé pour ne pas laisser de données de test.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BlocsTest extends BaseTest {

    private static final String PAGE_BLOCS = "/plan/parametresalle/bloc";
    private static final String NOM_CHAMP = "Nom du bloc";

    private static String blocCree;

    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'ajouter bloc')]");
    private final By dialog = By.xpath(DIALOG);
    private final By champNom = By.xpath(DIALOG + "//input[@placeholder='Nom du bloc']");
    private final By boutonAjouterPlus = By.xpath(DIALOG
            + "//*[self::button or @role='button'][contains(translate(normalize-space(.),"
            + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'ajouter plus')]");
    private final By champsNom = By.xpath(DIALOG + "//input[@placeholder='Nom du bloc']");
    private final By annuler = By.xpath(DIALOG
            + "//button[contains(translate(normalize-space(.),'ANNULER','annuler'),'annuler')]");

    @Test
    @Order(1)
    void listeAfficheLesActionsPrincipales() {
        ouvrirListe();

        assertTrue(isVisible(boutonAjouter, 10), "Bouton « +Ajouter Bloc » absent");
        assertTrue(isPresent(textLocatorIgnoreCase("Exporter"), 5), "Action « Exporter » absente");
        assertTrue(isPresent(By.xpath("//select | //*[@role='combobox']"), 5),
                "Sélecteur du nombre d'entrées par page absent");
    }

    @Test
    @Order(2)
    void formulaireAjouterBlocProposeLeChampNom() {
        ouvrirListe();
        openAddForm("ajouter bloc", "blocs-ajout");

        assertTrue(isPresent(By.xpath(DIALOG + "//*[contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                + xpathLiteral(NOM_CHAMP.toLowerCase()) + ")]"), 5),
                "Libellé « Nom du bloc » absent");
        assertTrue(isVisible(champNom, 5), "Champ « Nom du Bloc » absent");
        assertTrue(isVisible(boutonAjouterPlus, 5), "Bouton « +Ajouter Plus » absent");
        int nombreChampsAvant = driver.findElements(champsNom).size();
        safeClick(driver.findElement(boutonAjouterPlus));
        wait.until(ExpectedConditions.numberOfElementsToBe(champsNom, nombreChampsAvant + 1));
        closeDialog();
    }

    @Test
    @Order(3)
    void formulaireVideNeSEnregistrePas() {
        ouvrirListe();
        openAddForm("ajouter bloc", "blocs-ajout-vide");

        submitDialog();
        assertTrue(isVisible(dialog, 5), "Le formulaire ne doit pas se fermer sans nom de bloc");
        closeDialog();
    }

    @Test
    @Order(4)
    void creerUnBloc() {
        String nom = "BlocAuto" + String.valueOf(System.currentTimeMillis()).substring(6);

        ouvrirListe();
        openAddForm("ajouter bloc", "blocs-ajout");
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nom);
        submitDialog();
        confirmSwal(2);

        blocCree = nom;
        assertTrue(chercherBloc(nom), "Le bloc créé est absent de la liste : " + nom);
        System.out.println("CRÉATION BLOC OK : " + blocCree);
    }

    @Test
    @Order(5)
    void modifierLeBlocCree() {
        Assumptions.assumeTrue(blocCree != null, "Aucun bloc créé : modification ignorée");
        assertTrue(chercherBloc(blocCree), "Bloc introuvable avant modification : " + blocCree);

        cliquerAction(blocCree, "edit-enterprise-page", "EditIcon", "Modifier", 2);
        wait.until(ExpectedConditions.visibilityOfElementLocated(dialog));

        String nomModifie = blocCree + "Modifie";
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nomModifie);
        submitDialog();
        confirmSwal(2);

        blocCree = nomModifie;
        assertTrue(chercherBloc(blocCree), "Le bloc modifié est absent de la liste : " + blocCree);
        System.out.println("MODIFICATION BLOC OK : " + blocCree);
    }

    @Test
    @Order(6)
    void supprimerLeBlocCree() {
        Assumptions.assumeTrue(blocCree != null, "Aucun bloc créé : suppression ignorée");
        assertTrue(chercherBloc(blocCree), "Bloc introuvable avant suppression : " + blocCree);

        cliquerAction(blocCree, "delete-enterprise", "DeleteIcon", "Supprimer", 3);
        confirmSwal(3);

        ouvrirListe();
        assertTrue(isAbsent(textLocator(blocCree), 10),
                "Le bloc est toujours présent après suppression : " + blocCree);
        System.out.println("SUPPRESSION BLOC OK : " + blocCree);
    }

    private void ouvrirListe() {
        openPage(PAGE_BLOCS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouter));
    }

    private boolean chercherBloc(String nom) {
        ouvrirListe();
        By recherche = By.xpath("//input[contains(translate(@placeholder,"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'recherch')]");
        List<WebElement> champsRecherche = driver.findElements(recherche);
        if (!champsRecherche.isEmpty() && champsRecherche.get(0).isDisplayed()) {
            WebElement champ = champsRecherche.get(0);
            replaceText(champ, nom);
            champ.sendKeys(Keys.ENTER);
            pause(1000);
        }
        return isPresent(textLocator(nom), 10);
    }

    private void cliquerAction(String nom, String id, String testId, String label, int index) {
        String ligne = rowXpath(nom);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(ligne)));
        String actionXpath = ligne + "//*[(@id=" + xpathLiteral(id)
                + " or @data-testid=" + xpathLiteral(testId)
                + " or @aria-label=" + xpathLiteral(label)
                + " or @title=" + xpathLiteral(label) + ")]";
        List<WebElement> actions = driver.findElements(By.xpath(actionXpath));

        if (actions.isEmpty()) {
            actions = driver.findElements(By.xpath(
                    "(" + ligne + "//td[last()]//*[self::span or self::button or local-name()='svg'])["
                            + index + "]"));
        }
        if (actions.isEmpty()) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Action « " + label + " » introuvable sur la ligne du bloc : " + nom);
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
