package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Gestion financière > Charges : scénario complet, dans l'ordre.
 *  1. créer une catégorie de charge
 *  2. modifier cette catégorie
 *  3. créer une "autre charge" qui utilise cette catégorie
 *  4. supprimer l'autre charge
 *  5. supprimer la catégorie (possible seulement une fois l'autre charge supprimée)
 * Les données créées portent le préfixe "Cat-" / "Ch-" suivi d'un horodatage, et sont supprimées en fin de scénario.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ChargesCrudTest extends BaseTest {

    private static final String PAGE_CATEGORIES = "/administration/finance/gestionCharge/typeCharge";
    private static final String PAGE_AUTRES = "/administration/finance/gestionCharge/autreCharges";

    private static String categorie;     // nom de la catégorie créée (puis modifiée)
    private static String autreCharge;   // titre de l'autre charge créée

    private static By ligneContenant(String texte) {
        return By.xpath("//table//tbody//tr[contains(., " + xpathLiteral(texte) + ")]");
    }

    private static void rechercherDansListe(String texte) {
        By champRecherche = By.xpath("//input[contains(translate(@placeholder,"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'recherch')"
                + " and translate(normalize-space(@placeholder),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé')!='rechercher']");
        WebElement champ = wait.until(org.openqa.selenium.support.ui.ExpectedConditions
                .elementToBeClickable(champRecherche));
        replaceText(champ, texte);
        champ.sendKeys(Keys.ENTER);
        pause(1500);
    }

    /** Ouvre une liste, cherche le texte dans le champ de recherche, et dit s'il est affiché. */
    private static boolean afficheDansLaListe(String page, String texte) {
        openPage(page);
        assertTrue(isVisible(By.xpath("//table//tbody//tr"), 15), "Le tableau devrait s'afficher sur " + page);
        rechercherDansListe(texte);
        return isVisible(ligneContenant(texte), 10);
    }

    /**
     * Sélectionne une date avec le calendrier du champ "Dates" : un simple texte tapé n'est pas pris en compte
     * (message "Au moins une date doit être sélectionnée"), il faut cliquer sur un jour du calendrier.
     */
    private static void selectionnerDate() {
        WebElement date = dialogFieldByName("dates");
        safeClick(date);
        pause(1000);

        By jourFlatpickr = By.cssSelector(".flatpickr-calendar.open .flatpickr-day:not(.flatpickr-disabled)"
                + ":not(.prevMonthDay):not(.nextMonthDay)");
        By jourGenerique = By.xpath("//*[contains(@class,'alendar') or contains(@class,'icker')]"
                + "//*[self::button or self::td or self::span or self::div][normalize-space(text())='15']");

        if (isPresent(jourFlatpickr, 3)) {
            List<WebElement> jours = driver.findElements(jourFlatpickr);
            safeClick(jours.get(Math.min(14, jours.size() - 1))); // un jour au milieu du mois
        } else {
            if (!isPresent(jourGenerique, 2)) {
                // l'icône calendrier ouvre peut-être le sélecteur
                List<WebElement> icones = date.findElements(By.xpath(
                        "./following::*[self::button or local-name()='svg' or self::i or self::span][1]"));
                if (!icones.isEmpty()) {
                    safeClick(icones.get(0));
                    pause(800);
                }
            }
            if (isPresent(jourGenerique, 3)) {
                safeClick(driver.findElement(jourGenerique));
            } else {
                diagnostiquerDate(date);
                Assertions.fail("Impossible d'ouvrir le calendrier du champ 'Dates' (voir la Console).");
            }
        }
        pause(800);
        screenshot("charges-crud-date-choisie");

        // On ferme le calendrier en cliquant sur le titre de la fenêtre
        List<WebElement> titre = driver.findElements(By.xpath(
                "//*[@role='dialog']//*[normalize-space(text())='Ajouter une autre charge']"));
        if (!titre.isEmpty()) {
            safeClick(titre.get(0));
        }
        pause(600);

        String valeur = String.valueOf(date.getAttribute("value"));
        System.out.println("Date sélectionnée : '" + valeur + "'");
        if (valeur.isBlank() || valeur.matches("\\d+")) {
            diagnostiquerDate(date);
            Assertions.fail("La date n'a pas été prise en compte : '" + valeur + "' (voir la Console).");
        }
    }

    /** Affiche le HTML autour du champ date pour identifier le composant de calendrier. */
    private static void diagnostiquerDate(WebElement date) {
        Object html = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "var p = arguments[0].parentElement; return p ? p.outerHTML.substring(0, 1500) : '';", date);
        Object nbFlatpickr = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "return document.querySelectorAll('.flatpickr-calendar').length;");
        System.out.println("=== DIAGNOSTIC CHAMP DATE ===");
        System.out.println("Calendriers flatpickr dans la page : " + nbFlatpickr);
        System.out.println("HTML autour du champ : " + html);
        System.out.println("=============================");
        screenshot("charges-crud-date-diagnostic");
    }

    // ------------------------------------------------------------ catégories

    @Test
    @Order(1)
    void creerCategorie() {
        openPage(PAGE_CATEGORIES);
        String nom = "Cat-" + System.currentTimeMillis();

        openAddForm("ajouter une catégorie de charge", "charges-crud-ajout-categorie");
        replaceText(dialogFieldByName("chargeType"), nom);
        submitDialog();
        confirmSwal(2);

        assertTrue(afficheDansLaListe(PAGE_CATEGORIES, nom), "La catégorie '" + nom + "' devrait apparaître dans la liste");
        categorie = nom;
        System.out.println("CRÉATION CATÉGORIE OK : " + categorie);
    }

    @Test
    @Order(2)
    void modifierCategorie() {
        Assumptions.assumeTrue(categorie != null, "Catégorie non créée : modification ignorée");
        assertTrue(afficheDansLaListe(PAGE_CATEGORIES, categorie), "Catégorie introuvable avant modification");

        clickRowAction(categorie, "EditIcon", 1); // crayon
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(By.xpath(DIALOG)));
        screenshot("charges-crud-modif-categorie");
        dumpDialog();

        String modifie = categorie + "M";
        replaceText(dialogFieldByName("chargeType"), modifie);
        submitDialog();
        confirmSwal(2);

        categorie = modifie;
        assertTrue(afficheDansLaListe(PAGE_CATEGORIES, categorie), "La catégorie modifiée devrait apparaître dans la liste");
        System.out.println("MODIFICATION CATÉGORIE OK : " + categorie);
    }

    // --------------------------------------------------------- autres charges

    @Test
    @Order(3)
    void creerAutreCharge() {
        Assumptions.assumeTrue(categorie != null, "Catégorie non créée : création de la charge ignorée");
        openPage(PAGE_AUTRES);
        String titre = "Ch-" + System.currentTimeMillis();

        openAddForm("ajouter une autre charge", "charges-crud-ajout-autre-charge");
        selectComboboxByPlaceholder("Choisir une catégorie de charge", categorie);
        selectComboboxByPlaceholder("Choisir un type de charge", null);
        replaceText(dialogFieldByName("titre"), titre);

        selectionnerDate();

        replaceText(dialogFieldByName("valeur"), "123");
        replaceText(wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                By.xpath(DIALOG + "//textarea[@placeholder='Description']"))), "Charge créée par Selenium");

        submitDialog();
        confirmSwal(2);

        assertTrue(afficheDansLaListe(PAGE_AUTRES, titre), "La charge '" + titre + "' devrait apparaître dans la liste");
        autreCharge = titre;
        System.out.println("CRÉATION AUTRE CHARGE OK : " + autreCharge);
    }

    @Test
    @Order(4)
    void supprimerAutreCharge() {
        Assumptions.assumeTrue(autreCharge != null, "Charge non créée : suppression ignorée");
        assertTrue(afficheDansLaListe(PAGE_AUTRES, autreCharge), "Charge introuvable avant suppression");

        clickRowAction(autreCharge, "DeleteIcon", 2); // corbeille
        confirmSwal(3);

        openPage(PAGE_AUTRES);
        rechercherDansListe(autreCharge);
        assertTrue(isAbsent(ligneContenant(autreCharge), 10), "La charge '" + autreCharge + "' est toujours présente");
        System.out.println("SUPPRESSION AUTRE CHARGE OK : " + autreCharge);
    }

    // ------------------------------------------------- suppression catégorie

    @Test
    @Order(5)
    void supprimerCategorie() {
        Assumptions.assumeTrue(categorie != null, "Catégorie non créée : suppression ignorée");
        assertTrue(afficheDansLaListe(PAGE_CATEGORIES, categorie), "Catégorie introuvable avant suppression");

        clickRowAction(categorie, "DeleteIcon", 2); // corbeille
        confirmSwal(3);

        openPage(PAGE_CATEGORIES);
        rechercherDansListe(categorie);
        assertTrue(isAbsent(ligneContenant(categorie), 10), "La catégorie '" + categorie + "' est toujours présente");
        System.out.println("SUPPRESSION CATÉGORIE OK : " + categorie);
    }
}