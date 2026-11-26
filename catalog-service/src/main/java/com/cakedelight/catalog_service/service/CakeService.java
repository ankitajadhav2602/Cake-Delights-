package com.cakedelight.catalog_service.service;

import com.cakedelight.catalog_service.entity.Cake;
import com.cakedelight.catalog_service.repository.CakeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CakeService {

    private final CakeRepository cakeRepository;

    public CakeService(CakeRepository cakeRepository) {
        this.cakeRepository = cakeRepository;
    }

    @Transactional(readOnly = true)
    public List<Cake> getAllCakes(
            String name,
            String category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean available) {

        if (minPrice != null && minPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot be negative");
        }

        if (maxPrice != null && maxPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Maximum price cannot be negative");
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot exceed maximum price");
        }

        if (name == null || name.isBlank()) {
            name = null;
        } else {
            name = name.trim();
        }

        if (category == null || name.isBlank()) {
            category = null;
        } else {
            category = category.trim();
        }

        return cakeRepository.filterCakes(
                name,
                category,
                minPrice,
                maxPrice,
                available
        );
    }

    @Transactional(readOnly = true)
    public Cake getCakeById(Long id) {
        return cakeRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Cake not found with ID: " + id
                        )
                );
    }

    @Transactional
    public Cake addCake(Cake cake) {
        cake.setId(null);
        return cakeRepository.save(cake);
    }

    @Transactional
    public Cake updateCake(Long id, Cake updatedCake) {

        Cake existingCake = getCakeById(id);

        existingCake.setName(updatedCake.getName());
        existingCake.setDescription(
                updatedCake.getDescription());
        existingCake.setCategory(updatedCake.getCategory());
        existingCake.setPrice(updatedCake.getPrice());
        existingCake.setAvailable(
                updatedCake.getAvailable());
        existingCake.setImageUrl(
                updatedCake.getImageUrl());

        return cakeRepository.save(existingCake);
    }

    @Transactional
    public void deleteCake(Long id) {
        Cake cake = getCakeById(id);
        cakeRepository.delete(cake);
    }
}