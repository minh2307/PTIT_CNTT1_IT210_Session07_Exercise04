package com.example.ss07ex02;

import com.example.ss07ex02.model.Food;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({MaxUploadSizeExceededException.class, MultipartException.class, IllegalStateException.class})
    public String handleUploadException(Exception ex, Model model) {
        model.addAttribute("food", new Food());
        model.addAttribute("imageError", "File vượt quá dung lượng cho phép 2MB hoặc request upload không hợp lệ");
        return "food-add";
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public String handleMissingParam(Exception ex, Model model) {
        model.addAttribute("errorMessage", "Thiếu tham số cần thiết trong request");
        return "food-detail";
    }
}