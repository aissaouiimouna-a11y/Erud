package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

abstract class ResponsableB2BTestSupport extends BaseTest {

    private static final String PAGE_AJOUT = "/administration/responsables/add-responsable-B2B";
    private static final String PAGE_LISTE = "/administration/responsables";
    private static final String PRENOM = "TestAuto";
    private static final String NOM_MODIFIE = "ResponsableModifie";

    protected String creerResponsableB2B() {
        String suffixe = String.valueOf(System.currentTimeMillis()).substring(6);
        String email = "responsable." + suffixe + "@example.com";

        openPage(PAGE_AJOUT);
        saisir("//input[@placeholder='Nom de la société']", "Société Selenium " + suffixe);
        saisir("//input[@placeholder='Matricule fiscal de société']", "MF" + suffixe);
        saisir("//input[@placeholder='Nom']", "Responsable");
        saisir("//input[@placeholder='Prénon']", PRENOM);
        saisir("//input[@placeholder='Email']", email);
        saisir("//input[@placeholder='Cin']", "2" + suffixe);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//input[@type='tel'])[1]")))
                .sendKeys("2" + suffixe);

        By ajouter = By.xpath(
                "//button[@type='submit' and translate(normalize-space(.),'AJOUTER','ajouter')='ajouter']");
        WebElement boutonAjouter = wait.until(ExpectedConditions.elementToBeClickable(ajouter));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", boutonAjouter);
        safeClick(boutonAjouter);

        WebElement popup = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".swal2-popup")));
        String message = popup.getText();
        System.out.println("POPUP RESPONSABLE B2B : " + message.replace("\n", " | "));
        assertTrue(message.toLowerCase().contains("responsable")
                        || message.toLowerCase().contains("succès")
                        || message.toLowerCase().contains("ajout"),
                "La confirmation de création du responsable est absente : " + message);
        confirmSwal(1);
        return email;
    }

    protected void ouvrirFicheResponsableB2B(String email) {
        ouvrirListeB2B();
        searchByPlaceholder("nom ou email", email);
        assertTrue(isPresent(textLocator(email), 10),
                "Responsable B2B introuvable : " + email);
    }

    protected void ouvrirMenuResponsableB2B(String email) {
        String carte = "//div[contains(@class,'MuiCard-root')][.//*[contains(.,"
                + xpathLiteral(email) + ")]]";
        By menu = By.xpath(carte + "//span[normalize-space(.)='more_vert']");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(menu)));
    }

    protected void modifierResponsableB2B(String email) {
        ouvrirFicheResponsableB2B(email);
        ouvrirMenuResponsableB2B(email);
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@role='menuitem'][contains(.,'Modifier')]"))));

        WebElement nom = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[@placeholder='Nom']")));
        replaceText(nom, NOM_MODIFIE);

        By enregistrer = By.xpath("//button[contains(translate(normalize-space(.),"
                + "'MODIFIER','modifier'),'modifier')]");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(enregistrer)));
        WebElement popup = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".swal2-popup")));
        String message = popup.getText();
        assertTrue(message.toLowerCase().contains("modifi"),
                "La modification B2B n'a pas été confirmée : " + message);
        confirmSwal(1);

        ouvrirFicheResponsableB2B(email);
        assertTrue(isPresent(textLocatorIgnoreCase(NOM_MODIFIE + " " + PRENOM), 10),
                "Le nom du responsable B2B devrait être '" + NOM_MODIFIE + "'");
    }

    protected void supprimerResponsableB2B(String email) {
        ouvrirFicheResponsableB2B(email);
        ouvrirMenuResponsableB2B(email);
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@role='menuitem'][contains(.,'Supprimer')]"))));
        confirmSwal(3);

        ouvrirListeB2B();
        searchByPlaceholder("nom ou email", email);
        assertTrue(isAbsent(textLocator(email), 10),
                "Le responsable B2B '" + email + "' est toujours présent après suppression");
    }

    private void ouvrirListeB2B() {
        openPage(PAGE_LISTE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[contains(@placeholder,'nom ou email')]")));
        By ongletB2B = By.xpath("//*[@role='tab' and normalize-space(.)='B2B']");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(ongletB2B)));
    }

    private void saisir(String xpath, String valeur) {
        WebElement champ = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
        champ.clear();
        champ.sendKeys(valeur);
    }
}
