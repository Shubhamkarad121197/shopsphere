package com.shopsphere.shopsphere.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order,Integer> {
    List<Order> findByUser_Id(Integer user_id);
    Optional<Order> findByIdAndUser_Id(Integer orderId, Integer userId);
}
