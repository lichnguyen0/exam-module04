package com.example.ordermanagement.exception;

import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    // ==========================
    // XỬ LÝ VALIDATION DTO (@Valid)
    // ==========================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public String handleValidationErrors(
            MethodArgumentNotValidException ex,
            Model model
    ) {
        BindingResult bindingResult = ex.getBindingResult();
        Map<String, String> errors = new HashMap<>();

        for (FieldError error : bindingResult.getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        model.addAttribute("errors", errors);
        return "orders"; // quay lại trang danh sách
    }

    // ==========================
    // XỬ LÝ BUSINESS VALIDATION
    // ==========================
    @ExceptionHandler(ValidationException.class)
    public String handleBusinessException(
            ValidationException ex,
            Model model
    ) {
        model.addAttribute("errorMessage", ex.getMessage());
        return "orders";
    }

    // ==========================
    // XỬ LÝ LỖI CHUNG
    // ==========================
    @ExceptionHandler(Exception.class)
    public String handleOtherException(
            Exception ex,
            Model model
    ) {
        model.addAttribute("errorMessage", "Có lỗi hệ thống xảy ra");
        return "orders";
    }
}
