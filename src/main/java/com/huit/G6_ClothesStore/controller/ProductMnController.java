package com.huit.G6_ClothesStore.controller;

import com.huit.G6_ClothesStore.entity.SanPham;
import com.huit.G6_ClothesStore.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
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
import java.util.Date;
import java.util.List;
import java.io.IOException;
import java.text.SimpleDateFormat;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;

@Controller
@RequestMapping("/ProductMn")
public class ProductMnController {

    @Autowired
    private SanPhamRepository sanPhamRepo;
    @Autowired
    private DanhMucRepository danhMucRepo;
    @Autowired
    private LoaiSpRepository loaiSpRepo;
    @Autowired
    private ThuongHieuRepository thuongHieuRepo;
    @Autowired
    private NhaCungCapRepository nhaCungCapRepo; // Nhớ tạo file Repository này nếu chưa có nhé

    // Đường dẫn lưu ảnh (Tương đương Server.MapPath bên C#)
    private final String UPLOAD_DIR = "src/main/resources/static/Content/ImageSP/";

    // 1. GET: /ProductMn/Index
    @GetMapping({"", "/", "/Index"})
    public String index(Model model) {
        // Lấy danh sách sản phẩm, sắp xếp giảm dần theo mã sản phẩm (Mới nhất lên đầu)
        List<SanPham> sanPhams = sanPhamRepo.findAll(Sort.by(Sort.Direction.DESC, "masp"));
        model.addAttribute("sanPhams", sanPhams);
        return "productmn/index"; // Trỏ tới file templates/productmn/index.html
    }

    // 2. GET: /ProductMn/Create
    @GetMapping("/Create")
    public String create(Model model) {
        // Truyền 1 object rỗng để form HTML điền vào
        model.addAttribute("sanpham", new SanPham());
        
        // Truyền dữ liệu cho các thẻ Dropdown (Select)
        loadDropdownData(model);
        return "productmn/create";
    }

    // 3. POST: /ProductMn/Create
    @PostMapping("/Create")
    public String createPost(@ModelAttribute("sanpham") SanPham sanpham,
                             @RequestParam(value = "ImageFile", required = false) MultipartFile imageFile,
                             Model model) {
        try {
            // Xử lý Upload Ảnh
            if (imageFile != null && !imageFile.isEmpty()) {
                String fileName = StringUtils.cleanPath(imageFile.getOriginalFilename());
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                InputStream inputStream = imageFile.getInputStream();
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                
                sanpham.setAnhchinh(fileName);
            } else {
                sanpham.setAnhchinh("no-image.png");
            }

            if (sanpham.getNgaynhap() == null) {
                sanpham.setNgaynhap(new Date()); // Gán ngày hiện tại
            }

            // Lưu vào Database
            sanPhamRepo.save(sanpham);
            return "redirect:/ProductMn/Index";

        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi thêm: " + e.getMessage());
            loadDropdownData(model);
            return "productmn/create";
        }
    }

    // 4. GET: /ProductMn/Edit
    @GetMapping("/Edit")
    public String edit(@RequestParam("id") int id, Model model) {
        SanPham sanpham = sanPhamRepo.findById(id).orElse(null);
        if (sanpham == null) return "redirect:/ProductMn/Index";

        model.addAttribute("sanpham", sanpham);
        loadDropdownData(model);
        return "productmn/edit";
    }

    // 5. POST: /ProductMn/Edit
    @PostMapping("/Edit")
    public String editPost(@ModelAttribute("sanpham") SanPham sanpham,
                           @RequestParam(value = "ImageFile", required = false) MultipartFile imageFile,
                           Model model) {
        try {
            // Xử lý đổi ảnh mới
            if (imageFile != null && !imageFile.isEmpty()) {
                String fileName = StringUtils.cleanPath(imageFile.getOriginalFilename());
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                InputStream inputStream = imageFile.getInputStream();
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                
                sanpham.setAnhchinh(fileName);
            }
            // (Nếu không chọn ảnh mới, Thymeleaf Form sẽ tự giữ lại tên ảnh cũ qua thẻ input hidden)

            sanPhamRepo.save(sanpham); // save() trong JPA tự hiểu là Update nếu đã có ID
            return "redirect:/ProductMn/Index";

        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi cập nhật: " + e.getMessage());
            loadDropdownData(model);
            return "productmn/edit";
        }
    }

