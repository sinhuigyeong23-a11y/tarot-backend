package com.springProject.tarot.repository;

import com.springProject.tarot.entity.CardRanking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardRankingRepository extends JpaRepository<CardRanking, String> {
    List<CardRanking> findTop10ByOrderByDrawCountDesc();
}
