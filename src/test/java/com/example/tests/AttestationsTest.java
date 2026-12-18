package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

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
 * Page Demandes > Attestations.
 * Aucun de ces tests ne clique sur « Définir comme template » : ce bouton change le
 * modèle par défaut de tout l'établissement. Les modifications de texte ne sont
 * jamais enregistrées.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AttestationsTest extends BaseTest {

    private static final String BASE_URL = "https://staging.erudaxis.com";
    private static final String PAGE_ATTESTATIONS = "/schooling/demandes/attestations";

    private static final String[] MODELES = {
            "Attestation de stage",
            "Attestation de travail",
            "Attestation de participation formation",
            "Attestation de présence",
            "Attestation d'inscription"
    };

    private final By titrePage = By.xpath("//*[contains(text(),'Quelle attestation')]");
    private final By changerDeType = By.xpath(
            "//button[contains(normalize-space(.),'Changer de type')]");
    private final By editeur = By.cssSelector(".ql-editor, [contenteditable='true'], iframe");

    @Test
    @Order(1)
    void lesCinqModelesSontProposes() {
        ouvrir(PAGE_ATTESTATIONS, titrePage);

        for (String modele : MODELES) {
            assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
                    carteModele(modele))).isDisplayed(), "Modèle absent : " + modele);
        }
    }

    @Test
    @Order(2)
    void chaqueModeleOuvreSonEditeur() {
        for (String modele : MODELES) {
            ouvrir(PAGE_ATTESTATIONS, titrePage);
            cliquer(boutonChoisir(modele));

            // Étiquette du modèle choisi, éditeur, aperçu et bouton de retour
            assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[normalize-space(text())=\"" + modele + "\"]")))
                    .isDisplayed(), "Éditeur non ouvert pour : " + modele);
            assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(text(),'Aperçu du document')]")))
                    .isDisplayed(), "Aperçu absent : " + modele);
            System.out.println("MODELE OK : " + modele);
        }
    }

    @Test
    @Order(3)
    void changerDeTypeRamenerAuxModeles() {
        ouvrir(PAGE_ATTESTATIONS, titrePage);
        cliquer(boutonChoisir("Attestation de stage"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Aperçu du document')]")));

        cliquer(changerDeType);

        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(titrePage))
                .isDisplayed(), "Retour à la liste des modèles impossible");
    }

    @Test
    @Order(4)
    void modifierLeTexteSansEnregistrer() {
        String ajout = " TEST-AUTO-" + System.currentTimeMillis();

        ouvrir(PAGE_ATTESTATIONS, titrePage);
        cliquer(boutonChoisir("Attestation de stage"));

        ajouterTexteDansEditeur("Attestation de stage", ajout);

        // On quitte la page sans enregistrer : rien n'est modifié côté établissement
        ouvrir(PAGE_ATTESTATIONS, titrePage);
        System.out.println("MODIFICATION TEMPORAIRE OK (non enregistrée)");
    }

    private By carteModele(String modele) {
        return By.xpath("//*[normalize-space(text())=\"" + modele + "\"]");
    }

    // Lien « Choisir → » situé dans la carte du modèle
    private By boutonChoisir(String modele) {
        return By.xpath("(//*[normalize-space(text())=\"" + modele + "\"]"
                + "/following::*[contains(normalize-space(text()),'Choisir')])[1]");
    }

    private void ajouterTexteDansEditeur(String modele, String ajout) {
        try {
            WebElement zone = wait.until(driver -> {
                for (WebElement candidate : driver.findElements(editeur)) {
                    if (candidate.isDisplayed()) {
                        return candidate;
                    }
                }
                return null;
            });
            if ("iframe".equalsIgnoreCase(zone.getTagName())) {
                driver.switchTo().frame(zone);
                try {
                    WebElement contenu = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(By.tagName("body")));
                    safeClick(contenu);
                    contenu.sendKeys(Keys.chord(Keys.CONTROL, Keys.END), ajout);
                    assertTrue(wait.until(ExpectedConditions.textToBePresentInElement(
                            contenu, ajout.trim())),
                            "Le texte saisi n'apparaît pas dans l'éditeur");
                } finally {
                    driver.switchTo().defaultContent();
                }
            } else {
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block:'center'});", zone);
                pause(300);
                safeClick(zone);
                zone.sendKeys(Keys.chord(Keys.CONTROL, Keys.END), ajout);
                assertTrue(wait.until(ExpectedConditions.textToBePresentInElement(
                        zone, ajout.trim())),
                        "Le texte saisi n'apparaît pas dans l'éditeur");
            }
        } catch (TimeoutException e) {
            screenshot("attestation-editeur-introuvable");
            dumpPage("Éditeur absent pour " + modele);
            for (WebElement candidate : driver.findElements(
                    By.cssSelector("iframe, [contenteditable], [role='textbox'], textarea"))) {
                System.out.println("Candidat éditeur : tag=" + candidate.getTagName()
                        + " class=" + candidate.getAttribute("class")
                        + " id=" + candidate.getAttribute("id")
                        + " contenteditable=" + candidate.getAttribute("contenteditable"));
            }
            throw e;
        }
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