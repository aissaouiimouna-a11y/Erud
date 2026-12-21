package com.example.tests;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.InputStream;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 * Classe de base : configuration, navigateur partagé par tous les tests de la classe,
 * login et méthodes utilitaires réutilisables pour les futurs scénarios.
 */
abstract class BaseTest {

    protected static Properties config;
    protected static WebDriver driver;
    protected static WebDriverWait wait;

    /** Fenêtre modale ouverte (dernier dialog du DOM). */
    protected static final String DIALOG = "(//*[@role='dialog'][.//input or .//textarea])[last()]";

    // ------------------------------------------------------------ cycle de vie

    @BeforeAll
    static void initialiser() throws Exception {
        config = new Properties();
        try (InputStream in = BaseTest.class.getResourceAsStream("/config.properties")) {
            config.load(in);
        }
        checkServerAvailable();
        startBrowser();
        login();
    }

    @AfterAll
    static void terminer() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    // Les valeurs peuvent être surchargées : mvn test -Dbase.url=https://monsite.com
    protected static String cfg(String key) {
        return System.getProperty(key, config.getProperty(key, defaut(key)));
    }

    /** Construit une URL propre (évite le double slash si base.url se termine par "/"). */
    protected static String url(String path) {
        String base = cfg("base.url");
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        if (path == null || path.isEmpty()) {
            return base + "/";
        }
        return base + (path.startsWith("/") ? path : "/" + path);
    }

    /** Valeurs par défaut si une clé manque dans config.properties. */
    private static String defaut(String key) {
        switch (key) {
            case "projets.path": return "/suiviTache/ListeProjet";
            case "dashboard.path": return "/dashboards/default";
            case "login.path": return "";
            case "headless": return "false";
            case "salaires.employe": return "zied salhi";
            default: return null;
        }
    }

    private static void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized", "--remote-allow-origins=*", "--disable-notifications");
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.notifications", 2); // bloque la popup de notifications
        options.setExperimentalOption("prefs", prefs);
        if (Boolean.parseBoolean(cfg("headless"))) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ---------------------------------------------------------- vérifications

    /** Le serveur répond-il correctement (HTTP < 400) ? Évite d'attendre des timeouts si le staging est en panne. */
    private static void checkServerAvailable() throws Exception {
        String url = url(cfg("login.path"));
        int status;
        try {
            java.net.http.HttpClient client = java.net.http.HttpClient.newBuilder()
                    .followRedirects(java.net.http.HttpClient.Redirect.NORMAL)
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder(java.net.URI.create(url))
                    .timeout(Duration.ofSeconds(15)).GET().build();
            status = client.send(request, java.net.http.HttpResponse.BodyHandlers.discarding()).statusCode();
        } catch (java.io.IOException e) {
            Assertions.fail("Serveur injoignable (" + url + ") : " + e.getMessage());
            return;
        }
        System.out.println("Vérification serveur : " + url + " -> HTTP " + status);
        if (status >= 400) {
            Assertions.fail("Le serveur de staging renvoie une erreur HTTP " + status + " sur " + url
                    + ". Test annulé : problème côté serveur, pas côté test.");
        }
    }

    /** Vérifie que la page affichée n'est pas une page d'erreur serveur. */
    protected static void assertNoServerErrorPage(String etape) {
        String title = String.valueOf(driver.getTitle());
        String body = "";
        try {
            body = driver.findElement(By.tagName("body")).getText();
        } catch (WebDriverException ignored) {
            // page sans body
        }
        String texte = (title + " " + body).toLowerCase();
        String[] erreurs = {"403 forbidden", "500 internal server error", "502 bad gateway",
                "503 service", "504 gateway", "404 not found"};
        for (String e : erreurs) {
            if (texte.contains(e) && body.length() < 500) {
                Assertions.fail("Page d'erreur serveur détectée à l'étape \"" + etape + "\" : " + e.toUpperCase()
                        + " (URL : " + driver.getCurrentUrl() + ").");
            }
        }
    }