    // 6. GET: /ProductMn/Delete
    @GetMapping("/Delete")
    public String delete(@RequestParam("id") int id, Model model) {
        SanPham sanpham = sanPhamRepo.findById(id).orElse(null);
        if (sanpham == null) return "redirect:/ProductMn/Index";
        
        model.addAttribute("sanpham", sanpham);
        return "productmn/delete";
    }

    // 7. POST: /ProductMn/Delete
    @PostMapping("/Delete")
    public String deleteConfirmed(@RequestParam("id") int id, RedirectAttributes redirectAttrs) {
        SanPham sanpham = sanPhamRepo.findById(id).orElse(null);
        if (sanpham != null) {
            try {
                // Xóa file ảnh vật lý khỏi ổ cứng
                if (sanpham.getAnhchinh() != null && !sanpham.getAnhchinh().equals("no-image.png")) {
                    Path imagePath = Paths.get(UPLOAD_DIR + sanpham.getAnhchinh().trim());
                    Files.deleteIfExists(imagePath);
                }

                // Xóa khỏi DB
                sanPhamRepo.delete(sanpham);
                return "redirect:/ProductMn/Index";

            } catch (DataIntegrityViolationException e) {
                // Bắt lỗi khóa ngoại (tương đương DbUpdateException của C#)
                redirectAttrs.addFlashAttribute("error", "Không thể xóa sản phẩm này vì đã có dữ liệu liên quan (Chi tiết SP hoặc Đơn hàng).");
                return "redirect:/ProductMn/Delete?id=" + id;
            } catch (Exception e) {
                redirectAttrs.addFlashAttribute("error", "Đã xảy ra lỗi: " + e.getMessage());
                return "redirect:/ProductMn/Delete?id=" + id;
            }
        }
        return "redirect:/ProductMn/Index";
    }

    // --- Hàm tiện ích gom chung logic load Dropdown ---
    private void loadDropdownData(Model model) {
        model.addAttribute("ListDanhMuc", danhMucRepo.findAll());
        model.addAttribute("ListLoai", loaiSpRepo.findAll());
        model.addAttribute("ListNCC", nhaCungCapRepo.findAll());
        model.addAttribute("ListTH", thuongHieuRepo.findAll());
    }

    // 8. GET: /ProductMn/ExportExcel
    @GetMapping("/ExportExcel")
    public void exportExcel(HttpServletResponse response) throws IOException {
        // Lấy toàn bộ sản phẩm từ DB
        List<SanPham> sanPhams = sanPhamRepo.findAll(Sort.by(Sort.Direction.DESC, "masp"));

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Kho hàng");

            // Style tiêu đề lớn
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("BÁO CÁO TỒN KHO HÀNG HÓA");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

            // Dòng mô tả ngày giờ xuất báo cáo
            SimpleDateFormat sdfDateOnly = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            Row descRow = sheet.createRow(1);
            Cell descCell = descRow.createCell(0);
            descCell.setCellValue("Thời điểm xuất: " + sdfDateOnly.format(new Date()));
            Font descFont = workbook.createFont();
            descFont.setItalic(true);
            CellStyle descStyle = workbook.createCellStyle();
            descStyle.setFont(descFont);
            descCell.setCellStyle(descStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 6));

            sheet.createRow(2); // Dòng trống

