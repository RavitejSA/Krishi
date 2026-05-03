package com.krishi.controller;

import com.krishi.model.MarketEntry;
import com.krishi.service.DataService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/market")
public class MarketController {

    private final DataService dataService;

    public MarketController(DataService dataService) {
        this.dataService = dataService;
    }

    @GetMapping("/crops")
    public List<String> getCrops() {
        return dataService.getAvailableCrops();
    }

    @GetMapping("/trends/{crop}")
    public List<MarketEntry> getPriceTrends(@PathVariable String crop) {
        return dataService.getMarketData(crop);
    }

    @GetMapping("/trends/{crop}/summary")
    public ResponseEntity<String> getPriceTrendSummary(@PathVariable String crop) {
        List<MarketEntry> entries = dataService.getMarketData(crop);
        if (entries.isEmpty()) {
            return ResponseEntity.ok("No data available for " + crop);
        }
        double avgModal = entries.stream().mapToDouble(MarketEntry::getModal).average().orElse(0);
        return ResponseEntity.ok("Average modal price for " + crop + ": ₹" + avgModal + " (based on " + entries.size() + " entries)");
    }

    @PostMapping(path = "/csv", consumes = "multipart/form-data")
    public ResponseEntity<String> importCsv(@RequestParam("file") MultipartFile file) {
        try {
            List<MarketEntry> entries = parseCsv(file);
            if (entries.isEmpty()) {
                return ResponseEntity.badRequest().body("No valid rows found in CSV. Use crop, mandi, state, min, max, modal columns.");
            }
            dataService.addMarketEntries(entries);
            return ResponseEntity.ok("Imported " + entries.size() + " rows.");
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to import CSV: " + ex.getMessage());
        }
    }

    private List<MarketEntry> parseCsv(MultipartFile file) throws Exception {
        List<MarketEntry> entries = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return entries;
            }
            String[] headers = headerLine.split(",");
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] values = line.split(",");
                if (values.length < 6) {
                    continue;
                }
                entries.add(new MarketEntry(
                        values[0].trim().toLowerCase(),
                        values[1].trim(),
                        values[2].trim(),
                        parseDoubleOrZero(values[3]),
                        parseDoubleOrZero(values[4]),
                        parseDoubleOrZero(values[5])
                ));
            }
        }
        return entries;
    }

    private double parseDoubleOrZero(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
