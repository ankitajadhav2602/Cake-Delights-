
package com.cakedelight.catalog_service.controller;

import com.cakedelight.catalog_service.entity.Cake;
import com.cakedelight.catalog_service.service.CakeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cakes")
public class CakeController {

    private final CakeService cakeService;

    public CakeController(CakeService cakeService) {
        this.cakeService = cakeService;
    }

    @GetMapping
    public ResponseEntity<List<Cake>> getAllCakes(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean available) {

        List<Cake> cakes = cakeService.getAllCakes(
                name,
                category,
                minPrice,
                maxPrice,
                available
        );

        return ResponseEntity.ok(cakes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cake> getCakeById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                cakeService.getCakeById(id)
        );
    }

    @PostMapping("/add")
    public ResponseEntity<Cake> addCake(
            @Valid @RequestBody Cake cake) {

        Cake savedCake = cakeService.addCake(cake);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedCake);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Cake> updateCake(
            @PathVariable Long id,
            @Valid @RequestBody Cake cake) {

        return ResponseEntity.ok(
                cakeService.updateCake(id, cake)
        );
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteCake(
            @PathVariable Long id) {

        cakeService.deleteCake(id);

        return ResponseEntity.noContent().build();
    }
}
