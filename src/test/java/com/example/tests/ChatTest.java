package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Messagerie.
 * Vérifie l'écran et la recherche de contacts sans créer de conversation ni envoyer de message.
 */
class ChatTest extends BaseTest {

    private static final String PAGE_CHAT = "/chat";

    private final By titrePage = By.xpath(
            "//*[normalize-space(.)='Messagerie']");
    private final By nouveauMessage = By.xpath(
            "//button[@aria-label='Nouvelle conversation' or @title='Nouvelle conversation' "
                    + "or .//*[local-name()='svg' and @data-testid='AddIcon']]");
    private final By titreNouvelleConversation = By.xpath(
            "//*[normalize-space(.)='Nouvelle conversation']");
    private final By rechercheContacts = By.xpath(
            "//input[@placeholder='Nom, email...']");
    private final By listeContacts = By.xpath(
            "//*[normalize-space(.) and (contains(normalize-space(.),'Contacts ('))]");

    @Test
    void ouvrirEtFermerLaRechercheDeNouvelleConversation() {
        openPage(PAGE_CHAT);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titrePage));

        assertTrue(isVisible(nouveauMessage, 5),
                "Bouton de nouvelle conversation absent");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(nouveauMessage)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreNouvelleConversation));

        assertTrue(isVisible(rechercheContacts, 5),
                "Champ « Rechercher des contacts » absent");
        assertTrue(isVisible(listeContacts, 5),
                "Liste de contacts absente");

        WebElement dialogue = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[@role='dialog']")));
        assertTrue(dialogue.isDisplayed(), "La fenêtre « Nouvelle conversation » n'est pas visible");

        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        assertTrue(isAbsent(By.xpath("//*[@role='dialog']"), 5),
                "La fenêtre « Nouvelle conversation » ne s'est pas fermée");
    }
}
