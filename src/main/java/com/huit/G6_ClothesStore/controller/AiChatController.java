package com.huit.G6_ClothesStore.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import com.huit.G6_ClothesStore.entity.SanPham;
import com.huit.G6_ClothesStore.repository.SanPhamRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Autowired
    private SanPhamRepository sanPhamRepo;

    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        if (message == null || message.trim().isEmpty()) {
            return Map.of("response", "Vui lòng nhập tin nhắn của bạn.");
        }

        // Kiểm tra API Key xem đã được cấu hình chưa
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.equals("YOUR_GEMINI_API_KEY")) {
            return Map.of("response", "Chào bạn! Tôi là Trợ lý AI của ToSix Store. Hiện tại chủ cửa hàng chưa cấu hình Gemini API Key chính xác trong file application.properties. Khi được cấu hình xong, tôi sẽ sẵn sàng tư vấn size và gợi ý phối đồ cho bạn nhé!");
        }

        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3-flash-preview:generateContent?key=" + apiKey;

            // 1. Lấy danh sách sản phẩm từ database để nhúng vào prompt của AI
            List<SanPham> allProducts = sanPhamRepo.findAll();
            StringBuilder productsText = new StringBuilder("\nDanh sách sản phẩm hiện đang có tại cửa hàng ToSix Store:\n");
            for (SanPham sp : allProducts) {
                String cleanMota = sp.getMota();
                if (cleanMota != null) {
                    cleanMota = cleanMota.replaceAll("<[^>]*>", ""); // Loại bỏ thẻ HTML trong mô tả
                    if (cleanMota.length() > 100) {
                        cleanMota = cleanMota.substring(0, 100) + "...";
                    }
                } else {
                    cleanMota = "Không có mô tả";
                }
                productsText.append(String.format("- %s (Mã SP: %d): Giá bán %,.0f VNĐ. Danh mục: %s. Mô tả sơ lược: %s\n",
                    sp.getTensp(),
                    sp.getMasp(),
                    sp.getGiaban().doubleValue(),
                    sp.getMadm() != null ? sp.getMadm().getTendm() : "Thời trang",
                    cleanMota
                ));
            }

            // 2. System Instruction định nghĩa vai trò, bảng size và quy tắc chèn link sản phẩm
            String systemInstructionText = "Bạn là trợ lý tư vấn thời trang thông minh và thân thiện của ToSix Store (cửa hàng bán quần áo thời trang hiện đại tại TP.HCM). "
                    + "Hãy trả lời khách hàng thật lịch sự, ngắn gọn, tự nhiên, xưng hô thân mật phù hợp phong cách thời trang trẻ trung. "
                    + "Dưới đây là thông tin bảng size chuẩn của cửa hàng chúng tôi để tư vấn cho khách: "
                    + "- Size S: Chiều cao < 1m60, Cân nặng < 50kg "
                    + "- Size M: Chiều cao 1m60 - 1m68, Cân nặng 50kg - 60kg "
                    + "- Size L: Chiều cao 1m68 - 1m75, Cân nặng 60kg - 70kg "
                    + "- Size XL: Chiều cao 1m75 - 1m82, Cân nặng 70kg - 82kg "
                    + "- Size XXL: Chiều cao > 1m82, Cân nặng > 82kg "
                    + "Khi khách hàng hỏi về cách chọn size hoặc hỏi size dựa trên chiều cao và cân nặng, hãy phân tích cẩn thận và đưa ra gợi ý size phù hợp nhất. "
                    + "Nếu họ hỏi về cách phối đồ (mix-match) hoặc hỏi shop có bán gì, hãy tư vấn thật phong cách, sáng tạo, chủ động giới thiệu các sản phẩm từ danh sách dưới đây. "
                    + "ĐẶC BIỆT QUAN TRỌNG: Khi nhắc đến hoặc giới thiệu bất kỳ sản phẩm nào có trong danh sách bên dưới, bạn BẮT BUỘC phải chèn link dẫn đến trang chi tiết sản phẩm đó bằng định dạng markdown: [Tên sản phẩm](/Product/ChiTietSP?masp=Mã_SP). Ví dụ: 'Bạn có thể xem qua sản phẩm [Áo thun Basic](/Product/ChiTietSP?masp=1) này của shop nhé!'. "
                    + "Hãy trả lời bằng định dạng văn bản ngắn gọn, thân thiện.\n"
                    + productsText.toString();

            // Tạo payload request JSON tương thích cấu trúc của Gemini API
            GeminiRequest geminiRequest = new GeminiRequest(
                List.of(new GeminiRequest.Content(List.of(new GeminiRequest.Part(message)))),
                new GeminiRequest.SystemInstruction(List.of(new GeminiRequest.Part(systemInstructionText)))
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<GeminiRequest> entity = new HttpEntity<>(geminiRequest, headers);
            ResponseEntity<GeminiResponse> responseEntity = restTemplate.postForEntity(url, entity, GeminiResponse.class);

            GeminiResponse body = responseEntity.getBody();
            if (body != null && body.candidates() != null && !body.candidates().isEmpty()) {
                GeminiResponse.Candidate candidate = body.candidates().get(0);
                if (candidate.content() != null && candidate.content().parts() != null && !candidate.content().parts().isEmpty()) {
                    String aiResponse = candidate.content().parts().get(0).text();
                    return Map.of("response", aiResponse);
                }
            }

            return Map.of("response", "Xin lỗi bạn, trợ lý AI hiện đang bận xử lý dữ liệu. Vui lòng hỏi lại sau giây lát.");
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("response", "Đã xảy ra sự cố khi kết nối với máy chủ AI (Lỗi: " + e.getMessage() + "). Bạn vui lòng thử lại sau nhé.");
        }
    }

    public record GeminiRequest(List<Content> contents, SystemInstruction systemInstruction) {
        public record Content(List<Part> parts) {}
        public record SystemInstruction(List<Part> parts) {}
        public record Part(String text) {}
    }

    public record GeminiResponse(List<Candidate> candidates) {
        public record Candidate(Content content) {}
        public record Content(List<Part> parts) {}
        public record Part(String text) {}
    }
}
