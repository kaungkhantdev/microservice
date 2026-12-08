package com.astronity.review;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "reviews")
@Getter
@Setter
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "int")
    private Long productId;

    @Column(columnDefinition = "int")
    private Long userId;

    @Column(length = 100)
    private String title;

    @Column(length = 100)
    private String content;
}
