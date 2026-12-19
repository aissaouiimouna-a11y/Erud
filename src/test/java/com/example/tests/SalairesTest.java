package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Gestion financière > Salaires : navigation, catégories de rémunération, recherche et ouverture des formulaires.
 * Les collaborateurs et enseignants permanents sont rémunérés au mois ; les enseignants vacataires le sont à la séance.
 * Employé recherché : clé "salaires.employe" de config.properties (par défaut "zied salhi").
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SalairesTest extends BaseTest {

    private static final String PAGE_SALAIRES = "/administration/finance/gestionCharge/salaires";

    @Test
    @Order(1)
    void naviguerVersSalaires() {
        clickByText("Gestion Administration");
        clickByText("Gestion financière");
        clickByExactText("Salaires");

        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.urlContains("salaires"));
        assertTrue(isPresent(textLocator("Liste des salaires"), 15), "Le titre 'Liste des salaires' devrait s'afficher");
        System.out.println("NAVIGATION OK : Salaires");
    }

    @Test
    @Order(2)
    void afficherListeSalaires() {
        openPage(PAGE_SALAIRES);
        assertTrue(isPresent(textLocator("Liste des salaires"), 15));
        assertTrue(isPresent(textLocator("Collaborateurs"), 5), "L'onglet 'Collaborateurs' devrait être visible");
        assertTrue(isPresent(textLocator("Enseignants"), 5), "L'onglet 'Enseignants' devrait être visible");
        assertTrue(isPresent(textLocator("Nom et prénom"), 10), "La colonne 'Nom et prénom' devrait être visible");
        assertTrue(isPresent(textLocatorIgnoreCase("ajouter un salaire"), 5), "Le bouton d'ajout devrait être visible");
        System.out.println("LISTE SALAIRES OK");
    }

    @Test
    @Order(3)
    void changerOnglet() {
        openPage(PAGE_SALAIRES);
        assertTrue(isPresent(textLocator("Enseignants"), 15));

        clickByExactText("Enseignants");
        pause(1500);
        screenshot("salaires-enseignants");
        dumpPage("Salaires > Enseignants");
        assertTrue(isPresent(textLocator("Enseignants"), 5));

        clickByExactText("Collaborateurs");
        pause(1500);
        assertTrue(isPresent(textLocator("Nom et prénom"), 10), "Retour sur l'onglet Collaborateurs");
        System.out.println("ONGLETS OK");
    }

    @Test
    @Order(4)
    void verifierModesDeRemuneration() {
        openPage(PAGE_SALAIRES);
        assertTrue(isPresent(textLocator("Liste des salaires"), 15));

        clickByExactText("Collaborateurs");
        assertTrue(isPresent(textLocator("Les collaborateurs sont tous permanents"), 5),
                "La liste devrait indiquer que les collaborateurs sont permanents");
        assertTrue(isPresent(enteteTableau("Salaire mensuel"), 10),
                "Les collaborateurs doivent être affichés avec leur salaire mensuel");
        assertTrue(isPresent(textLocator("DT / mois"), 5),
                "Le salaire des collaborateurs devrait être exprimé par mois");
        screenshot("salaires-collaborateurs-mensuels");

        clickByExactText("Enseignants");
        assertTrue(isPresent(textLocator("Permanent · au mois"), 10),
                "La catégorie des enseignants permanents devrait être visible");
        assertTrue(isPresent(textLocator("Vacataire · à la séance"), 10),
                "La catégorie des enseignants vacataires devrait être visible");

        clickByExactText("Permanent · au mois");
        assertTrue(isPresent(enteteTableau("Salaire mensuel"), 10),
                "Les enseignants permanents doivent être affichés avec un salaire mensuel");
        assertTrue(isPresent(textLocator("Enseignant · Permanent"), 5),
                "La liste devrait identifier les enseignants permanents");
        assertTrue(isPresent(textLocator("DT / mois"), 5),
                "Le salaire des enseignants permanents devrait être exprimé par mois");
        screenshot("salaires-enseignants-permanents");
        dumpPage("Salaires > Enseignants permanents au mois");

        clickByExactText("Vacataire · à la séance");
        assertTrue(isPresent(textLocator("Mois affiché"), 10),
                "Le filtre du mois devrait être visible pour les enseignants vacataires");
        assertTrue(isPresent(textLocator("Enseignant · Vacataire"), 5),
                "La liste devrait identifier les enseignants vacataires");
        assertTrue(isPresent(textLocator("Par séance"), 5),
                "Le mode de rémunération à la séance devrait être visible");
        assertTrue(isPresent(textLocator("DT / séance"), 5),
                "Le tarif vacataire devrait être exprimé par séance");
        assertTrue(isPresent(enteteTableau("Mode"), 10), "La colonne « Mode » devrait être visible");
        assertTrue(isPresent(enteteTableau("Tarif"), 10), "La colonne « Tarif » devrait être visible");
        assertTrue(isPresent(enteteTableau("Séances rémunérées"), 10),
                "La colonne « Séances rémunérées » devrait être visible");
        assertTrue(isPresent(enteteTableau("Personnes retenues"), 10),
                "La colonne « Personnes retenues » devrait être visible");
        assertTrue(isPresent(enteteTableau("Total de la période"), 10),
                "La colonne « Total de la période » devrait être visible");
        dumpPage("Salaires > Enseignants vacataires à la séance");
        screenshot("salaires-enseignants-vacataires");
        By selecteurMois = By.xpath("//*[@role='combobox' and @aria-label="
                + xpathLiteral("Mois affiché") + "]");
        assertTrue(isPresent(selecteurMois, 5), "Le sélecteur du mois devrait être présent");
        WebElement mois = wait.until(ExpectedConditions.visibilityOfElementLocated(selecteurMois));
        assertFalse(mois.getText().trim().isEmpty(), "Le mois affiché devrait avoir une valeur");
        safeClick(mois);
        By optionsMois = By.xpath("//*[@role='listbox']//*[@role='option']");
        assertTrue(isPresent(optionsMois, 5), "La liste des mois devrait s'ouvrir");
        System.out.println("SÉLECTEUR DE MOIS OK : " + mois.getText().trim());
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        System.out.println("MODES DE RÉMUNÉRATION OK");
    }

    @Test
    @Order(5)
    void rechercherUnEmploye() {
        openPage(PAGE_SALAIRES);
        assertTrue(isPresent(textLocator("Nom et prénom"), 15));
        String employe = cfg("salaires.employe");

        searchByPlaceholder("employ", employe);
        assertTrue(isPresent(textLocatorIgnoreCase(employe), 10),
                "L'employé '" + employe + "' devrait s'afficher après la recherche");

        searchByPlaceholder("employ", "zzz_inexistant_zzz");
        assertTrue(isAbsent(textLocatorIgnoreCase(employe), 10),
                "L'employé '" + employe + "' ne devrait plus s'afficher pour une recherche sans résultat");
        System.out.println("RECHERCHE EMPLOYÉ OK : " + employe);
    }

    @Test
    @Order(6)
    void ouvrirFormulaireAjoutSalaire() {
        openPage(PAGE_SALAIRES);
        assertTrue(isPresent(textLocator("Liste des salaires"), 15));
        openAddForm("ajouter un salaire", "salaires-ajout");
        closeDialog();
        System.out.println("FORMULAIRE AJOUT SALAIRE OK");
    }

    private static By enteteTableau(String texte) {
        return By.xpath("//th[normalize-space(.)=" + xpathLiteral(texte) + "]"
                + " | //*[@role='columnheader' and normalize-space(.)=" + xpathLiteral(texte) + "]");
    }
}