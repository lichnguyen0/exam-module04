package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.OrderViewDTO;

import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OrderService {

    // Yêu cầu 1 + phân trang
    Page<OrderViewDTO> getAllOrders(int page, int size);

    // Yêu cầu 2 + phân trang
    Page<OrderViewDTO> getOrdersByDateRange(
            LocalDate start,
            LocalDate end,
            int page,
            int size
    );

    // Yêu cầu 3 + phân trang
    Page<OrderViewDTO> getTopOrdersByTotalPrice(
            int limit,
            int page
    );

    // Yêu cầu 5
    Optional<OrderViewDTO> getOrderById(Long id);

    void updateOrder(
            Long maDonHang,
            Long maSanPham,
            LocalDate ngayMua,
            int soLuong
    );

    // phục vụ popup edit
    List<?> getAllCategories();
}
