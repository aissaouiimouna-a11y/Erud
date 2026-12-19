package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Paramètres des salles > Types de salles.
 * La page ne propose pas de suppression ; le type créé reste donc dans la liste.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TypesSallesTest extends BaseTest {

    private static final String PAGE_TYPES = "/plan/parametresalle/type";
    private static final String NOM_PLACEHOLDER = "Nom du type";

    private static String typeCree;

    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzé'),'ajouter type')]");
    private final By dialog = By.xpath(DIALOG);
    private final By champNom = By.xpath(DIALOG
            + "//input[@placeholder='Nom du type' or @name='name']");

    @Test
    @Order(1)
    void listeAfficheLesColonnesEtActions() {
        ouvrirListe();

        for (String entete : new String[] {"Code", "Nom du type", "Salles", "Action"}) {
            assertTrue(isPresent(By.xpath("//th[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + xpathLiteral(entete.toLowerCase()) + ")]"), 5),
                    "Colonne « " + entete + " » absente");
        }
        assertTrue(isVisible(boutonAjouter, 5), "Bouton « +Ajouter Type » absent");
        assertTrue(isPresent(By.xpath("//select | //*[@role='combobox']"), 5),
                "Sélecteur du nombre d'entrées par page absent");
        assertTrue(isPresent(By.xpath("//input[contains(translate(@placeholder,"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'recherch')]"), 5),
                "Champ de recherche absent");
    }

    @Test
    @Order(2)
    void formulaireAjouterTypeProposeLeChampNom() {
        ouvrirListe();
        openAddForm("ajouter type", "types-salles-ajout");

        assertTrue(isVisible(champNom, 5), "Champ « Nom du type » absent");
        closeDialog();
    }

    @Test
    @Order(3)
    void formulaireVideNeSEnregistrePas() {
        ouvrirListe();
        openAddForm("ajouter type", "types-salles-ajout-vide");

        submitDialog();
        assertTrue(isVisible(dialog, 5), "Le formulaire ne doit pas se fermer sans nom de type");
        closeDialog();
    }

    @Test
    @Order(4)
    void creerUnType() {
        String nom = "TypeAuto" + String.valueOf(System.currentTimeMillis()).substring(6);

        ouvrirListe();
        openAddForm("ajouter type", "types-salles-ajout");
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nom);
        submitDialog();
        confirmSwal(2);

        typeCree = nom;
        assertTrue(chercherType(nom), "Le type créé est absent de la liste : " + nom);
        System.out.println("CRÉATION TYPE DE SALLE OK : " + typeCree);
    }

    @Test
    @Order(5)
    void consulterLeTypeSansPossibiliteDeModification() {
        Assumptions.assumeTrue(typeCree != null, "Aucun type créé : consultation ignorée");
        assertTrue(chercherType(typeCree), "Type introuvable avant consultation : " + typeCree);

        String fenetreListe = driver.getWindowHandle();
        Set<String> fenetresAvant = driver.getWindowHandles();
        String urlListe = driver.getCurrentUrl();
        String contenuListe = driver.findElement(By.tagName("body")).getText();
        cliquerAction(typeCree, "VisibilityIcon", "Consulter", 1);
        try {
            wait.until(d -> !d.getCurrentUrl().equals(urlListe)
                    || d.getWindowHandles().size() > fenetresAvant.size()
                    || !d.findElement(By.tagName("body")).getText().equals(contenuListe));
        } catch (TimeoutException e) {
            screenshot("types-salles-consultation-timeout");
            dumpPage("Après clic sur Consulter le type " + typeCree);
            throw new TimeoutException("Le clic sur « Consulter » n'a ouvert aucune vue différente"
                    + " (URL : " + driver.getCurrentUrl() + ")", e);
        }

        try {
            for (String fenetre : driver.getWindowHandles()) {
                if (!fenetresAvant.contains(fenetre)) {
                    driver.switchTo().window(fenetre);
                    break;
                }
            }

            assertTrue(isPresent(textLocator(typeCree), 10),
                    "Le nom du type est absent de sa page de consultation : " + typeCree
                            + " (URL : " + driver.getCurrentUrl() + ")");
            assertTrue(isAbsent(By.xpath("//input[@placeholder='" + NOM_PLACEHOLDER
                    + "' or @name='name'][not(@readonly) and not(@disabled)]"), 3),
                    "La page de consultation expose un champ modifiable pour le nom du type");
            System.out.println("CONSULTATION TYPE DE SALLE OK (lecture seule) : " + typeCree);
        } finally {
            if (!driver.getWindowHandle().equals(fenetreListe)
                    && !fenetresAvant.contains(driver.getWindowHandle())) {
                driver.close();
            }
            if (driver.getWindowHandles().contains(fenetreListe)) {
                driver.switchTo().window(fenetreListe);
                openPage(PAGE_TYPES);
                attendreListe();
            }
        }
    }

    @Test
    @Order(6)
    void modifierLeTypeCree() {
        Assumptions.assumeTrue(typeCree != null, "Aucun type créé : modification ignorée");
        assertTrue(chercherType(typeCree), "Type introuvable avant modification : " + typeCree);

        cliquerAction(typeCree, "EditIcon", "Modifier", 2);
        wait.until(ExpectedConditions.visibilityOfElementLocated(dialog));

        String nomModifie = typeCree + "Modifie";
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nomModifie);
        submitDialog();
        confirmSwal(2);

        typeCree = nomModifie;
        assertTrue(chercherType(typeCree), "Le type modifié est absent de la liste : " + typeCree);
        System.out.println("MODIFICATION TYPE DE SALLE OK : " + typeCree);
    }

    private void ouvrirListe() {
        openPage(PAGE_TYPES);
        attendreListe();
    }

    private void attendreListe() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouter));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table//tbody//tr")));
    }

    private boolean chercherType(String nom) {
        ouvrirListe();
        By recherche = By.xpath("//input[contains(translate(@placeholder,"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'recherch')]");
        WebElement champ = wait.until(ExpectedConditions.elementToBeClickable(recherche));
        replaceText(champ, nom);
        champ.sendKeys(Keys.ENTER);
        pause(800);
        return isPresent(By.xpath(rowXpath(nom)), 10);
    }

    private void cliquerAction(String nom, String testId, String label, int index) {
        String ligne = rowXpath(nom);
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(ligne)));
        List<WebElement> actions = row.findElements(By.xpath(
                ".//*[local-name()='svg' and @data-testid=" + xpathLiteral(testId) + "]"));
        if (actions.isEmpty()) {
            actions = row.findElements(By.xpath(
                    ".//*[@aria-label=" + xpathLiteral(label) + " or @title=" + xpathLiteral(label) + "]"));
        }
        if (actions.isEmpty()) {
            actions = row.findElements(By.xpath(
                    ".//td[last()]//*[self::button or @role='button' or local-name()='svg']"));
            if (actions.size() >= index) {
                actions = List.of(actions.get(index - 1));
            } else {
                actions = List.of();
            }
        }
        if (actions.isEmpty()) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Action « " + label + " » introuvable sur la ligne du type : " + nom);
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
