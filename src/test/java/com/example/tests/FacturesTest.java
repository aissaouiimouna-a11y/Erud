package com.example.tests;

/** Gestion financière > Facturation > Factures. Les scénarios sont dans BillingListBase. */
class FacturesTest extends BillingListBase {
    @Override protected String menuLabel() { return "Factures"; }
    @Override protected String pagePath() { return "/administration/billing/factures"; }
    @Override protected String urlFragment() { return "factures"; }
    @Override protected String titreFragment() { return "facture ("; }
    @Override protected String[] onglets() { return new String[] {"À payer", "En cours", "Payée"}; }
    @Override protected String champRecherche() { return "facture"; }
    @Override protected String boutonNouveau() { return "Nouvelle facture"; }
}
