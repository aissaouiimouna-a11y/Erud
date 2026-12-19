package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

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
 * Paramètres des salles > Salles.
 * La salle créée par le scénario est modifiée puis supprimée.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SallesTest extends BaseTest {

    private static final String PAGE_SALLES = "/plan/parametresalle/salle";

    private static String salleCreee;

    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzé'),'ajouter salle')]");
    private final By dialog = By.xpath(DIALOG);
    private final By nomSalle = By.xpath("//input[@placeholder='Nom de la salle']");
    private final By capacite = By.xpath("//input[@placeholder='Capacité']");
    private final By typeSalle = By.xpath("//input[@placeholder='Toutes les types']");
    private final By blocSalle = By.xpath("//input[@placeholder='Toutes les blocs']");

    @Test
    @Order(1)
    void listeAfficheLesActionsPrincipales() {
        ouvrirListe();

        assertTrue(isVisible(boutonAjouter, 5), "Bouton « +Ajouter Salle » absent");
        assertTrue(isPresent(textLocatorIgnoreCase("Export"), 5), "Action « Export » absente");
        assertTrue(isPresent(By.xpath("//select | //*[@role='combobox']"), 5),
                "Sélecteur du nombre d'entrées par page absent");
        assertTrue(isPresent(champRecherche(), 5), "Champ de recherche absent");
    }

    @Test
    @Order(2)
    void formulaireAjouterSalleProposeLesQuatreChamps() {
        ouvrirListe();
        openAddForm("ajouter salle", "salles-ajout");

        assertTrue(isVisible(nomSalle, 5), "Champ « Nom de la salle » absent");
        assertTrue(isVisible(capacite, 5), "Champ « Capacité » absent");
        assertTrue(isVisible(typeSalle, 5), "Sélection « Type de salle » absente");
        assertTrue(isVisible(blocSalle, 5), "Sélection « Bloc » absente");
        closeDialog();
    }

    @Test
    @Order(3)
    void formulaireVideNeSEnregistrePas() {
        ouvrirListe();
        openAddForm("ajouter salle", "salles-ajout-vide");

        submitDialog();
        assertTrue(isVisible(dialog, 5), "Le formulaire ne doit pas se fermer sans informations");
        closeDialog();
    }

    @Test
    @Order(4)
    void creerUneSalle() {
        String nom = "SalleAuto" + String.valueOf(System.currentTimeMillis()).substring(6);

        ouvrirListe();
        openAddForm("ajouter salle", "salles-ajout");
        saisirSalle(nom, "20");
        submitDialog();
        confirmSwal(2);

        salleCreee = nom;
        assertTrue(chercherSalle(nom), "La salle créée est absente de la liste : " + nom);
        System.out.println("CRÉATION SALLE OK : " + salleCreee);
    }

    @Test
    @Order(5)
    void modifierLaSalleCreee() {
        Assumptions.assumeTrue(salleCreee != null, "Aucune salle créée : modification ignorée");
        assertTrue(chercherSalle(salleCreee), "Salle introuvable avant modification : " + salleCreee);

        cliquerActionSalle(salleCreee, "edit-enterprise-page", "EditIcon", 1);
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(nomSalle));
        } catch (org.openqa.selenium.TimeoutException e) {
            screenshot("salles-formulaire-modification-introuvable");
            dumpPage("Après clic sur Modifier la salle " + salleCreee);
            throw e;
        }

        String nomModifie = salleCreee + "Modifie";
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(nomSalle)), nomModifie);
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(capacite)), "25");
        soumettreFormulaireSalle();
        confirmSwal(2);

        salleCreee = nomModifie;
        assertTrue(chercherSalle(salleCreee),
                "La salle modifiée est absente de la liste : " + salleCreee);
        System.out.println("MODIFICATION SALLE OK : " + salleCreee);
    }

    @Test
    @Order(6)
    void supprimerLaSalleCreee() {
        Assumptions.assumeTrue(salleCreee != null, "Aucune salle créée : suppression ignorée");
        assertTrue(chercherSalle(salleCreee), "Salle introuvable avant suppression : " + salleCreee);

        cliquerActionSalle(salleCreee, "delete-enterprise", "DeleteIcon", 2);
        confirmSwal(3);

        ouvrirListe();
        saisirRecherche(salleCreee);
        assertTrue(isAbsent(textLocator(salleCreee), 10),
                "La salle est toujours présente après suppression : " + salleCreee);
        System.out.println("SUPPRESSION SALLE OK : " + salleCreee);
    }

    private void ouvrirListe() {
        openPage(PAGE_SALLES);
        wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouter));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table//tbody//tr")));
    }

    private void saisirSalle(String nom, String nombrePlaces) {
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(nomSalle)), nom);
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(capacite)), nombrePlaces);
        selectComboboxByPlaceholder("Toutes les types", null);
        selectComboboxByPlaceholder("Toutes les blocs", null);
    }

    private void soumettreFormulaireSalle() {
        if (isVisible(dialog, 2)) {
            submitDialog();
            return;
        }

        By enregistrer = By.xpath("//button[contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                + "'modifier') or contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'enregistrer')"
                + " or contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'mettre à jour')]");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(enregistrer)));
    }

    private void cliquerActionSalle(String nom, String id, String testId, int index) {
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
            By actions = By.xpath(".//td[last()]//*[self::button or @role='button' or local-name()='svg']");
            java.util.List<WebElement> elements = row.findElements(actions);
            if (elements.size() < index) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "Action de salle introuvable (id=" + id + ") sur la ligne : " + nom);
            }
            cible = elements.get(index - 1);
        }

        java.util.List<WebElement> boutons = cible.findElements(By.xpath(
                "./ancestor::*[self::button or @role='button' or self::a][1]"));
        if (!boutons.isEmpty()) {
            cible = boutons.get(0);
        }
        System.out.println("ACTION SALLE " + id + " : " + cible.getAttribute("outerHTML"));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", cible);
        safeClick(cible);
    }

    private boolean chercherSalle(String nom) {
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
}
