package com.example.tests;

/** Gestion financière > Facturation > Inscriptions. Les scénarios sont dans BillingListBase. */
class InscriptionsTest extends BillingListBase {
    @Override protected String menuLabel() { return "Inscriptions"; }
    @Override protected String pagePath() { return "/administration/billing/inscriptions"; }
    @Override protected String urlFragment() { return "inscriptions"; }
    @Override protected String titreFragment() { return "inscription("; }
    @Override protected String[] onglets() { return new String[] {"À payer", "En cours", "Payée"}; }
    @Override protected String champRecherche() { return "inscription"; }
    @Override protected String boutonNouveau() { return "Nouvelle inscription"; }
}
