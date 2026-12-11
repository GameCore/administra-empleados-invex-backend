package com.invex.employer.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;

@Service
public class JwtService {

    private final PrivateKey privateKey;
    private final PublicKey publicKey;
    private final long expirationSeconds;

    public JwtService(
            @Value("${app.jwt.private-key-base64}") String privateKeyBase64,
            @Value("${app.jwt.public-key-base64}") String publicKeyBase64,
            @Value("${app.jwt.expiration-seconds:3600}") long expirationSeconds
    ) {
        this.privateKey = parsePrivateKey(privateKeyBase64);
        this.publicKey = parsePublicKey(publicKeyBase64);
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(UserDetails userDetails) {
        long exp = Instant.now().getEpochSecond() + expirationSeconds;
        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("ROLE_USER");

        String header = base64Url("{\"alg\":\"RS256\",\"typ\":\"JWT\"}");
        String payload = base64Url(
                "{\"sub\":\"" + userDetails.getUsername() + "\",\"role\":\"" + role + "\",\"exp\":" + exp + "}"
        );
        String unsigned = header + "." + payload;
        String signature = sign(unsigned);
        return unsigned + "." + signature;
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username != null && username.equals(userDetails.getUsername()) && !isExpired(token);
    }

    public String extractUsername(String token) {
        String json = decodePayload(token);
        return json != null ? extractJsonString(json, "sub") : null;
    }

    private boolean isExpired(String token) {
        String json = decodePayload(token);
        if (json == null) return true;
        Long exp = extractJsonLong(json, "exp");
        return exp == null || Instant.now().getEpochSecond() >= exp;
    }

    private String decodePayload(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) return null;
        String unsigned = parts[0] + "." + parts[1];
        if (!verify(unsigned, parts[2])) return null;
        return new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
    }

    private String sign(String data) {
        try {
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initSign(privateKey);
            sig.update(data.getBytes(StandardCharsets.UTF_8));
            byte[] signed = sig.sign();
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signed);
        } catch (Exception e) {
            throw new IllegalStateException("Error al firmar JWT con RSA", e);
        }
    }

    private boolean verify(String data, String signatureB64Url) {
        try {
            byte[] sigBytes = Base64.getUrlDecoder().decode(signatureB64Url);
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initVerify(publicKey);
            sig.update(data.getBytes(StandardCharsets.UTF_8));
            return sig.verify(sigBytes);
        } catch (Exception e) {
            return false;
        }
    }

    private static PrivateKey parsePrivateKey(String base64Der) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64Der.replaceAll("\\s+", ""));
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            return KeyFactory.getInstance("RSA").generatePrivate(spec);
        } catch (Exception e) {
            throw new IllegalStateException("Clave privada RSA inválida", e);
        }
    }

    private static PublicKey parsePublicKey(String base64Der) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64Der.replaceAll("\\s+", ""));
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            return KeyFactory.getInstance("RSA").generatePublic(spec);
        } catch (Exception e) {
            throw new IllegalStateException("Clave pública RSA inválida", e);
        }
    }

    private static String base64Url(String input) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }

    private static String extractJsonString(String json, String key) {
        String marker = "\"" + key + "\":\"";
        int start = json.indexOf(marker);
        if (start == -1) return null;
        int valStart = start + marker.length();
        int valEnd = json.indexOf("\"", valStart);
        return valEnd != -1 ? json.substring(valStart, valEnd) : null;
    }

    private static Long extractJsonLong(String json, String key) {
        String marker = "\"" + key + "\":";
        int start = json.indexOf(marker);
        if (start == -1) return null;
        int valStart = start + marker.length();
        int valEnd = valStart;
        while (valEnd < json.length() && Character.isDigit(json.charAt(valEnd))) {
            valEnd++;
        }
        return valEnd > valStart ? Long.parseLong(json.substring(valStart, valEnd)) : null;
    }
}