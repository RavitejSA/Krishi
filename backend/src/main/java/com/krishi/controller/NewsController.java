package com.krishi.controller;

import com.krishi.model.NewsItem;
import com.krishi.service.DataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final DataService dataService;

    public NewsController(DataService dataService) {
        this.dataService = dataService;
    }

    @GetMapping
    public List<NewsItem> getNews(@RequestParam(required = false) String crop) {
        List<NewsItem> news = dataService.getNewsItems();
        if (crop != null && !crop.isEmpty()) {
            news = news.stream().filter(n -> n.getCategory().toLowerCase().contains(crop.toLowerCase())).collect(Collectors.toList());
        }
        return news;
    }
}
