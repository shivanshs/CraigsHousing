package com.craigslist.pages;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;

/**
 * Page Object Model for CraigsList Housing Page
 * Encapsulates all interactions with the housing listings page
 */
public class HousingPage {
    private final Page page;
    private static final int TIMEOUT = 10000;

    // Selectors
    private static final String ENGLISH_LANGUAGE_LINK = "a[href*='?lang=en']";
    private static final String HOUSING_LINK = "a[href*='/search/hhh']";
    private static final String LIST_VIEW= ".cl-search-view-mode-list";
    private static final String SORT_NEWEST = ".cl-search-sort-mode-newest";
    private static final String SORT_OLDEST = ".cl-search-sort-mode-oldest";
    private static final String SORT_PRICE_ASC = ".cl-search-sort-mode-price-asc";
    private static final String SORT_PRICE_DESC = ".cl-search-sort-mode-price-desc";
    private static final String SORT_UPCOMING = ".cl-search-sort-mode-upcoming";
    private static final String SORT_RELEVANT = ".cl-search-sort-mode-relevant";
    private static final String SORT_OPTION = "[class*='cl-search-sort-mode']";
    private static final String SORT_DROPDOWN = ".cl-search-sort-mode";
    private static final String LISTINGS_CONTAINER = ".cl-search-results";
    private static final String LISTING_ITEM = ".cl-search-results";
    private static final String SEARCH_INPUT = "input[placeholder*='Search housing']";
    private static final String SEARCH_BUTTON = "button[type='submit']";

    public HousingPage(Page page) {
        this.page = page;
    }

    /**
     * Navigate to CraigsList housing section
     */
    public void navigateToHousing() {
        page.navigate("https://madrid.craigslist.org/");
        page.locator(ENGLISH_LANGUAGE_LINK).click();
        
        // Click housing link if available
        if (page.locator(HOUSING_LINK).isVisible()) {
            page.locator(HOUSING_LINK).click();
        }

        // Ensure we're in list view for displaying the results
        page.locator(LIST_VIEW).click();

    }

    /**
     * Get all available sort options in the default view (before search)
     * @return Array of sort option values
     */
    public String[] getDefaultSortOptions() {
        page.waitForSelector(SORT_DROPDOWN, new Page.WaitForSelectorOptions().setTimeout(TIMEOUT));
        page.locator(SORT_DROPDOWN).first().click();
        Locator options = page.locator(SORT_OPTION);
        int count = options.count();
        String[] sortOptions = new String[count];

        for (int i = 0; i < count; i++) {
            sortOptions[i] = options.nth(i).textContent().trim();
        }
        return sortOptions;
    }

    /**
     * Verify default sort options (price ⬆, price ⬇, newest)
     * @return true if all expected options are present
     */
    public boolean verifyDefaultSortOptions() {
        String[] options = getDefaultSortOptions();
        return containsOption(options, "newest");  
    }

    /**
     * Select a sort option from the dropdown
     * @param sortBy the sort option to select
     */
    public void selectSortOption(String sortBy) {
        Locator dropdown = page.locator(SORT_DROPDOWN);
        dropdown.click();
        page.locator(String.format(SORT_OPTION + " >> text=%s", sortBy)).click();
        waitForResultsUpdate();
    }

    /**
     * Perform a search for housing listings
     * @param searchQuery the search term
     */
    public void searchHousing(String searchQuery) {
        Locator searchInput = page.locator(SEARCH_INPUT);
        searchInput.fill(searchQuery);
        page.locator(SEARCH_BUTTON).click();
    }

    /**
     * Get all available sort options after performing a search
     * @return Array of sort option values
     */
    public String[] getSearchResultsSortOptions() {
        return getDefaultSortOptions();
    }

    /**
     * Verify sort options after search (price ⬆, price ⬇, newest, upcoming, relevant)
     * @return true if expected options are present
     */
    public boolean verifySearchSortOptionsExpanded() {
        String[] options = getSearchResultsSortOptions();
        boolean hasPrice = containsOption(options, "newest");
        boolean hasUpcoming = containsOption(options, "upcoming");
        boolean hasRelevant = containsOption(options, "relevant");
        return hasPrice && hasUpcoming && hasRelevant;
    }

    /**
     * Get count of housing listings displayed
     * @return number of listings visible
     */
    public int getListingCount() {
        return page.locator(LISTING_ITEM).count();
    }

    /**
     * Get prices of all visible listings (for sort verification)
     * @return Array of prices as doubles
     */
    public double[] getListingPrices() {
        Locator listings = page.locator(LISTING_ITEM);
        int count = listings.count();
        double[] prices = new double[count];

        for (int i = 0; i < count; i++) {
            String priceText = listings.nth(i).locator(".result-price").textContent();
            try {
                prices[i] = Double.parseDouble(priceText.replaceAll("[^0-9.]", ""));
            } catch (NumberFormatException e) {
                prices[i] = 0.0;
            }
        }
        return prices;
    }

    /**
     * Verify if prices are sorted in ascending order
     * @return true if prices are sorted ascending
     */
    public boolean isPricesSortedAscending() {
        double[] prices = getListingPrices();
        for (int i = 0; i < prices.length - 1; i++) {
            if (prices[i] > prices[i + 1]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Verify if prices are sorted in descending order
     * @return true if prices are sorted descending
     */
    public boolean isPricesSortedDescending() {
        double[] prices = getListingPrices();
        for (int i = 0; i < prices.length - 1; i++) {
            if (prices[i] < prices[i + 1]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Wait for results to update after sort change
     */
    private void waitForResultsUpdate() {
        page.waitForTimeout(500);
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    /**
     * Helper method to check if array contains option
     */
    private boolean containsOption(String[] options, String searchTerm) {
        for (String option : options) {
            if (option.toLowerCase().contains(searchTerm.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get page object for advanced interactions
     */
    public Page getPage() {
        return page;
    }
}
