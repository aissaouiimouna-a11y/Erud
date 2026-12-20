package com.example.tests;

/**
 * Création d'une facture. ATTENTION : le menu ⋮ d'une facture ne propose pas de suppression (payée / voir plus /
 * modifier) ; chaque exécution laisse donc une facture de plus sur le staging.
 */
class CreationFactureTest extends BillingCreationBase {
    @Override protected String nomDocument() { return "facture"; }
    @Override protected String pageListe() { return "/administration/billing/factures"; }
    @Override protected String pageNouveau() { return "/administration/billing/new-bill"; }
    @Override protected String titreFragment() { return "facture ("; }
    @Override protected String[] boutonCreer() { return new String[] {"créer", "facture"}; }
    @Override protected String statutInitial() { return "À payer"; }
    @Override protected String boutonNouveau() { return "Nouvelle facture"; }
}