    protected static void selectFormationProfileIfPrompted(
            WebDriver browser, WebDriverWait browserWait, String dashboardPath) {
        String textLower = "ABCDEFGHIJKLMNOPQRSTUVWXYZÉ";
        String textLowercase = "abcdefghijklmnopqrstuvwxyzé";
        String profileLabel = "établissement formation";
        By formationProfile = By.xpath("//*[contains(translate(normalize-space(.),'"
                + textLower + "','" + textLowercase + "'),'" + profileLabel + "')"
                + " and not(.//*[contains(translate(normalize-space(.),'"
                + textLower + "','" + textLowercase + "'),'" + profileLabel + "')])]");

        browserWait.until(currentDriver -> currentDriver.getCurrentUrl().contains(dashboardPath)
                || profileChooserIsVisible(currentDriver));

        if (browser.getCurrentUrl().contains(dashboardPath)) {
            return;
        }

        WebElement formationOption = browserWait.until(currentDriver ->
                currentDriver.findElements(formationProfile).stream()
                        .filter(WebElement::isDisplayed)
                        .findFirst()
                        .orElse(null));
        formationOption.click();
        browserWait.until(ExpectedConditions.urlContains(dashboardPath));
    }

    private static boolean profileChooserIsVisible(WebDriver browser) {
        String body = browser.findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
        return body.contains("formation") && body.contains("facult");
    }

    // ------------------------------------------------------------------ login

