package com.huit.G6_ClothesStore.controller;

import com.huit.G6_ClothesStore.entity.TaiKhoan;
import com.huit.G6_ClothesStore.repository.TaiKhoanRepository;
import com.huit.G6_ClothesStore.repository.QuyenRepository; // Giả sử chú có Repo này để lấy danh sách quyền
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/ClientMn")
public class ClientMnController {

    @Autowired
    private TaiKhoanRepository taiKhoanRepo;

    @Autowired
    private QuyenRepository quyenRepo; // Để đổ dữ liệu vào Dropdown khi Edit

    // 1. DANH SÁCH TÀI KHOẢN
    @GetMapping({"", "/Index"})
    public String index(Model model) {
        List<TaiKhoan> accounts = taiKhoanRepo.findAllByOrderByMaquyenAscTenkhAsc();
        model.addAttribute("accounts", accounts);
        return "ClientMn/Index"; // Đường dẫn file HTML
    }

    // 2. GET: HIỂN THỊ TRANG CHỈNH SỬA
    @GetMapping("/Edit/{id}")
    public String edit(@PathVariable("id") int id, Model model) {
        TaiKhoan tk = taiKhoanRepo.findById(id).orElse(null);
        if (tk == null) return "redirect:/error";
        
        model.addAttribute("tk", tk);
        model.addAttribute("listQuyen", quyenRepo.findAll()); // Gửi danh sách quyền để chọn
        return "ClientMn/Edit";
    }

    // 3. POST: XỬ LÝ CHỈNH SỬA (Chỉ cập nhật quyền)
   @PostMapping("/Edit")
    public String editPost(@RequestParam("matk") int matk, @RequestParam("maquyen") int maquyen) {
        // 1. Tìm tài khoản cần sửa
        TaiKhoan tk = taiKhoanRepo.findById(matk).orElse(null);

        if (tk != null) {
            // 2. Tìm Object Quyền mới từ database dựa trên ID (maquyen) truyền lên
            // Chú em phải dùng quyenRepo để tìm nhé
            com.huit.G6_ClothesStore.entity.Quyen newQuyen = quyenRepo.findById(maquyen).orElse(null);

            if (newQuyen != null) {
                // 3. THAY THẾ toàn bộ Object Quyền (không phải set ID bên trong)
                tk.setMaquyen(newQuyen); 

                // 4. Lưu lại
                taiKhoanRepo.save(tk);
            }
        }
        return "redirect:/ClientMn/Index";
    }

    // 4. GET: XÁC NHẬN XÓA
    @GetMapping("/Delete/{id}")
    public String delete(@PathVariable("id") int id, Model model) {
        TaiKhoan tk = taiKhoanRepo.findById(id).orElse(null);
        if (tk == null) return "redirect:/error";
        
        model.addAttribute("tk", tk);
        return "ClientMn/Delete";
    }

    // 5. POST: XÁC NHẬN XÓA THẬT SỰ
    @PostMapping("/Delete")
    public String deleteConfirmed(@RequestParam("id") int id) {
        if (taiKhoanRepo.existsById(id)) {
            taiKhoanRepo.deleteById(id);
        }
        return "redirect:/ClientMn/Index";
    }
}