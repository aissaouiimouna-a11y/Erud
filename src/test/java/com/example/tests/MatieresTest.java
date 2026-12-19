package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Gestion scolaire > Matières.
 * La matière de test reçoit un enseignant, est modifiée, puis supprimée.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MatieresTest extends BaseTest {

    private static final String PAGE_MATIERES = "/subject";

    private static String matiereCreee;

    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÈÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzèé'),'ajouter mati')]");
    private final By dialog = By.xpath(DIALOG);
    private final By champNom = By.xpath(DIALOG + "//input[@placeholder='Nom de la matière']");
    private final By caseEnseignant = By.xpath(DIALOG + "//input[@type='checkbox']");
    private final By boutonTransfertDroite = By.xpath(DIALOG
            + "//button[.//*[local-name()='svg' and (@data-testid='ArrowForwardIcon'"
            + " or @data-testid='KeyboardArrowRightIcon' or @data-testid='ChevronRightIcon')]]"
            + " | " + DIALOG + "//button[normalize-space(.)='›' or normalize-space(.)='>']");

    @Test
    @Order(1)
    void listeAfficheLesActionsPrincipales() {
        ouvrirListe();

        assertTrue(isVisible(boutonAjouter, 5), "Bouton « +Ajouter Matière » absent");
        assertTrue(isPresent(textLocatorIgnoreCase("Import Excel"), 5),
                "Action « Import Excel » absente");
        assertTrue(isPresent(champRecherche(), 5), "Champ de recherche absent");
        assertTrue(isPresent(By.xpath("//th[contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÈÉ','abcdefghijklmnopqrstuvwxyzèé'),'action')]"), 5),
                "Colonne « Action » absente");
    }

    @Test
    @Order(2)
    void formulaireAjouterMatiereProposeNomEtEnseignants() {
        ouvrirListe();
        ouvrirFormulaireAjout();

        assertTrue(isVisible(champNom, 5), "Champ « Nom de la matière » absent");
        assertTrue(isPresent(By.xpath(DIALOG
                + "//*[contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÈÉ','abcdefghijklmnopqrstuvwxyzèé'),'enseignants')]"), 5),
                "Sélection des enseignants absente");
        assertTrue(isPresent(By.xpath(DIALOG + "//input[contains(@placeholder,'Rechercher')]"), 5),
                "Champs de recherche des enseignants absents");
        assertTrue(isPresent(caseEnseignant, 5), "Aucun enseignant sélectionnable dans la liste");
        assertTrue(isVisible(boutonTransfertDroite, 5), "Bouton de transfert des enseignants absent");
        closeDialog();
    }

    @Test
    @Order(3)
    void formulaireVideNeSEnregistrePas() {
        ouvrirListe();
        ouvrirFormulaireAjout();

        submitDialog();
        assertTrue(isVisible(dialog, 5), "Le formulaire ne doit pas se fermer sans matière");
        closeDialog();
    }

    @Test
    @Order(4)
    void creerUneMatiereAvecUnEnseignant() {
        String nom = "MatiereAuto" + String.valueOf(System.currentTimeMillis()).substring(6);

        ouvrirListe();
        ouvrirFormulaireAjout();
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nom);
        ajouterPremierEnseignant();
        submitDialog();
        confirmSwal(2);

        matiereCreee = nom;
        assertTrue(chercherMatiere(nom), "La matière créée est absente de la liste : " + nom);
        System.out.println("CRÉATION MATIÈRE OK : " + matiereCreee);
    }

    @Test
    @Order(5)
    void modifierLaMatiereCreee() {
        Assumptions.assumeTrue(matiereCreee != null,
                "Aucune matière créée : modification ignorée");
        assertTrue(chercherMatiere(matiereCreee),
                "Matière introuvable avant modification : " + matiereCreee);

        clickRowAction(matiereCreee, "EditIcon", 1);
        wait.until(ExpectedConditions.visibilityOfElementLocated(champNom));

        String nomModifie = matiereCreee + "Modifie";
        replaceText(wait.until(ExpectedConditions.elementToBeClickable(champNom)), nomModifie);
        submitDialog();
        confirmSwal(2);

        matiereCreee = nomModifie;
        assertTrue(chercherMatiere(matiereCreee),
                "La matière modifiée est absente de la liste : " + matiereCreee);
        System.out.println("MODIFICATION MATIÈRE OK : " + matiereCreee);
    }

    @Test
    @Order(6)
    void supprimerLaMatiereCreee() {
        Assumptions.assumeTrue(matiereCreee != null,
                "Aucune matière créée : suppression ignorée");
        assertTrue(chercherMatiere(matiereCreee),
                "Matière introuvable avant suppression : " + matiereCreee);

        clickRowAction(matiereCreee, "DeleteIcon", 2);
        confirmSwal(3);

        ouvrirListe();
        saisirRecherche(matiereCreee);
        assertTrue(isAbsent(textLocator(matiereCreee), 10),
                "La matière est toujours présente après suppression : " + matiereCreee);
        System.out.println("SUPPRESSION MATIÈRE OK : " + matiereCreee);
    }

    private void ouvrirListe() {
        openPage(PAGE_MATIERES);
        wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouter));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table//tbody//tr")));
    }

    private void ouvrirFormulaireAjout() {
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAjouter)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(dialog));
        pause(800);
        screenshot("matieres-ajout");
        dumpDialog();
    }

    private void ajouterPremierEnseignant() {
        List<WebElement> cases = driver.findElements(caseEnseignant);
        if (cases.isEmpty()) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Aucun enseignant disponible pour associer à la matière.");
        }
        safeClick(cases.get(0));

        if (!isVisible(boutonTransfertDroite, 3)) {
            List<WebElement> boutons = driver.findElements(By.xpath(DIALOG + "//button"));
            if (boutons.size() < 2) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "Bouton de transfert vers les enseignants sélectionnés introuvable.");
            }
            safeClick(boutons.get(1));
        } else {
            safeClick(driver.findElement(boutonTransfertDroite));
        }
        pause(400);
    }

    private boolean chercherMatiere(String nom) {
        ouvrirListe();
        saisirRecherche(nom);
        return isPresent(By.xpath(rowXpath(nom)), 10);
    }

    private void saisirRecherche(String texte) {
        WebElement recherche = wait.until(
                ExpectedConditions.elementToBeClickable(champRecherche()));
        replaceText(recherche, texte);
        recherche.sendKeys(Keys.ENTER);
        pause(800);
    }

    private By champRecherche() {
        return By.xpath("//input[contains(translate(@placeholder,"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÈÉ','abcdefghijklmnopqrstuvwxyzèé'),'recherch')]");
    }
}
