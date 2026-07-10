package com.huit.G6_ClothesStore.controller;

import com.huit.G6_ClothesStore.entity.HoaDon;
import com.huit.G6_ClothesStore.repository.HoaDonRepository;
import com.huit.G6_ClothesStore.service.SystemService; // Import Service xử lý ngầm
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.io.IOException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;

@Controller
@RequestMapping("/OrdersMn")
public class OrdersMnController {

    @Autowired 
    private HoaDonRepository hoaDonRepo;

    // Bổ sung SystemService để gọi luồng gửi mail ngầm
    @Autowired
    private SystemService systemService;

    // Gác cổng Admin (Đang mở cửa cho ông dễ test)
    private boolean isAdmin(HttpSession session) {
        return true; 
    }

    // 1. Xem danh sách đơn hàng
    @GetMapping({"", "/Index"})
    public String index(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/Account/Login";

        List<HoaDon> orders = hoaDonRepo.findAllByOrderByNgaylapDesc();
        model.addAttribute("orders", orders);
        return "OrdersMn/Index"; 
    }

    // 2. Cập nhật trạng thái (SQL Trigger 't_hoan_kho_khi_huy_don' tự chạy nếu status thành 'Đã hủy')
    @PostMapping("/UpdateStatus")
    @Transactional
    public String updateStatus(@RequestParam("id") int id, @RequestParam("nextStatus") String nextStatus, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/Account/Login";

        HoaDon order = hoaDonRepo.findById(id).orElse(null);
        if (order != null) {
            order.setTinhtrang(nextStatus);
            hoaDonRepo.save(order); // Spring lưu xuống DB -> SQL Trigger tự cộng lại kho nếu là 'Đã hủy'
            
            // GỌI ĐA LUỒNG GỬI EMAIL THÔNG BÁO CHO KHÁCH HÀNG CHẠY NGẦM
            if (order.getMatk() != null && order.getMatk().getEmail() != null && !order.getMatk().getEmail().trim().isEmpty()) {
                systemService.sendOrderStatusEmailAsync(order.getMatk().getEmail(), order.getMahd(), nextStatus);
            }
        }
        return "redirect:/OrdersMn/Index";
    }

    // 3. Nút Hủy đơn nhanh (Dành cho Admin)
    @PostMapping("/Cancel")
    @Transactional
    public String cancel(@RequestParam("id") int id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/Account/Login";

        HoaDon hd = hoaDonRepo.findById(id).orElse(null);
        if (hd != null && "Chờ xác nhận".equals(hd.getTinhtrang())) {
            hd.setTinhtrang("Đã hủy");
            hoaDonRepo.save(hd); // Lưu xong SQL tự cộng hàng trả lại kho
            
            // GỌI ĐA LUỒNG GỬI EMAIL THÔNG BÁO HỦY ĐƠN
            if (hd.getMatk() != null && hd.getMatk().getEmail() != null && !hd.getMatk().getEmail().trim().isEmpty()) {
                systemService.sendOrderStatusEmailAsync(hd.getMatk().getEmail(), hd.getMahd(), "Đã hủy");
            }
        }
        return "redirect:/OrdersMn/Index";
    }

    // 4. Xác nhận tiền (COD hoặc QR thủ công)
    @PostMapping("/XacNhanThanhToan")
    public String xacNhanThanhToan(@RequestParam("id") int id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/Account/Login";

        HoaDon hd = hoaDonRepo.findById(id).orElse(null);
        if (hd != null && !"Đã hủy".equals(hd.getTinhtrang())) {
            hd.setDathanhtoan(true);
            hoaDonRepo.save(hd);
        }
        return "redirect:/OrdersMn/Index";
    }

    // 5. Xuất báo cáo Excel theo khoảng ngày
    @GetMapping("/ExportExcel")
    public void exportExcel(
            @RequestParam("startDate") @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam("endDate") @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate,
            HttpSession session,
            HttpServletResponse response) throws IOException {

        // Gác cổng kiểm tra quyền admin
        if (!isAdmin(session)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Không có quyền truy cập");
            return;
        }

        // Đưa thời gian startDate về 00:00:00.000
        Calendar calStart = Calendar.getInstance();
        calStart.setTime(startDate);
        calStart.set(Calendar.HOUR_OF_DAY, 0);
        calStart.set(Calendar.MINUTE, 0);
        calStart.set(Calendar.SECOND, 0);
        calStart.set(Calendar.MILLISECOND, 0);
        Date start = calStart.getTime();

        // Đưa thời gian endDate về 23:59:59.999
        Calendar calEnd = Calendar.getInstance();
        calEnd.setTime(endDate);
        calEnd.set(Calendar.HOUR_OF_DAY, 23);
        calEnd.set(Calendar.MINUTE, 59);
        calEnd.set(Calendar.SECOND, 59);
        calEnd.set(Calendar.MILLISECOND, 999);
        Date end = calEnd.getTime();

        // Lấy danh sách hóa đơn nằm trong khoảng ngày
        List<HoaDon> orders = hoaDonRepo.findByNgaylapBetweenOrderByNgaylapDesc(start, end);

        // Tạo Excel Workbook bằng Apache POI
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Báo cáo đơn hàng");

            // Style tiêu đề lớn
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("BÁO CÁO ĐƠN HÀNG ĐÃ BÁN");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            // Style dòng mô tả khoảng ngày
            SimpleDateFormat sdfDateOnly = new SimpleDateFormat("dd/MM/yyyy");
            Row descRow = sheet.createRow(1);
            Cell descCell = descRow.createCell(0);
            descCell.setCellValue("Từ ngày: " + sdfDateOnly.format(start) + " - Đến ngày: " + sdfDateOnly.format(end));
            Font descFont = workbook.createFont();
            descFont.setItalic(true);
            CellStyle descStyle = workbook.createCellStyle();
            descStyle.setFont(descFont);
            descCell.setCellStyle(descStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 7));

