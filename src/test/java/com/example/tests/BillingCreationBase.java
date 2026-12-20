package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Création d'un document de facturation (devis, facture, inscription) :
 *  1. compte les documents de la liste, 2. ouvre le formulaire "Nouveau ...", 3. l'affiche dans la Console,
 *  4. le remplit (listes déroulantes = première option, nombres = 10, textes = "Texte Selenium", dates),
 *  5. clique sur "Créer ...", 6. vérifie que la liste contient un document de plus.
 *
 * Le formulaire n'ayant pas encore été décrit, le contenu de chaque champ (libellé, type, id) est affiché dans la
 * Console avant le remplissage, ainsi que les messages d'erreur si l'application refuse la création.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
abstract class BillingCreationBase extends BaseTest {

    /** Référence (ex. D260000000033) du document créé par ce test, si elle a pu être identifiée. */
    protected static String nouvelleReference;

    protected abstract String nomDocument();      // "devis"
    protected abstract String pageListe();        // "/administration/billing/quotations"
    protected abstract String pageNouveau();      // "/administration/billing/new-quotations"
    protected abstract String titreFragment();    // "devis ("
    protected abstract String[] boutonCreer();    // fragments du texte du bouton, ex. {"créer", "devis"}
    protected abstract String statutInitial();    // statut sélectionné avant d'ouvrir le formulaire
    protected abstract String boutonNouveau();    // libellé de la tuile de création dans la liste

    // ------------------------------------------------------------------ outils

    private void ouvrirListe() {
        openPage(pageListe());
        assertTrue(isPresent(textLocatorIgnoreCase(titreFragment()), 15),
                "Le titre de la liste ('" + titreFragment() + "...') devrait s'afficher");
        pause(1500);
    }

    /** Nombre annoncé dans le titre, par exemple 2 pour "Devis (2)" ; -1 si introuvable. */
    private int total() {
        try {
            WebElement titre = driver.findElement(textLocatorIgnoreCase(titreFragment()));
            Matcher m = Pattern.compile("\\((\\d+)\\)").matcher(titre.getText());
            return m.find() ? Integer.parseInt(m.group(1)) : -1;
        } catch (RuntimeException e) {
            return -1;
        }
    }

    private static Set<String> references() {
        String corps = driver.findElement(By.tagName("body")).getText();
        Set<String> refs = new TreeSet<>();
        Matcher m = Pattern.compile("\\b[A-Z]\\d{12}\\b").matcher(corps);
        while (m.find()) {
            refs.add(m.group());
        }
        return refs;
    }

    private String boutonXpath() {
        String bas = "translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈÀ','abcdefghijklmnopqrstuvwxyzéèà')";
        StringBuilder sb = new StringBuilder("//button[");
        String[] fragments = boutonCreer();
        for (int i = 0; i < fragments.length; i++) {
            if (i > 0) {
                sb.append(" and ");
            }
            sb.append("contains(").append(bas).append(",'").append(fragments[i]).append("')");
        }
        return sb.append("]").toString();
    }

    /** Champs de saisie visibles du formulaire (hors champs cachés, cases à cocher...). */
    private static List<WebElement> champsFormulaire() {
        List<WebElement> res = new ArrayList<>();
        for (WebElement e : driver.findElements(By.cssSelector("input, textarea"))) {
            try {
                String type = String.valueOf(e.getAttribute("type"));
                if (!e.isDisplayed() || type.equals("hidden") || type.equals("search")
                        || type.equals("checkbox") || type.equals("radio")
                        || "true".equals(e.getAttribute("aria-hidden"))) {
                    continue;
                }
                res.add(e);
            } catch (WebDriverException ignored) {
                // élément remplacé pendant la lecture
            }
        }
        return res;
    }

    private static String libelle(WebElement champ) {
        Object lib = ((JavascriptExecutor) driver).executeScript(
                "var e = arguments[0];"
                + "for (var i = 0; i < 6 && e; i++) {"
                + "  e = e.parentElement; if (!e) break;"
                + "  var l = e.querySelector('label');"
                + "  if (l && l.innerText.trim()) return l.innerText.trim();"
                + "} return '';", champ);
        return String.valueOf(lib);
    }

