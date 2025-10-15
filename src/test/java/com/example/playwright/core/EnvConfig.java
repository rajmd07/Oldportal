package com.example.playwright.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EnvConfig {
  private String name;
  private String baseUrl;
  private String apiUrl;
  private String browser = "chromium"; // chromium, firefox, webkit
  private boolean headless = true;
  private int slowMoMs = 0;
  private int defaultTimeoutMs = 30000;
  private boolean trace = true; // capture tracing during tests
  private String storageState; // optional path to storage state JSON

  public String getName() { return name; }
  public void setName(String name) { this.name = name; }

  public String getBaseUrl() { return baseUrl; }
  public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

  public String getApiUrl() { return apiUrl; }
  public void setApiUrl(String apiUrl) { this.apiUrl = apiUrl; }

  public String getBrowser() { return browser; }
  public void setBrowser(String browser) { this.browser = browser; }

  public boolean isHeadless() { return headless; }
  public void setHeadless(boolean headless) { this.headless = headless; }

  public int getSlowMoMs() { return slowMoMs; }
  public void setSlowMoMs(int slowMoMs) { this.slowMoMs = slowMoMs; }

  public int getDefaultTimeoutMs() { return defaultTimeoutMs; }
  public void setDefaultTimeoutMs(int defaultTimeoutMs) { this.defaultTimeoutMs = defaultTimeoutMs; }

  public boolean isTrace() { return trace; }
  public void setTrace(boolean trace) { this.trace = trace; }

  public String getStorageState() { return storageState; }
  public void setStorageState(String storageState) { this.storageState = storageState; }
}
