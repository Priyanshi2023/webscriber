package com.web.controller;

public class ScraperController {
    @Autowired
    ScraperService scraperService;

    @GetMapping("/september2025")
    public String runScraper() throws InterruptedException {
        scraperService.scrapeSeptember2025();
        return "Scraping completed!";
    }
}
