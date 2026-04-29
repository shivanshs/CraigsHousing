package com.playwright.utils;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;

/**
 * Utility class for common Playwright operations
 */
public class PlaywrightUtils {

    /**
     * Create a new Playwright browser instance
     */
    public static Browser createBrowser(BrowserType.LaunchOptions options) {
        Playwright playwright = Playwright.create();
        return playwright.chromium().launch(options);
    }

    /**
     * Create a new Playwright browser instance with default options (headless)
     */
    public static Browser createBrowser() {
        return createBrowser(new BrowserType.LaunchOptions().setHeadless(true));
    }

    /**
     * Navigate to a URL and wait for page load
     */
    public static void navigateTo(Page page, String url) {
        page.navigate(url);
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    /**
     * Take a screenshot of the current page
     */
    public static void takeScreenshot(Page page, String filename) {
        page.screenshot(new Page.ScreenshotOptions().setPath(java.nio.file.Paths.get("screenshots/" + filename)));
    }

    /**
     * Wait for an element to be visible
     */
    public static void waitForElement(Page page, String selector) {
        page.locator(selector).waitFor(new Locator.WaitForOptions().setTimeout(10000));
    }

    /**
     * Fill a text field
     */
    public static void fillTextField(Page page, String selector, String text) {
        page.locator(selector).fill(text);
    }

    /**
     * Click an element
     */
    public static void clickElement(Page page, String selector) {
        page.locator(selector).click();
    }

    /**
     * Get text content from an element
     */
    public static String getElementText(Page page, String selector) {
        return page.locator(selector).textContent();
    }
}
