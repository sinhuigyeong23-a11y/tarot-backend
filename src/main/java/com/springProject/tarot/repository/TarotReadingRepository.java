package com.springProject.tarot.repository;

import com.springProject.tarot.entity.TarotReading;
import com.springProject.tarot.enums.FortuneType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TarotReadingRepository extends JpaRepository<TarotReading, Long> {

    @Query("SELECT r.fortuneType, COUNT(r) FROM TarotReading r GROUP BY r.fortuneType ORDER BY COUNT(r) DESC")
    List<Object[]> findFortuneTypeRankings();
}
