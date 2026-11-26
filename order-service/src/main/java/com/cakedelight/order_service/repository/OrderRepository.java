
package com.cakedelight.order_service.repository;

import com.cakedelight.order_service.entity.CakeOrder;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository
        extends JpaRepository<CakeOrder, Long> {
}
