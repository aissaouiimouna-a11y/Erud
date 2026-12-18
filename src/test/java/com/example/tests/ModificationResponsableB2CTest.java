package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

class ModificationResponsableB2CTest extends BaseTest {

    private static final String PAGE_LISTE = "/administration/responsables";
    private static final String EMAIL = "resp-pro@gmail.com";
    private static final String NOM_MODIFIE = "res res modif";

    @Test
    void modifierLeNomDeResRes() {
        ouvrirFicheResponsable();
        ouvrirMenuResponsable();
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@role='menuitem'][contains(.,'Modifier')]"))));

        WebElement nom = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[@placeholder='Nom']")));
        replaceText(nom, NOM_MODIFIE);

        By enregistrer = By.xpath("//button[contains(translate(normalize-space(.),"
                + "'MODIFIER','modifier'),'modifier')]");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(enregistrer)));
        confirmSwal(2);

        ouvrirFicheResponsable();
        assertTrue(isPresent(textLocatorIgnoreCase(NOM_MODIFIE), 10),
                "Le nom du responsable devrait être '" + NOM_MODIFIE + "'");
        System.out.println("MODIFICATION RESPONSABLE B2C OK : " + NOM_MODIFIE + " (" + EMAIL + ")");
    }

    private void ouvrirFicheResponsable() {
        openPage(PAGE_LISTE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[contains(@placeholder,'nom ou email')]")));
        By ongletB2C = By.xpath("//*[@role='tab' and normalize-space(.)='B2C']");
        if (isPresent(ongletB2C, 2)) {
            safeClick(wait.until(ExpectedConditions.elementToBeClickable(ongletB2C)));
        }
        searchByPlaceholder("nom ou email", EMAIL);
        Assumptions.assumeTrue(isPresent(textLocator(EMAIL), 5),
                "Responsable B2C déjà supprimé, modification ignorée : " + EMAIL);
    }

    private void ouvrirMenuResponsable() {
        String carte = "//div[contains(@class,'MuiCard-root')][.//*[contains(.,"
                + xpathLiteral(EMAIL) + ")]]";
        By menu = By.xpath(carte + "//span[normalize-space(.)='more_vert']");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(menu)));
    }
}
