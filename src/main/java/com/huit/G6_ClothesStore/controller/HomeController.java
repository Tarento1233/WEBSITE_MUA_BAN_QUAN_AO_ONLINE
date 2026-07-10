package com.huit.G6_ClothesStore.controller;

import com.huit.G6_ClothesStore.entity.SanPham;
import com.huit.G6_ClothesStore.repository.SanPhamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    @Autowired
    private SanPhamRepository sanPhamRepo;

    // 1. GET: Home/Index
    @GetMapping({"/", "/Home/Index"})
    public String index(Model model) {
        // Lấy tất cả sản phẩm
        List<SanPham> allProducts = sanPhamRepo.findAll();

        // 1. HOT SALE (Bán chạy nhất - Sắp xếp theo số lượng (giả sử số lượng là lượt bán hoặc tồn kho thấp))
        List<SanPham> hotSales = allProducts.stream()
                .sorted(Comparator.comparing(SanPham::getSoluong, Comparator.nullsLast(Comparator.naturalOrder())))
                .limit(10)
                .collect(Collectors.toList());

        // 2. NEW PRODUCTS (Hàng mới về - Sắp xếp theo ngày nhập)
        List<SanPham> newProducts = allProducts.stream()
                .sorted(Comparator.comparing(SanPham::getNgaynhap, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(10)
                .collect(Collectors.toList());

        // 3. SUGGEST PRODUCTS (Gợi ý ngẫu nhiên)
        List<SanPham> suggestProducts = new ArrayList<>(allProducts);
        Collections.shuffle(suggestProducts); // Trộn ngẫu nhiên
        suggestProducts = suggestProducts.stream().limit(10).collect(Collectors.toList());

        // Đẩy 3 list này xuống HTML thay vì 1 list lstSP như cũ
        model.addAttribute("hotSales", hotSales);
        model.addAttribute("newProducts", newProducts);
        model.addAttribute("suggestProducts", suggestProducts);

        return "home/index"; // Trỏ tới file index.html
    }

    // 2. GET: Home/Contact
    @GetMapping("/contact")
    public String contact() {
        return "home/contact"; // Trỏ tới file contact.html
    }

    // 3. POST: Home/Contact
    @PostMapping("/contact")
    public String submitContact(
            @RequestParam("FullName") String fullName,
            @RequestParam("Email") String email,
            @RequestParam("Phone") String phone,
            @RequestParam("Message") String message,
            Model model, RedirectAttributes redirectAttributes) {

        // Kiểm tra Email
        if (!checkEmail(email)) {
            model.addAttribute("error", "Email không đúng định dạng.");
            return "home/contact"; // Nên sửa "contact" thành "home/contact" cho chuẩn
        }

        // Kiểm tra SĐT
        if (!checkPhone(phone)) {
            model.addAttribute("error", "Số điện thoại không đúng định dạng Việt Nam.");
            return "home/contact";
        }

        // Ghi file liên hệ
        try {
            // Lưu ngay tại thư mục gốc của project cho dễ tìm
            Path path = Paths.get("contact_messages.txt"); 
            
            StringBuilder sb = new StringBuilder();
            sb.append("------ LIÊN HỆ MỚI ------\n");
            sb.append("Thời gian: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n");
            sb.append("Họ tên: ").append(fullName).append("\n");
            sb.append("Email: ").append(email).append("\n");
            sb.append("SĐT: ").append(phone).append("\n");
            sb.append("Nội dung: ").append(message).append("\n\n");

            Files.writeString(path, sb.toString(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            
        } catch (IOException e) {
            model.addAttribute("error", "Lỗi lưu file hệ thống!");
            return "home/contact";
        }

        // TempData["Success"] bên C# chuyển sang dùng RedirectAttributes
        redirectAttributes.addFlashAttribute("success", "Gửi liên hệ thành công!");
        return "redirect:/contact"; 
    }

    // --- Các hàm Validate y hệt C# ---
    private boolean checkEmail(String email) {
        if (email == null || email.trim().isEmpty() || email.contains(" ")) return false;
        int atIndex = email.indexOf('@');
        int dotIndex = email.lastIndexOf('.');
        if (atIndex <= 0 || dotIndex <= atIndex + 1 || dotIndex == email.length() - 1) return false;
        return true;
    }

    private boolean checkPhone(String phone) {
        if (phone == null || phone.trim().isEmpty() || phone.length() != 10 || !phone.matches("\\d+")) return false;
        if (!phone.startsWith("0")) return false;
        String prefix = phone.substring(0, 2);
        List<String> validPrefixes = Arrays.asList("03", "05", "07", "08", "09");
        return validPrefixes.contains(prefix);
    }
}