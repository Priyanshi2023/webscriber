package com.web.service;

public class ScraperService {
    @Autowired
    WebDriver driver;

    @Autowired
    DARepository repository;

    private final String baseUrl =
            "https://da.shoalhaven.nsw.gov.au/Pages/XC.Track/SearchApplication.aspx";


    public void scrapeSeptember2025() throws InterruptedException {

        driver.get(baseUrl);

        // STEP 1 — Select date range (1 Sept to 30 Sept 2025)
        driver.findElement(By.id("ctl00_Content_dpFrom_dateInput")).sendKeys("01/09/2025");
        driver.findElement(By.id("ctl00_Content_dpTo_dateInput")).sendKeys("30/09/2025");
        driver.findElement(By.id("ctl00_Content_btnSearch")).click();

        Thread.sleep(2000);

        boolean hasNextPage = true;

        while (hasNextPage) {

            List<WebElement> rows = driver.findElements(By.cssSelector(".resultRow"));

            for (WebElement row : rows) {
                DARecord record = extractRecord(row);
                repository.save(record);
            }

            // STEP 2 — Pagination
            List<WebElement> nextButtons =
                    driver.findElements(By.linkText("Next >"));

            if (nextButtons.size() > 0) {
                nextButtons.get(0).click();
                Thread.sleep(1500);
            } else {
                hasNextPage = false;
            }
        }

        driver.quit();
    }

    private DARecord extractRecord(WebElement row) {
        DARecord da = new DARecord();

        String appNo = row.findElement(By.cssSelector(".colApp")).getText();
        String desc = row.findElement(By.cssSelector(".colDescription")).getText();
        String addr = row.findElement(By.cssSelector(".colAddress")).getText();
        String lodgement = row.findElement(By.cssSelector(".colDate")).getText();

        // CLEANING RULES
        appNo = appNo.trim();
        desc = Jsoup.parse(desc).text();
        addr = addr.replace("\n", " ").trim();

        da.setApplicationNo(appNo);
        da.setDescription(desc);
        da.setAddress(addr);
        da.setLodgementDate(lodgement);

        return da;
}
