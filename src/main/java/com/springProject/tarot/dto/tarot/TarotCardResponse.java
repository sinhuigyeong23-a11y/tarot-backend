package com.springProject.tarot.dto.tarot;

import com.springProject.tarot.entity.TarotCard;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
public class TarotCardResponse {
    private final String id;
    private final String name;
    private final String name_kr;
    private final String category;
    private final String subcategory;
    private final List<String> keywords;
    private final String description;
    private final String colorTheme;

    public TarotCardResponse(TarotCard card) {
        this.id = card.getId();
        this.name = card.getNameEn();
        this.name_kr = card.getNameKr();
        this.category = card.getCategory();
        this.subcategory = card.getSubcategory();
        this.keywords = Arrays.asList(card.getKeywords().split(","));
        this.description = card.getDescription();
        this.colorTheme = card.getColorTheme();
    }
}
