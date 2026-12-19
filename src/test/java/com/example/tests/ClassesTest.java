package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Gestion scolaire > Classes.
 * La classe créée est modifiée puis supprimée pour nettoyer les données de test.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ClassesTest extends BaseTest {

    private static final String PAGE_CLASSES = "/classes";
    private static final String PAGE_AJOUT = "/classes/add-class";

    private static String classeCreee;

    private final By champNom = By.xpath(
            "//input[@placeholder='Nom de la classe' or @name='name' or @name='className']");
    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzé'),'ajouter')]");
    private final By boutonAjouterMatiere = By.xpath(
            "//*[self::button or @role='button'][contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'ajouter une autre matière')]");
    private final By selections = By.xpath(
            "//input[@placeholder='Toutes les périodes' or @placeholder='Tous les niveaux'"
                    + " or @placeholder='Tous les parcours' or @placeholder='Toutes les sections'"
                    + " or @placeholder='Toutes les matières' or @placeholder='Tous les enseignants']");

    @Test
    @Order(1)
    void listeAfficheLesCartesEtLeFiltre() {
        ouvrirListe();

        assertTrue(isPresent(By.xpath("//*[contains(normalize-space(.),'Afficher Filtres')]"), 5),
                "Contrôle « Afficher Filtres » absent");
        assertTrue(isPresent(By.xpath("//*[contains(normalize-space(.),'Ajouter classe')]"), 5),
                "Carte « Ajouter classe » absente");
    }

    @Test
    @Order(2)
    void formulaireAjouterClasseProposeLesChamps() {
        ouvrirFormulaireAjout();

        assertTrue(isVisible(champNom, 5), "Champ « Nom de la classe » absent");
        assertTrue(driver.findElements(selections).size() >= 6,
                "Une ou plusieurs sélections obligatoires sont absentes");
        assertTrue(isVisible(boutonAjouterMatiere, 5),
                "Bouton « Ajouter une autre matière » absent");
    }

    @Test
    @Order(3)
    void formulaireVideNeSEnregistrePas() {
        ouvrirFormulaireAjout();
        cliquerAjouter();

        assertTrue(isVisible(champNom, 5), "Le formulaire vide ne doit pas être quitté");
    }

    @Test
    @Order(4)
    void creerUneClasse() {
        String nom = "ClasseAuto" + String.valueOf(System.currentTimeMillis()).substring(6);

        ouvrirFormulaireAjout();
        remplirClasse(nom);
        cliquerAjouter();
        confirmSwal(2);

        classeCreee = nom;
        ouvrirListe();
        assertTrue(isPresent(carte(classeCreee), 10),
                "La classe créée est absente de la liste : " + classeCreee);
        System.out.println("CRÉATION CLASSE OK : " + classeCreee);
    }

    @Test
    @Order(5)
    void modifierLaClasseCreee() {
        Assumptions.assumeTrue(classeCreee != null, "Aucune classe créée : modification ignorée");
        ouvrirListe();
        assertTrue(isPresent(carte(classeCreee), 10),
                "Classe introuvable avant modification : " + classeCreee);

        ouvrirMenuActions(classeCreee);
        cliquerMenu("Modifier");
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(champNom));
        } catch (TimeoutException e) {
            screenshot("classes-formulaire-modification-introuvable");
            dumpPage("Après clic sur Modifier la classe " + classeCreee);
            throw e;
        }

        String nomModifie = classeCreee + "Modifie";
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nomModifie);
        cliquerModifier();
        confirmSwal(2);

        classeCreee = nomModifie;
        ouvrirListe();
        assertTrue(isPresent(carte(classeCreee), 10),
                "La classe modifiée est absente de la liste : " + classeCreee);
        System.out.println("MODIFICATION CLASSE OK : " + classeCreee);
    }

    @Test
    @Order(6)
    void supprimerLaClasseCreee() {
        Assumptions.assumeTrue(classeCreee != null, "Aucune classe créée : suppression ignorée");
        ouvrirListe();
        assertTrue(isPresent(carte(classeCreee), 10),
                "Classe introuvable avant suppression : " + classeCreee);

        ouvrirMenuActions(classeCreee);
        cliquerMenu("Supprimer");
        confirmSwal(3);

        ouvrirListe();
        assertTrue(isAbsent(carte(classeCreee), 10),
                "La classe est toujours présente après suppression : " + classeCreee);
        System.out.println("SUPPRESSION CLASSE OK : " + classeCreee);
    }

    private void ouvrirListe() {
        openPage(PAGE_CLASSES);
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(normalize-space(.),'Ajouter classe')]")));
    }

    private void ouvrirFormulaireAjout() {
        openPage(PAGE_AJOUT);
        wait.until(ExpectedConditions.visibilityOfElementLocated(champNom));
    }

    private void remplirClasse(String nom) {
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nom);
        choisirPremiereOption("Toutes les périodes");
        choisirPremiereOption("Tous les niveaux");
        choisirPremiereOption("Tous les parcours");
        choisirPremiereOption("Toutes les sections");
        choisirPremiereOption("Toutes les matières");
        choisirPremiereOption("Tous les enseignants");
    }

    private void choisirPremiereOption(String placeholder) {
        By champ = By.xpath("//input[@placeholder=" + xpathLiteral(placeholder) + "]");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(champ)));
        pickFirstOption();
    }

    private void cliquerAjouter() {
        By ajouter = By.xpath("//button[normalize-space(.)='AJOUTER'"
                + " or normalize-space(.)='Ajouter']");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(ajouter)));
    }

    private void cliquerModifier() {
        By modifier = By.xpath("//button[normalize-space(.)='MODIFIER'"
                + " or normalize-space(.)='Modifier'"
                + " or normalize-space(.)='ENREGISTRER']");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(modifier)));
    }

    private By carte(String nom) {
        return By.xpath("//*[text()[contains(.,"
                + xpathLiteral(nom) + ")]]/ancestor::*[.//span[normalize-space(.)='more_vert']][1]");
    }

    private void ouvrirMenuActions(String nom) {
        WebElement elementCarte = wait.until(
                ExpectedConditions.visibilityOfElementLocated(carte(nom)));
        By menu = By.xpath(".//span[normalize-space(.)='more_vert']");
        WebElement boutonMenu = elementCarte.findElement(menu);
        safeClick(boutonMenu);
    }

    private void cliquerMenu(String libelle) {
        By menuItem = By.xpath("//*[@role='menuitem'][contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                + xpathLiteral(libelle.toLowerCase()) + ")]");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(menuItem)));
    }
}
