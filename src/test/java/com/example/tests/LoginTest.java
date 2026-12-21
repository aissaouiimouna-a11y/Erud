package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.InputStream;
import java.time.Duration;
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

    private static final By EMAIL_INPUT = By.cssSelector(
            "input[type='email'], input[name='email'], input#email");
    private static final By PASSWORD_INPUT = By.cssSelector(
            "input[autocomplete='current-password'], input[type='password'], "
                    + "input[name='password'], input#password, input#sign-in-password-input");
    private static final By LOGIN_BUTTON = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'se connecter')] | //input[@type='submit' and "
                    + "contains(translate(@value,'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'connecter')]");
    private static final By FORGOT_PASSWORD_LINK = By.xpath(
            "//*[self::a or self::button][contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ','abcdefghijklmnopqrstuvwxyzéè'),'mot de passe oublié')]");
    private static final By PASSWORD_VISIBILITY_CONTROL = By.xpath(
            "//*[@id='password-box']//*[local-name()='svg' and "
                    + "(@id='visibility-icon' or contains(@data-testid,'Visibility'))]");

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

    @Test
    void afficherLesControlesDuFormulaireDeConnexion() {
        ouvrirPageConnexion();

        assertTrue(driver.findElement(By.xpath("//*[contains(normalize-space(.),'Accéder à votre compte')]"))
                        .isDisplayed(),
                "Le titre du formulaire de connexion devrait être visible");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT)).isDisplayed(),
                "Le champ e-mail devrait être visible");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(PASSWORD_INPUT)).isDisplayed(),
                "Le champ mot de passe devrait être visible");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(FORGOT_PASSWORD_LINK)).isDisplayed(),
                "Le lien « Mot de passe oublié ? » devrait être visible");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_BUTTON)).isDisplayed(),
                "Le bouton « Se connecter » devrait être visible");
        System.out.println("FORMULAIRE DE CONNEXION OK");
    }

    @Test
    void afficherEtMasquerLeMotDePasse() {
        ouvrirPageConnexion();
        WebElement password = wait.until(ExpectedConditions.visibilityOfElementLocated(PASSWORD_INPUT));
        password.sendKeys("Selenium-Test-Password");
        assertTrue("password".equalsIgnoreCase(password.getAttribute("type")),
                "Le mot de passe devrait être masqué par défaut");

        WebElement toggle = wait.until(ExpectedConditions.elementToBeClickable(PASSWORD_VISIBILITY_CONTROL));
        toggle.click();
        wait.until(ExpectedConditions.attributeToBe(PASSWORD_INPUT, "type", "text"));
        assertTrue("Selenium-Test-Password".equals(driver.findElement(By.cssSelector(
                        "input[type='text'][autocomplete='current-password'], input#sign-in-password-input[type='text']"))
                                .getAttribute("value")),
                "Le contenu devrait être conservé lors de l'affichage du mot de passe");

        wait.until(ExpectedConditions.elementToBeClickable(PASSWORD_VISIBILITY_CONTROL)).click();
        wait.until(ExpectedConditions.attributeToBe(PASSWORD_INPUT, "type", "password"));
        System.out.println("AFFICHAGE / MASQUAGE DU MOT DE PASSE OK");
    }

    @Test
    void ouvrirLeParcoursMotDePasseOublieSansSoumettre() {
        ouvrirPageConnexion();
        wait.until(ExpectedConditions.elementToBeClickable(FORGOT_PASSWORD_LINK)).click();
        wait.until(ExpectedConditions.urlContains("forget-password"));
        assertTrue(driver.getCurrentUrl().contains("forget-password"),
                "Le lien devrait ouvrir la page de réinitialisation du mot de passe");
        System.out.println("NAVIGATION MOT DE PASSE OUBLIÉ OK (aucune demande envoyée)");
    }

    @Test
    void seConnecterEtAtteindreLeTableauDeBord() {
        ouvrirPageConnexion();
        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT));
        email.clear();
        email.sendKeys(cfg("user.email"));

        WebElement password = wait.until(ExpectedConditions.visibilityOfElementLocated(PASSWORD_INPUT));
        password.clear();
        password.sendKeys(cfg("user.password"));

        wait.until(ExpectedConditions.elementToBeClickable(LOGIN_BUTTON)).click();
        try {
            BaseTest.selectFormationProfileIfPrompted(driver, wait, cfg("dashboard.path"));
        } catch (TimeoutException e) {
            assertNoServerErrorPage("redirection après connexion");
            throw e;
        }
        assertNoServerErrorPage("chargement du dashboard");
        assertTrue(driver.getCurrentUrl().contains(cfg("dashboard.path")),
                "Redirection attendue vers " + cfg("dashboard.path") + ", URL actuelle : " + driver.getCurrentUrl());
        System.out.println("CONNEXION OK");
    }

    private void ouvrirPageConnexion() {
        driver.get(cfg("base.url") + cfg("login.path"));
        assertNoServerErrorPage("ouverture de la page de connexion");
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}