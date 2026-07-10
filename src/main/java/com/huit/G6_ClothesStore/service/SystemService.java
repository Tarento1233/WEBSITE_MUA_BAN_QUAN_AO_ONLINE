package com.huit.G6_ClothesStore.service;

import com.huit.G6_ClothesStore.repository.SanPhamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class SystemService {

    @Autowired
    private SanPhamRepository sanPhamRepo;

    @Autowired
    private com.huit.G6_ClothesStore.repository.GiamGiaRepository giamGiaRepo;

    @Autowired
    private com.huit.G6_ClothesStore.repository.HoaDonRepository hoaDonRepo;

    @Autowired
    private JavaMailSender mailSender; // Công cụ gửi mail của Spring Boot

    // 1. Tác vụ lập lịch ngầm (Giữ nguyên)
    @Scheduled(fixedRate = 60000)
    public void autoInventoryReport() {
        long count = sanPhamRepo.count();
        System.out.println(">>> [HE THONG TU DONG]: Dang kiem tra kho... Hien co " + count + " mau san pham.");
    }

    // Tác vụ lập lịch tự động xóa voucher hết hạn mỗi 60 giây
    @Scheduled(fixedRate = 60000)
    @org.springframework.transaction.annotation.Transactional
    public void autoDeleteExpiredVouchers() {
        try {
            executeDeleteExpiredVouchers();
            System.out.println(">>> [HE THONG TU DONG]: Da check va xoa cac voucher het han luc " + new java.util.Date());
        } catch (Exception e) {
            System.err.println(">>> [HE THONG TU DONG] Loi khi xoa voucher: " + e.getMessage());
        }
    }

    // Phương thức xóa thủ công để gọi từ Controller
    @org.springframework.transaction.annotation.Transactional
    public void executeDeleteExpiredVouchers() {
        java.util.Date now = new java.util.Date();
        hoaDonRepo.nullifyExpiredVouchers(now);
        giamGiaRepo.deleteExpiredVouchers(now);
    }

    // 2. KỸ THUẬT ĐA LUỒNG: Gửi Email thật (Mới)
    @Async
    public void sendVoucherEmailAsync(String emailKhachHang, String voucherCode, int mucGiam) {
        try {
            System.out.println(">>> [LUONG RIENG]: Dang tien hanh gui Email cho " + emailKhachHang + "...");

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("email_cua_may@gmail.com"); // Mày nhớ đổi lại thành Gmail thật của mày ở đây nhé
            message.setTo(emailKhachHang);
            message.setSubject("🔥 HOT SALE: ToSix Store tang ban Voucher giam " + mucGiam + "%!");
            message.setText("Chào bạn,\n\n"
                    + "Shop ToSix vừa tung ra Voucher siêu xịn: " + voucherCode + " \n"
                    + "Giảm ngay " + mucGiam + "% cho mọi đơn hàng.\n"
                    + "Số lượng có hạn, nhanh tay ghé shop mua sắm nhé!\n\n"
                    + "Trân trọng,\nToSix Store.");

            // Bấm cò gửi email
            mailSender.send(message);

            System.out.println(">>> [LUONG RIENG]: Da gui Email THANH CONG toi " + emailKhachHang + "!");
        } catch (Exception e) {
            System.err.println(">>> [LOI EMAIL]: Khong the gui mail. Chi tiet: " + e.getMessage());
        }
    }
    
    // KỸ THUẬT ĐA LUỒNG: Gửi Email thông báo cập nhật trạng thái đơn hàng chạy ngầm
    @Async
    public void sendOrderStatusEmailAsync(String emailKhachHang, int maHd, String tinhTrangMoi) {
        try {
            System.out.println(">>> [LUỒNG RIÊNG]: Đang tiến hành gửi Email cập nhật trạng thái đơn #" + maHd + " cho " + emailKhachHang + "...");

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("email_cua_may@gmail.com"); // Nhớ đổi thành email thật của shop ông
            message.setTo(emailKhachHang);
            message.setSubject("📦 CẬP NHẬT TRẠNG THÁI ĐƠN HÀNG #" + maHd + " - ToSix Store");
            message.setText("Chào bạn,\n\n"
                    + "Đơn hàng #" + maHd + " của bạn tại ToSix Store vừa được hệ thống cập nhật sang trạng thái mới:\n"
                    + "👉 Trạng thái hiện tại: " + tinhTrangMoi + "\n\n"
                    + "Nếu có bất kỳ thắc mắc nào, vui lòng liên hệ với shop để được hỗ trợ.\n"
                    + "Cảm ơn bạn đã tin tưởng và mua sắm tại shop!\n\n"
                    + "Trân trọng,\nToSix Store.");

            // Bắn email đi
            mailSender.send(message);

            System.out.println(">>> [LUỒNG RIÊNG]: Đã gửi Email cập nhật đơn hàng THÀNH CÔNG tới " + emailKhachHang + "!");
        } catch (Exception e) {
            System.err.println(">>> [LỖI EMAIL]: Không thể gửi mail thông báo đơn hàng. Chi tiết: " + e.getMessage());
        }
    }
}