package com.example.playwright.core;

import com.microsoft.playwright.*;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class BaseTest {
  protected Playwright playwright;
  protected Browser browser;
  protected BrowserContext context;
  protected Page page;
  protected EnvConfig config;

  @BeforeClass(alwaysRun = true)
  public void setUpClass() {
    config = ConfigLoader.getConfig();
    playwright = Playwright.create();
    browser = PlaywrightFactory.createBrowser(playwright, config);
  }

  @AfterClass(alwaysRun = true)
  public void tearDownClass() {
    if (browser != null) browser.close();
    if (playwright != null) playwright.close();
  }

  @BeforeMethod(alwaysRun = true)
  public void setUpMethod() {
    context = PlaywrightFactory.createContext(browser, config);
    page = context.newPage();
    page.setDefaultTimeout(config.getDefaultTimeoutMs());

    if (config.isTrace()) {
      context.tracing().start(new Tracing.StartOptions()
          .setScreenshots(true)
          .setSnapshots(true)
          .setSources(true));
    }
  }

  @AfterMethod(alwaysRun = true)
  public void tearDownMethod(ITestResult result) {
    boolean failed = result.getStatus() == ITestResult.FAILURE;
    try {
      if (failed) {
        saveArtifacts(result.getMethod().getMethodName());
      }
      if (config.isTrace()) {
        stopAndSaveTrace(result.getMethod().getMethodName(), failed);
      }
    } finally {
      if (context != null) context.close();
    }
  }

  protected void navigateToBaseUrl() {
    String baseUrl = config.getBaseUrl();
    if (baseUrl == null || baseUrl.isBlank()) {
      throw new IllegalStateException("Base URL is not configured in env '" + config.getName() + "'");
    }
    page.navigate(baseUrl);
  }

  private void saveArtifacts(String methodName) {
    try {
      String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now());
      Path screenshotsDir = Paths.get("target", "screenshots");
      Files.createDirectories(screenshotsDir);
      Path screenshotPath = screenshotsDir.resolve(simpleName() + "_" + methodName + "_" + timestamp + ".png");
      page.screenshot(new Page.ScreenshotOptions().setPath(screenshotPath).setFullPage(true));
    } catch (Exception ignored) {
      // intentionally ignored; artifact saving should not break test teardown
    }
  }

  private void stopAndSaveTrace(String methodName, boolean failed) {
    try {
      String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now());
      Path tracesDir = Paths.get("target", "traces");
      Files.createDirectories(tracesDir);
      Path tracePath = tracesDir.resolve(simpleName() + "_" + methodName + "_" + timestamp + ".zip");
      context.tracing().stop(new Tracing.StopOptions().setPath(tracePath));
      if (!failed) {
        // optional: delete trace when test passes to save space
        // Files.deleteIfExists(tracePath);
      }
    } catch (Exception ignored) {
    }
  }

  private String simpleName() {
    return getClass().getSimpleName();
  }
}
