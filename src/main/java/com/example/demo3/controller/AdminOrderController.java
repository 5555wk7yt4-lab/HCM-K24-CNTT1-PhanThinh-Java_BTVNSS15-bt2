package com.example.demo3.controller;

import com.example.demo3.exception.InvalidOrderException;
import com.example.demo3.exception.OrderAlreadyDeliveredException;
import com.example.demo3.exception.OrderNotFoundException;
import com.example.demo3.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    /**
     * API hủy đơn hàng gian lận
     * POST /api/admin/orders/{orderId}/cancel
     */
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Map<String, String>> cancelFraudulentOrder(@PathVariable Long orderId) {
        try {
            String message = orderService.cancelFraudulentOrder(orderId);
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", message
            ));
        } catch (InvalidOrderException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        } catch (OrderNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        } catch (OrderAlreadyDeliveredException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        }
    }
}
