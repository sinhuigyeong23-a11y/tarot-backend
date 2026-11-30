package com.springProject.tarot.repository;

import com.springProject.tarot.entity.TarotCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TarotCardRepository extends JpaRepository<TarotCard, String> {
    List<TarotCard> findByFortuneCategory(String fortuneCategory);
}
