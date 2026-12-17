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

    /**
     * Tạo chi tiết địa điểm với các danh sách hoạt động, từ khóa và ảnh ban đầu rỗng.
     */
    public PlaceDetail() {
        super();

        activities = new ArrayList<>();
        tags = new ArrayList<>();
        images = new ArrayList<>();
    }

    /**
     * Trả về nội dung mô tả.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gán nội dung mô tả.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Trả về nội dung lịch sử địa điểm.
     */
    public String getHistory() {
        return history;
    }

    /**
     * Gán nội dung lịch sử địa điểm.
     */
    public void setHistory(String history) {
        this.history = history;
    }

    /**
     * Trả về thông tin giá trị văn hóa.
     */
    public String getCulturalValue() {
        return culturalValue;
    }

    /**
     * Gán thông tin giá trị văn hóa.
     */
    public void setCulturalValue(String culturalValue) {
        this.culturalValue = culturalValue;
    }

    /**
     * Trả về các điểm nổi bật của địa điểm.
     */
    public String getHighlights() {
        return highlights;
    }

    /**
     * Gán các điểm nổi bật của địa điểm.
     */
    public void setHighlights(String highlights) {
        this.highlights = highlights;
    }

    /**
     * Trả về thông tin kiến trúc.
     */
    public String getArchitecture() {
        return architecture;
    }

    /**
     * Gán thông tin kiến trúc.
     */
    public void setArchitecture(String architecture) {
        this.architecture = architecture;
    }

    /**
     * Trả về thông tin giờ mở cửa.
     */
    public String getOpeningHours() {
        return openingHours;
    }

    /**
     * Gán thông tin giờ mở cửa.
     */
    public void setOpeningHours(String openingHours) {
        this.openingHours = openingHours;
    }

    /**
     * Trả về thông tin giá vé.
     */
    public String getTicketPriceInfo() {
        return ticketPriceInfo;
    }

    /**
     * Gán thông tin giá vé.
     */
    public void setTicketPriceInfo(String ticketPriceInfo) {
        this.ticketPriceInfo = ticketPriceInfo;
    }

    /**
     * Trả về thời lượng tham quan được gợi ý.
     */
    public String getRecommendedDuration() {
        return recommendedDuration;
    }

    /**
     * Gán thời lượng tham quan được gợi ý.
     */
    public void setRecommendedDuration(String recommendedDuration) {
        this.recommendedDuration = recommendedDuration;
    }

    /**
     * Trả về thời điểm tham quan phù hợp.
     */
    public String getBestTimeToVisit() {
        return bestTimeToVisit;
    }

    /**
     * Gán thời điểm tham quan phù hợp.
     */
    public void setBestTimeToVisit(String bestTimeToVisit) {
        this.bestTimeToVisit = bestTimeToVisit;
    }

    /**
     * Trả về hướng dẫn di chuyển.
     */
    public String getTransportation() {
        return transportation;
    }

    /**
     * Gán hướng dẫn di chuyển.
     */
    public void setTransportation(String transportation) {
        this.transportation = transportation;
    }

    /**
     * Trả về các lưu ý khi tham quan.
     */
    public String getVisitTips() {
        return visitTips;
    }

    /**
     * Gán các lưu ý khi tham quan.
     */
    public void setVisitTips(String visitTips) {
        this.visitTips = visitTips;
    }

    /**
     * Trả về đường dẫn website chính thức.
     */
    public String getOfficialWebsite() {
        return officialWebsite;
    }

    /**
     * Gán đường dẫn website chính thức.
     */
    public void setOfficialWebsite(String officialWebsite) {
        this.officialWebsite = officialWebsite;
    }

    /**
     * Trả về số điện thoại liên hệ.
     */
    public String getContactPhone() {
        return contactPhone;
    }

    /**
     * Gán số điện thoại liên hệ.
     */
    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    /**
     * Trả về danh sách hoạt động trải nghiệm.
     */
    public List<String> getActivities() {
        return activities;
    }

    /**
     * Gán danh sách hoạt động trải nghiệm.
     */
    public void setActivities(List<String> activities) {
        this.activities = activities;
    }

    /**
     * Trả về danh sách từ khóa gắn với địa điểm.
     */
    public List<String> getTags() {
        return tags;
    }

    /**
     * Gán danh sách từ khóa gắn với địa điểm.
     */
    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    /**
     * Trả về danh sách ảnh của địa điểm.
     */
    public List<PlaceImage> getImages() {
        return images;
    }

    /**
     * Gán danh sách ảnh của địa điểm.
     */
    public void setImages(List<PlaceImage> images) {
        this.images = images;
    }

    /**
     * Trả về đường dẫn nguồn tham khảo.
     */
    public String getSourceUrl() {
        return sourceUrl;
    }

    /**
     * Gán đường dẫn nguồn tham khảo.
     */
    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    /**
     * Trả về đường dẫn bài viết Wikipedia.
     */
    public String getWikipediaUrl() {
        return wikipediaUrl;
    }

    /**
     * Gán đường dẫn bài viết Wikipedia.
     */
    public void setWikipediaUrl(String wikipediaUrl) {
        this.wikipediaUrl = wikipediaUrl;
    }

    /**
     * Trả về thời điểm cập nhật thông tin gần nhất.
     */
    public String getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    /**
     * Gán thời điểm cập nhật thông tin gần nhất.
     */
    public void setLastUpdatedAt(String lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }

    /**
     * Trả về thời điểm xác minh thông tin.
     */
    public String getVerifiedAt() {
        return verifiedAt;
    }

    /**
     * Gán thời điểm xác minh thông tin.
     */
    public void setVerifiedAt(String verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
}

