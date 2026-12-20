package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Gestion financière > Charges : "Catégories des charges" et "Autres charges".
 * Étape actuelle : navigation, affichage de la liste, recherche, ouverture du formulaire d'ajout
 * (son contenu est affiché dans la Console pour écrire ensuite les tests de création/modification/suppression).
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ChargesTest extends BaseTest {

    private static final String PAGE_CATEGORIES = "/administration/finance/gestionCharge/typeCharge";
    private static final String PAGE_AUTRES = "/administration/finance/gestionCharge/autreCharges";

    private static By ligneContenant(String texte) {
        return By.xpath("//table//tbody//tr[contains(., " + xpathLiteral(texte) + ")]");
    }

    private static void rechercherDansListe(String texte) {
        By champRecherche = By.xpath("//input[contains(translate(@placeholder,"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'recherch')"
                + " and translate(normalize-space(@placeholder),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé')!='rechercher']");
        WebElement champ = wait.until(ExpectedConditions.elementToBeClickable(champRecherche));
        replaceText(champ, texte);
        champ.sendKeys(Keys.ENTER);
        pause(1500);
    }

    // ------------------------------------------------------ Catégories des charges

    @Test
    @Order(1)
    void naviguerVersCategoriesDeCharges() {
        clickByText("Gestion Administration");
        clickByText("Gestion financière");
        clickByExactText("Charges");
        clickByExactText("Catégories des charges");

        wait.until(ExpectedConditions.urlContains("typeCharge"));
        assertTrue(isVisible(textLocator("Liste des catégories de charges"), 15),
                "Le titre 'Liste des catégories de charges' devrait s'afficher");
        System.out.println("NAVIGATION OK : Catégories des charges");
    }

    @Test
    @Order(2)
    void afficherListeCategories() {
        openPage(PAGE_CATEGORIES);
        assertTrue(isVisible(textLocator("Liste des catégories de charges"), 15));
        assertTrue(isVisible(By.xpath("//table//tbody//tr"), 15), "Le tableau devrait contenir des lignes");
        assertTrue(isVisible(textLocatorIgnoreCase("ajouter une catégorie de charge"), 5),
                "Le bouton d'ajout devrait être visible");
        System.out.println("LISTE CATÉGORIES OK : " + rowCount() + " ligne(s) affichée(s)");
    }

    @Test
    @Order(3)
    void rechercherUneCategorie() {
        openPage(PAGE_CATEGORIES);
        assertTrue(isVisible(By.xpath("//table//tbody//tr"), 15));
        String valeur = driver.findElement(By.xpath("(//table//tbody//tr)[1]/td[1]")).getText().trim();
        Assumptions.assumeTrue(!valeur.isEmpty(), "Première catégorie vide : recherche ignorée");

        rechercherDansListe(valeur);
        assertTrue(isVisible(ligneContenant(valeur), 10),
                "La catégorie '" + valeur + "' devrait rester affichée après la recherche");
        System.out.println("RECHERCHE CATÉGORIE OK : " + valeur);
    }

    @Test
    @Order(4)
    void ouvrirFormulaireAjoutCategorie() {
        openPage(PAGE_CATEGORIES);
        assertTrue(isVisible(textLocator("Liste des catégories de charges"), 15));
        openAddForm("ajouter une catégorie de charge", "charges-ajout-categorie");
        assertTrue(isVisible(By.xpath(DIALOG + "//input[@name='chargeType' "
                        + "and @placeholder='Nom de la catégorie']"), 5),
                "Le formulaire devrait proposer le nom de la catégorie");
        assertTrue(isVisible(By.xpath(DIALOG + "//button[@type='submit' and "
                        + "translate(normalize-space(.),'AJOUTER','ajouter')='ajouter']"), 5),
                "Le bouton d'ajout de catégorie devrait être visible");
        closeDialog();
        System.out.println("FORMULAIRE AJOUT CATÉGORIE OK");
    }

    // ----------------------------------------------------------- Autres charges

    @Test
    @Order(5)
    void naviguerVersAutresCharges() {
        openPage(PAGE_CATEGORIES);
        assertTrue(isVisible(textLocator("Liste des catégories de charges"), 15));
        clickByExactText("Autres charges");

        wait.until(ExpectedConditions.urlContains("autreCharges"));
        assertTrue(isVisible(textLocator("Liste des autres charges"), 15),
                "Le titre 'Liste des autres charges' devrait s'afficher");
        System.out.println("NAVIGATION OK : Autres charges");
    }

    @Test
    @Order(6)
    void afficherListeAutresCharges() {
        openPage(PAGE_AUTRES);
        assertTrue(isVisible(textLocator("Liste des autres charges"), 15));
        assertTrue(isVisible(By.xpath("//table//tbody//tr"), 15), "Le tableau devrait contenir des lignes");
        assertTrue(isVisible(textLocatorIgnoreCase("ajouter une autre charge"), 5),
                "Le bouton d'ajout devrait être visible");
        assertTrue(isVisible(textLocatorIgnoreCase("afficher filtres"), 5), "Le bouton 'Afficher Filtres' devrait être visible");
        System.out.println("LISTE AUTRES CHARGES OK : " + rowCount() + " ligne(s) affichée(s)");
    }

    @Test
    @Order(7)
    void rechercherUneAutreCharge() {
        openPage(PAGE_AUTRES);
        assertTrue(isVisible(By.xpath("//table//tbody//tr"), 15));
        // 2e colonne = titre de la charge
        String titre = driver.findElement(By.xpath("(//table//tbody//tr)[1]/td[2]")).getText().trim();
        Assumptions.assumeTrue(!titre.isEmpty(), "Premier titre vide : recherche ignorée");

        rechercherDansListe(titre);
        assertTrue(isVisible(ligneContenant(titre), 10),
                "La charge '" + titre + "' devrait rester affichée après la recherche");

        rechercherDansListe("zzz_inexistant_zzz");
        assertTrue(isAbsent(ligneContenant(titre), 10),
                "La charge '" + titre + "' ne devrait plus s'afficher pour une recherche sans résultat");
        System.out.println("RECHERCHE AUTRE CHARGE OK : " + titre);
    }

    @Test
    @Order(8)
    void ouvrirFormulaireAjoutAutreCharge() {
        openPage(PAGE_AUTRES);
        assertTrue(isVisible(textLocator("Liste des autres charges"), 15));
        openAddForm("ajouter une autre charge", "charges-ajout-autre-charge");
        assertTrue(isVisible(By.xpath(DIALOG + "//input[@role='combobox' "
                        + "and @placeholder='Choisir une catégorie de charge']"), 5),
                "Le formulaire devrait proposer une catégorie de charge");
        assertTrue(isVisible(By.xpath(DIALOG + "//input[@role='combobox' "
                        + "and @placeholder='Choisir un type de charge']"), 5),
                "Le formulaire devrait proposer un type de charge");
        assertTrue(isVisible(By.xpath(DIALOG + "//input[@name='titre']"), 5),
                "Le formulaire devrait proposer un titre");
        assertTrue(isVisible(By.xpath(DIALOG + "//input[@name='dates']"), 5),
                "Le formulaire devrait proposer une date");
        assertTrue(isVisible(By.xpath(DIALOG + "//input[@name='valeur']"), 5),
                "Le formulaire devrait proposer une valeur en DT");
        assertTrue(isVisible(By.xpath(DIALOG + "//textarea[@placeholder='Description']"), 5),
                "Le formulaire devrait proposer une description");
        closeDialog();
        System.out.println("FORMULAIRE AJOUT AUTRE CHARGE OK");
    }
}