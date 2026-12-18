package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Gestion scolaire > Année scolaire > Sous-périodes.
 * Ces tests ne créent rien : les options de la liste « Type » ne sont pas encore connues.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SousPeriodesTest extends BaseTest {

    private static final String BASE_URL = "https://staging.erudaxis.com";
    private static final String PAGE_LISTE = "/plan/parametres/sous-period";

    private final By titreListe = By.xpath("//*[contains(text(),'Liste des sous périodes')]");
    private final By titreModal = By.xpath("//*[normalize-space(text())='Ajouter sous période']");
    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzé'),'ajouter sous période')]");
    private final By ajouterDansModal = By.xpath(
            "//button[translate(normalize-space(.),'AJOUTER','ajouter')='ajouter']");
    private final By annuler = By.xpath(
            "//button[normalize-space(.)='ANNULER' or normalize-space(.)='Annuler']");

    @Test
    @Order(1)
    void listeAfficheLeTableau() {
        ouvrir(PAGE_LISTE, titreListe);

        for (String entete : new String[] {"nom sous période", "date de début", "date de fin", "action"}) {
            assertTrue(visible("//*[translate(normalize-space(text()),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzé')='" + entete + "']"),
                    "Colonne absente : " + entete);
        }
    }

    @Test
    @Order(2)
    void laFenetreAjouterProposeLesQuatreChamps() {
        ouvrir(PAGE_LISTE, titreListe);
        cliquer(boutonAjouter);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreModal));

        assertTrue(visible("//input[@placeholder='Nom du sous période']"), "Champ « Nom » absent");
        assertTrue(visible("//*[@role='combobox' or @aria-haspopup='listbox' or self::select]"),
                "Liste « Type » absente");
        assertTrue(visible("//*[starts-with(normalize-space(text()),'Date de début')]"),
                "Champ « Date de début » absent");
        assertTrue(visible("//*[starts-with(normalize-space(text()),'Date de fin')]"),
                "Champ « Date de fin » absent");
        cliquer(annuler);
    }

    @Test
    @Order(3)
    void formulaireVideNeSEnregistrePas() {
        ouvrir(PAGE_LISTE, titreListe);
        cliquer(boutonAjouter);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreModal));

        cliquer(ajouterDansModal);
        pause(1000);

        assertTrue(visible("//*[normalize-space(text())='Ajouter sous période']"),
                "La fenêtre ne doit pas se fermer avec un formulaire vide");
        cliquer(annuler);
    }

    // ---------- Outils ----------

    private boolean visible(String xpath) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath))).isDisplayed();
    }

    // Ouvre une page : essaie openPage(chemin), puis l'URL complète si l'on est ailleurs
    private void ouvrir(String chemin, By attendu) {
        openPage(chemin);
        if (!driver.getCurrentUrl().contains(chemin)) {
            driver.get(BASE_URL + chemin);
        }
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(attendu));
        } catch (TimeoutException e) {
            System.out.println("DIAGNOSTIC URL=" + driver.getCurrentUrl()
                    + " | TITRE=" + driver.getTitle());
            throw e;
        }
    }

    private void cliquer(By cible) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(cible));
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        safeClick(element);
    }
}
