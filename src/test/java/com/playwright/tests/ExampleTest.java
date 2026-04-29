package com.playwright.tests;

import com.microsoft.playwright.*;
import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExampleTest {
    private Browser browser;
    private Page page;

    @Before
    public void setUp() {
        Playwright playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
    }

    @After
    public void tearDown() {
        page.close();
        browser.close();
    }

    @Test
    public void testNavigateToWebsite() {
        page.navigate("https://example.com");
        String title = page.title();
        assertEquals("Example Domain", title);
    }

    @Test
    public void testFindElement() {
        page.navigate("https://example.com");
        Locator heading = page.locator("h1");
        assertTrue(heading.isVisible());
        assertEquals("Example Domain", heading.textContent());
    }
}
