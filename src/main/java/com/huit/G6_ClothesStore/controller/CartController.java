package com.huit.G6_ClothesStore.controller;

import model.CartItem; // NHỚ ĐỔI VỀ model.CartItem NẾU MÀY ĐANG LƯU Ở THƯ MỤC NÀY
import com.huit.G6_ClothesStore.entity.CTSanPham;
import com.huit.G6_ClothesStore.entity.SanPham;
import com.huit.G6_ClothesStore.repository.CTSanPhamRepository;
import com.huit.G6_ClothesStore.repository.SanPhamRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/Cart")
public class CartController {

    @Autowired
    private SanPhamRepository sanPhamRepo;

    @Autowired
    private CTSanPhamRepository ctSanPhamRepo;

    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("Cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("Cart", cart);
        }
        return cart;
    }

    @GetMapping({"", "/Index"})
    public String index(HttpSession session, Model model) {
        if (session.getAttribute("UserID") == null) {
            return "redirect:/Account/Login";
        }
        List<CartItem> cart = getCart(session);
        double tongTien = cart.stream().mapToDouble(CartItem::getThanhTien).sum();
        model.addAttribute("TongTien", tongTien);
        model.addAttribute("cart", cart);
        return "cart/index"; 
    }

    @RequestMapping(value = "/AddToCart", method = {RequestMethod.GET, RequestMethod.POST})
    public String addToCart(@RequestParam("masp") Integer masp,
                            @RequestParam(value = "mam", required = false) Integer mam,
                            @RequestParam(value = "mas", required = false) Integer mas,
                            @RequestParam(value = "quantity", defaultValue = "1") Integer quantity,
                            HttpSession session) {
        
        if (mam == null || mas == null) {
            return "redirect:/Product/ChiTietSP?masp=" + masp;
        }
        
        List<CartItem> cart = getCart(session);
        SanPham sp = sanPhamRepo.findById(masp).orElse(null);
        if (sp == null) return "redirect:/Cart/Index";

        // === ĐÃ FIX LỖI getMasp() TẠI ĐÂY ===
        String image = "macdinh.png";
        for (CTSanPham ct : ctSanPhamRepo.findAll()) {
            if (ct.getSanPham() != null && ct.getSanPham().getMasp().equals(masp)) {
                image = ct.getLink();
                break;
            }
        }

        CartItem item = cart.stream().filter(x -> x.getMaSP().equals(masp)).findFirst().orElse(null);

        if (item != null) {
            item.setSoLuong(item.getSoLuong() + quantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setMaSP(masp);
            newItem.setMaMau(mam);
            newItem.setMaSize(mas);
            newItem.setTenSP(sp.getTensp());
            newItem.setGia(sp.getGiaban() != null ? sp.getGiaban().doubleValue() : 0.0);
            newItem.setSoLuong(quantity);
            newItem.setImage(image);
            cart.add(newItem);
        }

        session.setAttribute("Cart", cart);
        return "redirect:/Cart/Index";
    }

    @PostMapping("/Update")
    public String update(@RequestParam("MaSP") Integer MaSP, @RequestParam("action") String action, HttpSession session) {
        List<CartItem> cart = getCart(session);
        CartItem item = cart.stream().filter(x -> x.getMaSP().equals(MaSP)).findFirst().orElse(null);

        if (item != null) {
            if ("plus".equals(action)) {
                item.setSoLuong(item.getSoLuong() + 1);
            } else if ("minus".equals(action) && item.getSoLuong() > 1) {
                item.setSoLuong(item.getSoLuong() - 1);
            }
        }
        
        session.setAttribute("Cart", cart);
        return "redirect:/Cart/Index";
    }

    @PostMapping("/Remove")
    public String remove(@RequestParam("MaSP") Integer MaSP, HttpSession session) {
        List<CartItem> cart = getCart(session);
        cart.removeIf(x -> x.getMaSP().equals(MaSP));
        session.setAttribute("Cart", cart);
        return "redirect:/Cart/Index";
    }

    @RequestMapping(value = "/BuyNow", method = {RequestMethod.GET, RequestMethod.POST})
    public String buyNow(@RequestParam("masp") Integer masp,
                         @RequestParam(value = "mam", required = false) Integer mam,
                         @RequestParam(value = "mas", required = false) Integer mas,
                         @RequestParam(value = "quantity", defaultValue = "1") Integer quantity,
                         HttpSession session) {
                             
        if (session.getAttribute("UserID") == null) {
            return "redirect:/Account/Login";
        }
        
        if (mam == null || mas == null) {
            return "redirect:/Product/ChiTietSP?masp=" + masp;
        }

        SanPham sp = sanPhamRepo.findById(masp).orElse(null);
        if (sp == null) return "redirect:/";

        List<CartItem> cart = getCart(session);
        cart.clear();

        CartItem newItem = new CartItem();
        newItem.setMaSP(sp.getMasp());
        newItem.setTenSP(sp.getTensp());
        newItem.setImage(sp.getAnhchinh()); 
        newItem.setGia(sp.getGiaban() != null ? sp.getGiaban().doubleValue() : 0.0);
        newItem.setSoLuong(quantity);
        newItem.setMaMau(mam);
        newItem.setMaSize(mas);
        
        cart.add(newItem);
        session.setAttribute("Cart", cart);

        return "redirect:/Paying/Index";
    }
}