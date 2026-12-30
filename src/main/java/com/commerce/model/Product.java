package com.commerce.model;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;
    private double price;
    private int stock;
    private boolean flashSale;

    @Column(length = 500)
    private String tags;

    @Version
    private Long version; // Crucial for Optimistic Locking during flash sales

    public Product() {}

    public Product(String name, String category, double price, int stock, boolean flashSale, String tags) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.flashSale = flashSale;
        this.tags = tags;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public boolean isFlashSale() { return flashSale; }
    public void setFlashSale(boolean flashSale) { this.flashSale = flashSale; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
