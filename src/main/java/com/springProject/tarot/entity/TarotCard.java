package com.springProject.tarot.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tarot_card")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TarotCard {

    @Id
    @Column(length = 20)
    private String id;

    @Column(name = "name_en", nullable = false, length = 100)
    private String nameEn;

    @Column(name = "name_kr", nullable = false, length = 100)
    private String nameKr;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false, length = 100)
    private String subcategory;

    @Column(nullable = false, length = 200)
    private String keywords;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "fortune_category", nullable = false, length = 30)
    private String fortuneCategory;

    @Column(name = "color_theme", nullable = false, length = 20)
    private String colorTheme;

    @Builder
    public TarotCard(String id, String nameEn, String nameKr, String category, String subcategory,
                     String keywords, String description, String fortuneCategory, String colorTheme) {
        this.id = id;
        this.nameEn = nameEn;
        this.nameKr = nameKr;
        this.category = category;
        this.subcategory = subcategory;
        this.keywords = keywords;
        this.description = description;
        this.fortuneCategory = fortuneCategory;
        this.colorTheme = colorTheme;
    }
}
