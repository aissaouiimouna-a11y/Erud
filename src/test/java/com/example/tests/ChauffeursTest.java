package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Transport > Configuration > Chauffeurs.
 * Vérifie les actions visibles et le formulaire sans créer ni modifier de chauffeur.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ChauffeursTest extends BaseTest {

    private static final String PAGE_CHAUFFEURS = "/gestion-bus/configuration/chauffeurs";

    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'ajouter un chauffeur')]");
    private final By boutonsMenuChauffeur = By.xpath(
            "//button[.//*[local-name()='svg' and @data-testid='MoreVertIcon']]");
    private final By titreAjout = By.xpath(
            "//*[normalize-space(.)='Ajouter un nouveau chauffeur']");
    private final By dialog = By.xpath(DIALOG);
    private final By boutonAnnuler = By.xpath(
            "//*[@role='dialog']//button[normalize-space(.)='Annuler']");

    @Test
    @Order(1)
    void listeAfficheLesChauffeursEtLeursActions() {
        ouvrirListe();

        assertTrue(isVisible(boutonAjouter, 5), "Bouton « Ajouter un Chauffeur » absent");
        assertTrue(isVisible(boutonsMenuChauffeur, 5),
                "Aucune carte de chauffeur avec menu d'actions n'est visible");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonsMenuChauffeur)));
        assertTrue(isVisible(By.xpath("//*[normalize-space(.)='Modifier']"), 5),
                "Action « Modifier » absente");
        assertTrue(isVisible(By.xpath("//*[normalize-space(.)='Supprimer']"), 5),
                "Action « Supprimer » absente");
        driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
    }

    @Test
    @Order(2)
    void formulaireAjoutAfficheLesChampsObligatoires() {
        ouvrirListe();
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAjouter)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreAjout));
        wait.until(ExpectedConditions.visibilityOfElementLocated(dialog));

        for (String placeholder : new String[] {
                "Ex: Ahmed", "Ex: Benali", "Ex: ahmed.benali@email.com",
                "Ex: 12345678", "Ex: 12 Rue Mohammed V"}) {
            assertTrue(isVisible(By.xpath(DIALOG + "//input[@placeholder="
                    + xpathLiteral(placeholder) + "]"), 5),
                    "Champ absent : " + placeholder);
        }

        assertTrue(isVisible(By.xpath(DIALOG
                + "//*[contains(normalize-space(.),'Numéro de Téléphone')]"), 5),
                "Champ « Numéro de Téléphone » absent");
        assertTrue(isVisible(selecteurSousLabel("Pays"), 5),
                "Sélecteur « Pays » absent");
        assertTrue(isVisible(selecteurSousLabel("Ville"), 5),
                "Sélecteur « Ville » absent");
        assertTrue(isVisible(boutonAnnuler, 5), "Bouton « Annuler » absent");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAnnuler)));
        assertTrue(isAbsent(dialog, 5), "Le formulaire d'ajout du chauffeur ne s'est pas fermé");
    }

    private void ouvrirListe() {
        openPage(PAGE_CHAUFFEURS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouter));
        wait.until(ExpectedConditions.presenceOfElementLocated(boutonsMenuChauffeur));
    }

    private By selecteurSousLabel(String label) {
        return By.xpath(DIALOG + "//label[contains(normalize-space(.),"
                + xpathLiteral(label) + ")]/following::*[self::select or @role='combobox' "
                + "or @aria-haspopup='listbox' or self::button][1]"
                + " | " + DIALOG + "//*[normalize-space(.)=" + xpathLiteral(label)
                + "]/following::*[self::select or @role='combobox' "
                + "or @aria-haspopup='listbox' or self::button][1]");
    }
}
