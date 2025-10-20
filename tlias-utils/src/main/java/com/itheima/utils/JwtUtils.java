package com.itheima.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

public class JwtUtils {

    private static String signKey = "uYj7VpZ3QmTlXwN1sKv6hBdGcFzLpOe0RtM4JyPbxEw=";
    private static Long expire = 43200000L;

    /**
     * 生成JWT令牌
     * @return
     */
    public static String generateJwt(Map<String,Object> claims){
        SecretKey secretKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(signKey));
        String jwt = Jwts.builder()
                .claims(claims)
                .signWith(secretKey)
                .expiration(new Date(System.currentTimeMillis() + expire))
                .compact();
        return jwt;
    }

    /**
     * 解析JWT令牌
     * @param jwt JWT令牌
     * @return JWT第二部分负载 payload 中存储的内容
     */
    public static Claims parseJWT(String jwt){
        SecretKey secretKey=  new SecretKeySpec(
                Base64.getDecoder().decode(signKey),
                "HmacSHA256"
        );
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
        return claims;
    }
}
