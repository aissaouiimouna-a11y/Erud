package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Salaire > Mon salaire.
 * Vérifie l'état de consultation du salarié sans modifier les données de paie.
 */
class MonSalaireTest extends BaseTest {

    private static final String PAGE_MON_SALAIRE = "/salaire";

    private final By titrePage = By.xpath(
            "//*[normalize-space(.)='Mon salaire']");
    private final By sousTitre = By.xpath(
            "//*[contains(normalize-space(.),'Employé')"
                    + " and contains(normalize-space(.),'paiements')]");
    private final By messageAucuneFiche = By.xpath(
            "//*[normalize-space(.)='Aucune fiche de salaire']");

    @Test
    void pageMonSalaireAfficheLeStatutDeLaFiche() {
        openPage(PAGE_MON_SALAIRE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titrePage));

        assertTrue(isVisible(sousTitre, 5),
                "Description du détail mensuel et du statut de paiement absente");
        assertTrue(isVisible(messageAucuneFiche, 5),
                "État « Aucune fiche de salaire » absent");
        assertTrue(isPresent(By.xpath(
                "//*[contains(normalize-space(.),'Votre fiche de salaire')"
                        + " and contains(normalize-space(.),'créée')]"), 5),
                "Message expliquant l'absence de fiche de salaire absent");
    }
}
