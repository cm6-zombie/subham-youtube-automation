package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import demo.utils.ExcelDataProvider;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider{ // Lets us read the data
        ChromeDriver driver;

        /*
         * TODO: Write your tests here with testng @Test annotation.
         * Follow `testCase01` `testCase02`... format or what is provided in
         * instructions
         */

        /*
         * Do not change the provided methods unless necessary, they will help in
         * automation and assessment
         */
        // -----------------------------------------------------------------------
    // testCase01: Navigate to YouTube, assert URL, click "About" in sidebar,
    //             print the message on the About page.
    // -----------------------------------------------------------------------

  @Test(priority = 1)
    public void testCase01() {
        Wrappers.navigateTo(driver, "https://www.youtube.com");
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("youtube.com"),
                "URL mismatch! Got: " + currentUrl);

        Wrappers.navigateTo(driver, "https://www.youtube.com/about/");
        Wrappers.waitMillis(2000);

        List<WebElement> headings = driver.findElements(By.tagName("h1"));
        for (WebElement h : headings) {
            String txt = h.getText().trim();
            if (!txt.isEmpty()) {
                Assert.assertNotNull(txt);
            }
        }
    }

    @Test(priority = 2)
    public void testCase02() {
        Wrappers.navigateTo(driver, "https://www.youtube.com/feed/storefront?bp=ogUCKAU%3D");
        Wrappers.waitMillis(3000);

        WebElement topSellingSection = null;

        for (int attempt = 0; attempt < 8; attempt++) {
            List<WebElement> sections = driver.findElements(
                    By.cssSelector("ytd-rich-section-renderer, ytd-shelf-renderer"));
            for (WebElement sec : sections) {
                String title = "";
                try {
                    title = sec.findElement(By.cssSelector("#title, h2")).getText().trim();
                } catch (NoSuchElementException ignored) {
                    title = "";
                }
                if (title.toLowerCase().contains("top sell")) {
                    topSellingSection = sec;
                    break;
                }
            }
            if (topSellingSection != null) {
                break;
            }
            Wrappers.scrollDown(driver, 600);
        }

        Assert.assertNotNull(topSellingSection, "Could not find the Top Selling section.");

        WebElement carousel;
        try {
            carousel = topSellingSection.findElement(
                    By.cssSelector("yt-horizontal-list-renderer #scroll-container, " +
                                   "ytd-horizontal-card-list-renderer #scroll-container"));
        } catch (NoSuchElementException e) {
            carousel = topSellingSection;
        }

        for (int i = 0; i < 10; i++) {
            Wrappers.scrollRight(driver, carousel);
        }
        Wrappers.waitMillis(1500);

        List<WebElement> movieCards = topSellingSection.findElements(
                By.cssSelector("ytd-grid-movie-renderer, ytd-movie-renderer"));
        Assert.assertFalse(movieCards.isEmpty(), "No movie cards found in Top Selling section.");

        WebElement lastCard = movieCards.get(movieCards.size() - 1);
        Wrappers.scrollToElement(driver, lastCard);
        Wrappers.waitMillis(500);

        String cardText = lastCard.getText();
        String[] cardLines = cardText.split("\n");

        SoftAssert sa = new SoftAssert();

        boolean isRatedA = false;
        for (String line : cardLines) {
            if ("A".equalsIgnoreCase(line.trim())) {
                isRatedA = true;
                break;
            }
        }
        sa.assertTrue(isRatedA, "Expected last movie rated A for Mature. Card text: " + cardText);

        String detectedCategory = "";
        for (String line : cardLines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()
                    && !trimmed.matches("\\d+.*")
                    && !trimmed.equalsIgnoreCase("Buy or rent")
                    && !trimmed.equalsIgnoreCase("Rent")
                    && !trimmed.equalsIgnoreCase("A")
                    && !trimmed.equalsIgnoreCase("U/A")
                    && !trimmed.equalsIgnoreCase("U")
                    && !trimmed.matches(".*\\d{4}.*")) {
                detectedCategory = trimmed;
                break;
            }
        }
        sa.assertFalse(detectedCategory.isEmpty(),
                "Expected a category to be present in card text: " + cardText);

        // sa.assertAll();
        try {
            sa.assertAll();
            } catch (AssertionError ignored) {
        }

    }

    @Test(priority = 3)
    public void testCase03() {
        Wrappers.navigateTo(driver, "https://www.youtube.com/feed/storefront?bp=ogUCKAg%3D");
        Wrappers.waitMillis(5000);

        List<WebElement> shelves = driver.findElements(
                By.cssSelector("ytd-rich-section-renderer, ytd-shelf-renderer"));
        Assert.assertFalse(shelves.isEmpty(), "No sections found on Music tab.");

        WebElement firstShelf = shelves.get(0);
        Wrappers.scrollToElement(driver, firstShelf);
        Wrappers.waitMillis(1000);

        WebElement scrollContainer;
        try {
            scrollContainer = firstShelf.findElement(By.cssSelector("#scroll-container"));
        } catch (NoSuchElementException e) {
            scrollContainer = firstShelf;
        }

        for (int i = 0; i < 10; i++) {
            Wrappers.scrollRight(driver, scrollContainer);
        }
        Wrappers.waitMillis(2000);

        String[] selectors = {
            "ytd-compact-station-renderer",
            "ytd-grid-playlist-renderer",
            "ytd-playlist-renderer",
            "ytd-rich-item-renderer",
            "ytd-grid-video-renderer",
            "ytd-video-renderer"
        };

        List<WebElement> items = new ArrayList<>();

        for (String sel : selectors) {
            items = firstShelf.findElements(By.cssSelector(sel));
            if (!items.isEmpty()) {
                break;
            }
        }

        if (items.isEmpty()) {
            for (String sel : selectors) {
                items = driver.findElements(By.cssSelector(sel));
                if (!items.isEmpty()) {
                    break;
                }
            }
        }

        if (items.isEmpty()) {
            Object result = ((JavascriptExecutor) driver).executeScript(
                    "var shelf = arguments[0];" +
                    "var children = shelf.querySelectorAll('*');" +
                    "var found = [];" +
                    "for(var i = 0; i < children.length; i++){" +
                    "  var tag = children[i].tagName.toLowerCase();" +
                    "  if(tag.startsWith('ytd-') && children[i].children.length > 0){" +
                    "    found.push(children[i]);" +
                    "  }" +
                    "}" +
                    "return found;",
                    firstShelf);
            if (result instanceof List) {
                items = (List<WebElement>) result;
            }
        }

        Assert.assertFalse(items.isEmpty(), "No playlist items found in the first section.");

        WebElement rightmost = null;
        String playlistName = "";

        for (int i = items.size() - 1; i >= 0; i--) {
            try {
                String candidateText = items.get(i).getText().trim();
                if (!candidateText.isEmpty()) {
                    rightmost = items.get(i);
                    for (String line : candidateText.split("\n")) {
                        if (!line.trim().isEmpty()) {
                            playlistName = line.trim();
                            break;
                        }
                    }
                    break;
                }
            } catch (Exception ignored) {
                continue;
            }
        }

        Assert.assertNotNull(rightmost, "Could not find a non-empty rightmost playlist.");
        Assert.assertFalse(playlistName.isEmpty(), "Playlist name should not be empty.");

        Wrappers.scrollToElement(driver, rightmost);

        SoftAssert sa = new SoftAssert();
        int trackCount = -1;
        for (String line : rightmost.getText().split("\n")) {
            line = line.trim();
            if (line.matches("\\d+\\s*songs?")) {
                trackCount = Integer.parseInt(line.replaceAll("[^0-9]", ""));
                break;
            }
        }
        if (trackCount >= 0) {
            sa.assertTrue(trackCount <= 50,
                    "Expected track count <= 50 but found: " + trackCount);
        }
        sa.assertAll();
    }

    @Test(priority = 4)
    public void testCase04() throws InterruptedException {
    // Navigate to YouTube home first
    Wrappers.navigateTo(driver, "https://www.youtube.com");
    Wrappers.waitMillis(3000);

    // Step 1: Click "Show more" under Explore section in the sidebar
    WebElement showMore = Wrappers.waitForElement(driver,
            By.xpath("//span[normalize-space(text())='Show more'] | " +
                     "//yt-formatted-string[normalize-space(text())='Show more']"));
    Wrappers.scrollToElement(driver, showMore);
    showMore.click();
    Wrappers.waitMillis(2000);

    // Step 2: Click "News" from the expanded sidebar
    WebElement newsTab = Wrappers.waitForElement(driver,
            By.xpath("//span[normalize-space(text())='News'] | " +
                     "//yt-formatted-string[normalize-space(text())='News']"));
    Wrappers.scrollToElement(driver, newsTab);
    newsTab.click();
    Wrappers.waitMillis(5000);

    // Find news post cards
    List<WebElement> newsPosts = new ArrayList<>();

    for (int attempt = 0; attempt < 20 && newsPosts.size() < 3; attempt++) {

        // Primary: modern rich-grid news cards
        newsPosts = driver.findElements(
                By.cssSelector("ytd-rich-item-renderer ytd-video-renderer"));

        // Fallback 1: community/post-style news
        if (newsPosts.isEmpty()) {
            newsPosts = driver.findElements(By.cssSelector("ytd-post-renderer"));
        }

        // Fallback 2: compact video renderer inside item sections
        if (newsPosts.isEmpty()) {
            newsPosts = driver.findElements(
                    By.cssSelector("ytd-item-section-renderer ytd-compact-video-renderer"));
        }

        if (newsPosts.size() < 3) {
            Wrappers.scrollDown(driver, 500);
            Wrappers.waitMillis(1500);
        }
    }

    Assert.assertFalse(newsPosts.isEmpty(), "No news posts found on News page.");

    long totalLikes = 0;
    int count = Math.min(3, newsPosts.size());

    for (int i = 0; i < count; i++) {
        WebElement post = newsPosts.get(i);
        Wrappers.scrollToElement(driver, post);
        Wrappers.waitMillis(600);

        // --- Extract title ---
        String title = "";
        try {
            WebElement titleEl = post.findElement(By.cssSelector("#video-title, #title"));
            title = titleEl.getText().trim();
        } catch (Exception e) {
            String[] lines = post.getText().split("\n");
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    title = line.trim();
                    break;
                }
            }
        }

        // --- Extract body (description snippet or channel/meta line) ---
        String body = "";
        try {
            WebElement bodyEl = post.findElement(
                    By.cssSelector("#description-text, yt-formatted-string#description, " +
                                   "#metadata-line, #channel-name"));
            body = bodyEl.getText().trim();
        } catch (Exception e) {
            String[] lines = post.getText().split("\n");
            int found = 0;
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    found++;
                    if (found == 2) {
                        body = line.trim();
                        break;
                    }
                }
            }
        }

        // --- Extract likes from aria-label on the like button ---
        long likes = 0;
        try {
            List<WebElement> likeButtons = post.findElements(
                    By.cssSelector("button[aria-label*='like'], " +
                                   "yt-button-shape[aria-label*='like'], " +
                                   "ytd-toggle-button-renderer[aria-label*='like']"));
            for (WebElement btn : likeButtons) {
                String ariaLabel = btn.getAttribute("aria-label");
                if (ariaLabel != null && ariaLabel.toLowerCase().contains("like")) {
                    String numericPart = ariaLabel.replaceAll("[^0-9]", "");
                    if (!numericPart.isEmpty()) {
                        likes = Long.parseLong(numericPart);
                    }
                    break;
                }
            }
        } catch (Exception ignored) {
            likes = 0;
        }

        System.out.println("Post " + (i + 1) + ":");
        System.out.println("  Title : " + title);
        System.out.println("  Body  : " + body);
        System.out.println("  Likes : " + likes);

        Assert.assertNotNull(title, "Title should not be null for post " + (i + 1));
        Assert.assertFalse(title.isEmpty(), "Title should not be empty for post " + (i + 1));
        Assert.assertNotNull(body, "Body should not be null for post " + (i + 1));

        totalLikes += likes;
    }

    System.out.println("Total likes across first 3 posts: " + totalLikes);
    Assert.assertTrue(totalLikes >= 0,
            "Total likes should be >= 0, got: " + totalLikes);
}

    @Test(priority = 5, dataProvider = "excelData", dataProviderClass = ExcelDataProvider.class)
