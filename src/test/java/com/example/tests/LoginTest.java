package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.InputStream;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginTest {

    private static Properties config;
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeAll
    static void loadConfig() throws Exception {
        config = new Properties();
        try (InputStream in = LoginTest.class.getResourceAsStream("/config.properties")) {
            config.load(in);
        }
        checkServerAvailable();
    }

    /**
     * Vérification préalable : le serveur répond-il correctement (statut HTTP < 400) ?
     * Évite de lancer Chrome et d'attendre des timeouts si le staging est en panne (403, 500, 502, 503...).
     */
    private static void checkServerAvailable() throws Exception {
        String url = cfg("base.url") + cfg("login.path");
        int status;
        try {
            java.net.http.HttpClient client = java.net.http.HttpClient.newBuilder()
                    .followRedirects(java.net.http.HttpClient.Redirect.NORMAL)
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder(java.net.URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();
            status = client.send(request, java.net.http.HttpResponse.BodyHandlers.discarding()).statusCode();
        } catch (java.io.IOException e) {
            Assertions.fail("Serveur injoignable (" + url + ") : " + e.getMessage()
                    + ". Vérifiez la connexion ou l'état du serveur de staging.");
            return;
        }
        System.out.println("Vérification serveur : " + url + " -> HTTP " + status);
        if (status >= 400) {
            Assertions.fail("Le serveur de staging renvoie une erreur HTTP " + status + " sur " + url
                    + ". Test annulé : le problème vient du serveur, pas du test. Réessayez plus tard ou contactez l'équipe technique.");
        }
    }

    /** Vérifie que la page affichée dans Chrome n'est pas une page d'erreur serveur (403, 500, 502, 503...). */
    private void assertNoServerErrorPage(String etape) {
        String title = String.valueOf(driver.getTitle());
        String body = "";
        try {
            body = driver.findElement(By.tagName("body")).getText();
        } catch (WebDriverException ignored) {
            // page sans body : on se base sur le titre
        }
        String texte = (title + " " + body).toLowerCase();
        String[] erreurs = {"403 forbidden", "500 internal server error", "502 bad gateway",
                "503 service", "504 gateway", "404 not found"};
        for (String e : erreurs) {
            if (texte.contains(e) && body.length() < 500) {
                Assertions.fail("Page d'erreur serveur détectée à l'étape \"" + etape + "\" : " + e.toUpperCase()
                        + " (URL : " + driver.getCurrentUrl() + "). Problème côté serveur, pas côté test.");
            }
        }
    }

    // Les valeurs peuvent être surchargées : mvn test -Dbase.url=https://monsite.com
    private static String cfg(String key) {
        return System.getProperty(key, config.getProperty(key));
    }

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized", "--remote-allow-origins=*", "--disable-notifications");
        // Bloque la popup "Autoriser Erudaxis à envoyer des notifications"
        java.util.Map<String, Object> prefs = new java.util.HashMap<>();
        prefs.put("profile.default_content_setting_values.notifications", 2); // 2 = bloquer
        options.setExperimentalOption("prefs", prefs);
        if (Boolean.parseBoolean(cfg("headless"))) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        driver = new ChromeDriver(options); // Selenium Manager télécharge le driver automatiquement
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ------------------------------------------------------------------ helpers

    /** Clique sur un élément (lien de menu, bouton...) dont le texte contient 'text' (insensible à la casse). */
    private void clickByText(String text) {
        String lower = text.toLowerCase();
        By locator = By.xpath("//*[self::a or self::button or self::span or self::div or self::li or self::p]"
                + "[contains(translate(normalize-space(text()),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ','abcdefghijklmnopqrstuvwxyzéè'),'"
                + lower + "')]");
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        safeClick(el);
    }

    private void safeClick(WebElement el) {
        try {
            el.click();
        } catch (WebDriverException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    /** MUI Autocomplete : clique sur la flèche (popup indicator) du champ situé sous le label donné. */
    private void openAutocompleteUnderLabel(String label) {
        By arrow = By.xpath("//label[contains(normalize-space(), '" + label + "')]"
                + "/following::button[contains(@class,'MuiAutocomplete-popupIndicator')][1]");
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(arrow));
        safeClick(btn);
    }

    /** Choisit la première option (li[role=option]) de la liste ouverte. */
    private void pickFirstOption() {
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
    private void selectAutocompleteByEmail(String label, String email) {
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

    // --------------------------------------------------------------------- test

    @Test
    void loginAndCreateProject() {
        // 1) Login
        driver.get(cfg("base.url") + cfg("login.path"));
        System.out.println("URL de la page de login : " + driver.getCurrentUrl());
        assertNoServerErrorPage("ouverture de la page de login");

        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(
                "input[type='email'], input[name='email'], input#email")));
        email.clear();
        email.sendKeys(cfg("user.email"));

        WebElement password = driver.findElement(By.cssSelector(
                "input[type='password'], input[name='password'], input#password"));
        password.clear();
        password.sendKeys(cfg("user.password"));

        // Clic sur le bouton "Se connecter"
        WebElement submit = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(normalize-space(), 'Se connecter')]"
                + " | //input[@type='submit' and @value='Se connecter']"
                + " | //button[@type='submit']")));
        submit.click();

        try {
            wait.until(ExpectedConditions.urlContains(cfg("dashboard.path")));
        } catch (TimeoutException e) {
            assertNoServerErrorPage("redirection après connexion");
            throw e;
        }
        assertNoServerErrorPage("chargement du dashboard");
        assertTrue(driver.getCurrentUrl().contains(cfg("dashboard.path")),
                "Redirection attendue vers " + cfg("dashboard.path") + ", URL actuelle : " + driver.getCurrentUrl());

        // 2) Navigation dans le menu latéral
        clickByText("Gestion Administration");
        clickByText("Gestion de projet");
        clickByText("Liste des projets");

        // 3) Bouton "+ Ajouter projet" (le texte s'affiche en majuscules via CSS)
        clickByText("Ajouter projet");

        // 4) Fenêtre "Nouveau projet"
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(normalize-space(text()),'Nouveau projet')]")));

        // Titre de projet
        // Titre court : la liste tronque les longs titres (« ... »), la partie unique doit rester au début
        String titre = "Sel-" + System.currentTimeMillis();
        // On cible les champs à l'intérieur de la fenêtre modale (dernier dialog du DOM)
        String dialog = "(//*[@role='dialog'])[last()]";
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(dialog)));
        WebElement titreInput = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(dialog
                + "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'titre')]")));
        safeClick(titreInput);
        titreInput.clear();
        titreInput.sendKeys(titre);

        // Collaborateurs et Chef de projet : on recherche l'email de l'utilisateur et on le sélectionne
        selectAutocompleteByEmail("Collaborateurs", cfg("user.email"));
        selectAutocompleteByEmail("Chef de Projet", cfg("user.email"));

        // Description
        WebElement description = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath(dialog + "//textarea[not(@aria-hidden='true')]")));
        description.clear();
        description.sendKeys("Description du projet créé automatiquement avec Selenium.");

        // Vérification : le titre saisi est bien présent dans le formulaire
        Assertions.assertEquals(titre, titreInput.getAttribute("value"));

        // Clic sur le bouton "Ajouter" de la fenêtre (texte exactement "Ajouter", affiché en majuscules)
        WebElement ajouter = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "(//button[translate(normalize-space(.),'AJOUTER','ajouter')='ajouter'])[last()]")));
        safeClick(ajouter);

        // Popup de confirmation de l'ajout : clic sur "OK"
        By okLocator = By.xpath("//button[contains(@class,'swal2-confirm') "
                + "or translate(normalize-space(.),'OK','ok')='ok']");
        WebElement ok = wait.until(ExpectedConditions.elementToBeClickable(okLocator));
        safeClick(ok);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(okLocator));

        // Vérification : le nouveau projet apparaît dans la liste.
        // On recharge la page (la liste ne se rafraîchit pas toujours seule), puis on cherche le titre.
        driver.navigate().refresh();
        By projet = By.xpath("//*[text()[contains(.,'" + titre + "')]]");
        boolean visible = isPresent(projet, 10);

        if (!visible) {
            // La liste est paginée (10 par page) : on utilise le champ de recherche par titre de projet
            List<WebElement> champs = driver.findElements(By.xpath(
                    "//input[contains(translate(@placeholder,'PROJET','projet'),'projet')]"));
            for (WebElement champ : champs) {
                if (champ.isDisplayed()) {
                    champ.clear();
                    champ.sendKeys(titre);
                    champ.sendKeys(Keys.ENTER);
                    break;
                }
            }
            visible = isPresent(projet, 15);
        }
        assertTrue(visible, "Le projet '" + titre + "' n'est pas visible dans la liste des projets "
                + "(ni sur la page courante, ni via la recherche).");
        System.out.println("Projet créé et visible dans la liste : " + titre);
    }

    /** Retourne true si l'élément apparaît dans le délai donné (en secondes). */
    private boolean isPresent(By locator, int secondes) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secondes))
                    .until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}