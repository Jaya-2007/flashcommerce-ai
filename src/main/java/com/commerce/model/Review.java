package com.commerce.model;

import jakarta.persistence.*;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;
    private String reviewerName;
    private int rating;

    @Column(length = 1000)
    private String comment;

    public Review() {}

    public Review(Long productId, String reviewerName, int rating, String comment) {
        this.productId = productId;
        this.reviewerName = reviewerName;
        this.rating = rating;
        this.comment = comment;
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getReviewerName() { return reviewerName; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
}