            // Style cho Header của bảng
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
            String[] columns = {"STT", "Mã sản phẩm", "Tên sản phẩm", "Giá bán", "Số lượng tồn", "Danh mục", "Thương hiệu"};
            Row headerRow = sheet.createRow(3);
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerCellStyle);
            }

            // CellStyle cơ bản cho nội dung
            CellStyle dataCellStyle = workbook.createCellStyle();
            dataCellStyle.setBorderBottom(BorderStyle.THIN);
            dataCellStyle.setBorderTop(BorderStyle.THIN);
            dataCellStyle.setBorderLeft(BorderStyle.THIN);
            dataCellStyle.setBorderRight(BorderStyle.THIN);

            // CellStyle hiển thị định dạng tiền tệ VNĐ (ví dụ: 500,000 đ)
            CellStyle currencyCellStyle = workbook.createCellStyle();
            currencyCellStyle.cloneStyleFrom(dataCellStyle);
            DataFormat format = workbook.createDataFormat();
            currencyCellStyle.setDataFormat(format.getFormat("#,##0\" đ\""));

            int rowNum = 4;
            int stt = 1;
            int tongSoLuong = 0;

            // Điền dữ liệu sản phẩm
            for (SanPham sp : sanPhams) {
                Row row = sheet.createRow(rowNum++);

                // STT
                Cell cellStt = row.createCell(0);
                cellStt.setCellValue(stt++);
                cellStt.setCellStyle(dataCellStyle);

                // Mã sản phẩm
                Cell cellMa = row.createCell(1);
                cellMa.setCellValue("#" + sp.getMasp());
                cellMa.setCellStyle(dataCellStyle);

                // Tên sản phẩm
                Cell cellTen = row.createCell(2);
                cellTen.setCellValue(sp.getTensp() != null ? sp.getTensp() : "");
                cellTen.setCellStyle(dataCellStyle);

                // Giá bán
                Cell cellGia = row.createCell(3);
                double giaVal = sp.getGiaban() != null ? sp.getGiaban().doubleValue() : 0.0;
                cellGia.setCellValue(giaVal);
                cellGia.setCellStyle(currencyCellStyle);

                // Số lượng
                Cell cellQty = row.createCell(4);
                cellQty.setCellValue(sp.getSoluong());
                cellQty.setCellStyle(dataCellStyle);
                tongSoLuong += sp.getSoluong();

                // Danh mục
                Cell cellDm = row.createCell(5);
                cellDm.setCellValue(sp.getMadm() != null ? sp.getMadm().getTendm() : "Không");
                cellDm.setCellStyle(dataCellStyle);

                // Thương hiệu
                Cell cellTh = row.createCell(6);
                cellTh.setCellValue(sp.getMath() != null ? sp.getMath().getTenth() : "Không");
                cellTh.setCellStyle(dataCellStyle);
            }

            // Dòng tổng cộng tồn kho ở cuối bảng
            Row totalRow = sheet.createRow(rowNum);
            Cell totalLabelCell = totalRow.createCell(0);
            totalLabelCell.setCellValue("Tổng số lượng tồn kho");
            Font totalFont = workbook.createFont();
            totalFont.setBold(true);
            CellStyle totalStyle = workbook.createCellStyle();
            totalStyle.setFont(totalFont);
            totalStyle.cloneStyleFrom(dataCellStyle);
            totalLabelCell.setCellStyle(totalStyle);
            sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 3));

            for (int i = 1; i <= 3; i++) {
                totalRow.createCell(i).setCellStyle(dataCellStyle);
            }

            Cell totalValCell = totalRow.createCell(4);
            totalValCell.setCellValue(tongSoLuong);
            CellStyle totalValStyle = workbook.createCellStyle();
            totalValStyle.setFont(totalFont);
            totalValStyle.cloneStyleFrom(dataCellStyle);
            totalValCell.setCellStyle(totalValStyle);

            totalRow.createCell(5).setCellStyle(dataCellStyle);
            totalRow.createCell(6).setCellStyle(dataCellStyle);

            // Tự động căn rộng kích cỡ các cột
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Cấu hình Header và ghi OutputStream
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=BaoCaoKhoHang.xlsx");

            workbook.write(response.getOutputStream());
        }
    }
}