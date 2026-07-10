package com.huit.G6_ClothesStore.controller;

import model.DashboardDTO;
import com.huit.G6_ClothesStore.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.Date;

@Controller
@RequestMapping("/Admin")
public class AdminController {

    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private HoaDonRepository hoaDonRepo;
    @Autowired private SanPhamRepository sanPhamRepo;
    @Autowired private GiamGiaRepository giamGiaRepo;

    @GetMapping("/DashBoard")
    public String dashBoard(Model model) {
        DashboardDTO dto = new DashboardDTO();

        // 1. Thống kê số lượng
        dto.setSoLuongKhachHang(taiKhoanRepo.countByMaquyen_Maquyen(2));
        dto.setSoLuongDonHang(hoaDonRepo.count());

         // 2. Tính tổng doanh thu (CHỈ TÍNH ĐƠN THÀNH CÔNG - GỌI TỪ REPO)
         // Xóa bỏ đoạn stream().findAll() cũ cho nhẹ máy
        // Trong AdminController.java, hàm dashBoard
            BigDecimal totalRevenue = hoaDonRepo.sumTongTienDaThu();
            dto.setTongDoanhThu(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);

        // 3. Voucher còn hạn
        dto.setSoMaGiamGia(giamGiaRepo.countByNgayktAfter(new Date()));

        // 4. Sản phẩm sắp hết hàng (< 5 và > 0)
        dto.setSanPhamSapHetHang(sanPhamRepo.countBySoluongLessThanAndSoluongGreaterThan(5, 0));
        dto.setListSapHetHang(sanPhamRepo.findTop5BySoluongLessThanAndSoluongGreaterThanOrderBySoluongAsc(5, 0));

        // 5. 5 Đơn hàng mới nhất (Dùng hàm đã viết ở OrdersMn)
        dto.setDonHangMoi(hoaDonRepo.findAllByOrderByNgaylapDesc().stream().limit(5).toList());

        model.addAttribute("data", dto);
        return "Admin/DashBoard";
        
       
    }
}