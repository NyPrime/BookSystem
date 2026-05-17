package Application.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtUtils {
    // 1. 使用Keys工具类生成256位（32字节）的安全密钥（生产环境需持久化存储）
    private static final SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    // （HS256要求密钥≥256位，该方法生成的密钥自动满足）

    // 2. Token过期时间（24小时）
    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000;

    // 生成Token（使用SecretKey）
    public static String generateToken(int userId) {
        try {
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", userId);

            return Jwts.builder()
                    .setClaims(claims)
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                    .signWith(SECRET_KEY) // 直接使用SecretKey，无需指定算法（自动匹配）
                    .compact();
        } catch (Exception e) {
            System.err.println("生成Token失败：" + e.getMessage());
            throw new RuntimeException("Token生成失败");
        }
    }

    // 解析Token（使用SecretKey）
    public static int getUserIdFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY) // 使用相同的SecretKey解析
                .build()
                .parseClaimsJws(token)
                .getBody();
        return (int) claims.get("userId");
    }

    // 验证Token（使用SecretKey）
    public static boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
