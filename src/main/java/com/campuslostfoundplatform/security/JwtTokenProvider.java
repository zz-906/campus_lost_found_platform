package com.campuslostfoundplatform.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.stream.Collectors;

@Component
public class JwtTokenProvider {

    // 密钥对象，由构造函数初始化，设为final是良好实践
    private final SecretKey key;
    // Token过期时间，由构造函数初始化
    private final int jwtExpirationMs;

    // 使用构造函数注入配置，这是Spring推荐的方式
    public JwtTokenProvider(@Value("${app.jwtSecret}") String jwtSecret,
                            @Value("${app.jwtExpirationMs}") int jwtExpirationMs) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        this.jwtExpirationMs = jwtExpirationMs;
    }

    /**
     * 从Authentication对象生成一个JWT Token。
     * 这个Token会包含用户名和角色信息。
     * @param authentication Spring Security的认证对象
     * @return 生成的JWT字符串
     */
    public String generateToken(Authentication authentication) {
        String username = authentication.getName();
        // 将用户的角色（GrantedAuthority）转换成一个用逗号分隔的字符串
        String roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .setSubject(username)
                .claim("roles", roles) // 添加自定义信息“roles”
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key) // 使用新版API进行签名
                .compact();
    }

    /**
     * 从JWT Token中解析出用户名。
     * @param token JWT字符串
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        // 使用 Jwts.parser() 配合 .verifyWith() 是新版API的便捷用法
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }

    /**
     * 验证JWT Token的有效性（包括签名、是否过期等）。
     * @param authToken JWT字符串
     * @return 如果Token有效则返回true，否则返回false
     */
    public boolean validateToken(String authToken) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(authToken);
            return true;
        } catch (SignatureException ex) {
            System.err.println("Invalid JWT signature: " + ex.getMessage());
        } catch (MalformedJwtException ex) {
            System.err.println("Invalid JWT token: " + ex.getMessage());
        } catch (ExpiredJwtException ex) {
            System.err.println("Expired JWT token: " + ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            System.err.println("Unsupported JWT token: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            System.err.println("JWT claims string is empty: " + ex.getMessage());
        }
        return false;
    }
}