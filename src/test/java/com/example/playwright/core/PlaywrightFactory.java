package com.example.playwright.core;

import com.microsoft.playwright.*;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class PlaywrightFactory {
  private PlaywrightFactory() {}

  public static Browser createBrowser(Playwright playwright, EnvConfig config) {
    BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
        .setHeadless(config.isHeadless());
    if (config.getSlowMoMs() > 0) {
      options.setSlowMo(config.getSlowMoMs());
    }

    String browserName = config.getBrowser() == null ? "chromium" : config.getBrowser().toLowerCase();
    switch (browserName) {
      case "firefox":
        return playwright.firefox().launch(options);
      case "webkit":
        return playwright.webkit().launch(options);
      case "chromium":
      default:
        return playwright.chromium().launch(options);
    }
  }

  public static BrowserContext createContext(Browser browser, EnvConfig config) {
    Browser.NewContextOptions options = new Browser.NewContextOptions();
    if (config.getStorageState() != null && !config.getStorageState().isBlank()) {
      Path storageStatePath = Paths.get(config.getStorageState());
      options.setStorageStatePath(storageStatePath);
    }
    return browser.newContext(options);
  }
}
