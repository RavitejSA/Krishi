package com.krishi.controller;

import com.krishi.model.AdvisoryItem;
import com.krishi.service.DataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/advisory")
public class AdvisoryController {

    private final DataService dataService;

    public AdvisoryController(DataService dataService) {
        this.dataService = dataService;
    }

    @GetMapping
    public List<AdvisoryItem> getAdvisory() {
        return dataService.getAdvisoryItems();
    }
}
