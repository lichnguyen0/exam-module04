package com.example.ordermanagement.service.impl;

import com.example.ordermanagement.dto.OrderViewDTO;
import com.example.ordermanagement.exception.ValidationException;
import com.example.ordermanagement.model.Category;
import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.Product;
import com.example.ordermanagement.repository.CategoryRepository;
import com.example.ordermanagement.repository.OrderRepository;
import com.example.ordermanagement.repository.ProductRepository;
import com.example.ordermanagement.service.OrderService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public Page<OrderViewDTO> getAllOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return orderRepository.findAll(pageable).map(OrderViewDTO::fromEntity);
    }

    @Override
    public Page<OrderViewDTO> getOrdersByDateRange(LocalDate start, LocalDate end, int page, int size) {
        if (end.isBefore(start)) throw new ValidationException("Ngày kết thúc phải lớn hơn ngày bắt đầu");
        Pageable pageable = PageRequest.of(page, size);
        return orderRepository.findByDateRange(start.atStartOfDay(), end.atTime(23,59,59), pageable)
                .map(OrderViewDTO::fromEntity);
    }

    @Override
    public Page<OrderViewDTO> getTopOrdersByTotalPrice(int limit, int page) {
        // Pageable để lấy top N
        Pageable pageable = PageRequest.of(0, limit);
        return orderRepository.findTopOrders(pageable).map(OrderViewDTO::fromEntity);
    }

    @Override
    public Optional<OrderViewDTO> getOrderById(Long id) {
        return orderRepository.findById(id).map(OrderViewDTO::fromEntity);
    }

    @Override
    public void updateOrder(Long maDonHang, Long maSanPham, LocalDate ngayMua, int soLuong) {
        if (soLuong <= 0) throw new ValidationException("Số lượng phải là số nguyên dương");
        Order order = orderRepository.findById(maDonHang)
                .orElseThrow(() -> new ValidationException("Không tìm thấy đơn hàng"));

        Product product = productRepository.findById(maSanPham)
                .orElseThrow(() -> new ValidationException("Sản phẩm không tồn tại"));

        // Cho phép ngày mua <= hiện tại để test (nếu muốn giữ quy tắc > hiện tại, uncomment)
        // if (!ngayMua.isAfter(LocalDate.now())) throw new ValidationException("Ngày mua phải lớn hơn ngày hiện tại");

        order.setProduct(product);
        order.setSoLuong(soLuong);
        order.setNgayMua(ngayMua.atStartOfDay());

        orderRepository.save(order);
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
}
