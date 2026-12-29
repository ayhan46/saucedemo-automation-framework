# Project Guidelines: SauceDemo Test Automation Framework

## 1. Project Overview
This project is an enterprise-grade Web UI Test Automation Framework targeting [SauceDemo](https://www.saucedemo.com/).
It strictly follows the **Layered Page Object Model (POM) + Page Component** design pattern integrated with **BDD (Cucumber/Gherkin)** and an optional **AI Middleware** layer (Gemini API) for Self-Healing Locators and Failure Analysis.
 
---

## 2. Technology Stack
- **Language & Build:** Java 21 (LTS) + Maven (`pom.xml`)
- **UI Automation Engine:** Selenium WebDriver 4.x (built-in Selenium Manager)
- **BDD Framework:** Cucumber-Java + Gherkin (`Given / When / Then`)
- **Test Runner:** JUnit 5 (Cucumber JUnit Platform Engine)
- **Assertions:** AssertJ (fluent assertions)
- **Reporting:** Allure Report
- **Logging:** SLF4J + Logback (never use `System.out.println`)
- **Data & Config:** Jackson (JSON parsing), Java `Properties` / Owner, DataFaker
- **CI/CD:** GitHub Actions (Headless & parallel execution)
- **AI Layer (Optional):** Java `HttpClient` + Gemini API (Free Tier friendly with 429 retry/backoff)

---

## 3. Architecture & Directory Structure
Maintain strict separation of concerns using this structure:

```text
saucedemo-automation-framework/
├── pom.xml
├── src/
│   ├── main/java/com/saucedemo/
│   │   ├── config/          # ConfigManager.java (env, browser, timeout, baseUrl)
│   │   ├── core/            # DriverFactory.java (ThreadLocal), BasePage.java, WaitHelper.java
│   │   ├── models/          # POJOs / Java Records for test data (Jackson)
│   │   ├── pages/           # Page Object classes (NO assertions allowed)
│   │   │   └── components/  # Reusable UI components (e.g., HeaderComponent.java)
│   │   ├── utils/           # ScreenshotUtil.java, JsonReader.java
│   │   └── ai/              # GeminiClient.java, SelfHealingHandler.java, FailureAnalyzer.java
│   └── test/
│       ├── java/com/saucedemo/
│       │   ├── hooks/           # Hooks.java (@Before driver init, @After screenshot + AI + quit)
│       │   ├── runners/         # TestRunner.java (JUnit 5 @Suite)
│       │   └── stepdefinitions/ # Gherkin step bindings & AssertJ assertions
│       └── resources/
│           ├── config/          # qa.properties, prod.properties
│           ├── testdata/        # users.json
│           ├── features/        # *.feature Gherkin files (@smoke, @regression, @negative)
│           ├── junit-platform.properties
│           └── logback.xml
```
 
---

## 4. Golden Rules & Coding Standards (STRICT)

### A. Driver & Concurrency
- Always manage `WebDriver` instances inside `ThreadLocal<WebDriver>` via `DriverFactory` to guarantee thread safety during parallel execution.
- Always quit the driver in `Hooks.@After` (inside a cleanup block) and call `ThreadLocal.remove()`.

### B. Page Object Model (POM)
- **NO Assertions in Pages:** Classes under `pages/` and `pages/components/` must NEVER contain assertions (`AssertJ`, `JUnit`). They perform actions and return values/states (e.g., `String getErrorMessage()`, `int getCartBadgeCount()`).
- **NO Locators in Tests/Steps:** Classes under `stepdefinitions/` must NEVER contain `By.id`, `By.cssSelector`, `By.xpath`, or direct `driver.findElement(...)` calls.
- **Locator Priority:** Prefer `data-test` attributes (`By.cssSelector("[data-test='...']")`) or `By.id` over fragile XPath selectors.
- **Encapsulation:** Keep all `By` locators `private final`. Expose only meaningful business-level action methods.

### C. Synchronization & Waits
- **ZERO `Thread.sleep()`:** Never use `Thread.sleep()` anywhere in the codebase.
- Use **Explicit Waits** (`WebDriverWait` / `ExpectedConditions`) centralized in `WaitHelper` and `BasePage`.

### D. BDD & Step Definitions
- Keep Gherkin `.feature` files declarative (business-readable), not imperative (avoid mentioning clicks, CSS, or DOM details in Gherkin).
- Every scenario must be completely independent (able to run alone or in parallel in any order).
- Put all **AssertJ** validations inside `stepdefinitions/` (`assertThat(actual).isEqualTo(expected)`).

### E. Configuration & Test Data
- Never hardcode URLs, browser names, credentials, or API keys in Java classes.
- Read environment settings via `ConfigManager` (supporting `-Dbrowser=chrome` or `-Denv=qa` CLI overrides).
- Read API keys (e.g., `GEMINI_API_KEY`) strictly from environment variables.

### F. Logging & Error Handling
- Use `private static final Logger log = LoggerFactory.getLogger(...)` for logging.
- Attach failure screenshots to Allure / Cucumber reports inside `Hooks.@After` whenever `scenario.isFailed()` is true.

---

## 5. AI Integration Guidelines (Gemini API Free Tier)
- Only invoke the AI client on **exceptions/failures** (`NoSuchElementException` for self-healing, or test failure in `@After` for root cause analysis). Never call the AI on every UI step.
- Implement exponential backoff / retry logic for `HTTP 429 (Too Many Requests)` responses.
- Keep `ai.enabled=true/false` configurable in properties so tests can run cleanly without an API key in offline/CI environments.

---

## 6. Common Maven Commands
- Run all tests: `mvn clean test`
- Run by tag: `mvn test -Dcucumber.filter.tags="@smoke"`
- Run headless with specific browser: `mvn test -Dbrowser=chrome -Dheadless=true`
- Generate Allure report: `mvn allure:serve`