package com.huit.G6_ClothesStore.controller;

import com.huit.G6_ClothesStore.entity.*;
import com.huit.G6_ClothesStore.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/Product")
public class ProductController {

    @Autowired private SanPhamRepository sanPhamRepo;
    @Autowired private DanhMucRepository danhMucRepo;
    @Autowired private ThuongHieuRepository thuongHieuRepo;
    @Autowired private LoaiSpRepository loaiSpRepo;
    @Autowired private SizeRepository sizeRepo;
    @Autowired private CTSanPhamRepository ctSanPhamRepo;
    @Autowired private BinhLuanRepository binhLuanRepo;

    @GetMapping("/Index")
    public String index(
            @RequestParam(required = false) String sortOrder,
            @RequestParam(required = false) String searchString,
            @RequestParam(required = false) Integer categoryID,
            @RequestParam(required = false) Integer brandID,
            @RequestParam(required = false) Integer typeID,
            @RequestParam(required = false) Integer sizeID,
            @RequestParam(required = false) String priceRange,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        // 1. Lấy tất cả sản phẩm ra để lọc qua Stream
        List<SanPham> sanPhams = sanPhamRepo.findAll();

        // 2. TÌM KIẾM GẦN ĐÚNG THEO TÊN (Giải quyết vấn đề cực đoan)
        // Gõ "áo", "Áo", "AO" đều ra "Áo thun", "Áo sơ mi"...
        if (searchString != null && !searchString.trim().isEmpty()) {
            sanPhams = sanPhams.stream()
                    .filter(s -> s.getTensp() != null && 
                            s.getTensp().toLowerCase().contains(searchString.trim().toLowerCase()))
                    .collect(Collectors.toList());
        }

        // 3. CÁC BỘ LỌC KHÁC
        if (categoryID != null) {
            sanPhams = sanPhams.stream()
                   .filter(s -> s.getMadm() != null && s.getMadm().getMadm().equals(categoryID))
                   .collect(Collectors.toList());
        }

        if (brandID != null) {
            sanPhams = sanPhams.stream()
                    .filter(s -> s.getMath() != null && s.getMath().getMath().equals(brandID))
                    .collect(Collectors.toList());
        }

        if (typeID != null) {
            sanPhams = sanPhams.stream()
                    .filter(s -> s.getMaloai() != null && s.getMaloai().getMaloai().equals(typeID))
                    .collect(Collectors.toList());
        }

        if (sizeID != null) {
            List<Integer> spCoSize = ctSanPhamRepo.findAll().stream()
                    .filter(ct -> ct.getCTSanPhamPK().getMas() == sizeID)
                    .map(ct -> ct.getCTSanPhamPK().getMasp())
                    .distinct()
                    .collect(Collectors.toList());
            sanPhams = sanPhams.stream().filter(s -> spCoSize.contains(s.getMasp())).collect(Collectors.toList());
        }

        if (priceRange != null && !priceRange.isEmpty()) {
            switch (priceRange) {
                case "under100": sanPhams = sanPhams.stream().filter(s -> s.getGiaban().doubleValue() < 100000).collect(Collectors.toList()); break;
                case "100-300": sanPhams = sanPhams.stream().filter(s -> s.getGiaban().doubleValue() >= 100000 && s.getGiaban().doubleValue() <= 300000).collect(Collectors.toList()); break;
                case "300-500": sanPhams = sanPhams.stream().filter(s -> s.getGiaban().doubleValue() >= 300000 && s.getGiaban().doubleValue() <= 500000).collect(Collectors.toList()); break;
                case "above500": sanPhams = sanPhams.stream().filter(s -> s.getGiaban().doubleValue() > 500000).collect(Collectors.toList()); break;
            }
        }

        // 4. SẮP XẾP SẢN PHẨM
        if (sortOrder != null) {
            switch (sortOrder) {
                case "price_asc": sanPhams.sort(Comparator.comparing(SanPham::getGiaban)); break;
                case "price_desc": sanPhams.sort(Comparator.comparing(SanPham::getGiaban).reversed()); break;
                case "newest": sanPhams.sort(Comparator.comparing(SanPham::getNgaynhap, Comparator.nullsLast(Comparator.reverseOrder()))); break;
                case "sales": sanPhams.sort(Comparator.comparing(SanPham::getSoluong, Comparator.nullsLast(Comparator.naturalOrder()))); break;
                default: sanPhams.sort(Comparator.comparing(SanPham::getTensp)); break;
            }
        }

        // 5. PHÂN TRANG (PAGINATION BẰNG TAY CHO LIST)
        int pageSize = 9;
        int totalItems = sanPhams.size();
        int totalPages = totalItems == 0 ? 1 : (int) Math.ceil((double) totalItems / pageSize);
        if (page > totalPages) page = totalPages; // Tránh lỗi vượt quá số trang
        if (page < 1) page = 1;

        int startIndex = (page - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalItems);
        List<SanPham> hienThiSP = startIndex < totalItems ? sanPhams.subList(startIndex, endIndex) : List.of();

        // 6. GỬI DỮ LIỆU SẢN PHẨM & DANH MỤC XUỐNG VIEW
        model.addAttribute("TotalPages", totalPages);
        model.addAttribute("CurrentPage", page);
        model.addAttribute("ListDanhMuc", danhMucRepo.findAll());
        model.addAttribute("ListThuongHieu", thuongHieuRepo.findAll());
        model.addAttribute("ListLoai", loaiSpRepo.findAll());
        model.addAttribute("ListSize", sizeRepo.findAll());
        model.addAttribute("sanPhams", hienThiSP);

        // 7. CỰC KỲ QUAN TRỌNG: TRẢ LẠI TRẠNG THÁI BỘ LỌC CHO GIAO DIỆN HTML
        // Nhờ mấy dòng này mà UI giữ được từ khóa đang tìm, và lúc chuyển trang không bị mất filter
        model.addAttribute("SearchString", searchString);
        model.addAttribute("CurrentCategory", categoryID);
        model.addAttribute("CurrentBrand", brandID);
        model.addAttribute("CurrentType", typeID);
        model.addAttribute("CurrentSize", sizeID);
        model.addAttribute("CurrentPrice", priceRange);
        model.addAttribute("CurrentSort", sortOrder);

        return "product/index"; 
    }

