package com.example.demo3.service;

import com.example.demo3.entity.Order;
import com.example.demo3.entity.OrderStatus;
import com.example.demo3.exception.InvalidOrderException;
import com.example.demo3.exception.OrderAlreadyDeliveredException;
import com.example.demo3.exception.OrderNotFoundException;
import com.example.demo3.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;

    /**
     * Hủy đơn hàng gian lận với validation đầy đủ
     * 
     * EDGE CASES XỬ LÝ:
     * 1. orderId <= 0 (số âm hoặc 0): throw InvalidOrderException
     * 2. orderId không tồn tại trong DB: throw OrderNotFoundException  
     * 3. Đơn hàng đã ở trạng thái DELIVERED: throw OrderAlreadyDeliveredException
     * 4. Đơn hàng đã bị CANCELLED: Không làm gì, trả về thông báo
     */
    @Transactional
    public String cancelFraudulentOrder(Long orderId) {
        log.info("Bắt đầu hủy đơn hàng gian lận: orderId={}", orderId);
        
        // EDGE CASE 1: Validate orderId phải là số dương
        if (orderId == null || orderId <= 0) {
            log.error("OrderId không hợp lệ: {}", orderId);
            throw new InvalidOrderException(
                String.format("Mã đơn hàng không hợp lệ: %s. OrderId phải là số nguyên dương.", orderId)
            );
        }
        
        // EDGE CASE 2: Kiểm tra đơn hàng có tồn tại không
        Order order = orderRepository.findByIdWithStatus(orderId)
            .orElseThrow(() -> {
                log.error("Không tìm thấy đơn hàng: orderId={}", orderId);
                return new OrderNotFoundException(
                    String.format("Không tìm thấy đơn hàng với mã: %d", orderId)
                );
            });
        
        // EDGE CASE 3: Không cho phép hủy đơn hàng đã giao thành công
        if (order.getStatus() == OrderStatus.DELIVERED) {
            log.error("Đơn hàng đã được giao, không thể hủy: orderId={}", orderId);
            throw new OrderAlreadyDeliveredException(
                String.format("Đơn hàng #%d đã được giao thành công (trạng thái: DELIVERED). " +
                             "Không thể hủy đơn hàng đã giao. Vui lòng sử dụng chức năng hoàn trả.", orderId)
            );
        }
        
        // EDGE CASE 4: Đơn hàng đã bị hủy trước đó
        if (order.getStatus() == OrderStatus.CANCELLED) {
            log.warn("Đơn hàng đã ở trạng thái CANCELLED: orderId={}", orderId);
            return String.format("Đơn hàng #%d đã được hủy trước đó. Không cần thao tác thêm.", orderId);
        }
        
        // Thực thi hủy đơn hàng
        int updatedRows = orderRepository.cancelFraudulentOrder(orderId);
        
        if (updatedRows > 0) {
            log.info("Đã hủy thành công đơn hàng gian lận: orderId={}, rowsAffected={}", orderId, updatedRows);
            return String.format("Hủy thành công đơn hàng #%d. Trạng thái đã chuyển sang CANCELLED.", orderId);
        } else {
            log.error("Không thể hủy đơn hàng: orderId={}", orderId);
            throw new OrderNotFoundException(
                String.format("Không thể hủy đơn hàng #%d. Vui lòng thử lại.", orderId)
            );
        }
    }
}
