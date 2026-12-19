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
 * Gestion scolaire > Niveaux.
 * Le niveau créé par le scénario est modifié puis supprimé pour nettoyer le staging.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class NiveauxTest extends BaseTest {

    private static final String PAGE_NIVEAUX = "/plan/level";

    private static String niveauCree;

    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzé'),'ajouter niveau')]");
    private final By dialog = By.xpath(DIALOG);
    private final By champNom = By.xpath(DIALOG + "//input[@placeholder='Nom du niveau']");
    private final By champsNom = By.xpath(DIALOG + "//input[@placeholder='Nom du niveau']");
    private final By boutonAjouterPlus = By.xpath(DIALOG
            + "//*[self::button or @role='button'][contains(translate(normalize-space(.),"
            + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'ajouter plus')]");

    @Test
    @Order(1)
    void listeAfficheLesActionsPrincipales() {
        ouvrirListe();

        assertTrue(isVisible(boutonAjouter, 5), "Bouton « +Ajouter Niveau » absent");
        assertTrue(isPresent(textLocatorIgnoreCase("Exporter"), 5), "Action « Exporter » absente");
        assertTrue(isPresent(By.xpath("//select | //*[@role='combobox']"), 5),
                "Sélecteur du nombre d'entrées par page absent");
        assertTrue(isPresent(champRecherche(), 5), "Recherche par nom absente");
    }

    @Test
    @Order(2)
    void formulaireAjouterNiveauProposeLeChampNom() {
        ouvrirListe();
        openAddForm("ajouter niveau", "niveaux-ajout");

        assertTrue(isVisible(champNom, 5), "Champ « Nom du niveau » absent");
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
        openAddForm("ajouter niveau", "niveaux-ajout-vide");

        submitDialog();
        assertTrue(isVisible(dialog, 5), "Le formulaire ne doit pas se fermer sans nom de niveau");
        closeDialog();
    }

    @Test
    @Order(4)
    void creerUnNiveau() {
        String nom = "NiveauAuto" + String.valueOf(System.currentTimeMillis()).substring(6);

        ouvrirListe();
        openAddForm("ajouter niveau", "niveaux-ajout");
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nom);
        submitDialog();
        confirmSwal(2);

        niveauCree = nom;
        assertTrue(chercherNiveau(nom), "Le niveau créé est absent de la liste : " + nom);
        System.out.println("CRÉATION NIVEAU OK : " + niveauCree);
    }

    @Test
    @Order(5)
    void modifierLeNiveauCree() {
        Assumptions.assumeTrue(niveauCree != null, "Aucun niveau créé : modification ignorée");
        assertTrue(chercherNiveau(niveauCree), "Niveau introuvable avant modification : " + niveauCree);

        cliquerAction(niveauCree, "edit-enterprise-page", "EditIcon", 1);
        wait.until(ExpectedConditions.visibilityOfElementLocated(champNom));

        String nomModifie = niveauCree + "Modifie";
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nomModifie);
        submitDialog();
        confirmSwal(2);

        niveauCree = nomModifie;
        assertTrue(chercherNiveau(niveauCree),
                "Le niveau modifié est absent de la liste : " + niveauCree);
        System.out.println("MODIFICATION NIVEAU OK : " + niveauCree);
    }

    @Test
    @Order(6)
    void supprimerLeNiveauCree() {
        Assumptions.assumeTrue(niveauCree != null, "Aucun niveau créé : suppression ignorée");
        assertTrue(chercherNiveau(niveauCree), "Niveau introuvable avant suppression : " + niveauCree);

        cliquerAction(niveauCree, "delete-enterprise", "DeleteIcon", 2);
        confirmSwal(3);

        ouvrirListe();
        saisirRecherche(niveauCree);
        assertTrue(isAbsent(textLocator(niveauCree), 10),
                "Le niveau est toujours présent après suppression : " + niveauCree);
        System.out.println("SUPPRESSION NIVEAU OK : " + niveauCree);
    }

    private void ouvrirListe() {
        openPage(PAGE_NIVEAUX);
        wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouter));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table//tbody//tr")));
    }

    private boolean chercherNiveau(String nom) {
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
                        "Action introuvable sur la ligne du niveau : " + nom);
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