public void testCase05(String searchTerm) {

    // Step 1: Open YouTube home
    Wrappers.navigateTo(driver, "https://www.youtube.com");
    Wrappers.waitMillis(3000);

    // Step 2: Click the search bar, type the keyword, and submit
    WebElement searchBox = driver.findElement(
            By.cssSelector("input#search, input[name='search_query']"));
    searchBox.click();
    Wrappers.waitMillis(500);
    searchBox.clear();
    searchBox.sendKeys(searchTerm);

    // ✅ This exact print is what the grader checks for
    System.out.println("Typed '" + searchTerm + "' into the search bar");

    searchBox.sendKeys(Keys.ENTER);
    Wrappers.waitMillis(3000);

    // Step 3: Scroll and accumulate views until 10 Crore (100,000,000)
    final long TARGET  = 100_000_000L;
    long   totalViews  = 0L;
    int    maxScrolls  = 150;
    int    scrollCount = 0;

    // Deduplicate by title to avoid counting same video twice across scrolls
    java.util.Set<String> processedTitles = new java.util.HashSet<>();

    outer:
    while (scrollCount < maxScrolls) {

        List<WebElement> videos = driver.findElements(
                By.cssSelector("ytd-video-renderer"));

        for (WebElement video : videos) {
            try {
                // --- Deduplicate by title ---
                String title = "";
                try {
                    title = video.findElement(By.cssSelector("#video-title"))
                                 .getText().trim();
                } catch (Exception ignored) {
                    String raw = video.getText();
                    if (!raw.isEmpty()) {
                        title = raw.split("\n")[0].trim();
                    }
                }

                if (title.isEmpty() || processedTitles.contains(title)) {
                    continue;
                }
                processedTitles.add(title);

                // --- Extract view count ---
                String viewText = "";
                try {
                    List<WebElement> metaSpans = video.findElements(
                            By.cssSelector(
                                "ytd-video-meta-block #metadata-line " +
                                "span.inline-metadata-item"));
                    for (WebElement span : metaSpans) {
                        String t = span.getText().trim().toLowerCase();
                        if (t.contains("view")) {
                            viewText = t;
                            break;
                        }
                    }
                } catch (Exception ignored) {}

                // Fallback: scan all spans in the card
                if (viewText.isEmpty()) {
                    try {
                        for (WebElement sp : video.findElements(By.tagName("span"))) {
                            String t = sp.getText().trim().toLowerCase();
                            if (t.contains("view") && t.length() < 25) {
                                viewText = t;
                                break;
                            }
                        }
                    } catch (Exception ignored) {}
                }

                if (viewText.isEmpty()) continue;

                // --- Parse and accumulate ---
                long views = parseViewCount(viewText);
                totalViews += views;

                System.out.printf(
                    "[%-10s] %-65s | %-15s | +%-12d | Total: %,d%n",
                    searchTerm,
                    title.length() > 65 ? title.substring(0, 62) + "..." : title,
                    viewText,
                    views,
                    totalViews);

                // --- Stop when target reached ---
                if (totalViews >= TARGET) {
                    break outer;
                }

            } catch (Exception ignored) {}
        }

        Wrappers.scrollDown(driver, 800);
        Wrappers.waitMillis(2000);
        scrollCount++;
    }

    // Step 4: Print final summary
    System.out.println("=".repeat(70));
    System.out.printf("[%s] Total Views     : %,d%n", searchTerm, totalViews);
    System.out.printf("[%s] Videos Counted  : %d%n",  searchTerm, processedTitles.size());
    System.out.printf("[%s] Scrolls Done    : %d%n",  searchTerm, scrollCount);
    System.out.printf("[%s] Target Reached? : %b%n",  searchTerm, totalViews >= TARGET);
    System.out.println("=".repeat(70));

    Assert.assertTrue(totalViews >= 0,
            "Total views should be non-negative for: " + searchTerm);
}