    /** Affiche les champs du formulaire : libellé, type, id, valeur et, pour les listes déroulantes, le choix actuel. */
    private static void dumpChamps(String titre) {
        System.out.println("=== " + titre + " ===");
        int i = 0;
        for (WebElement c : champsFormulaire()) {
            try {
                String id = String.valueOf(c.getAttribute("id"));
                String choix = id.startsWith("react-select") ? choixActuel(c) : "";
                System.out.println("  #" + (i++) + " libellé=[" + libelle(c) + "] type=" + c.getAttribute("type")
                        + " id=" + id + " placeholder=" + c.getAttribute("placeholder")
                        + " valeur=[" + c.getAttribute("value") + "]" + (choix.isEmpty() ? "" : " choix=[" + choix + "]"));
            } catch (WebDriverException ignored) {
                // champ remplacé pendant la lecture
            }
        }
    }

    /** Affiche le formulaire (champs, libellés, titres, boutons) pour pouvoir écrire des scénarios précis. */
    private void dumpFormulaire() {
        dumpChamps("FORMULAIRE '" + pageNouveau() + "' (avant remplissage)");
        StringBuilder labels = new StringBuilder();
        for (WebElement l : driver.findElements(By.tagName("label"))) {
            if (l.isDisplayed() && !l.getText().isBlank()) {
                labels.append("[").append(l.getText().trim()).append("] ");
            }
        }
        System.out.println("Libellés de la page : " + labels);
        dumpPage("Formulaire " + nomDocument());
    }

    /** Messages d'erreur visibles dans le formulaire (champs obligatoires, valeurs refusées...). */
    private static void dumpErreursFormulaire() {
        Object erreurs = ((JavascriptExecutor) driver).executeScript(
                "var out = [];"
                + "document.querySelectorAll('[class*=error],[class*=invalid],[class*=Mui-error],[class*=text-danger],"
                + "[class*=helper],[aria-invalid=true],[role=alert]').forEach(function (e) {"
                + "  var x = (e.innerText || '').trim(); if (x && x.length < 200) out.push(x); });"
                + "return out.join(' || ');");
        System.out.println("=== ERREURS VISIBLES DANS LE FORMULAIRE ===");
        System.out.println(erreurs);
        System.out.println("===========================================");
    }

    // ------------------------------------------------------- remplissage

    /** Textes de libellés correspondant à des champs facultatifs, qu'on laisse vides s'ils le sont. */
    private static final String[] OPTIONNELS = {"note", "pied", "conclusion", "introduction", "conditions générales"};

    /**
     * Type de paiement à utiliser (clé facultative "facturation.typePaiement" de config.properties, "Espèce" par défaut).
     * Le mode Chèque est évité : il impose un numéro de chèque valide, sinon la création est refusée.
     */
    private static String typePaiementVoulu() {
        String v = cfg("facturation.typePaiement");
        return (v == null || v.isBlank()) ? "Espèce" : v.trim();
    }

    /** Début du texte à taper dans la liste (sans accent ni fin de mot : "Esp" trouve "Espèce" et "Espèces"). */
    private static String filtreTypePaiement() {
        String v = typePaiementVoulu();
        return v.length() > 3 ? v.substring(0, 3) : v;
    }

