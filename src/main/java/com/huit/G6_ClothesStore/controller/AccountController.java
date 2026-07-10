package com.huit.G6_ClothesStore.controller;

import com.huit.G6_ClothesStore.entity.TaiKhoan;
import com.huit.G6_ClothesStore.entity.Quyen;
import com.huit.G6_ClothesStore.repository.QuyenRepository;
import com.huit.G6_ClothesStore.repository.TaiKhoanRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Controller
@RequestMapping("/Account")
public class AccountController {

    @Autowired
    private TaiKhoanRepository taiKhoanRepo;

    @Autowired
    private JavaMailSender mailSender; // Dùng thư viện Mail của Spring Boot

    private final String UPLOAD_DIR = "src/main/resources/static/Content/Avatar/";
    
    @Autowired
    private QuyenRepository quyenRepo; // Nhớ thêm dòng này ở trên cùng

    // --- HÀM GỬI EMAIL OTP ---
    public void sendOTPEmail(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("apitest114@gmail.com");
        message.setTo(toEmail);
        message.setSubject("Mã xác thực đăng ký (OTP)");
        message.setText("Mã OTP của bạn là: " + code);
        mailSender.send(message);
    }

    // ================== ĐĂNG NHẬP ==================
    @GetMapping("/Login")
    public String login() {
        return "account/login";
    }

    @PostMapping("/Login")
    public String loginPost(@RequestParam("username") String username,
                            @RequestParam("password") String password,
                            HttpSession session, Model model) {
        
        String userTrim = username != null ? username.trim() : "";
        String passTrim = password != null ? password.trim() : "";

        TaiKhoan user = taiKhoanRepo.findAll().stream()
                .filter(t -> t.getTenkh().trim().equals(userTrim) && t.getMatkhau().trim().equals(passTrim))
                .findFirst().orElse(null);

        if (user == null) {
            model.addAttribute("Error", "Sai tên đăng nhập hoặc mật khẩu!");
            return "account/login";
        }

        // Lưu Session
        session.setAttribute("UserID", user.getMatk());
        session.setAttribute("UserName", user.getTenkh());
        session.setAttribute("Role", user.getMaquyen());
        session.setAttribute("Avatar", (user.getAnhdaidien() == null || user.getAnhdaidien().isEmpty()) ? "macdinh.png" : user.getAnhdaidien());

        // Phân quyền Redirect
       if (user.getMaquyen() != null && user.getMaquyen().getMaquyen() == 1) {
    return "redirect:/Admin/DashBoard";
}
        return "redirect:/"; // Về trang chủ
    }

    // ================== ĐĂNG KÝ ==================
    @GetMapping("/Register")
    public String register() {
        return "account/register";
    }

    @PostMapping("/Register")
    public String registerPost(@RequestParam("username") String username,
                               @RequestParam("password") String password,
                               @RequestParam("fullname") String fullname,
                               @RequestParam("email") String email,
                               @RequestParam("phone") String phone,
                               HttpSession session, Model model) {

        if (!checkEmail(email)) {
            model.addAttribute("Error", "Email không hợp lệ!");
            return "account/register";
        }
        if (!checkPhone(phone)) {
            model.addAttribute("Error", "Số điện thoại không hợp lệ!");
            return "account/register";
        }
        if (taiKhoanRepo.findAll().stream().anyMatch(t -> t.getTenkh().trim().equals(username.trim()))) {
            model.addAttribute("Error", "Tên đăng nhập đã tồn tại!");
            return "account/register";
        }
        if (taiKhoanRepo.findAll().stream().anyMatch(t -> t.getEmail() != null && t.getEmail().equals(email))) {
            model.addAttribute("Error", "Email đã được sử dụng!");
            return "account/register";
        }
        if (taiKhoanRepo.findAll().stream().anyMatch(t -> t.getSdt() != null && t.getSdt().equals(phone))) {
            model.addAttribute("Error", "Số điện thoại đã được sử dụng!");
            return "account/register";
        }

        // Tạo OTP 6 số
        Random rd = new Random();
        String otp = String.valueOf(rd.nextInt(900000) + 100000); // Random 100000 -> 999999

        // Lưu tạm vào Session
        session.setAttribute("PendingUsername", username);
        session.setAttribute("PendingPassword", password);
        session.setAttribute("PendingFullName", fullname);
        session.setAttribute("PendingEmail", email);
        session.setAttribute("PendingPhone", phone);
        session.setAttribute("OTP", otp);

        // Gửi Mail
        try {
            sendOTPEmail(email, otp);
        } catch (Exception e) {
            model.addAttribute("Error", "Lỗi gửi mail: " + e.getMessage());
            return "account/register";
        }

        return "redirect:/Account/VerifyOTP";
    }

    // ================== XÁC THỰC OTP ==================
    @GetMapping("/VerifyOTP")
    public String verifyOTP() {
        return "account/verifyOTP";
    }

