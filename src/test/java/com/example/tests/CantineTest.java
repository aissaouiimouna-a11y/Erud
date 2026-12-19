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
 * Cantine > Gestion de la cantine.
 * Ces tests ne créent aucun repas : la suppression d'un repas n'est pas encore connue,
 * et un repas de test resterait visible des élèves.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CantineTest extends BaseTest {

    private static final String BASE_URL = "https://staging.erudaxis.com";
    private static final String PAGE_CANTINE = "/cantine/gestion-cantine";

    private static final String[] CATEGORIES = {
            "Tous les repas", "Petit-déjeuner", "Goûter matin", "Déjeuner",
            "Goûter l'après-midi", "Dîner"
    };

    private final By titrePage = By.xpath("//*[contains(text(),'Gestion de la Cantine')]");
    private final By titreModal = By.xpath("//*[normalize-space(text())='Ajouter un nouveau repas']");
    private final By boutonAjouterRepas = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                    + "'abcdefghijklmnopqrstuvwxyz'),'ajouter un repas')]");
    private final By boutonCreer = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzé'),'créer le repas')]");
    private final By annuler = By.xpath(
            "//button[normalize-space(.)='ANNULER' or normalize-space(.)='Annuler']");
    private final By nomRepas = By.xpath("//input[contains(@placeholder,'Pizza Margherita')]");

    @Test
    @Order(1)
    void laPageAfficheLesOnglets() {
        ouvrir(PAGE_CANTINE, titrePage);

        assertTrue(visible("//*[contains(text(),'Repas Disponibles')]"), "Onglet « Repas Disponibles » absent");
        assertTrue(visible("//*[contains(text(),'Toutes les Réservations')]"),
                "Onglet « Toutes les Réservations » absent");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouterRepas))
                .isDisplayed(), "Bouton « Ajouter un repas » absent");
    }

    @Test
    @Order(2)
    void lesSixCategoriesSontProposees() {
        ouvrir(PAGE_CANTINE, titrePage);

        for (String categorie : CATEGORIES) {
            assertTrue(visible("//*[normalize-space(text())=\"" + categorie + "\"]"),
                    "Catégorie absente : " + categorie);
        }
    }

    @Test
    @Order(3)
    void laFenetreAjouterProposeLesChamps() {
        ouvrir(PAGE_CANTINE, titrePage);
        cliquer(boutonAjouterRepas);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreModal));

        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(nomRepas)).isDisplayed(),
                "Champ « Nom du repas » absent");
        for (String libelle : new String[] {"Catégorie", "Emoji", "Date", "Description",
                "Prix (TND", "Quantité"}) {
            assertTrue(visible("//*[starts-with(normalize-space(text()),'" + libelle + "')]"),
                    "Champ absent : " + libelle);
        }
        cliquer(annuler);
    }

    @Test
    @Order(4)
    void leCompteurDeCaracteresSuitLaSaisie() {
        ouvrir(PAGE_CANTINE, titrePage);
        cliquer(boutonAjouterRepas);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreModal));

        assertTrue(visibleComplet("0/35 caractères"), "Compteur initial « 0/35 » absent");
        saisir(nomRepas, "Pizza");
        assertTrue(visibleComplet("5/35 caractères"), "Le compteur n'affiche pas « 5/35 »");
        cliquer(annuler);
    }

    @Test
    @Order(5)
    void formulaireVideNeSEnregistrePas() {
        ouvrir(PAGE_CANTINE, titrePage);
        cliquer(boutonAjouterRepas);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreModal));

        cliquer(boutonCreer);
        pause(1000);

        assertTrue(visible("//*[normalize-space(text())='Ajouter un nouveau repas']"),
                "La fenêtre ne doit pas se fermer avec un formulaire vide");
        cliquer(annuler);
    }

    @Test
    @Order(6)
    void lOngletReservationsAfficheLesReservations() {
        ouvrir(PAGE_CANTINE, titrePage);
        assertTrue(visible("//*[normalize-space(text())='Petit-déjeuner']"),
                "Sous-onglets des repas absents au départ");

        cliquer(By.xpath("//*[contains(text(),'Toutes les Réservations')]"));

        // Les catégories de repas laissent la place à la liste des réservations
        assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='Petit-déjeuner']"))),
                "L'onglet « Toutes les Réservations » ne s'affiche pas");
        // Aucun clic sur ANNULER : cela annulerait une vraie réservation
    }

    // ---------- Outils ----------

    // Texte réparti sur plusieurs nœuds (ex. « 5 » puis « /35 caractères ») : on cherche
    // l'élément le plus petit dont le texte complet contient la phrase
    private boolean visibleComplet(String phrase) {
        return visible("//*[contains(normalize-space(.),'" + phrase + "')"
                + " and not(*[contains(normalize-space(.),'" + phrase + "')])]");
    }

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

    private void saisir(By champ, String valeur) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(champ));
        element.click();
        element.sendKeys(valeur);
    }

    private void cliquer(By cible) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(cible));
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        safeClick(element);
    }
}