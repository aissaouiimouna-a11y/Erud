package com.example.tests;

/**
 * Création d'un devis. ATTENTION : l'application ne propose pas de suppression des devis (menu ⋮ : signé / refusé /
 * voir plus) ; chaque exécution laisse donc un devis de plus sur le staging.
 */
class CreationDevisTest extends BillingCreationBase {
    @Override protected String nomDocument() { return "devis"; }
    @Override protected String pageListe() { return "/administration/billing/quotations"; }
    @Override protected String pageNouveau() { return "/administration/billing/new-quotations"; }
    @Override protected String titreFragment() { return "devis ("; }
    @Override protected String[] boutonCreer() { return new String[] {"créer", "devis"}; }
    @Override protected String statutInitial() { return "Neutre"; }
    @Override protected String boutonNouveau() { return "Nouveau devis"; }
}
