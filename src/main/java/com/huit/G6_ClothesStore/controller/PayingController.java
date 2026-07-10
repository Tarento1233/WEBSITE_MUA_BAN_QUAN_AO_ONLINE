package com.huit.G6_ClothesStore.controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.huit.G6_ClothesStore.entity.*;
import com.huit.G6_ClothesStore.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import model.CartItem;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@Controller
@RequestMapping("/Paying")
public class PayingController {

    @Autowired private HoaDonRepository hoaDonRepo;
    @Autowired private CTHoaDonRepository ctHoaDonRepo;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private GiamGiaRepository giamGiaRepo;
    @Autowired private SimpMessagingTemplate messagingTemplate;

    @GetMapping("/Index")
    public String index(
            @RequestParam(value = "ship", defaultValue = "0") BigDecimal ship,
            @RequestParam(value = "gg", defaultValue = "0") int gg,
            @RequestParam(value = "tt", defaultValue = "") String tt,
            HttpSession session, Model model) {

        Integer userID = (Integer) session.getAttribute("UserID");
        if (userID == null) return "redirect:/Account/Login";

        List<CartItem> cart = (List<CartItem>) session.getAttribute("Cart");
        if (cart == null || cart.isEmpty()) return "redirect:/Cart/Index";

        TaiKhoan user = taiKhoanRepo.findById(userID).orElse(null);
        if (user == null) return "redirect:/Account/Login";

        double tienHangDouble = cart.stream().mapToDouble(x -> x.getGia() * x.getSoLuong()).sum();
        BigDecimal tienHang = BigDecimal.valueOf(tienHangDouble);

        GiamGia voucher = null;
        if (gg > 0) voucher = giamGiaRepo.findById(gg).orElse(null);

        int mucGiam = (voucher != null && voucher.getMucgiam() != null) ? voucher.getMucgiam() : 0;
        BigDecimal phanTram = BigDecimal.valueOf(mucGiam).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal tienGiam = tienHang.multiply(phanTram);
        BigDecimal tongTien = tienHang.add(ship).subtract(tienGiam);

        model.addAttribute("Cart", cart);
        model.addAttribute("Ship", ship);
        model.addAttribute("GiamGia", voucher);
        model.addAttribute("TT", tt);
        model.addAttribute("TienHang", tienHang);
        model.addAttribute("TienGiam", tienGiam);
        model.addAttribute("TongTien", tongTien);
        model.addAttribute("TK", user); 
        model.addAttribute("GG", giamGiaRepo.findAll());
        
        session.setAttribute("MaGG", gg);
        session.setAttribute("Ship", ship);

        return "Paying/Index"; 
    }

    // Hàm tạo hóa đơn nội bộ (Không cần @Transactional ở đây nữa)
    public void taoHoaDon(String hinhThucThanhToan, HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("Cart");
        Integer userID = (Integer) session.getAttribute("UserID");
        
        if (cart == null || cart.isEmpty() || userID == null) return;

        TaiKhoan userLog = taiKhoanRepo.findById(userID).orElse(null);
        if (userLog == null) return;

        int magg = session.getAttribute("MaGG") != null ? (int) session.getAttribute("MaGG") : 0;
        BigDecimal ship = session.getAttribute("Ship") != null ? (BigDecimal) session.getAttribute("Ship") : BigDecimal.ZERO;

        double tienHangDouble = cart.stream().mapToDouble(x -> x.getGia() * x.getSoLuong()).sum();
        BigDecimal tienHang = BigDecimal.valueOf(tienHangDouble);
        BigDecimal tienGiam = BigDecimal.ZERO;

        GiamGia ggEntity = null;
        if (magg > 0) {
            ggEntity = giamGiaRepo.findById(magg).orElse(null);
            if (ggEntity != null && ggEntity.getMucgiam() != null) {
                BigDecimal phanTram = BigDecimal.valueOf(ggEntity.getMucgiam()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                tienGiam = tienHang.multiply(phanTram);
            }
        }

        BigDecimal tongTien = tienHang.add(ship).subtract(tienGiam);

        HoaDon hd = new HoaDon();
        hd.setMatk(userLog);
        hd.setMagg(ggEntity);
        hd.setNgaylap(new Date());
        hd.setDiachigiaohang(userLog.getDiachi());
        hd.setTinhtrang("Chờ xác nhận");
        hd.setDathanhtoan("ONLINE".equals(hinhThucThanhToan));
        hd.setTongtien(tongTien);

        hd = hoaDonRepo.save(hd);

        // Lưu CTHoaDon -> Dòng này sẽ tự động gọi TRIGGER trong SQL Server để trừ kho
        for (CartItem item : cart) {
            CTHoaDon ct = new CTHoaDon(hd.getMahd(), item.getMaSP());
            
            // BẮT BUỘC có 2 dòng này để Trigger SQL tìm đúng màu và size mà trừ
            ct.setMam(item.getMaMau());
            ct.setMas(item.getMaSize());
            
            ct.setSoluong(item.getSoLuong());
            ct.setDongia(BigDecimal.valueOf(item.getGia()));
            ctHoaDonRepo.save(ct);
        }

        // Gửi thông báo WebSocket thời gian thực tới Admin
        try {
            String timeStr = new java.text.SimpleDateFormat("HH:mm").format(new Date());
            String jsonPayload = String.format(
                "{\"type\":\"ORDER\",\"message\":\"Đơn hàng mới #%d vừa được đặt bởi %s!\",\"link\":\"/OrdersMn/Index\",\"time\":\"%s\"}",
                hd.getMahd(), userLog.getTenkh(), timeStr
            );
            messagingTemplate.convertAndSend("/topic/admin-notifications", jsonPayload);
        } catch (Exception e) {
            System.err.println(">>> [LỖI WEBSOCKET]: Không thể phát tin nhắn đặt hàng: " + e.getMessage());
        }

        session.removeAttribute("Cart");
        session.removeAttribute("MaGG");
        session.removeAttribute("Ship");
    }

    // Đẩy @Transactional lên các điểm vào để Spring quản lý Rollback chuẩn xác
    @PostMapping("/ThanhToanCOD")
    @Transactional
    public String thanhToanCOD(HttpSession session) {
        taoHoaDon("COD", session);
        return "redirect:/Order/MyOrders";
    }

    @PostMapping("/XacNhanThanhToan")
    @Transactional
    public String xacNhanThanhToan(HttpSession session) {
        taoHoaDon("ONLINE", session);
        return "redirect:/Order/MyOrders";
    }

    @GetMapping("/QRThanhToan")
    @ResponseBody
    public ResponseEntity<byte[]> qrThanhToan(
            @RequestParam("soTien") int soTien, 
            @RequestParam("noiDung") String noiDung) {
        try {
            String bankBin = "970436"; 
            String accountNumber = "1040408564";
            String lengthBankBin = String.format("%02d", bankBin.length());
            String lengthAccNum = String.format("%02d", accountNumber.length());
            String merchantInfo = "0010A000000727" + "01" + lengthBankBin + bankBin + "02" + lengthAccNum + accountNumber;
            String lengthMerchant = String.format("%02d", merchantInfo.length());
            String formattedTien = String.format("%06d", soTien);
            String lengthNoiDung = String.format("%02d", noiDung.length());
            String qrContent = "000201010212" + "38" + lengthMerchant + merchantInfo + "5303704" + "54" + formattedTien + "5802VN" + "62" + lengthNoiDung + noiDung;

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(qrContent, BarcodeFormat.QR_CODE, 200, 200);
            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
            
            return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(pngOutputStream.toByteArray());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}