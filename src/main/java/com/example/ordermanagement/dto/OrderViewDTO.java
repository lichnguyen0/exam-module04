package com.example.ordermanagement.dto;

import com.example.ordermanagement.model.Order;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderViewDTO {

    private Long maDonHang;
    private String tenSanPham;
    private BigDecimal giaSanPham;
    private String tenLoaiSanPham;
    private LocalDateTime ngayMua;
    private int soLuong;
    private BigDecimal tongTien;

    public static OrderViewDTO fromEntity(Order order) {

        BigDecimal gia = BigDecimal.valueOf(order.getProduct().getGiaSp());
        BigDecimal soLuong = BigDecimal.valueOf(order.getSoLuong());

        return new OrderViewDTO(
                order.getMaDonHang(),
                order.getProduct().getTenSp(),
                gia,
                order.getProduct().getCategory().getTenLoaiSp(),
                order.getNgayMua(),
                order.getSoLuong(),
                gia.multiply(soLuong)
        );
    }
}