    protected static void login() {
        driver.get(url(cfg("login.path")));
        assertNoServerErrorPage("ouverture de la page de login");

        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(
                "input[type='email'], input[name='email'], input#email")));
        email.clear();
        email.sendKeys(cfg("user.email"));

        WebElement password = driver.findElement(By.cssSelector(
                "input[type='password'], input[name='password'], input#password"));
        password.clear();
        password.sendKeys(cfg("user.password"));

        WebElement submit = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(normalize-space(), 'Se connecter')]"
                + " | //input[@type='submit' and @value='Se connecter']"
                + " | //button[@type='submit']")));
        submit.click();

        try {
            selectFormationProfileIfPrompted(driver, wait, cfg("dashboard.path"));
        } catch (TimeoutException e) {
            assertNoServerErrorPage("redirection après connexion");
            throw e;
        }
        assertNoServerErrorPage("chargement du dashboard");
    }

    // ------------------------------------------------------------- utilitaires

    protected static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    protected static void safeClick(WebElement el) {
        try {
            el.click();
        } catch (WebDriverException e) {
            // Les icônes SVG n'ont pas de méthode click() : on envoie un vrai évènement de clic
            ((JavascriptExecutor) driver).executeScript(
                    "var e = arguments[0];"
                    + "if (typeof e.click === 'function') { e.click(); }"
                    + "else { e.dispatchEvent(new MouseEvent('click', {bubbles: true, cancelable: true, view: window})); }", el);
        }
    }

    /** Efface un champ (même contrôlé par React) puis saisit le texte. */
    protected static void replaceText(WebElement el, String text) {
        safeClick(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        el.sendKeys(Keys.BACK_SPACE);
        el.sendKeys(text);
    }

    /** Clique sur un élément (menu, bouton...) dont le texte contient 'text' (insensible à la casse). */
    protected static void clickByText(String text) {
        String lower = text.toLowerCase();
        By locator = By.xpath("//*[self::a or self::button or self::span or self::div or self::li or self::p]"
                + "[contains(translate(normalize-space(text()),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ','abcdefghijklmnopqrstuvwxyzéè'),'"
                + lower + "')]");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(locator)));
    }

    protected static boolean isPresent(By locator, int secondes) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secondes))
                    .until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Attend (jusqu'à N secondes) que l'élément disparaisse. Vrai s'il est absent ou invisible. */
    protected static boolean isAbsent(By locator, int secondes) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(secondes))
                    .until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected static boolean isVisible(By locator, int secondes) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secondes))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Clique sur "OK"/confirmer dans les popups SweetAlert (jusqu'à maxPopups popups successives). */
    protected static void confirmSwal(int maxPopups) {
        By ok = By.xpath("//button[contains(@class,'swal2-confirm')]");
        for (int i = 0; i < maxPopups; i++) {
            if (!isVisible(ok, i == 0 ? 10 : 4)) {
                return;
            }
            // On affiche le message de la popup (succès ou erreur) pour faciliter le diagnostic
            for (WebElement popup : driver.findElements(By.cssSelector(".swal2-popup"))) {
                if (popup.isDisplayed()) {
                    System.out.println("POPUP : " + popup.getText().replace("\n", " | "));
                }
            }
            safeClick(driver.findElement(ok));
            pause(800);
        }
    }

    /** MUI Autocomplete : clique sur la flèche du champ situé sous le label donné. */
    protected static void openAutocompleteUnderLabel(String label) {
        By arrow = By.xpath("//label[contains(normalize-space(), '" + label + "')]"
                + "/following::button[contains(@class,'MuiAutocomplete-popupIndicator')][1]");
        safeClick(wait.until(ExpectedConditions.presenceOfElementLocated(arrow)));
    }

    /** Choisit la première option de la liste déroulante ouverte. */
    protected static void pickFirstOption() {
        By option = By.xpath("//ul[@role='listbox']//li[@role='option']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(option));
        for (WebElement o : driver.findElements(option)) {
            if (o.isDisplayed()) {
                safeClick(o);
                return;
            }
        }
        throw new NoSuchElementException("Aucune option visible dans la liste déroulante");
    }

    /**
     * MUI Autocomplete : saisit l'email dans le champ situé sous le label donné, puis sélectionne
     * l'option correspondant à cet email (et non la première de la liste).
     */
    protected static void selectAutocompleteByEmail(String label, String email) {
        By input = By.xpath("//label[contains(normalize-space(), '" + label + "')]"
                + "/following::input[@role='combobox'][1]");
        WebElement champ = wait.until(ExpectedConditions.elementToBeClickable(input));
        safeClick(champ);
        champ.sendKeys(email);

        By option = By.xpath("//ul[@role='listbox']//li[@role='option'][contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + email.toLowerCase() + "')]");
        try {
            WebElement o = wait.until(ExpectedConditions.elementToBeClickable(option));
            safeClick(o);
            System.out.println(label + " : option sélectionnée -> " + email);
        } catch (TimeoutException e) {
            Assertions.fail("L'email '" + email + "' est introuvable dans la liste \"" + label
                    + "\". Vérifiez qu'il existe dans cette liste.");
        }
    }

    /**
     * Choisit dans la liste ouverte l'option qui contient le texte donné (insensible à la casse).
     * Si elle n'existe pas, choisit la première option et l'indique dans la Console.
     */
    protected static void pickOptionContaining(String texte) {
        By options = By.xpath("//ul[@role='listbox']//li[@role='option']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(options));
        for (WebElement o : driver.findElements(options)) {
            if (o.getText().toLowerCase().contains(texte.toLowerCase())) {
                safeClick(o);
                System.out.println("Option choisie : " + o.getText());
                return;
            }
        }
        System.out.println("ATTENTION : option '" + texte + "' introuvable, la première option est choisie.");
        pickFirstOption();
    }

    // ------------------------------------------------------ diagnostic / exploration

    /** Enregistre une capture d'écran dans target/screenshots/<nom>.png. */
    protected static void screenshot(String nom) {
        try {
            java.nio.file.Path dir = java.nio.file.Paths.get("target", "screenshots");
            java.nio.file.Files.createDirectories(dir);
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            java.nio.file.Path f = dir.resolve(nom + ".png");
            java.nio.file.Files.write(f, png);
            System.out.println("Capture enregistrée : " + f.toAbsolutePath());
        } catch (Exception e) {
            System.out.println("Capture impossible : " + e.getMessage());
        }
    }

    /** Affiche le menu latéral (texte de tous les éléments visibles). */
    protected static void dumpSidebar() {
        try {
            WebElement menu = driver.findElement(By.cssSelector(".MuiDrawer-root, nav, aside"));
            System.out.println("=== MENU LATÉRAL ===");
            System.out.println(menu.getText().replace("\n", " | "));
            System.out.println("====================");
        } catch (WebDriverException e) {
            System.out.println("Menu latéral introuvable : " + e.getMessage());
        }
    }

    /** Affiche la structure de la page courante : titres, boutons, en-têtes de tableau, champs. */
    protected static void dumpPage(String etape) {
        System.out.println("=== PAGE : " + etape + " ===");
        System.out.println("URL : " + driver.getCurrentUrl());
        dumpTexts("Titres", "h1,h2,h3,h4,h5,h6");
        dumpTexts("Onglets", "[role='tab']");
        dumpTexts("Boutons", "button");
        dumpTexts("En-têtes de tableau", "th");
        for (WebElement in : driver.findElements(By.cssSelector("input, textarea, select"))) {
            if (in.isDisplayed()) {
                System.out.println("Champ : " + in.getTagName() + " type=" + in.getAttribute("type")
                        + " placeholder=" + in.getAttribute("placeholder")
                        + " name=" + in.getAttribute("name") + " id=" + in.getAttribute("id"));
            }
        }
        System.out.println("=======================");
    }

    private static void dumpTexts(String libelle, String css) {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : driver.findElements(By.cssSelector(css))) {
            try {
                String t = e.isDisplayed() ? e.getText().trim() : "";
                if (t.isEmpty()) {
                    t = String.valueOf(e.getAttribute("aria-label")).replace("null", "");
                }
                if (!t.isEmpty() && e.isDisplayed()) {
                    sb.append("[").append(t.replace("\n", " ")).append("] ");
                }
            } catch (WebDriverException ignored) {
                // élément disparu pendant la lecture
            }
        }
        System.out.println(libelle + " : " + sb);
    }

    // --------------------------------------------------- pages "liste" génériques

    /** Localisateur d'un texte, insensible à la casse. */
    protected static By textLocatorIgnoreCase(String texte) {
        return By.xpath("//*[text()[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈÀ',"
                + "'abcdefghijklmnopqrstuvwxyzéèà'),'" + texte.toLowerCase() + "')]]");
    }

    /** Littéral XPath sûr (gère les apostrophes, ex. "Types d'article"). */
    protected static String xpathLiteral(String s) {
        if (!s.contains("'")) {
            return "'" + s + "'";
        }
        if (!s.contains("\"")) {
            return "\"" + s + "\"";
        }
        return "concat('" + s.replace("'", "', \"'\", '") + "')";
    }

    /** Renseigne un champ <input type="date"> (format ISO "aaaa-mm-jj") de façon fiable pour React. */
    protected static void setDateInput(WebElement champ, String iso) {
        ((JavascriptExecutor) driver).executeScript(
                "var el = arguments[0];"
                + "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;"
                + "setter.call(el, arguments[1]);"
                + "el.dispatchEvent(new Event('input', {bubbles: true}));"
                + "el.dispatchEvent(new Event('change', {bubbles: true}));", champ, iso);
    }

    /** Clique sur un élément dont le texte est exactement celui donné (menu latéral, onglet...). */
    protected static void clickByExactText(String text) {
        By locator = By.xpath("//*[self::a or self::button or self::span or self::div or self::li or self::p]"
                + "[normalize-space(text())=" + xpathLiteral(text) + "]");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(locator)));
    }

    /** Ouvre directement une page de l'application (chemin relatif à base.url). */
    protected static void openPage(String path) {
        driver.get(url(path));
        assertNoServerErrorPage("ouverture de " + path);
    }

    /** Nombre de lignes du tableau affiché. */
    protected static int rowCount() {
        return driver.findElements(By.xpath("//table//tbody//tr")).size();
    }

    /** Tape un texte dans le champ de recherche dont le placeholder contient 'fragment'. */
    protected static void searchByPlaceholder(String fragment, String texte) {
        By champ = By.xpath("//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                + "'abcdefghijklmnopqrstuvwxyzé'),'" + fragment.toLowerCase() + "')]");
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(champ));
        replaceText(el, texte);
        el.sendKeys(Keys.ENTER);
        pause(1500);
    }

    /** Clique sur un bouton "Ajouter ..." et vérifie qu'une fenêtre s'ouvre. Affiche son contenu dans la Console. */
    protected static void openAddForm(String texteBouton, String captureNom) {
        clickByText(texteBouton);
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(DIALOG)));
        } catch (TimeoutException e) {
            screenshot(captureNom + "-introuvable");
            dumpPage("Après clic sur '" + texteBouton + "'");
            Assertions.fail("Aucune fenêtre modale ne s'ouvre après le clic sur '" + texteBouton
                    + "'. Le formulaire est peut-être une page : voir la Console et target/screenshots.");
        }
        pause(800);
        screenshot(captureNom);
        dumpDialog();
    }

    /** Ferme la fenêtre modale ouverte (bouton "Annuler", sinon touche Échap). */
    protected static void closeDialog() {
        List<WebElement> annuler = driver.findElements(By.xpath(DIALOG
                + "//button[contains(translate(normalize-space(.),'ANULER','anuler'),'annuler')]"));
        if (!annuler.isEmpty() && annuler.get(0).isDisplayed()) {
            safeClick(annuler.get(0));
        } else {
            new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        }
        pause(600);
    }

    // ------------------------------------------------- liste des projets (page)

    /** Ouvre directement la liste des projets et attend que le tableau soit chargé. */
    protected static void openProjectList() {
        String url = url(cfg("projets.path"));
        driver.get(url);
        assertNoServerErrorPage("ouverture de la liste des projets");
        System.out.println("Liste des projets : " + url + " -> URL actuelle : " + driver.getCurrentUrl());
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.presenceOfElementLocated(By.xpath(
                            "//*[text()[contains(translate(.,'TITREDPOJ','titredpoj'),'titre de projet')]]")),
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//table//tr"))));
        } catch (TimeoutException e) {
            Assertions.fail("La liste des projets ne s'affiche pas. URL demandée : " + url
                    + " | URL actuelle : " + driver.getCurrentUrl()
                    + " | Titre de la page : " + driver.getTitle());
        }
    }

    /** Localisateur d'un texte (titre de projet) n'importe où dans la page. */
    protected static By textLocator(String texte) {
        return By.xpath("//*[text()[contains(.,'" + texte + "')]]");
    }

    /** Localisateur de la ligne du tableau contenant ce texte. */
    protected static String rowXpath(String titre) {
        return "//*[self::tr or @role='row'][.//*[text()[contains(.,'" + titre + "')]]]";
    }

    /** Saisit le titre dans le champ de recherche de la liste (si présent). Retourne true si la recherche a été lancée. */
    protected static boolean searchProject(String titre) {
        List<WebElement> champs = driver.findElements(By.xpath(
                "//input[contains(translate(@placeholder,'PROJET','projet'),'projet')]"));
        for (WebElement champ : champs) {
            if (champ.isDisplayed()) {
                replaceText(champ, titre);
                champ.sendKeys(Keys.ENTER);
                pause(1500);
                return true;
            }
        }
        return false;
    }

    /** Ouvre la liste et vérifie que le projet est visible (page courante, sinon via la recherche). */
    protected static boolean showProject(String titre) {
        openProjectList();
        if (isPresent(textLocator(titre), 10)) {
            return true;
        }
        searchProject(titre);
        return isPresent(textLocator(titre), 15);
    }

    /**
     * Clique sur une icône d'action de la ligne du projet.
     * testId : data-testid de l'icône MUI ("EditIcon", "DeleteIcon"), index : position de l'icône (1 = crayon, 2 = corbeille).
     */
    protected static void clickRowAction(String titre, String testId, int index) {
        String row = rowXpath(titre);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(row)));
        List<WebElement> els = driver.findElements(By.xpath(
                row + "//*[local-name()='svg' and @data-testid='" + testId + "']"));
        if (els.isEmpty()) {
            els = driver.findElements(By.xpath(
                    "(" + row + "//td[last()]//*[local-name()='svg'])[" + index + "]"));
        }
        if (els.isEmpty()) {
            els = driver.findElements(By.xpath("(" + row + "//*[local-name()='svg'])[" + index + "]"));
        }
        if (els.isEmpty()) {
            throw new NoSuchElementException("Icône d'action '" + testId + "' introuvable sur la ligne du projet '" + titre + "'");
        }
        // On clique sur le bouton qui contient l'icône (sinon sur l'icône elle-même)
        WebElement icone = els.get(0);
        WebElement cible = icone;
        List<WebElement> parents = icone.findElements(By.xpath(
                "./ancestor::*[self::button or @role='button' or self::a][1]"));
        if (!parents.isEmpty()) {
            cible = parents.get(0);
        }
        // L'icône est-elle désactivée (grisée) ? Dans ce cas on le dit clairement au lieu de cliquer dans le vide.
        String classes = String.valueOf(cible.getAttribute("class")).toLowerCase();
        boolean desactive = !cible.isEnabled()
                || "true".equals(cible.getAttribute("aria-disabled"))
                || cible.getAttribute("disabled") != null
                || classes.contains("disabled");
        if (desactive) {
            Assertions.fail("L'icône d'action '" + testId + "' est DÉSACTIVÉE (grisée) pour le projet '" + titre
                    + "'. L'utilisateur connecté (" + cfg("user.email") + ") n'a probablement pas le droit de "
                    + "modifier/supprimer ce projet (il n'en est peut-être pas le chef de projet).");
        }
        // La ligne peut être en bas de l'écran : on la centre avant de cliquer
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", cible);
        pause(400);
        safeClick(cible);
    }

    /** Champ "titre" de la fenêtre modale ouverte (placeholder "titre", ou label "Titre", ou premier champ texte). */
    protected static WebElement dialogTitleInput() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(DIALOG)));
        By titre = By.xpath(
                DIALOG + "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'titre')]"
                + " | " + DIALOG + "//label[contains(translate(normalize-space(.),'TITRE','titre'),'titre')]/following::input[1]"
                + " | (" + DIALOG + "//input[(@type='text' or not(@type)) and not(@role='combobox')])[1]");
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(titre));
        } catch (TimeoutException e) {
            dumpDialog();
            throw e;
        }
    }

    /** Affiche dans la Console le contenu de la fenêtre modale ouverte (aide au diagnostic). */
    protected static void dumpDialog() {
        try {
            WebElement dialog = driver.findElement(By.xpath(DIALOG));
            System.out.println("=== CONTENU DE LA FENÊTRE MODALE ===");
            System.out.println("Texte : " + dialog.getText().replace("\n", " | "));
            for (WebElement in : dialog.findElements(By.xpath(".//input | .//textarea | .//button"))) {
                System.out.println(in.getTagName()
                        + " type=" + in.getAttribute("type")
                        + " placeholder=" + in.getAttribute("placeholder")
                        + " name=" + in.getAttribute("name")
                        + " id=" + in.getAttribute("id")
                        + " role=" + in.getAttribute("role")
                        + " valeur=" + in.getAttribute("value")
                        + " texte=" + in.getText());
            }
            System.out.println("====================================");
        } catch (WebDriverException e) {
            System.out.println("Aucune fenêtre modale à afficher : " + e.getMessage());
        }
    }

    /** Champ (input ou textarea) d'une fenêtre modale, repéré par son attribut name. */
    protected static WebElement dialogFieldByName(String name) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(DIALOG)));
        By champ = By.xpath("//*[@role='dialog']//input[@name='" + name + "'] | //*[@role='dialog']//textarea[@name='" + name + "']");
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(champ));
        } catch (TimeoutException e) {
            screenshot("champ-" + name + "-introuvable");
            int i = 0;
            for (WebElement d : driver.findElements(By.xpath("//*[@role='dialog']"))) {
                i++;
                System.out.println("FENÊTRE " + i + " (visible=" + d.isDisplayed() + ") : "
                        + d.getText().replace("\n", " | "));
            }
            Assertions.fail("Champ '" + name + "' introuvable dans les fenêtres ouvertes (voir la Console).");
            return null;
        }
    }

    /**
     * Liste déroulante MUI (combobox) de la fenêtre modale, repérée par son placeholder.
     * Si 'recherche' est renseigné, on la tape puis on choisit l'option qui la contient ; sinon la première option.
     */
    protected static void selectComboboxByPlaceholder(String placeholder, String recherche) {
        WebElement champ = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                DIALOG + "//input[@placeholder=" + xpathLiteral(placeholder) + "]")));
        safeClick(champ);
        if (recherche == null) {
            pickFirstOption();
            return;
        }
        champ.sendKeys(recherche);
        By option = By.xpath("//ul[@role='listbox']//li[@role='option'][contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + recherche.toLowerCase() + "')]");
        try {
            safeClick(wait.until(ExpectedConditions.elementToBeClickable(option)));
        } catch (TimeoutException e) {
            Assertions.fail("L'option '" + recherche + "' est introuvable dans la liste \"" + placeholder + "\".");
        }
    }

    /** Champ description de la fenêtre modale ouverte (on ignore le textarea caché de MUI). */
    protected static WebElement dialogDescription() {
        return wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath(DIALOG + "//textarea[not(@aria-hidden='true')]")));
    }

    /** Clique sur le bouton de validation (dernier bouton qui n'est pas "Annuler") de la fenêtre modale. */
    protected static void submitDialog() {
        WebElement bouton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "(" + DIALOG + "//button[not(contains(translate(normalize-space(.),'ANULER','anuler'),'annuler'))])[last()]")));
        safeClick(bouton);
    }
}