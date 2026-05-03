package com.krishi.service;

import com.krishi.model.AdvisoryItem;
import com.krishi.model.Bid;
import com.krishi.model.MarketEntry;
import com.krishi.model.MarketplaceListing;
import com.krishi.model.NewsItem;
import com.krishi.model.VerificationRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DataService {
    private final Map<String, List<MarketEntry>> marketData = new HashMap<>();
    private final List<MarketplaceListing> listings = new ArrayList<>();
    private final List<AdvisoryItem> advisoryItems = new ArrayList<>();
    private final List<NewsItem> newsItems = new ArrayList<>();
    private final List<VerificationRequest> verificationRequests = new ArrayList<>();

    public DataService() {
        initializeMarketData();
        initializeMarketplace();
        initializeAdvisory();
        initializeNews();
    }

    private void initializeMarketData() {
        marketData.put("wheat", List.of(
                new MarketEntry("wheat", "Karnal", "Haryana", 2380, 2450, 2430),
                new MarketEntry("wheat", "Ludhiana", "Punjab", 2360, 2420, 2390),
                new MarketEntry("wheat", "Agra", "Uttar Pradesh", 2330, 2390, 2365)
        ));
        marketData.put("rice", List.of(
                new MarketEntry("rice", "Nellore", "Andhra Pradesh", 2360, 2440, 2400),
                new MarketEntry("rice", "Kolkata", "West Bengal", 2220, 2310, 2280),
                new MarketEntry("rice", "Bangalore", "Karnataka", 2390, 2500, 2465)
        ));
        marketData.put("tomato", List.of(
                new MarketEntry("tomato", "Mumbai", "Maharashtra", 4600, 5100, 4850),
                new MarketEntry("tomato", "Ahmedabad", "Gujarat", 4300, 4700, 4500),
                new MarketEntry("tomato", "Hyderabad", "Telangana", 4400, 4950, 4680)
        ));
        marketData.put("cotton", List.of(
                new MarketEntry("cotton", "Surat", "Gujarat", 10200, 10800, 10550),
                new MarketEntry("cotton", "Nanded", "Maharashtra", 10100, 10700, 10470),
                new MarketEntry("cotton", "Nagpur", "Maharashtra", 10050, 10650, 10420)
        ));
    }

    private void initializeMarketplace() {
        MarketplaceListing listing1 = new MarketplaceListing("Ravi Kumar", "Wheat", 20, 2450, "Haryana");
        listing1.setId(1L);
        listings.add(listing1);
        MarketplaceListing listing2 = new MarketplaceListing("Priya Sharma", "Tomato", 8, 4900, "Maharashtra");
        listing2.setId(2L);
        listings.add(listing2);
    }

    private void initializeAdvisory() {
        AdvisoryItem a1 = new AdvisoryItem("wheat", "Wheat Advisory", "Monitor rust and aphids. Apply fungicide after sunset and use balanced irrigation.", "Spray Azoxystrobin 25% WG at 500 g/acre with 200 litres of water.", "Use protective gloves and avoid spraying during windy conditions.");
        a1.setId(1L);
        advisoryItems.add(a1);
        AdvisoryItem a2 = new AdvisoryItem("rice", "Rice Advisory", "Check for blast and sheath blight symptoms. Keep fields drained when necessary.", "Apply Tricyclazole 75% WP at 300 g/acre and maintain proper spacing.", "Wear a mask and wash hands after handling pesticides.");
        a2.setId(2L);
        advisoryItems.add(a2);
        AdvisoryItem a3 = new AdvisoryItem("tomato", "Tomato Advisory", "Prevent fruit borer and early blight with timely sprays.", "Use Chlorantraniliprole 18.5% SC at 60 ml/acre plus Azoxystrobin 25% WG at 200 g/acre.", "Avoid harvesting within 7 days of the spray.");
        a3.setId(3L);
        advisoryItems.add(a3);
        AdvisoryItem a4 = new AdvisoryItem("cotton", "Cotton Advisory", "Manage bollworms and aphids with integrated pest control.", "Spray Emamectin benzoate 5% SG at 120 g/acre and monitor regularly.", "Do not mix with alkaline products and store chemicals safely.");
        a4.setId(4L);
        advisoryItems.add(a4);
    }

    private void initializeNews() {
        NewsItem n1 = new NewsItem("Government announces MSP hike for wheat and rice", "New minimum support prices aim to improve farmer incomes this season.", "Policy");
        n1.setId(1L);
        newsItems.add(n1);
        NewsItem n2 = new NewsItem("Monsoon outlook favorable in central India", "Weather agencies predict timely rains, supporting Kharif sowing.", "Weather");
        n2.setId(2L);
        newsItems.add(n2);
        NewsItem n3 = new NewsItem("Training workshops for pesticide safety", "Local extension centers are hosting farmer awareness sessions.", "Advisory");
        n3.setId(3L);
        newsItems.add(n3);
    }

    public List<MarketEntry> getMarketData(String crop) {
        return marketData.getOrDefault(crop.toLowerCase(), new ArrayList<>());
    }

    public List<String> getAvailableCrops() {
        return marketData.keySet().stream().sorted().collect(Collectors.toList());
    }

    public void addMarketEntries(List<MarketEntry> entries) {
        for (MarketEntry entry : entries) {
            String cropKey = entry.getCrop().trim().toLowerCase();
            marketData.computeIfAbsent(cropKey, key -> new ArrayList<>()).add(entry);
        }
    }

    public List<MarketplaceListing> getMarketplaceListings() {
        return listings;
    }

    public void addListing(MarketplaceListing listing) {
        listing.setId((long) (listings.size() + 1));
        listings.add(0, listing);
    }

    public MarketplaceListing getListingById(Long id) {
        return listings.stream().filter(l -> l.getId().equals(id)).findFirst().orElse(null);
    }

    public void addBid(Long listingId, Bid bid) {
        MarketplaceListing listing = getListingById(listingId);
        if (listing != null) {
            bid.setId((long) (listing.getBids().size() + 1));
            listing.getBids().add(bid);
        }
    }

    public void updateBidStatus(Long listingId, Long bidId, String status) {
        MarketplaceListing listing = getListingById(listingId);
        if (listing != null) {
            listing.getBids().stream().filter(b -> b.getId().equals(bidId)).findFirst().ifPresent(b -> b.setStatus(status));
        }
    }

    public List<AdvisoryItem> getAdvisoryItems() {
        return advisoryItems;
    }

    public List<NewsItem> getNewsItems() {
        return newsItems;
    }

    public AdvisoryItem addAdvisoryItem(AdvisoryItem item) {
        Long nextId = advisoryItems.stream()
                .map(AdvisoryItem::getId)
                .filter(id -> id != null)
                .max(Long::compareTo)
                .orElse(0L) + 1L;
        item.setId(nextId);
        advisoryItems.add(0, item);
        return item;
    }

    public AdvisoryItem updateAdvisoryItem(Long id, AdvisoryItem update) {
        for (int i = 0; i < advisoryItems.size(); i++) {
            AdvisoryItem item = advisoryItems.get(i);
            if (id.equals(item.getId())) {
                item.setCrop(update.getCrop());
                item.setTitle(update.getTitle());
                item.setDescription(update.getDescription());
                item.setRecommendation(update.getRecommendation());
                item.setSafety(update.getSafety());
                advisoryItems.set(i, item);
                return item;
            }
        }
        return null;
    }

    public boolean deleteAdvisoryItem(Long id) {
        return advisoryItems.removeIf(item -> id.equals(item.getId()));
    }

    public NewsItem addNewsItem(NewsItem item) {
        Long nextId = newsItems.stream()
                .map(NewsItem::getId)
                .filter(id -> id != null)
                .max(Long::compareTo)
                .orElse(0L) + 1L;
        item.setId(nextId);
        newsItems.add(0, item);
        return item;
    }

    public NewsItem updateNewsItem(Long id, NewsItem update) {
        for (int i = 0; i < newsItems.size(); i++) {
            NewsItem item = newsItems.get(i);
            if (id.equals(item.getId())) {
                item.setTitle(update.getTitle());
                item.setSummary(update.getSummary());
                item.setCategory(update.getCategory());
                newsItems.set(i, item);
                return item;
            }
        }
        return null;
    }

    public boolean deleteNewsItem(Long id) {
        return newsItems.removeIf(item -> id.equals(item.getId()));
    }

    public void addVerificationRequest(VerificationRequest request) {
        verificationRequests.add(request);
    }
}
