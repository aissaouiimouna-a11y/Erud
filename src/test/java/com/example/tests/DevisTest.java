package com.example.tests;

/** Gestion financière > Facturation > Devis. Les scénarios sont dans BillingListBase. */
class DevisTest extends BillingListBase {
    @Override protected String menuLabel() { return "Devis"; }
    @Override protected String pagePath() { return "/administration/billing/quotations"; }
    @Override protected String urlFragment() { return "quotations"; }
    @Override protected String titreFragment() { return "devis ("; }
    @Override protected String[] onglets() { return new String[] {"Neutre", "Signé", "Refusé"}; }
    @Override protected String champRecherche() { return "devis"; }
    @Override protected String boutonNouveau() { return "Nouveau devis"; }
}