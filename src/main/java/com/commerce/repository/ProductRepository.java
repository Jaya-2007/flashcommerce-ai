// ProductRepository.java
package com.commerce.repository;

import com.commerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryIgnoreCaseAndPriceLessThanEqual(String category, double maxPrice);
    List<Product> findByPriceLessThanEqual(double maxPrice);
}
