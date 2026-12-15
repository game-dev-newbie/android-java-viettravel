package com.example.projectviettravel.data.model;


import java.util.ArrayList;
import java.util.List;

public class PlaceDetail extends Place {

    // Introduction
    private String description;
    private String history;
    private String culturalValue;
    private String highlights;
    private String architecture;

    // Visitor Information
    private String openingHours;
    private String ticketPriceInfo;
    private String recommendedDuration;
    private String bestTimeToVisit;
    private String transportation;
    private String visitTips;
    private String officialWebsite;
    private String contactPhone;

    // Additional Content
    private List<String> activities;
    private List<String> tags;
    private List<PlaceImage> images;

    // Source and Metadata
    private String sourceUrl;
    private String wikipediaUrl;
    private String lastUpdatedAt;
    private String verifiedAt;

    public PlaceDetail() {
        super();

        activities = new ArrayList<>();
        tags = new ArrayList<>();
        images = new ArrayList<>();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getHistory() {
        return history;
    }

    public void setHistory(String history) {
        this.history = history;
    }

    public String getCulturalValue() {
        return culturalValue;
    }

    public void setCulturalValue(String culturalValue) {
        this.culturalValue = culturalValue;
    }

    public String getHighlights() {
        return highlights;
    }

    public void setHighlights(String highlights) {
        this.highlights = highlights;
    }

    public String getArchitecture() {
        return architecture;
    }

    public void setArchitecture(String architecture) {
        this.architecture = architecture;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(String openingHours) {
        this.openingHours = openingHours;
    }

    public String getTicketPriceInfo() {
        return ticketPriceInfo;
    }

    public void setTicketPriceInfo(String ticketPriceInfo) {
        this.ticketPriceInfo = ticketPriceInfo;
    }

    public String getRecommendedDuration() {
        return recommendedDuration;
    }

    public void setRecommendedDuration(String recommendedDuration) {
        this.recommendedDuration = recommendedDuration;
    }

    public String getBestTimeToVisit() {
        return bestTimeToVisit;
    }

    public void setBestTimeToVisit(String bestTimeToVisit) {
        this.bestTimeToVisit = bestTimeToVisit;
    }

    public String getTransportation() {
        return transportation;
    }

    public void setTransportation(String transportation) {
        this.transportation = transportation;
    }

    public String getVisitTips() {
        return visitTips;
    }

    public void setVisitTips(String visitTips) {
        this.visitTips = visitTips;
    }

    public String getOfficialWebsite() {
        return officialWebsite;
    }

    public void setOfficialWebsite(String officialWebsite) {
        this.officialWebsite = officialWebsite;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public List<String> getActivities() {
        return activities;
    }

    public void setActivities(List<String> activities) {
        this.activities = activities;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<PlaceImage> getImages() {
        return images;
    }

    public void setImages(List<PlaceImage> images) {
        this.images = images;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public String getWikipediaUrl() {
        return wikipediaUrl;
    }

    public void setWikipediaUrl(String wikipediaUrl) {
        this.wikipediaUrl = wikipediaUrl;
    }

    public String getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(String lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public String getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(String verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
}