    @GetMapping("/ChiTietSP")
    public String chiTietSP(@RequestParam("masp") int masp, Model model) {
        SanPham sp = sanPhamRepo.findById(masp).orElse(null);
        if (sp == null) return "redirect:/Product/Index";

        List<SanPham> spLienQuan = sanPhamRepo.findAll().stream()
                .filter(s -> (s.getMadm().equals(sp.getMadm()) || s.getMaloai().equals(sp.getMaloai()) || s.getMath().equals(sp.getMath()))
                        && s.getMasp() != masp)
                .collect(Collectors.toList());

        String tenTH = (sp.getMath() != null) ? sp.getMath().getTenth() : "Đang cập nhật";

        // Lấy danh sách tất cả các biến thể (dùng để chọn Size)
        List<CTSanPham> ctsp = ctSanPhamRepo.findAll().stream()
                .filter(ct -> ct.getSanPham().getMasp() == masp)
                .collect(Collectors.toList());

        // TẠO LIST MÀU UNIQUE ĐỂ HIỂN THỊ NÚT MÀU
        List<CTSanPham> uniqueColors = ctsp.stream()
                .filter(c -> c.getMau() != null)
                .collect(Collectors.toMap(
                    c -> c.getMau().getMam(),
                    c -> c,
                    (c1, c2) -> c1
                ))
                .values()
                .stream()
                .collect(Collectors.toList());

        // TẠO LIST SIZE UNIQUE ĐỂ HIỂN THỊ NÚT SIZE
        List<CTSanPham> uniqueSizes = ctsp.stream()
                .filter(c -> c.getSize1() != null)
                .collect(Collectors.toMap(
                    c -> c.getSize1().getMas(), 
                    c -> c,                     
                    (c1, c2) -> c1              
                ))
                .values()
                .stream()
                .collect(Collectors.toList());

        List<BinhLuan> reviews = binhLuanRepo.findAll().stream()
                .filter(bl -> bl.getBinhLuanPK().getMasp() == masp)
                .sorted(Comparator.comparing(BinhLuan::getNgay).reversed())
                .collect(Collectors.toList());

        model.addAttribute("sp", sp);
        model.addAttribute("LQ", spLienQuan);
        model.addAttribute("TH", tenTH);
        model.addAttribute("CTSP", ctsp); 
        model.addAttribute("UniqueColors", uniqueColors); 
        model.addAttribute("UniqueSizes", uniqueSizes);
        model.addAttribute("Reviews", reviews);

        return "product/ChiTietSP"; 
    }
}