package com.huit.G6_ClothesStore.controller;

import com.huit.G6_ClothesStore.entity.*;
import com.huit.G6_ClothesStore.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/Order")
public class OrderController {

    @Autowired private HoaDonRepository hoaDonRepo;
    @Autowired private CTHoaDonRepository ctHoaDonRepo;
    @Autowired private BinhLuanRepository binhLuanRepo;
    @Autowired private TaiKhoanRepository taiKhoanRepo; 
    @Autowired private SimpMessagingTemplate messagingTemplate; 
    
    // ĐÃ XÓA: SanPhamRepository

    private TaiKhoan getLoggedInUser(HttpSession session) {
        Integer userID = (Integer) session.getAttribute("UserID");
        if (userID == null) return null;
        return taiKhoanRepo.findById(userID).orElse(null);
    }

    @GetMapping("/MyOrders")
    public String myOrders(HttpSession session, Model model) {
        TaiKhoan user = getLoggedInUser(session);
        if (user == null) return "redirect:/Account/Login";

        List<HoaDon> orders = hoaDonRepo.findByMatkOrderByNgaylapDesc(user);
        model.addAttribute("orders", orders); 
        return "Order/MyOrders";
    }

    @GetMapping("/ReviewOrder")
    public String reviewOrder(@RequestParam("mahd") int mahd, HttpSession session, Model model) {
        TaiKhoan user = getLoggedInUser(session);
        if (user == null) return "redirect:/Account/Login";

        HoaDon order = hoaDonRepo.findByMahdAndMatk(mahd, user);
        if (order == null || !"Đã hoàn thành".equals(order.getTinhtrang())) {
            return "redirect:/Order/MyOrders";
        }

        model.addAttribute("MaHD", mahd);
        return "Order/ReviewOrder"; 
    }

    @PostMapping("/ReviewOrder")
    @Transactional
    public String reviewOrderPost(
            @RequestParam("mahd") int mahd, 
            @RequestParam("sosao") int sosao, 
            @RequestParam("mota") String mota,
            HttpSession session, 
            RedirectAttributes redirectAttributes) { 

        TaiKhoan user = getLoggedInUser(session);
        if (user == null) return "redirect:/Account/Login";

        List<CTHoaDon> listCTHD = ctHoaDonRepo.findByMahdCustom(mahd);
        
        List<Integer> listSP = listCTHD.stream()
                .map(ct -> ct.getCTHoaDonPK().getMasp())
                .distinct()
                .collect(Collectors.toList());

        boolean commentSaved = false;
        Integer lastMasp = null;
        for (Integer masp : listSP) {
            boolean exists = binhLuanRepo.existsByBinhLuanPK_MatkAndBinhLuanPK_Masp(user.getMatk(), masp);
            if (!exists) {
                BinhLuan bl = new BinhLuan(user.getMatk(), masp);
                bl.setSosao(sosao);
                bl.setMota(mota);
                bl.setNgay(new Date()); 
                binhLuanRepo.save(bl); 
                commentSaved = true;
                lastMasp = masp;
            }
        }

        if (commentSaved && lastMasp != null) {
            try {
                String timeStr = new java.text.SimpleDateFormat("HH:mm").format(new Date());
                String jsonPayload = String.format(
                    "{\"type\":\"COMMENT\",\"message\":\"Khách hàng %s vừa gửi bình luận đánh giá sản phẩm!\",\"link\":\"/Product/ChiTietSP?masp=%d\",\"time\":\"%s\"}",
                    user.getTenkh(), lastMasp, timeStr
                );
                messagingTemplate.convertAndSend("/topic/admin-notifications", jsonPayload);
            } catch (Exception e) {
                System.err.println(">>> [LỖI WEBSOCKET]: Không thể phát tin nhắn bình luận: " + e.getMessage());
            }
        }

        redirectAttributes.addFlashAttribute("Success", "Đánh giá thành công!");
        return "redirect:/Order/MyOrders";
    }

    @PostMapping("/CancelOrder")
    @Transactional
    public String cancelOrder(@RequestParam("id") int id, HttpSession session) {
        TaiKhoan user = getLoggedInUser(session);
        if (user == null) return "redirect:/Account/Login";

        HoaDon hd = hoaDonRepo.findById(id).orElse(null);
        if (hd != null && hd.getMatk().getMatk().equals(user.getMatk()) && "Chờ xác nhận".equals(hd.getTinhtrang())) {
            
            hd.setTinhtrang("Đã hủy");
            hoaDonRepo.save(hd); 
            // ĐÃ XÓA hàm cộng lại kho, nếu SQL có Trigger hoàn kho thì nó sẽ tự chạy
        }
        return "redirect:/Order/MyOrders";
    }

    @PostMapping("/RequestReturn")
    public String requestReturn(@RequestParam("id") int id, HttpSession session, RedirectAttributes redirectAttributes) {
        TaiKhoan user = getLoggedInUser(session);
        if (user == null) return "redirect:/Account/Login";

        HoaDon order = hoaDonRepo.findById(id).orElse(null);
        if (order != null && order.getMatk().getMatk().equals(user.getMatk()) && "Đã hoàn thành".equals(order.getTinhtrang())) {
            order.setTinhtrang("Chờ đổi trả");
            hoaDonRepo.save(order); 
            redirectAttributes.addFlashAttribute("Success", "Yêu cầu đổi trả đã được gửi!");
        }
        return "redirect:/Order/MyOrders";
    }
}