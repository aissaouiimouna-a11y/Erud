package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

class SuppressionResponsableB2CTest extends BaseTest {

    private static final String PAGE_LISTE = "/administration/responsables";
    private static final String EMAIL = "resp-pro@gmail.com";
    private static final String NOM = "res res modif";

    @Test
    void supprimerLeResponsableB2C() {
        ouvrirResponsablesB2C();

        if (isAbsent(textLocator(EMAIL), 5)) {
            System.out.println("SUPPRESSION RESPONSABLE B2C DÉJÀ EFFECTUÉE : " + EMAIL);
            return;
        }
        assertTrue(isPresent(textLocatorIgnoreCase(NOM), 10),
                "L'adresse " + EMAIL + " existe, mais le nom attendu '" + NOM + "' est absent");

        String carte = "//div[contains(@class,'MuiCard-root')][.//*[contains(.,"
                + xpathLiteral(EMAIL) + ")]]";
        By menu = By.xpath(carte + "//span[normalize-space(.)='more_vert']");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(menu)));

        By supprimer = By.xpath("//*[@role='menuitem'][contains(.,'Supprimer')]");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(supprimer)));
        confirmSwal(3);

        ouvrirResponsablesB2C();
        assertTrue(isAbsent(textLocator(EMAIL), 10),
                "Le responsable B2C '" + EMAIL + "' est toujours présent après suppression");
        System.out.println("SUPPRESSION RESPONSABLE B2C OK : " + EMAIL);
    }

    private void ouvrirResponsablesB2C() {
        openPage(PAGE_LISTE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[contains(@placeholder,'nom ou email')]")));
        By ongletB2C = By.xpath("//*[@role='tab' and normalize-space(.)='B2C']");
        if (isPresent(ongletB2C, 2)) {
            safeClick(wait.until(ExpectedConditions.elementToBeClickable(ongletB2C)));
        }
        searchByPlaceholder("nom ou email", EMAIL);
    }
}
