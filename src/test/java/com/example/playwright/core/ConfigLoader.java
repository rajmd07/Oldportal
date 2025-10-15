package com.example.playwright.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class ConfigLoader {
  private static volatile EnvConfig cachedConfig;

  private ConfigLoader() {}

  public static EnvConfig getConfig() {
    EnvConfig localRef = cachedConfig;
    if (localRef != null) {
      return localRef;
    }
    synchronized (ConfigLoader.class) {
      if (cachedConfig == null) {
        cachedConfig = load();
      }
      return cachedConfig;
    }
  }

  private static EnvConfig load() {
    String env = resolveEnvironment();
    String resourcePath = "environments/" + env + ".json";
    try (InputStream is = resourceAsStream(resourcePath)) {
      if (is == null) {
        throw new IllegalStateException("Missing environment file on classpath: " + resourcePath);
      }
      ObjectMapper mapper = new ObjectMapper();
      EnvConfig config = mapper.readValue(is, EnvConfig.class);
      if (config.getName() == null || config.getName().isBlank()) {
        config.setName(env);
      }
      return config;
    } catch (IOException e) {
      throw new RuntimeException("Failed to load environment config: " + resourcePath, e);
    }
  }

  private static String resolveEnvironment() {
    String fromSysProp = System.getProperty("env");
    if (isValuePresent(fromSysProp)) return fromSysProp;

    String fromEnvVar = System.getenv("ENV");
    if (isValuePresent(fromEnvVar)) return fromEnvVar;

    // Maven profile sets 'env' property; default to 'test'
    return "test";
  }

  private static boolean isValuePresent(String value) {
    return value != null && !value.trim().isEmpty();
  }

  private static InputStream resourceAsStream(String path) throws IOException {
    ClassLoader cl = Thread.currentThread().getContextClassLoader();
    InputStream in = cl.getResourceAsStream(path);
    if (in != null) return in;
    return ConfigLoader.class.getClassLoader().getResourceAsStream(path);
  }
}
