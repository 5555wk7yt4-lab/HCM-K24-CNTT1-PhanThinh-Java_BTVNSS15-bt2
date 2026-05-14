package com.example.demo3.repository;

import com.example.demo3.entity.Order;
import com.example.demo3.entity.OrderStatus;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Hủy đơn hàng gian lận - YÊU CẦU 2 ANNOTATION QUAN TRỌNG:
     * 
     * 1. @Modifying: Báo cho Spring Data JPA biết đây là câu lệnh thay đổi dữ liệu (UPDATE/DELETE/INSERT)
     *    - Nếu thiếu, Spring coi đây là SELECT query và KHÔNG THỰC THI
     * 
     * 2. @Transactional: Đảm bảo thay đổi được commit vào database
     *    - Nếu thiếu, thay đổi sẽ KHÔNG ĐƯỢC LƯU
     * 
     * Tham số clearAutomatically = true: Xóa cache của EntityManager sau khi update
     * để tránh trường hợp đọc dữ liệu cũ từ cache
     */
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Order o SET o.status = 'CANCELLED' WHERE o.id = :orderId")
    int cancelFraudulentOrder(@Param("orderId") Long orderId);
    
    /**
     * Tìm đơn hàng theo ID và trạng thái - dùng để validate edge cases
     */
    @Query("SELECT o FROM Order o WHERE o.id = :orderId")
    Optional<Order> findByIdWithStatus(@Param("orderId") Long orderId);
}