    private static String normaliserTexte(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private static boolean correspondTypePaiement(String choix) {
        String selection = normaliserTexte(choix);
        String attendu = normaliserTexte(typePaiementVoulu());
        return selection.equals(attendu) || selection.startsWith(attendu);
    }

    /** Texte du choix actuel d'une liste react-select ("" si rien n'est choisi). */
    private static String choixActuel(WebElement c) {
        Object r = ((JavascriptExecutor) driver).executeScript(
                "var ctrl = arguments[0].closest('[class*=\"control\"]');"
                + "if (!ctrl) return '';"
                + "var sv = ctrl.querySelector('[class*=\"singleValue\"],[class*=\"multiValue\"],"
                + "[class*=\"single-value\"],[class*=\"multi-value\"],"
                + "[class*=\"single_value\"],[class*=\"multi_value\"]');"
                + "if (sv) return sv.innerText.trim();"
                + "var ph = ctrl.querySelector('[class*=\"placeholder\"]');"
                + "return ph ? '' : ctrl.innerText.trim();", c);
        return r == null ? "" : String.valueOf(r);
    }

    private static boolean aUneValeur(WebElement c) {
        return !choixActuel(c).isEmpty();
    }

    private static void choisirOptionReactSelect(WebElement c, String preference, String lib) {
        String id = String.valueOf(c.getAttribute("id"));
        safeClick(c);
        if (preference != null) {
            c.sendKeys(preference);
        } else {
            c.sendKeys(Keys.ARROW_DOWN);
        }
        By option = By.xpath("//div[contains(@id,'-option-')] | //*[@role='option']");
        if (!lib.toLowerCase().contains("type de paiement")) {
            if (!isVisible(option, 4)) {
                System.out.println("  liste [" + lib + "] (" + id + ") : aucune option proposée");
                return;
            }
            String texte = "";
            for (WebElement o : driver.findElements(option)) {
                if (o.isDisplayed()) {
                    texte = o.getText().replace("\n", " | ");
                    break;
                }
            }
            c.sendKeys(Keys.ENTER);
            pause(400);
            System.out.println("  liste [" + lib + "] -> option choisie : " + texte);
            return;
        }

        String attendu = normaliserTexte(typePaiementVoulu());
        WebElement correspondance;
        try {
            correspondance = wait.until(d -> {
                WebElement prefixe = null;
                for (WebElement o : d.findElements(option)) {
                    if (!o.isDisplayed()) {
                        continue;
                    }
                    String texte = normaliserTexte(o.getText());
                    if (texte.equals(attendu)) {
                        return o;
                    }
                    if (prefixe == null && texte.startsWith(attendu)) {
                        prefixe = o;
                    }
                }
                return prefixe;
            });
        } catch (TimeoutException e) {
            throw new AssertionError("Aucune option de type de paiement ne correspond à '"
                    + typePaiementVoulu() + "'", e);
        }
        String texte = correspondance.getText().replace("\n", " | ");
        WebElement champPaiement = champTypePaiementActuel();
        if (champPaiement == null) {
            throw new AssertionError("Le champ de type de paiement a disparu avant la validation de l'option");
        }
        champPaiement.sendKeys(Keys.ENTER);
        String selection;
        try {
            selection = wait.until(d -> {
                String valeur = choixTypePaiementActuel();
                return correspondTypePaiement(valeur) ? valeur : null;
            });
        } catch (TimeoutException e) {
            WebElement champActuel = champTypePaiementActuel();
            if (champActuel != null) {
                Object dom = ((JavascriptExecutor) driver).executeScript(
                        "var e = arguments[0], out = []; for (var i = 0; i < 5 && e; i++, e = e.parentElement) "
                        + "out.push(e.outerHTML.slice(0, 2000)); return out.join('\\n--- parent ---\\n');",
                        champActuel);
                System.out.println("DOM DU CHAMP TYPE DE PAIEMENT APRÈS SÉLECTION : " + dom);
            }
            throw e;
        }
        System.out.println("  liste [" + lib + "] -> option choisie : " + selection + " (option : " + texte + ")");
    }

    /** Saisit une date au clavier (jour, mois, année dans l'ordre de la langue du navigateur), comme un utilisateur. */
    private static void saisirDateAuClavier(WebElement c, String iso) {
        String[] p = iso.split("-"); // aaaa-mm-jj
        Object ordre = ((JavascriptExecutor) driver).executeScript(
                "return new Intl.DateTimeFormat(navigator.language).formatToParts(new Date(2026, 11, 15))"
                + ".filter(function (p) { return p.type !== 'literal'; })"
                + ".map(function (p) { return p.type; }).join(',');");
        StringBuilder chiffres = new StringBuilder();
        for (String t : String.valueOf(ordre).split(",")) {
            if (t.equals("day")) {
                chiffres.append(p[2]);
            } else if (t.equals("month")) {
                chiffres.append(p[1]);
            } else if (t.equals("year")) {
                chiffres.append(p[0]);
            }
        }
        c.sendKeys(chiffres.toString());
        pause(300);
        if (String.valueOf(c.getAttribute("value")).isBlank()) {
            setDateInput(c, iso); // solution de repli
        }
    }

    /** Remplit le champ s'il en a besoin (d'après son état actuel). Retourne vrai si une action a été tentée. */
    private static boolean remplirSiNecessaire(WebElement c, String lib, String type, String preference,
                                               boolean premierSelect) {
        String id = String.valueOf(c.getAttribute("id"));
        String valeur = String.valueOf(c.getAttribute("value"));

        if (id.startsWith("react-select")) {
            if (lib.contains("type de paiement")) {
                if (correspondTypePaiement(choixActuel(c))) {
                    return false; // déjà sur le bon type (Espèce par défaut)
                }
                choisirOptionReactSelect(c, filtreTypePaiement(), lib);
                return true;
            }
            if (aUneValeur(c)) {
                return false;
            }
            choisirOptionReactSelect(c, premierSelect ? preference : null, lib.isEmpty() ? "destinataire" : lib);
            return true;
        }
        if ("date".equals(type)) {
            if (!valeur.isBlank()) {
                return false;
            }
            String iso = lib.contains("fin") ? "2027-01-15" : "2026-12-15";
            saisirDateAuClavier(c, iso);
            System.out.println("  date [" + lib + "] -> " + iso + " (saisie clavier)");
            return true;
        }
        if ("number".equals(type)) {
            if (lib.contains("prix")) {
                if (valeur.isBlank() || valeur.equals("0")) {
                    replaceText(c, "100");
                    System.out.println("  nombre [" + lib + "] -> 100");
                    return true;
                }
                return false;
            }
            if (lib.contains("remise") || lib.contains("réduction") || lib.contains("reduction")
                    || lib.contains("tva") || lib.contains("total") || lib.contains("taux")) {
                return false; // facultatifs ou calculés : on ne touche pas
            }
            if (valeur.isBlank()) {
                replaceText(c, "1");
                System.out.println("  nombre [" + lib + "] -> 1");
                return true;
            }
            return false;
        }
        if (!valeur.isBlank()) {
            return false;
        }
        for (String optionnel : OPTIONNELS) {
            if (lib.contains(optionnel)) {
                return false;
            }
        }
        String texte = lib.contains("description") ? "Description Selenium" : "Texte Selenium";
        replaceText(c, texte);
        System.out.println("  texte [" + lib + "] -> " + texte);
        return true;
    }

    /** Ordre des champs hors type de paiement, choisi une fois tous les champs remplis. */
    private static int priorite(String lib, String type, String id) {
        if (id.startsWith("react-select")) {
            return 0;
        }
        if ("date".equals(type)) {
            return 2;
        }
        if ("number".equals(type)) {
            return 3;
        }
        return 4;
    }

    /**
     * Remplit le formulaire par passes successives : à chaque passe, on relit tous les champs et on traite le premier
     * qui a besoin d'être rempli (en respectant l'ordre de priorité ci-dessus), puis on recommence. Si un remplissage
     * en efface un autre, le champ effacé est simplement rempli de nouveau à la passe suivante.
     */
    private void remplirFormulaire() {
        String destinataire = cfg("facturation.destinataire"); // optionnel : nom du destinataire à choisir
        Map<String, Integer> essais = new HashMap<>();
        boolean destinataireChoisi = false;
        System.out.println("=== REMPLISSAGE DU FORMULAIRE ===");
        for (int tour = 0; tour < 80; tour++) {
            List<Object[]> entrees = new ArrayList<>();
            try {
                Map<String, Integer> occurrences = new HashMap<>();
                for (WebElement c : champsFormulaire()) {
                    String lib = libelle(c).toLowerCase();
                    String type = String.valueOf(c.getAttribute("type"));
                    String id = String.valueOf(c.getAttribute("id"));
                    String base = lib + "|" + type;
                    int rang = occurrences.merge(base, 1, Integer::sum);
                    entrees.add(new Object[] {c, lib, type, id, base + "|" + rang});
                }
            } catch (StaleElementReferenceException e) {
                pause(500); // le formulaire se redessine : on relit
                continue;
            }

            boolean agi = false;
            for (int niveau = 0; niveau <= 4 && !agi; niveau++) {
                for (Object[] entree : entrees) {
                    WebElement c = (WebElement) entree[0];
                    String lib = (String) entree[1];
                    String type = (String) entree[2];
                    String id = (String) entree[3];
                    String cle = (String) entree[4];
                    boolean estTypePaiement = id.startsWith("react-select")
                            && lib.contains("type de paiement");
                    if (estTypePaiement) {
                        continue;
                    }
                    if (priorite(lib, type, id) != niveau || essais.getOrDefault(cle, 0) >= 5) {
                        continue;
                    }
                    // Le destinataire est la liste sans libellé ; on ne le rechoisit pas une fois choisi
                    boolean estDestinataire = id.startsWith("react-select") && lib.isEmpty();
                    if (estDestinataire && destinataireChoisi) {
                        continue;
                    }
                    try {
                        if (remplirSiNecessaire(c, lib, type, destinataire, estDestinataire)) {
                            if (estDestinataire) {
                                destinataireChoisi = true;
                            }
                            essais.merge(cle, 1, Integer::sum);
                            agi = true;
                            break;
                        }
                    } catch (StaleElementReferenceException e) {
                        agi = true; // redessiné pendant l'action : on relit
                        break;
                    } catch (RuntimeException e) {
                        System.out.println("  champ ignoré (" + e.getClass().getSimpleName() + ")");
                    }
                }
            }
            if (!agi) {
                break;
            }
            pause(700);
        }
        try {
            choisirTypePaiementUneFois();
        } catch (TimeoutException | AssertionError e) {
            System.out.println("ATTENTION : type de paiement non confirmé ("
                    + e.getMessage() + "). La création sera quand même tentée.");
        }
        dumpChamps("FORMULAIRE APRÈS REMPLISSAGE");
        System.out.println("=================================");
    }

    private static void choisirTypePaiementUneFois() {
        for (WebElement c : champsFormulaire()) {
            String id = String.valueOf(c.getAttribute("id"));
            String lib = libelle(c).toLowerCase();
            if (id.startsWith("react-select") && lib.contains("type de paiement")) {
                if (!correspondTypePaiement(choixActuel(c))) {
                    choisirOptionReactSelect(c, filtreTypePaiement(), lib);
                }
                return;
            }
        }
        throw new AssertionError("Champ 'type de paiement' introuvable dans le formulaire");
    }

    private static String choixTypePaiementActuel() {
        WebElement champ = champTypePaiementActuel();
        return champ == null ? "" : choixActuel(champ);
    }

    private static WebElement champTypePaiementActuel() {
        for (WebElement c : champsFormulaire()) {
            if (String.valueOf(c.getAttribute("id")).startsWith("react-select")
                    && libelle(c).toLowerCase().contains("type de paiement")) {
                return c;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------- test

    @Test
    @Order(1)
    void creerUnDocument() {
        ouvrirListe();
        clickByExactText(statutInitial());
        pause(1500);
        assertTrue(isPresent(textLocatorIgnoreCase(titreFragment()), 10),
                "La liste devrait rester visible après sélection du statut '" + statutInitial() + "'");
        int avant = total();
        Set<String> refsAvant = references();
        System.out.println("AVANT : " + avant + " " + nomDocument() + "(s) ; références : " + refsAvant);

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(
                textLocatorIgnoreCase(boutonNouveau()))));
        String fragmentUrl = pageNouveau().substring(pageNouveau().lastIndexOf('/') + 1);
        wait.until(ExpectedConditions.urlContains(fragmentUrl));
        assertTrue(isPresent(textLocatorIgnoreCase("destinataire"), 15), "Le formulaire devrait s'afficher");
        pause(2000);
        dumpFormulaire();
        remplirFormulaire();
        screenshot(nomDocument() + "-formulaire-rempli");

        WebElement creer = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(boutonXpath())));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", creer);
        pause(500);
        safeClick(creer);
        pause(2500);
        confirmSwal(2);
        pause(1500);

        System.out.println("URL après le clic sur Créer : " + driver.getCurrentUrl());
        if (driver.getCurrentUrl().contains("new-")) {
            screenshot(nomDocument() + "-apres-creation");
            dumpErreursFormulaire();
        }

        ouvrirListe();
        clickByExactText(statutInitial());
        pause(1500);
        int apres = total();
        Set<String> nouvelles = new TreeSet<>(references());
        nouvelles.removeAll(refsAvant);
        System.out.println("APRÈS : " + apres + " " + nomDocument() + "(s) ; nouvelles références : " + nouvelles);
        nouvelleReference = nouvelles.size() == 1 ? nouvelles.iterator().next() : null;

        assertEquals(avant + 1, apres, "La liste devrait contenir un " + nomDocument()
                + " de plus après la création (voir la Console : formulaire, erreurs, popups)");
        System.out.println("CRÉATION " + nomDocument().toUpperCase() + " OK : " + nouvelleReference);
    }
}