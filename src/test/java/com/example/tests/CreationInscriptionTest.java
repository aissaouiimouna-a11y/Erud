package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Création d'une inscription, puis suppression de l'inscription créée (le menu ⋮ propose "Supprimer inscription").
 * La suppression ne vise que la référence détectée comme NOUVELLE par le test de création (commençant par "I").
 */
class CreationInscriptionTest extends BillingCreationBase {
    @Override protected String nomDocument() { return "inscription"; }
    @Override protected String pageListe() { return "/administration/billing/inscriptions"; }
    @Override protected String pageNouveau() { return "/administration/billing/new-insc"; }
    @Override protected String titreFragment() { return "inscription("; }
    @Override protected String[] boutonCreer() { return new String[] {"créer", "inscription"}; }
    @Override protected String statutInitial() { return "À payer"; }
    @Override protected String boutonNouveau() { return "Nouvelle inscription"; }

    @Test
    @Order(2)
    void supprimerLInscriptionCreee() {
        Assumptions.assumeTrue(nouvelleReference != null && nouvelleReference.startsWith("I"),
                "Aucune nouvelle inscription identifiée : suppression ignorée (par sécurité)");
        String ref = nouvelleReference;

        openPage(pageListe());
        assertTrue(isPresent(textLocatorIgnoreCase(titreFragment()), 15));
        pause(1500);

        // Menu ⋮ de la carte qui contient la référence
        By menu = By.xpath("//*[text()[contains(.,'" + ref + "')]]"
                + "/ancestor::*[.//*[local-name()='svg' and @data-testid='MoreVertIcon']][1]"
                + "//*[local-name()='svg' and @data-testid='MoreVertIcon']/ancestor::button[1]");
        WebElement bouton = wait.until(ExpectedConditions.presenceOfElementLocated(menu));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", bouton);
        pause(500);
        safeClick(bouton);

        By supprimer = By.xpath("//*[@role='menuitem'][contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'supprimer')]");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(supprimer)));
        confirmSwal(3);

        openPage(pageListe());
        assertTrue(isPresent(textLocatorIgnoreCase(titreFragment()), 15));
        assertTrue(isAbsent(textLocator(ref), 10), "L'inscription '" + ref + "' est toujours présente");
        System.out.println("SUPPRESSION INSCRIPTION OK : " + ref);
    }
}
