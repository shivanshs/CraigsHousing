package com.craigslist.tests;

import com.craigslist.pages.HousingPage;
import com.microsoft.playwright.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import static org.junit.Assert.*;

/**
 * CraigsList Housing Sorting Tests
 *
 * This test suite validates the sorting functionality on CraigsList housing page:
 * - Default sort options (price ⬆, price ⬇, newest)
 * - Post-search sort options (includes upcoming, relevant)
 * - Actual price sorting verification
 *
 * Test Design Pattern: Page Object Model (POM)
 * Benefits:
 * - Maintainability: UI changes isolated to one place
 * - Readability: Tests describe business logic, not technical details
 * - Reusability: Page methods can be shared across tests
 * - Scalability: Easy to add new tests and extend functionality
 */
public class HousingPageSortingTest {
    private static final Logger logger = LoggerFactory.getLogger(HousingPageSortingTest.class);

    private Playwright playwright;
    private Browser browser;
    private Page page;
    private HousingPage housingPage;

    @Before
    public void setUp() {
        logger.info("╔════════════════════════════════════════════╗");
        logger.info("║      Initializing Playwright Browser       ║");
        logger.info("╚════════════════════════════════════════════╝");

        playwright = Playwright.create();
        browser = playwright.chromium().launch(
            new BrowserType.LaunchOptions()
                .setHeadless(false)
                .setArgs(Arrays.asList("--disable-blink-features=AutomationControlled"))
        );

        page = browser.newPage();
        housingPage = new HousingPage(page);
        logger.info("Browser initialized successfully");
    }

    @After
    public void tearDown() {
        logger.info("╔════════════════════════════════════════════╗");
        logger.info("║        Closing Playwright Browser          ║");
        logger.info("╚════════════════════════════════════════════╝");

        if (page != null) page.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
        logger.info("Browser closed successfully");
    }

    /**
     * TEST 1: Verify default sort options are available
     * Expected: Default view shows (price ⬆, price ⬇, newest)
     */
    @Test
    public void testDefaultSortOptionsAvailable() {
        logger.info("\nTEST: Verify Default Sort Options Available");
        logger.info("─────────────────────────────────────────────");

        try {
            housingPage.navigateToHousing();
            logger.info("Navigated to housing page successfully");

            String[] sortOptions = housingPage.getDefaultSortOptions();
            logger.info("Available sort options: {}", (Object[]) sortOptions);

            // Assertions
            assertTrue("Sort dropdown should not be empty", sortOptions.length > 0);
            logger.info("Sort options dropdown is populated");

            boolean hasPriceSort = housingPage.verifyDefaultSortOptions();
            assertTrue("Default sort options should include price sorting", hasPriceSort);
            logger.info("Price sorting options are available");

            logger.info("TEST PASSED: Default sort options verified\n");
        } catch (AssertionError e) {
            logger.error("TEST FAILED: {}\n", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("TEST ERROR: {}\n", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * TEST 2: Verify price ascending sort functionality
     * Expected: Listings sorted from lowest to highest price
     */
    @Test
    public void testPriceAscendingSortFunctionality() {
        logger.info("\n TEST: Verify Price Ascending Sort Functionality");
        logger.info("─────────────────────────────────────────────────");

        try {
            housingPage.navigateToHousing();
            logger.info("Navigated to housing page successfully");

            housingPage.selectSortOption("£ → £££");
            logger.info("Selected '£ → £££' sort option (price ascending)");

            int listingCount = housingPage.getListingCount();
            logger.info("Displayed listings: {}", listingCount);

            if (listingCount > 1) {
                boolean isAscending = housingPage.isPricesSortedAscending();
                assertTrue("Prices should be sorted in ascending order", isAscending);
                logger.info("Prices verified to be in ascending order");
            } else {
                logger.warn("Cannot verify sort order: insufficient listings ({})", listingCount);
            }

            logger.info("TEST PASSED: Price ascending sort verified\n");
        } catch (AssertionError e) {
            logger.error("TEST FAILED: {}\n", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("TEST ERROR: {}\n", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * TEST 3: Verify price descending sort functionality
     * Expected: Listings sorted from highest to lowest price
     */
    @Test
    public void testPriceDescendingSortFunctionality() {
        logger.info("\nTEST: Verify Price Descending Sort Functionality");
        logger.info("──────────────────────────────────────────────────");

        try {
            housingPage.navigateToHousing();
            logger.info("Navigated to housing page successfully");

            housingPage.selectSortOption("£££ → £");
            logger.info("Selected '£££ → £' sort option (price descending)");

            int listingCount = housingPage.getListingCount();
            logger.info("Displayed listings: {}", listingCount);

            if (listingCount > 1) {
                boolean isDescending = housingPage.isPricesSortedDescending();
                assertTrue("Prices should be sorted in descending order", isDescending);
                logger.info("Prices verified to be in descending order");
            } else {
                logger.warn("Cannot verify sort order: insufficient listings ({})", listingCount);
            }

            logger.info("TEST PASSED: Price descending sort verified\n");
        } catch (AssertionError e) {
            logger.error("TEST FAILED: {}\n", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("TEST ERROR: {}\n", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * TEST 4: Verify expanded sort options after search
     * Expected: After search, options include (price ⬆, price ⬇, newest, upcoming, relevant)
     */
    @Test
    public void testExpandedSortOptionsAfterSearch() {
        logger.info("\nTEST: Verify Expanded Sort Options After Search");
        logger.info("───────────────────────────────────────────────────");

        try {
            housingPage.navigateToHousing();
            logger.info("Navigated to housing page");

            housingPage.searchHousing("apartment");
            logger.info("Performed search for 'apartment'");

            String[] searchSortOptions = housingPage.getSearchResultsSortOptions();
            logger.info("Available sort options after search: {}", (Object[]) searchSortOptions);

            assertTrue("Search results should have sort options", searchSortOptions.length > 0);
            logger.info("Sort options available in search results");

            boolean hasExpandedOptions = housingPage.verifySearchSortOptionsExpanded();
            assertTrue("Search should provide expanded sort options (price, upcoming, relevant)", 
                       hasExpandedOptions);
            logger.info("Expanded sort options confirmed");

            logger.info("TEST PASSED: Expanded sort options verified\n");
        } catch (AssertionError e) {
            logger.error("TEST FAILED: {}\n", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("TEST ERROR: {}\n", e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
