package com.huit.G6_ClothesStore.controller;

import com.huit.G6_ClothesStore.entity.GiamGia;
import com.huit.G6_ClothesStore.entity.TaiKhoan; // <-- SỬA TÊN ENTITY TÀI KHOẢN/KHÁCH HÀNG NẾU CẦN
import com.huit.G6_ClothesStore.repository.GiamGiaRepository;
import com.huit.G6_ClothesStore.repository.TaiKhoanRepository; // <-- SỬA TÊN REPOSITORY TÀI KHOẢN NẾU CẦN
import com.huit.G6_ClothesStore.service.SystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/VouchersMn")
public class VouchersMnController {

    @Autowired
    private GiamGiaRepository giamGiaRepo;

    @Autowired
    private SystemService systemService; 

    // NHÉT CHỖ SỐ 1: Gọi Repository chứa thông tin khách hàng ra
    @Autowired
    private TaiKhoanRepository taiKhoanRepo; // <-- SỬA TÊN NẾU CỦA MÀY TÊN LÀ KhachHangRepository

    // 1. DANH SÁCH VOUCHER
    @GetMapping({"", "/Index"})
    public String index(Model model) {
        try {
            systemService.executeDeleteExpiredVouchers();
        } catch (Exception e) {
            System.out.println(">>> [LỖI TỰ ĐỘNG XÓA VOUCHER]: " + e.getMessage());
        }
        model.addAttribute("list", giamGiaRepo.findAllByOrderByNgaybdDesc());
        return "VouchersMn/Index"; 
    }

    // 2. TRANG THÊM MỚI
    @GetMapping("/Create")
    public String create(Model model) {
        model.addAttribute("voucher", new GiamGia());
        return "VouchersMn/Create";
    }

    @PostMapping("/Create")
    public String createPost(@ModelAttribute("voucher") GiamGia voucher, 
                             Model model, 
                             RedirectAttributes ra) {
        if (validateVoucher(voucher, model)) {
            // 1. Lưu voucher vào Database trước
            giamGiaRepo.save(voucher);

            // 2. LÔI TOÀN BỘ KHÁCH HÀNG RA GỬI MAIL
            try {
                // Lấy danh sách toàn bộ khách hàng
                List<TaiKhoan> danhSachKhach = taiKhoanRepo.findAll(); 
                
                // Quất vòng lặp, gửi cho từng người
                for (TaiKhoan kh : danhSachKhach) {
                    // Kiểm tra xem khách có để lại Email không (tránh lỗi văng app)
                    if (kh.getEmail() != null && !kh.getEmail().trim().isEmpty()) {
                        systemService.sendVoucherEmailAsync(kh.getEmail(), "TOSIX_SALE", voucher.getMucgiam());
                    }
                }
            } catch (Exception e) {
                System.out.println(">>> [LỖI]: Không thể lấy danh sách khách hàng để gửi mail: " + e.getMessage());
            }

            ra.addFlashAttribute("success", "Thêm voucher thành công! Đang tự động gửi mail cho toàn bộ khách hàng!");
            return "redirect:/VouchersMn/Index";
        }
        
        return "VouchersMn/Create";
    }

    // 3. TRANG SỬA
    @GetMapping("/Edit/{id}")
    public String edit(@PathVariable("id") int id, Model model) {
        GiamGia gg = giamGiaRepo.findById(id).orElse(null);
        if (gg == null) return "redirect:/VouchersMn/Index";
        model.addAttribute("voucher", gg);
        return "VouchersMn/Edit";
    }

    @PostMapping("/Edit")
    public String editPost(@ModelAttribute("voucher") GiamGia voucher, 
                           Model model, 
                           RedirectAttributes ra) {
        
        Integer magg = voucher.getMagg();
        if (magg == null) return "redirect:/VouchersMn/Index";

        if (validateVoucher(voucher, model)) {
            GiamGia existing = giamGiaRepo.findById(magg).orElse(null);
            if (existing != null) {
                existing.setMucgiam(voucher.getMucgiam());
                existing.setNgaybd(voucher.getNgaybd());
                existing.setNgaykt(voucher.getNgaykt());
                giamGiaRepo.save(existing);
                
                ra.addFlashAttribute("success", "Cập nhật thành công!");
            }
            return "redirect:/VouchersMn/Index";
        }
        return "VouchersMn/Edit";
    }

    // 4. XÓA VOUCHER
    @GetMapping("/Delete/{id}")
    public String delete(@PathVariable("id") int id, RedirectAttributes ra) {
        giamGiaRepo.deleteById(id);
        ra.addFlashAttribute("success", "Xóa voucher thành công!");
        return "redirect:/VouchersMn/Index";
    }

    // LOGIC KIỂM TRA LỖI 
    private boolean validateVoucher(GiamGia model, Model uiModel) {
        if (model.getMucgiam() == null || model.getMucgiam() > 99 || model.getMucgiam() < 1) {
            uiModel.addAttribute("error", "Mức giảm phải từ 1% đến 99%");
            return false;
        }
        
        if (model.getNgaybd() == null || model.getNgaykt() == null) {
            uiModel.addAttribute("error", "Vui lòng nhập đầy đủ ngày bắt đầu và kết thúc");
            return false;
        }

        if (model.getNgaykt().before(model.getNgaybd())) {
            uiModel.addAttribute("error", "Ngày kết thúc phải sau ngày bắt đầu");
            return false;
        }
        
        if (model.getNgaykt().before(new java.util.Date())) {
            uiModel.addAttribute("error", "Ngày kết thúc phải lớn hơn hoặc bằng ngày hiện tại");
            return false;
        }

        return true;
    }
}