            // Tạo hàng trống
            sheet.createRow(2);

            // Font & Style cho Header của bảng
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerFont.setFontHeightInPoints((short) 12);

            CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(headerFont);
            headerCellStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerCellStyle.setAlignment(HorizontalAlignment.CENTER);
            headerCellStyle.setBorderBottom(BorderStyle.THIN);
            headerCellStyle.setBorderTop(BorderStyle.THIN);
            headerCellStyle.setBorderLeft(BorderStyle.THIN);
            headerCellStyle.setBorderRight(BorderStyle.THIN);

            // Các cột Header
            String[] columns = {"STT", "Mã đơn hàng", "Khách hàng", "Ngày đặt", "Giảm giá", "Tổng tiền", "Trạng thái", "Thanh toán"};
            Row headerRow = sheet.createRow(3);
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerCellStyle);
            }

            // CellStyle cơ bản cho dữ liệu
            CellStyle dataCellStyle = workbook.createCellStyle();
            dataCellStyle.setBorderBottom(BorderStyle.THIN);
            dataCellStyle.setBorderTop(BorderStyle.THIN);
            dataCellStyle.setBorderLeft(BorderStyle.THIN);
            dataCellStyle.setBorderRight(BorderStyle.THIN);

            // CellStyle cho cột số tiền (Tiền tệ VNĐ)
            CellStyle currencyCellStyle = workbook.createCellStyle();
            currencyCellStyle.cloneStyleFrom(dataCellStyle);
            DataFormat format = workbook.createDataFormat();
            currencyCellStyle.setDataFormat(format.getFormat("#,##0\" đ\""));

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            int rowNum = 4;
            int stt = 1;
            double tongCongTien = 0;

            for (HoaDon order : orders) {
                Row row = sheet.createRow(rowNum++);

                // STT
                Cell cellStt = row.createCell(0);
                cellStt.setCellValue(stt++);
                cellStt.setCellStyle(dataCellStyle);

                // Mã đơn hàng
                Cell cellMa = row.createCell(1);
                cellMa.setCellValue("#" + order.getMahd());
                cellMa.setCellStyle(dataCellStyle);

                // Khách hàng
                Cell cellKh = row.createCell(2);
                cellKh.setCellValue(order.getMatk() != null ? order.getMatk().getTenkh() : "Khách vãng lai");
                cellKh.setCellStyle(dataCellStyle);

                // Ngày đặt
                Cell cellNgay = row.createCell(3);
                cellNgay.setCellValue(order.getNgaylap() != null ? sdf.format(order.getNgaylap()) : "");
                cellNgay.setCellStyle(dataCellStyle);

                // Giảm giá
                Cell cellGiam = row.createCell(4);
                cellGiam.setCellValue(order.getMagg() != null ? order.getMagg().getMucgiam() + "%" : "—");
                cellGiam.setCellStyle(dataCellStyle);

                // Tổng tiền
                Cell cellTien = row.createCell(5);
                double tienVal = order.getTongtien() != null ? order.getTongtien().doubleValue() : 0.0;
                cellTien.setCellValue(tienVal);
                cellTien.setCellStyle(currencyCellStyle);

                // Chỉ cộng tiền vào tổng doanh thu thực tế nếu đơn hàng đã ở trạng thái "Đã hoàn thành"
                if ("Đã hoàn thành".equals(order.getTinhtrang())) {
                    tongCongTien += tienVal;
                }

                // Trạng thái
                Cell cellTt = row.createCell(6);
                cellTt.setCellValue(order.getTinhtrang() != null ? order.getTinhtrang() : "");
                cellTt.setCellStyle(dataCellStyle);

                // Thanh toán
                Cell cellPayment = row.createCell(7);
                cellPayment.setCellValue(Boolean.TRUE.equals(order.getDathanhtoan()) ? "Đã thanh toán" : "Chưa thanh toán");
                cellPayment.setCellStyle(dataCellStyle);
            }

            // Dòng tổng cộng ở cuối bảng
            Row totalRow = sheet.createRow(rowNum);
            Cell totalLabelCell = totalRow.createCell(0);
            totalLabelCell.setCellValue("Tổng cộng doanh thu");
            Font totalFont = workbook.createFont();
            totalFont.setBold(true);
            CellStyle totalStyle = workbook.createCellStyle();
            totalStyle.setFont(totalFont);
            totalStyle.cloneStyleFrom(dataCellStyle);
            totalLabelCell.setCellStyle(totalStyle);
            sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 4));

            // Set viền cho các ô bị gộp
            for (int i = 1; i <= 4; i++) {
                totalRow.createCell(i).setCellStyle(dataCellStyle);
            }

            Cell totalValCell = totalRow.createCell(5);
            totalValCell.setCellValue(tongCongTien);
            CellStyle totalValStyle = workbook.createCellStyle();
            totalValStyle.setFont(totalFont);
            totalValStyle.cloneStyleFrom(currencyCellStyle);
            totalValCell.setCellStyle(totalValStyle);

            totalRow.createCell(6).setCellStyle(dataCellStyle);
            totalRow.createCell(7).setCellStyle(dataCellStyle);

            // Tự động điều chỉnh kích thước cột
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Ghi file Excel ra OutputStream của HttpServletResponse
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            String fileName = "BaoCaoDonHang_" + sdfDateOnly.format(start).replace("/", "-") + "_" + sdfDateOnly.format(end).replace("/", "-") + ".xlsx";
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            workbook.write(response.getOutputStream());
        }
    }
}