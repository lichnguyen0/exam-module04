package com.example.ordermanagement.controller;

import com.example.ordermanagement.dto.OrderViewDTO;
import com.example.ordermanagement.exception.ValidationException;
import com.example.ordermanagement.model.Product;
import com.example.ordermanagement.service.OrderService;
import com.example.ordermanagement.repository.ProductRepository;

import jakarta.validation.constraints.Min;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final ProductRepository productRepository;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    public OrderController(OrderService orderService, ProductRepository productRepository) {
        this.orderService = orderService;
        this.productRepository = productRepository;
    }

    // ====================== HIỂN THỊ TẤT CẢ ĐƠN HÀNG + PHÂN TRANG ======================
    @GetMapping
    public String getAllOrders(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<OrderViewDTO> orderPage = orderService.getAllOrders(page, 5);
        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", orderPage.getTotalPages());
        return "orders";
    }

    // ====================== FILTER THEO KHOẢNG NGÀY + PHÂN TRANG ======================
    @GetMapping("/filter")
    public String filterOrdersByDate(@RequestParam String startDate,
                                     @RequestParam String endDate,
                                     @RequestParam(defaultValue = "0") int page,
                                     Model model) {
        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(startDate, FORMATTER);
            end = LocalDate.parse(endDate, FORMATTER);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Ngày phải có định dạng dd/MM/yyyy");
        }

        Page<OrderViewDTO> orderPage = orderService.getOrdersByDateRange(start, end, page, 5);
        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", orderPage.getTotalPages());
        return "orders";
    }

    // ====================== TOP ĐƠN HÀNG TỔNG TIỀN CAO NHẤT ======================
    @GetMapping("/top")
    public String getTopOrders(@RequestParam @Min(1) int limit,
                               @RequestParam(defaultValue = "0") int page,
                               Model model) {
        Page<OrderViewDTO> orderPage = orderService.getTopOrdersByTotalPrice(limit, page);
        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", orderPage.getTotalPages());
        return "orders";
    }

    // ====================== FORM EDIT ĐƠN HÀNG ======================
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        OrderViewDTO order = orderService.getOrderById(id)
                .orElseThrow(() -> new ValidationException("Không tìm thấy đơn hàng"));

        model.addAttribute("order", order);
        model.addAttribute("categories", orderService.getAllCategories());
        return "order-edit";
    }

    // ====================== UPDATE ĐƠN HÀNG ======================
    @PostMapping("/edit")
    public String updateOrder(@RequestParam Long maDonHang,
                              @RequestParam Long maSanPham,
                              @RequestParam String ngayMua,
                              @RequestParam int soLuong) {
        LocalDate date;
        try {
            date = LocalDate.parse(ngayMua, FORMATTER);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Ngày mua phải có định dạng dd/MM/yyyy");
        }

        orderService.updateOrder(maDonHang, maSanPham, date, soLuong);
        return "redirect:/orders";
    }

    // ====================== AJAX LOAD PRODUCT THEO CATEGORY ======================
    @GetMapping("/products")
    @ResponseBody
    public List<Product> getProductsByCategory(@RequestParam Long categoryId) {
        return productRepository.findByCategory_MaLoaiSp(categoryId);
    }
}
