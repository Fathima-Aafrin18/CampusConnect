package com.campusconnect.CampusConnect.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.campusconnect.CampusConnect.entity.ItemMatch;

public interface ItemMatchRepository extends JpaRepository<ItemMatch, Long> {
    @Query("select distinct m from ItemMatch m where m.lostItem.owner.email = :email or m.foundItem.owner.email = :email order by m.score desc")
    List<ItemMatch> findMine(@Param("email") String email);
    List<ItemMatch> findAllByOrderByScoreDesc();
    java.util.Optional<ItemMatch> findByLostItem_IdAndFoundItem_Id(Long lostId, Long foundId);
    List<ItemMatch> findByLostItem_Id(Long lostId);
    List<ItemMatch> findByFoundItem_Id(Long foundId);
    void deleteByLostItem_Id(Long lostId);
    void deleteByFoundItem_Id(Long foundId);
    long countByLostItem_Id(Long lostId);
    long countByFoundItem_Id(Long foundId);
}
