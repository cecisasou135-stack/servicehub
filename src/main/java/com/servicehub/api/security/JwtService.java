package com.servicehub.api.security;
import com.servicehub.api.models.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
@Service
public class JwtService {
    @Value("${JWT_SECRET:ichave-secreta-padrao-servicehub-2026-super-segura}")
    private String secret;
    private final ObjectMapper mapper = new ObjectMapper();
    public String generateToken(User user) {
        try {
            String header = base64Url(mapper.writeValueAsBytes(Map.of("alg", "HS256", "typ", "JWT")));
            String payload = base64Url(mapper.writeValueAsBytes(Map.of("sub", String.valueOf(user.getId()), "email", user.getEmail(), "role", user.getRole(), "exp", Instant.now().plusSeconds(86400).getEpochSecond())));
            return header + "." + payload + "." + sign(header + "." + payload);
        } catch (Exception e) { throw new RuntimeException(e); }
    }
    public JsonNode parseAndValidate(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return null;
            if (!sign(parts[0] + "." + parts[1]).equals(parts[2])) return null;
            return mapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
        } catch (Exception e) { return null; }
    }
    private String sign(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF8), "HmacSHA256"));
        return base64Url(mac.doFinal(data.getBytes(StandardCharsets.UTF8)));
    }
    private String base64Url(byte[] bytes) { return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); }
}