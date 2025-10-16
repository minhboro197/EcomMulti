package org.example.Service;


import jakarta.persistence.criteria.Predicate;
import org.example.Products;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {
    public static Specification<Products> withFilters(String name, String category, String brand, BigDecimal minPrice, BigDecimal maxPrice){
        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if(StringUtils.hasText(name)){
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%"+name.toLowerCase()+"%"));
            }

            if(StringUtils.hasText(brand)){
                predicates.add(criteriaBuilder.equal(root.get("productBrand"), brand));
            }

            if(StringUtils.hasText(category)){
                predicates.add(criteriaBuilder.equal(root.get("productCategory"), category));
            }

            if(minPrice != null){
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice));
            }

            if(maxPrice != null){
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"),maxPrice));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
