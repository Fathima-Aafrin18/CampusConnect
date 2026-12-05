package com.campusconnect.CampusConnect.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "item_matches", uniqueConstraints = @UniqueConstraint(name = "uk_match_pair", columnNames = {"lost_item_id", "found_item_id"}),
        indexes = @Index(name = "idx_match_score", columnList = "score"))
public class ItemMatch {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "lost_item_id", nullable = false)
    private LostItem lostItem;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "found_item_id", nullable = false)
    private FoundItem foundItem;
    @Column(nullable = false)
    private int score;
    @Column(nullable = false, length = 1000)
    private String matchingReasons;
    @Column(nullable = false, length = 30)
    private String rulesVersion = "v1";
    @Column(nullable = false)
    private Instant calculatedAt;
    @PrePersist void onCreate() { calculatedAt = Instant.now(); }
    @PreUpdate void onUpdate() { calculatedAt = Instant.now(); }
    public Long getId() { return id; }
    public LostItem getLostItem() { return lostItem; }
    public void setLostItem(LostItem lostItem) { this.lostItem = lostItem; }
    public FoundItem getFoundItem() { return foundItem; }
    public void setFoundItem(FoundItem foundItem) { this.foundItem = foundItem; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getMatchingReasons() { return matchingReasons; }
    public void setMatchingReasons(String matchingReasons) { this.matchingReasons = matchingReasons; }
    public String getRulesVersion() { return rulesVersion; }
    public Instant getCalculatedAt() { return calculatedAt; }
}