    @PostMapping("/VerifyOTP")
    public String verifyOTPPost(@RequestParam("otp") String otp, HttpSession session, RedirectAttributes redirectAttrs, Model model) {
        String realOTP = (String) session.getAttribute("OTP");

        if (realOTP == null || !otp.equals(realOTP)) {
            model.addAttribute("Error", "Mã OTP không chính xác!");
            return "account/verifyOTP";
        }

        TaiKhoan tk = new TaiKhoan();
        tk.setTenkh(((String) session.getAttribute("PendingUsername")).trim());
        tk.setMatkhau(((String) session.getAttribute("PendingPassword")).trim());
        tk.setEmail(((String) session.getAttribute("PendingEmail")).trim());
        tk.setSdt(((String) session.getAttribute("PendingPhone")).trim());
        tk.setAnhdaidien("macdinh.png");
        tk.setDiachi("");
        Quyen roleKhachHang = quyenRepo.findById(2).orElse(null); 

        // Nếu tìm thấy thì set vào, không thì set đại cái gì đó hoặc throw lỗi để đừng lưu rác
        if (roleKhachHang != null) {
            tk.setMaquyen(roleKhachHang); 
        } else {
            // Nếu chưa có quyền ID=2 trong DB, mày vào SQL Server tạo thêm 1 dòng Quyen ID=2 đi nhé!
            System.out.println("Cảnh báo: Chưa tìm thấy quyền ID=2 trong Database!");
        }

        taiKhoanRepo.save(tk);

        // Xóa Session tạm
        session.removeAttribute("PendingUsername");
        session.removeAttribute("PendingPassword");
        session.removeAttribute("PendingFullName");
        session.removeAttribute("PendingEmail");
        session.removeAttribute("PendingPhone");
        session.removeAttribute("OTP");

        redirectAttrs.addFlashAttribute("Success", "Đăng ký thành công! Mời đăng nhập.");
        return "redirect:/Account/Login";
    }

    @PostMapping("/ResendOTP")
    public String resendOTP(HttpSession session, RedirectAttributes redirectAttrs) {
        String email = (String) session.getAttribute("PendingEmail");
        if (email == null) {
            redirectAttrs.addFlashAttribute("Error", "Không tìm thấy email để gửi lại OTP.");
            return "redirect:/Account/VerifyOTP";
        }

        String newOtp = String.valueOf(new Random().nextInt(900000) + 100000);
        session.setAttribute("OTP", newOtp);
        sendOTPEmail(email, newOtp);

        redirectAttrs.addFlashAttribute("Success", "Mã OTP mới đã được gửi!");
        return "redirect:/Account/VerifyOTP";
    }

    // ================== HỒ SƠ (PROFILE) ==================
    @GetMapping("/Profile")
    public String profile(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("UserID");
        if (userId == null) return "redirect:/Account/Login";

        TaiKhoan user = taiKhoanRepo.findById(userId).orElse(null);
        model.addAttribute("user", user);
        return "account/profile";
    }

