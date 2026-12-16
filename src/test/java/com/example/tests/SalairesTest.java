package com.example.tests;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Gestion financière > Salaires : navigation, onglets Collaborateurs / Enseignants, recherche d'un employé,
 * ouverture du formulaire "Ajouter un salaire" (contenu affiché dans la Console).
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
    @Order(5)
    void ouvrirFormulaireAjoutSalaire() {
        openPage(PAGE_SALAIRES);
        assertTrue(isPresent(textLocator("Liste des salaires"), 15));
        openAddForm("ajouter un salaire", "salaires-ajout");
        closeDialog();
        System.out.println("FORMULAIRE AJOUT SALAIRE OK");
    }
}