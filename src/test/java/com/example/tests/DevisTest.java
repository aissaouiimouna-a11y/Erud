package com.example.tests;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Gestion financière > Facturation > Devis. Les scénarios sont dans BillingListBase. */
class DevisTest extends BillingListBase {
    @Override protected String menuLabel() { return "Devis"; }
    @Override protected String pagePath() { return "/administration/billing/quotations"; }
    @Override protected String urlFragment() { return "quotations"; }
    @Override protected String titreFragment() { return "devis ("; }
    @Override protected String[] onglets() { return new String[] {"Neutre", "Signé", "Refusé"}; }
    @Override protected String champRecherche() { return "devis"; }
    @Override protected String boutonNouveau() { return "Nouveau devis"; }

    @Test
    void verifierLesSectionsDuFormulaireNouveauDevis() {
        ouvrirFormulaireDepuisOngletInitial();
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.urlContains("new-quotations"));

        assertTrue(isPresent(textLocator("Nouveau devis"), 15),
                "Le formulaire « Nouveau devis » devrait s'afficher");
        assertTrue(isPresent(textLocator("Destinataire"), 10),
                "Le formulaire devrait proposer le choix du destinataire");
        assertTrue(isPresent(textLocator("Informations"), 10),
                "La section des informations du devis devrait être visible");
        assertTrue(isPresent(textLocator("Règlement"), 10),
                "La section des conditions de règlement devrait être visible");
        assertTrue(isPresent(textLocator("État de devis"), 10),
                "Le formulaire devrait proposer l'état du devis");
        assertTrue(isPresent(textLocator("Articles"), 10),
                "La section des articles devrait être visible");
        assertTrue(isPresent(By.xpath("//button[contains(translate(normalize-space(.),"
                + "'CRÉER LE DEVIS','créer le devis'),'créer le devis')]"), 10),
                "Le bouton de création devrait être visible");
        screenshot("quotations-formulaire-sections");
        dumpPage("Facturation > Devis > Nouveau devis");
    }
}