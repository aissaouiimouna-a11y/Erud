package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Gestion financière > Salaires : ajouter un salaire, le modifier, puis le supprimer (dans l'ordre).
 *
 * SÉCURITÉ : la suppression d'un salaire radie définitivement la personne de la liste. Ce test ne travaille
 * donc que sur une personne de test indiquée par "salaires.nouveau" dans config.properties (une ou plusieurs
 * personnes séparées par des virgules), et seulement si cette personne n'a PAS déjà un salaire. Il ne modifie ni ne supprime jamais un salaire existant.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SalairesCrudTest extends BaseTest {

    private static final String PAGE = "/administration/finance/gestionCharge/salaires";

    /** Nom complet de la personne dont ce test a lui-même ajouté le salaire (null = rien d'ajouté). */
    private static String employe;

    // ------------------------------------------------------------------ outils

    /** Ouvre la page puis cherche la personne dans chaque vue (Collaborateurs, Enseignants permanents / vacataires). */
    private static boolean chercherEmploye(String nom) {
        openPage(PAGE);
        assertTrue(isPresent(textLocator("Nom et prénom"), 15), "La liste des salaires devrait s'afficher");
        String[][] vues = {
                {"Collaborateurs"},
                {"Enseignants", "Permanent · au mois"},
                {"Enseignants", "Vacataire · à la séance"}
        };
        for (String[] vue : vues) {
            for (String onglet : vue) {
                clickByExactText(onglet);
                pause(1000);
            }
            searchByPlaceholder("employ", nom);
            if (isPresent(textLocatorIgnoreCase(nom), 5)) {
                System.out.println("'" + nom + "' trouvé dans la vue : " + Arrays.toString(vue));
                return true;
            }
        }
        return false;
    }

    /** Bouton d'action de la ligne de la personne, repéré par son aria-label (ex. "Supprimer — nom"). */
    private static WebElement boutonAction(String action, String nom, String exclure) {
        String bas = "translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé')";
        String xp = "//button[contains(" + bas + ",'" + action + "') and contains(" + bas + ",'" + nom.toLowerCase() + "')"
                + (exclure != null ? " and not(contains(" + bas + ",'" + exclure + "'))" : "") + "]";
        List<WebElement> boutons = driver.findElements(By.xpath(xp));
        if (boutons.isEmpty()) {
            screenshot("salaires-crud-bouton-introuvable");
            System.out.println("Boutons de la page ayant un aria-label :");
            for (WebElement b : driver.findElements(By.xpath("//button[@aria-label]"))) {
                System.out.println("  - " + b.getAttribute("aria-label"));
            }
            Assertions.fail("Bouton '" + action + "' introuvable pour '" + nom + "' (voir la Console).");
        }
        return boutons.get(0);
    }

    private static void cliquer(WebElement bouton) {
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", bouton);
        pause(400);
        safeClick(bouton);
    }

    private static void attendreFenetre(String contexte) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(DIALOG)));
        } catch (TimeoutException e) {
            screenshot("salaires-crud-pas-de-fenetre");
            dumpPage(contexte);
            Assertions.fail("Aucune fenêtre ne s'ouvre : " + contexte + " (voir la Console).");
        }
        pause(800);
    }

    // ------------------------------------------------------------------- tests

    /** Noms (en minuscules) des personnes qui ont déjà un salaire, dans les trois vues et sur toutes les pages. */
    private static Set<String> nomsAvecSalaire() {
        Set<String> noms = new TreeSet<>();
        openPage(PAGE);
        assertTrue(isPresent(textLocator("Nom et prénom"), 15), "La liste des salaires devrait s'afficher");
        String[][] vues = {
                {"Collaborateurs"},
                {"Enseignants", "Permanent · au mois"},
                {"Enseignants", "Vacataire · à la séance"}
        };
        By suivant = By.xpath("//button[contains(translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                + "'abcdefghijklmnopqrstuvwxyz'),'suivante')]");
        for (String[] vue : vues) {
            for (String onglet : vue) {
                clickByExactText(onglet);
                pause(1000);
            }
            isPresent(By.xpath("//table//tbody//tr"), 10); // on attend que les lignes soient chargées
            pause(1500);
            for (int page = 0; page < 30; page++) {
                for (WebElement ligne : driver.findElements(By.xpath("//table//tbody//tr"))) {
                    String t = ligne.getText().trim();
                    if (!t.isEmpty()) {
                        noms.add(t.split("\\R")[0].trim().toLowerCase());
                    }
                }
                List<WebElement> boutons = driver.findElements(suivant);
                if (boutons.isEmpty() || !boutons.get(0).isEnabled()) {
                    break;
                }
                cliquer(boutons.get(0));
                pause(800);
            }
        }
        return noms;
    }

    /** Remplit les champs obligatoires qui apparaissent après le choix de la personne. */
    private static void remplirChampsObligatoires() {
        pause(1200);
        for (WebElement champ : driver.findElements(By.xpath(DIALOG + "//input[@type='date']"))) {
            if (String.valueOf(champ.getAttribute("value")).isBlank()) {
                setDateInput(champ, "2026-12-15");
                System.out.println("Date renseignée : " + champ.getAttribute("name"));
            }
        }
        int rang = 0;
        for (WebElement champ : driver.findElements(By.xpath(DIALOG + "//input[@type='number']"))) {
            if (String.valueOf(champ.getAttribute("value")).isBlank()) {
                replaceText(champ, rang == 0 ? "2000" : "50");
                System.out.println("Nombre renseigné : " + champ.getAttribute("name") + " = " + (rang == 0 ? "2000" : "50"));
            }
            rang++;
        }
    }

    /**
     * Information : liste les personnes proposées dans "Nom & Prénom" en indiquant, pour chacune, si elle a déjà un
     * salaire ou si elle est LIBRE (donc utilisable comme personne de test dans salaires.nouveau).
     */
    @Test
    @Order(0)
    void listerLesPersonnesProposees() {
        openPage(PAGE);
        assertTrue(isPresent(textLocator("Liste des salaires"), 15));
        openAddForm("ajouter un salaire", "salaires-crud-liste-personnes");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                DIALOG + "//input[@placeholder='Nom & Prénom']"))));
        By options = By.xpath("//ul[@role='listbox']//li[@role='option']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(options));
        List<String> propositions = new ArrayList<>();
        for (WebElement o : driver.findElements(options)) {
            propositions.add(o.getText().trim());
        }
        closeDialog();

        Set<String> salaries = nomsAvecSalaire();
        System.out.println("=== PERSONNES PROPOSÉES DANS 'Nom & Prénom' ===");
        for (String proposition : propositions) {
            String nom = proposition.replaceAll("\\s+-\\s+(Permanent|Vacataire)$", "").trim().toLowerCase();
            System.out.println("  - " + proposition + (salaries.contains(nom) ? "    [a déjà un salaire]" : "    [LIBRE]"));
        }
        System.out.println("(mettre dans config.properties : salaires.nouveau=<noms LIBRES de test séparés par des virgules>)");
        System.out.println("===============================================");
    }

    @Test
    @Order(1)
    void ajouterUnSalaire() {
        String configuree = cfg("salaires.nouveau");
        Assumptions.assumeTrue(configuree != null && !configuree.isBlank(),
                "Renseignez salaires.nouveau (une ou plusieurs personnes de test sans salaire, séparées par des virgules) "
                        + "dans config.properties : la suppression radie définitivement la personne, le test ne choisit "
                        + "donc pas au hasard");

        // On prend le premier candidat qui n'a PAS déjà un salaire dans la liste
        String cible = null;
        for (String candidat : configuree.split(",")) {
            String c = candidat.trim();
            if (c.isEmpty()) {
                continue;
            }
            if (!chercherEmploye(c)) {
                cible = c;
                break;
            }
            System.out.println("'" + c + "' a déjà un salaire : le test n'y touche pas, candidat suivant");
        }
        Assumptions.assumeTrue(cible != null,
                "Aucun candidat de salaires.nouveau n'est disponible (tous ont déjà un salaire) : "
                        + "ajoutez le nom d'une personne sans salaire");

        openPage(PAGE);
        assertTrue(isPresent(textLocator("Liste des salaires"), 15));
        openAddForm("ajouter un salaire", "salaires-crud-ajout");

        selectComboboxByPlaceholder("Nom & Prénom", cible);
        String nom = String.valueOf(wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                DIALOG + "//input[@placeholder='Nom & Prénom']"))).getAttribute("value")).trim();
        System.out.println("PERSONNE CHOISIE : '" + nom + "'");
        if (!nom.toLowerCase().contains(cible.toLowerCase())) {
            closeDialog();
            Assertions.fail("La personne sélectionnée ('" + nom + "') ne correspond pas à '" + cible + "'");
        }

        // Après le choix de la personne, le formulaire affiche d'autres champs obligatoires
        // (date d'embauche, salaire brut, frais d'une journée d'absence...)
        remplirChampsObligatoires();

        submitDialog();
        confirmSwal(2);
        pause(1500);

        // Si la fenêtre est restée ouverte, c'est que le formulaire a été refusé (champ obligatoire, erreur...)
        if (isVisible(By.xpath(DIALOG), 2)) {
            System.out.println("LA FENÊTRE EST TOUJOURS OUVERTE APRÈS 'AJOUTER' (formulaire refusé ?)");
            screenshot("salaires-crud-fenetre-restee-ouverte");
            dumpDialog();
            closeDialog();
        }

        boolean trouve = chercherEmploye(nom);
        if (!trouve) {
            System.out.println("Personnes ayant un salaire après l'ajout : " + nomsAvecSalaire());
        }
        assertTrue(trouve, "Le salaire de '" + nom + "' devrait apparaître dans la liste");
        employe = nom; // seulement maintenant : c'est bien ce test qui a créé ce salaire
        System.out.println("AJOUT SALAIRE OK : " + employe);
    }

    /**
     * Le bouton "Modifier" est grisé : on affiche tout ce qui peut expliquer pourquoi (statut de la ligne, attributs),
     * puis on regarde le formulaire "Modifier le statut" (sans rien enregistrer) pour connaître les statuts possibles.
     */
    private static void diagnostiquerModificationDesactivee(WebElement modifier) {
        System.out.println("=== MODIFIER DÉSACTIVÉ : DIAGNOSTIC ===");
        System.out.println("aria-label=" + modifier.getAttribute("aria-label")
                + " | disabled=" + modifier.getAttribute("disabled")
                + " | aria-disabled=" + modifier.getAttribute("aria-disabled")
                + " | title=" + modifier.getAttribute("title")
                + " | class=" + modifier.getAttribute("class"));
        try {
            WebElement ligne = driver.findElement(By.xpath("//tr[.//*[text()[contains(translate(.,"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + employe.toLowerCase() + "')]]]"));
            System.out.println("Ligne : " + ligne.getText().replace("\n", " | "));
            for (WebElement b : ligne.findElements(By.xpath(".//button"))) {
                System.out.println("  bouton : " + b.getAttribute("aria-label") + " (actif=" + b.isEnabled() + ")");
            }
            WebElement statut = boutonAction("modifier le statut", employe, null);
            if (statut.isEnabled()) {
                cliquer(statut);
                attendreFenetre("après clic sur 'Modifier le statut' (" + employe + ")");
                screenshot("salaires-crud-modif-statut");
                dumpDialog();
                for (WebElement champ : driver.findElements(By.xpath(DIALOG + "//input[@role='combobox']"))) {
                    safeClick(champ);
                    pause(600);
                    StringBuilder sb = new StringBuilder();
                    for (WebElement o : driver.findElements(By.xpath("//ul[@role='listbox']//li[@role='option']"))) {
                        sb.append("[").append(o.getText().trim()).append("] ");
                    }
                    System.out.println("Options de '" + champ.getAttribute("placeholder") + "' : " + sb);
                }
                closeDialog();
            }
        } catch (RuntimeException e) {
            System.out.println("Diagnostic partiel : " + e.getClass().getSimpleName() + " " + e.getMessage());
        }
        System.out.println("========================================");
    }

    @Test
    @Order(2)
    void modifierUnSalaire() {
        Assumptions.assumeTrue(employe != null, "Aucun salaire ajouté par ce test : modification ignorée");
        assertTrue(chercherEmploye(employe), "Personne introuvable avant modification : " + employe);

        WebElement modifier = boutonAction("modifier", employe, "statut");
        if (!modifier.isEnabled()) {
            diagnostiquerModificationDesactivee(modifier);
        }
        Assumptions.assumeTrue(modifier.isEnabled(),
                "Le bouton 'Modifier' est désactivé pour '" + employe + "' (statut du salaire ?) : modification ignorée");
        cliquer(modifier);
        attendreFenetre("après clic sur Modifier (" + employe + ")");
        screenshot("salaires-crud-modif");
        dumpDialog();

        List<WebElement> nombres = driver.findElements(By.xpath(DIALOG + "//input[@type='number']"));
        Assumptions.assumeTrue(!nombres.isEmpty(),
                "Aucun champ numérique dans le formulaire de modification : voir la Console pour adapter le test");
        replaceText(nombres.get(0), "1234");
        submitDialog();
        confirmSwal(2);

        assertTrue(chercherEmploye(employe));
        cliquer(boutonAction("modifier", employe, "statut"));
        attendreFenetre("réouverture de la modification (" + employe + ")");
        String lu = String.valueOf(driver.findElement(By.xpath(DIALOG + "//input[@type='number']")).getAttribute("value"));
        System.out.println("Valeur relue après modification : '" + lu + "'");
        closeDialog();
        double valeur = Double.parseDouble(lu.replace(",", ".").replaceAll("[^0-9.\\-]", ""));
        Assertions.assertEquals(1234.0, valeur, 0.001, "La valeur modifiée n'a pas été enregistrée");
        System.out.println("MODIFICATION SALAIRE OK : " + employe);
    }

    @Test
    @Order(3)
    void supprimerUnSalaire() {
        Assumptions.assumeTrue(employe != null, "Aucun salaire ajouté par ce test : suppression ignorée (par sécurité)");
        assertTrue(chercherEmploye(employe), "Personne introuvable avant suppression : " + employe);

        WebElement supprimer = boutonAction("supprimer", employe, null);
        assertTrue(supprimer.isEnabled(), "Le bouton 'Supprimer' est désactivé pour '" + employe + "'");
        cliquer(supprimer);
        confirmSwal(3);

        assertFalse(chercherEmploye(employe), "Le salaire de '" + employe + "' est toujours présent après suppression");
        System.out.println("SUPPRESSION SALAIRE OK : " + employe);
    }
}