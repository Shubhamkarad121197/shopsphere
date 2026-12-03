package com.shopsphere.shopsphere.specification;

import com.shopsphere.shopsphere.model.Product;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecification {

    public static Specification<Product> hasName(String keyword){
        return ((root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + keyword.toLowerCase()+"%"
                ));
    }

    public static Specification<Product> hasCategory(Integer categoryId){
        return(root,query,criteriaBuilder)->
                criteriaBuilder.equal(
                        root.get("category").get("id"),
                        categoryId
                );
    }

    public static Specification<Product> hasPriceBetween(BigDecimal minPrice,BigDecimal maxPrice){
        return (root,quert,criteriaBuilder)->
                criteriaBuilder.between(
                        root.get("price"),
                        minPrice,
                        maxPrice
                );
    }

    public static Specification<Product> hasMinPrice(BigDecimal minPrice){
        return (root,query,criteriaBuilder)->
            criteriaBuilder.greaterThanOrEqualTo(
                    root.get("price"),
                    minPrice
            );

    }

    public static Specification<Product> hasMaxPrice(BigDecimal maxPrice){
        return(root,query,criteriaBuilder)->
            criteriaBuilder.lessThanOrEqualTo(
                    root.get("price"),
                    maxPrice
            );
        }



    public static Specification<Product> hasStockAvailability(Boolean inStock) {
        return (root, query, criteriaBuilder) -> {

            if (Boolean.TRUE.equals(inStock)) {
                return criteriaBuilder.greaterThan(
                        root.get("stockQuantity"),
                        0
                );
            }

            return criteriaBuilder.equal(
                    root.get("stockQuantity"),
                    0
            );
        };
    }
}