    @PostMapping("/UpdateProfile")
    public String updateProfile(@ModelAttribute("user") TaiKhoan model,
                                @RequestParam(value = "AvatarFile", required = false) MultipartFile avatarFile,
                                HttpSession session, Model view) {
        Integer userId = (Integer) session.getAttribute("UserID");
        if (userId == null) return "redirect:/Account/Login";

        TaiKhoan user = taiKhoanRepo.findById(userId).orElse(null);

        // Check số điện thoại trùng (bỏ qua số của chính mình)
        boolean phoneExists = taiKhoanRepo.findAll().stream()
                .anyMatch(t -> t.getSdt() != null && t.getSdt().equals(model.getSdt()) && t.getMatk() != user.getMatk());
        
        if (phoneExists) {
            view.addAttribute("Error", "Số điện thoại đã được sử dụng!");
            view.addAttribute("user", user);
            return "account/profile";
        }

        // Xử lý Upload Avatar
        if (avatarFile != null && !avatarFile.isEmpty()) {
            if (avatarFile.getSize() > 9 * 1024 * 1024) {
                view.addAttribute("Error", "Ảnh không được vượt quá 9MB!");
                view.addAttribute("user", user);
                return "account/profile";
            }

            String ext = StringUtils.getFilenameExtension(avatarFile.getOriginalFilename()).toLowerCase();
            List<String> allowExt = Arrays.asList("jpg", "jpeg", "png");
            if (!allowExt.contains(ext)) {
                view.addAttribute("Error", "Chỉ cho phép ảnh JPG, PNG!");
                view.addAttribute("user", user);
                return "account/profile";
            }

            try {
                String fileName = "avatar_" + user.getMatk() + "." + ext;
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);

                InputStream inputStream = avatarFile.getInputStream();
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);

                user.setAnhdaidien(fileName);
                session.setAttribute("Avatar", fileName); // Cập nhật lại session Avatar
            } catch (Exception e) {
                view.addAttribute("Error", "Lỗi lưu ảnh!");
            }
        }

        user.setGioitinh(model.getGioitinh());
        user.setNgaysinh(model.getNgaysinh());
        user.setSdt(model.getSdt());
        user.setDiachi(model.getDiachi());

        taiKhoanRepo.save(user);

        view.addAttribute("Message", "Cập nhật thông tin thành công!");
        view.addAttribute("user", user);
        return "account/profile";
    }

    // ================== ĐỔI EMAIL & ĐỔI MẬT KHẨU (Giữ nguyên logic của mày) ==================
    @PostMapping("/RequestChangeEmail")
    public String requestChangeEmail(@RequestParam("newEmail") String newEmail, HttpSession session, RedirectAttributes redirectAttrs) {
        if (!checkEmail(newEmail)) {
            redirectAttrs.addFlashAttribute("ErrorEmail", "Email không hợp lệ!");
            return "redirect:/Account/Profile";
        }

        Integer userId = (Integer) session.getAttribute("UserID");
        TaiKhoan user = taiKhoanRepo.findById(userId).orElse(null);

        if (user.getEmail().trim().equalsIgnoreCase(newEmail.trim())) {
            redirectAttrs.addFlashAttribute("ErrorEmail", "Email mới phải khác email hiện tại!");
            return "redirect:/Account/Profile";
        }

        if (taiKhoanRepo.findAll().stream().anyMatch(t -> t.getEmail() != null && t.getEmail().equals(newEmail) && t.getMatk() != userId)) {
            redirectAttrs.addFlashAttribute("ErrorEmail", "Email đã được sử dụng!");
            return "redirect:/Account/Profile";
        }

        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        session.setAttribute("NewEmail", newEmail);
        session.setAttribute("EmailOTP", otp);
        sendOTPEmail(newEmail, otp);

        redirectAttrs.addFlashAttribute("ShowOTP", true);
        return "redirect:/Account/Profile";
    }

    @PostMapping("/ConfirmChangeEmail")
    public String confirmChangeEmail(@RequestParam("otp") String otp, HttpSession session, RedirectAttributes redirectAttrs) {
        String realOtp = (String) session.getAttribute("EmailOTP");
        if (realOtp == null || !realOtp.equals(otp)) {
            redirectAttrs.addFlashAttribute("ErrorEmail", "OTP không đúng!");
            redirectAttrs.addFlashAttribute("ShowOTP", true);
            return "redirect:/Account/Profile";
        }

        Integer userId = (Integer) session.getAttribute("UserID");
        TaiKhoan user = taiKhoanRepo.findById(userId).orElse(null);
        user.setEmail((String) session.getAttribute("NewEmail"));
        taiKhoanRepo.save(user);

        session.removeAttribute("NewEmail");
        session.removeAttribute("EmailOTP");

        redirectAttrs.addFlashAttribute("Message", "Đổi email thành công!");
        return "redirect:/Account/Profile";
    }

    @PostMapping("/ChangePassword")
    public String changePassword(@RequestParam("currentPass") String currentPass,
                                 @RequestParam("newPass") String newPass,
                                 @RequestParam("confirmPass") String confirmPass,
                                 HttpSession session, RedirectAttributes redirectAttrs) {
        Integer userId = (Integer) session.getAttribute("UserID");
        TaiKhoan user = taiKhoanRepo.findById(userId).orElse(null);

        if (!user.getMatkhau().trim().equals(currentPass.trim())) {
            redirectAttrs.addFlashAttribute("ErrorPass", "Mật khẩu hiện tại không đúng!");
            return "redirect:/Account/Profile";
        }
        if (!newPass.equals(confirmPass)) {
            redirectAttrs.addFlashAttribute("ErrorPass", "Mật khẩu xác nhận không khớp!");
            return "redirect:/Account/Profile";
        }

        user.setMatkhau(newPass.trim());
        taiKhoanRepo.save(user);

        redirectAttrs.addFlashAttribute("MessagePass", "Đổi mật khẩu thành công!");
        return "redirect:/Account/Profile";
    }

    // ================== LOGOUT ==================
    @GetMapping("/Logout")
    public String logout(HttpSession session) {
        session.invalidate(); // Hủy toàn bộ Session hiện tại (Tương đương Clear + Abandon bên C#)
        return "redirect:/";
    }

    // ================== HELPER (Validate) ==================
    private boolean checkEmail(String email) {
        if (email == null || email.trim().isEmpty() || email.contains(" ")) return false;
        int atIndex = email.indexOf('@');
        int dotIndex = email.lastIndexOf('.');
        return (atIndex > 0 && dotIndex > atIndex + 1 && dotIndex < email.length() - 1);
    }

    private boolean checkPhone(String phone) {
        if (phone == null || phone.trim().isEmpty() || phone.length() != 10 || !phone.matches("\\d+")) return false;
        if (!phone.startsWith("0")) return false;
        List<String> validPrefixes = Arrays.asList("03", "05", "07", "08", "09");
        return validPrefixes.contains(phone.substring(0, 2));
    }
}