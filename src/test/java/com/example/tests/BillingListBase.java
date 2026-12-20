package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Scénarios communs aux pages de Facturation présentées sous forme de cartes
 * (Devis, Factures, Inscriptions) : navigation, affichage, onglets, recherche par numéro,
 * ouverture du formulaire de création, menu d'actions (⋮) d'une carte.
 * Chaque sous-classe fournit seulement les libellés et l'adresse de sa page.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
abstract class BillingListBase extends BaseTest {

    /** Libellé exact du sous-menu (ex. "Devis"). */
    protected abstract String menuLabel();

    /** Chemin de la page (ex. "/administration/billing/quotations"). */
    protected abstract String pagePath();

    /** Partie caractéristique de l'URL (ex. "quotations"). */
    protected abstract String urlFragment();

    /** Début du titre de la liste, en minuscules (ex. "devis ("). */
    protected abstract String titreFragment();

    /** Libellés des onglets de statut. */
    protected abstract String[] onglets();

    /** Fragment (minuscules) du placeholder du champ de recherche. */
    protected abstract String champRecherche();

    /** Libellé du bouton de création (ex. "Nouveau devis"). */
    protected abstract String boutonNouveau();

    // ------------------------------------------------------------------ outils

    protected final void ouvrirFormulaireDepuisOngletInitial() {
        ouvrirLaPage();
        String statut = onglets()[0];
        clickByExactText(statut);
        pause(1000);
        assertTrue(isPresent(textLocatorIgnoreCase(titreFragment()), 10),
                "La liste devrait rester visible après sélection du statut '" + statut + "'");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(
                textLocatorIgnoreCase(boutonNouveau()))));
    }

    private void ouvrirLaPage() {
        openPage(pagePath());
        assertTrue(isPresent(textLocatorIgnoreCase(titreFragment()), 15),
                "Le titre de la liste ('" + titreFragment() + "...') devrait s'afficher sur " + pagePath());
    }

    /** Nombre annoncé dans le titre, par exemple 2 pour "Devis (2)" ; -1 si introuvable. */
    private int totalAnnonce() {
        try {
            WebElement titre = driver.findElement(textLocatorIgnoreCase(titreFragment()));
            Matcher m = Pattern.compile("\\((\\d+)\\)").matcher(titre.getText());
            return m.find() ? Integer.parseInt(m.group(1)) : -1;
        } catch (Exception e) {
            return -1;
        }
    }

    /** Nombre de cartes affichées (une carte contient "Numéro de référence"). */
    private int nombreDeCartes() {
        int n = 0;
        for (WebElement e : driver.findElements(textLocator("Numéro de référence"))) {
            if (e.isDisplayed()) {
                n++;
            }
        }
        return n;
    }

    // ------------------------------------------------------------------- tests

    @Test
    @Order(1)
    void naviguerVersLaPage() {
        clickByText("Gestion Administration");
        clickByText("Gestion financière");
        clickByExactText("Facturation");
        clickByExactText(menuLabel());

        wait.until(ExpectedConditions.urlContains(urlFragment()));
        assertTrue(isPresent(textLocatorIgnoreCase(titreFragment()), 15),
                "Le titre de la liste devrait s'afficher après la navigation par le menu");
        System.out.println("NAVIGATION OK : " + menuLabel());
    }

    @Test
    @Order(2)
    void afficherLaListe() {
        ouvrirLaPage();
        assertTrue(isPresent(textLocatorIgnoreCase("afficher filtres"), 5), "Bouton 'Afficher Filtres' attendu");
        for (String onglet : onglets()) {
            assertTrue(isPresent(textLocator(onglet), 5), "Onglet '" + onglet + "' attendu");
        }
        assertTrue(isPresent(textLocatorIgnoreCase(boutonNouveau()), 5),
                "Bouton '" + boutonNouveau() + "' attendu");
        assertTrue(isPresent(By.xpath("//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                + "'abcdefghijklmnopqrstuvwxyz'),'" + champRecherche() + "')]"), 5),
                "Champ de recherche attendu");

        int total = totalAnnonce();
        int cartes = nombreDeCartes();
        System.out.println("LISTE " + menuLabel() + " : " + total + " annoncé(s), " + cartes + " carte(s) affichée(s)");
        if (total >= 0) {
            assertTrue(cartes <= total, "Il y a plus de cartes (" + cartes + ") que le nombre annoncé (" + total + ")");
            assertTrue(total == 0 || cartes > 0, "Le titre annonce " + total + " élément(s) mais aucune carte n'est affichée");
        }
    }

    @Test
    @Order(3)
    void parcourirLesOnglets() {
        ouvrirLaPage();
        for (String onglet : onglets()) {
            clickByExactText(onglet);
            pause(1500);
            assertNoServerErrorPage("onglet " + onglet);
            assertTrue(isPresent(textLocatorIgnoreCase(titreFragment()), 10),
                    "Le titre de la liste devrait rester affiché sur l'onglet '" + onglet + "'");
            System.out.println("ONGLET '" + onglet + "' : " + totalAnnonce() + " annoncé(s), "
                    + nombreDeCartes() + " carte(s)");
        }
    }

    @Test
    @Order(4)
    void rechercherParNumero() {
        ouvrirLaPage();
        String corps = driver.findElement(By.tagName("body")).getText();
        Matcher m = Pattern.compile("\\b[A-Z]\\d{12}\\b").matcher(corps);
        Assumptions.assumeTrue(m.find(), "Aucun numéro de référence affiché : recherche ignorée");
        String reference = m.group();

        searchByPlaceholder(champRecherche(), reference);
        if (!isPresent(textLocator(reference), 10)) {
            screenshot(urlFragment() + "-recherche-reference-echec");
            dumpPage(menuLabel() + " après recherche " + reference);
            for (WebElement champ : driver.findElements(By.xpath(
                    "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                            + "'abcdefghijklmnopqrstuvwxyzé'),'" + champRecherche() + "')]"))) {
                if (champ.isDisplayed()) {
                    System.out.println("Recherche saisie : '" + champ.getAttribute("value")
                            + "' dans " + champ.getAttribute("outerHTML"));
                }
            }
            Assertions.fail("Le numéro '" + reference + "' devrait rester affiché après la recherche");
        }

        searchByPlaceholder(champRecherche(), "zzz_inexistant_zzz");
        assertTrue(isAbsent(textLocator(reference), 10),
                "Le numéro '" + reference + "' ne devrait plus s'afficher pour une recherche sans résultat");
        System.out.println("RECHERCHE OK : " + reference);
    }

    @Test
    @Order(5)
    void ouvrirLeFormulaireDeCreation() {
        String avant = driver.getCurrentUrl();
        ouvrirFormulaireDepuisOngletInitial();
        pause(2500);

        boolean fenetre = isVisible(By.xpath(DIALOG), 3);
        boolean autrePage = !driver.getCurrentUrl().equals(avant);
        screenshot(urlFragment() + "-nouveau");
        assertTrue(fenetre || autrePage, "Aucun formulaire ne s'ouvre après le clic sur '" + boutonNouveau() + "'");

        if (fenetre) {
            System.out.println("FORMULAIRE '" + boutonNouveau() + "' : fenêtre modale");
            dumpDialog();
            closeDialog();
        } else {
            System.out.println("FORMULAIRE '" + boutonNouveau() + "' : page " + driver.getCurrentUrl());
            dumpPage("Formulaire " + boutonNouveau());
            driver.navigate().back();
            assertTrue(isPresent(textLocatorIgnoreCase(titreFragment()), 15), "Retour sur la liste");
        }
    }

    @Test
    @Order(6)
    void ouvrirLeMenuActionsDUneCarte() {
        ouvrirLaPage();
        List<WebElement> menus = driver.findElements(By.xpath(
                "//*[local-name()='svg' and @data-testid='MoreVertIcon']/ancestor::button[1]"));
        Assumptions.assumeTrue(!menus.isEmpty(), "Aucune carte avec menu d'actions (⋮) trouvée");

        safeClick(menus.get(0));
        pause(900);
        screenshot(urlFragment() + "-menu-actions");
        List<WebElement> items = driver.findElements(By.xpath("//*[@role='menu']"));
        for (WebElement menu : items) {
            if (menu.isDisplayed()) {
                System.out.println("MENU D'ACTIONS (" + menuLabel() + ") : " + menu.getText().replace("\n", " | "));
            }
        }
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        pause(500);
    }
}