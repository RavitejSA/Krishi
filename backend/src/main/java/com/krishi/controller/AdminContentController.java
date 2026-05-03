package com.krishi.controller;

import com.krishi.model.AdvisoryItem;
import com.krishi.model.NewsItem;
import com.krishi.service.DataService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/content")
@PreAuthorize("hasRole('ADMIN')")
public class AdminContentController {

    private final DataService dataService;

    public AdminContentController(DataService dataService) {
        this.dataService = dataService;
    }

    @GetMapping("/news")
    public List<NewsItem> getNewsItems() {
        return dataService.getNewsItems();
    }

    @PostMapping("/news")
    public NewsItem addNewsItem(@RequestBody NewsItem newsItem) {
        return dataService.addNewsItem(newsItem);
    }

    @PutMapping("/news/{id}")
    public ResponseEntity<?> updateNewsItem(@PathVariable Long id, @RequestBody NewsItem newsItem) {
        NewsItem updated = dataService.updateNewsItem(id, newsItem);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("News not found");
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/news/{id}")
    public ResponseEntity<String> deleteNewsItem(@PathVariable Long id) {
        boolean deleted = dataService.deleteNewsItem(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("News not found");
        }
        return ResponseEntity.ok("News deleted");
    }

    @GetMapping("/advisory")
    public List<AdvisoryItem> getAdvisoryItems() {
        return dataService.getAdvisoryItems();
    }

    @PostMapping("/advisory")
    public AdvisoryItem addAdvisoryItem(@RequestBody AdvisoryItem advisoryItem) {
        return dataService.addAdvisoryItem(advisoryItem);
    }

    @PutMapping("/advisory/{id}")
    public ResponseEntity<?> updateAdvisoryItem(@PathVariable Long id, @RequestBody AdvisoryItem advisoryItem) {
        AdvisoryItem updated = dataService.updateAdvisoryItem(id, advisoryItem);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Advisory item not found");
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/advisory/{id}")
    public ResponseEntity<String> deleteAdvisoryItem(@PathVariable Long id) {
        boolean deleted = dataService.deleteAdvisoryItem(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Advisory item not found");
        }
        return ResponseEntity.ok("Advisory item deleted");
    }
}
