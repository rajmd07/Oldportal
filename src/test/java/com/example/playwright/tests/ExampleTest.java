package com.example.playwright.tests;

import com.example.playwright.core.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ExampleTest extends BaseTest {
  @Test
  public void canOpenHomePage() {
    navigateToBaseUrl();
    String title = page.title();
    Assert.assertNotNull(title);
  }
}
