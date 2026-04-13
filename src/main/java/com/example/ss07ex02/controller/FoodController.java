package com.example.ss07ex02.controller;

import com.example.ss07ex02.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Controller
@RequestMapping("/foods")
public class FoodController {

    private static final String UPLOAD_DIR = "C:/RikkeiFood_Temp/";
    private static final List<Food> FOOD_LIST = new ArrayList<>();
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);

    @ModelAttribute("categories")
    public List<String> getCategories() {
        return Arrays.asList("Khai vị", "Món chính", "Đồ uống", "Tráng miệng", "Topping");
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        if (!model.containsAttribute("food")) {
            model.addAttribute("food", new Food());
        }
        return "food-add";
    }

    @PostMapping("/add")
    public String addFood(@ModelAttribute("food") Food food,
                          @RequestParam("image") MultipartFile file,
                          Model model,
                          RedirectAttributes redirectAttributes) {

        boolean hasError = false;

        if (food.getName() == null || food.getName().trim().isEmpty()) {
            model.addAttribute("nameError", "Tên món ăn không được để trống");
            hasError = true;
        }

        if (food.getCategory() == null || food.getCategory().trim().isEmpty()) {
            model.addAttribute("categoryError", "Bạn phải chọn danh mục món ăn");
            hasError = true;
        }

        if (food.getPrice() == null) {
            model.addAttribute("priceError", "Giá tiền không được để trống");
            hasError = true;
        } else if (food.getPrice() < 0) {
            model.addAttribute("priceError", "Giá tiền phải lớn hơn hoặc bằng 0");
            hasError = true;
        }

        if (file == null || file.isEmpty()) {
            model.addAttribute("imageError", "Bạn phải chọn ảnh cho món ăn");
            hasError = true;
        } else {
            String originalFilename = file.getOriginalFilename();
            String safeFileName = originalFilename == null ? "" : Paths.get(originalFilename).getFileName().toString();

            if (!isValidImageExtension(safeFileName)) {
                model.addAttribute("imageError", "File không hợp lệ. Chỉ chấp nhận .jpg, .jpeg, .png");
                hasError = true;
            }

            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                model.addAttribute("imageError", "File tải lên phải là ảnh hợp lệ");
                hasError = true;
            }
        }

        if (hasError) {
            return "food-add";
        }

        File uploadFolder = new File(UPLOAD_DIR);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        String originalFilename = Paths.get(file.getOriginalFilename()).getFileName().toString();
        String uniqueFileName = UUID.randomUUID() + "_" + originalFilename;
        File destinationFile = new File(uploadFolder, uniqueFileName);

        try {
            file.transferTo(destinationFile);
        } catch (IOException e) {
            model.addAttribute("imageError", "Lỗi khi lưu file lên server: " + e.getMessage());
            return "food-add";
        }

        food.setId(ID_GENERATOR.getAndIncrement());
        food.setImageName(uniqueFileName);
        food.setImagePath(destinationFile.getAbsolutePath());

        FOOD_LIST.add(food);

        System.out.println("=== MÓN ĂN VỪA THÊM ===");
        System.out.println(food);
        System.out.println("=== TỔNG SỐ MÓN HIỆN TẠI === " + FOOD_LIST.size());

        redirectAttributes.addFlashAttribute("successMessage", "Thêm món ăn thành công");
        redirectAttributes.addAttribute("id", food.getId());

        return "redirect:/foods/detail";
    }

    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") Integer id, Model model) {
        Food foundFood = findFoodById(id);

        if (foundFood == null) {
            model.addAttribute("errorMessage", "Không tìm thấy món ăn với id = " + id);
            return "food-detail";
        }

        model.addAttribute("food", foundFood);
        return "food-detail";
    }

    private Food findFoodById(Integer id) {
        for (Food food : FOOD_LIST) {
            if (food.getId().equals(id)) {
                return food;
            }
        }
        return null;
    }

    private boolean isValidImageExtension(String fileName) {
        String lower = fileName.toLowerCase();
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png");
    }
}