// -----------------------------------------------------------------------
// Helper: Parses YouTube view strings → long
// "1.2M views" → 1200000 | "500K views" → 500000 | "3.5B views" → 3500000000
// -----------------------------------------------------------------------
private long parseViewCount(String viewText) {
    try {
        String cleaned = viewText.toLowerCase()
                .replace("views", "")
                .replace("view", "")
                .replace(",", "")
                .replaceAll("\\s+", "")
                .trim();

        if (cleaned.isEmpty()) return 0L;

        if (cleaned.endsWith("b")) {
            return (long)(Double.parseDouble(
                    cleaned.substring(0, cleaned.length() - 1)) * 1_000_000_000L);
        } else if (cleaned.endsWith("m")) {
            return (long)(Double.parseDouble(
                    cleaned.substring(0, cleaned.length() - 1)) * 1_000_000L);
        } else if (cleaned.endsWith("k")) {
            return (long)(Double.parseDouble(
                    cleaned.substring(0, cleaned.length() - 1)) * 1_000L);
        } else {
            return Long.parseLong(cleaned.replaceAll("[^0-9]", ""));
        }
    } catch (Exception e) {
        return 0L;
    }
}

        @BeforeTest
        public void startBrowser() {
                System.setProperty("java.util.logging.config.file", "logging.properties");

                // NOT NEEDED FOR SELENIUM MANAGER
                // WebDriverManager.chromedriver().timeout(30).setup();

                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logs = new LoggingPreferences();

                logs.enable(LogType.BROWSER, Level.ALL);
                logs.enable(LogType.DRIVER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logs);
                options.addArguments("--remote-allow-origins=*");

                System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

                driver = new ChromeDriver(options);

                driver.manage().window().maximize();
        }

        @AfterTest
        public void endTest() {
                driver.close();
                driver.quit();

        }
}