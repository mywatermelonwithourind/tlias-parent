package com.itheima;

import com.itheima.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JWTTest {

    /**
     * 测试jwt
     */

    @Test
    public void jwtTest(){
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1);
        claims.put("username","admin");
//        String secretString = "itheima"; // 原密钥（建议替换为更安全的随机字符串）

//        SecretKey key = Keys.hmacShaKeyFor(secretString.getBytes(StandardCharsets.UTF_8));

        SecretKey key = Jwts.SIG.HS256.key().build();
        System.out.println(key);

        // 获取密钥字节数组
        byte[] keyBytes = key.getEncoded();

// 转换为 Base64 字符串（便于存储）
        String base64Key = Base64.getEncoder().encodeToString(keyBytes);
        System.out.println("Base64 编码密钥: " + base64Key);


        //生成jwt令牌
        String jwt= Jwts.builder()
                .claims(claims)
                .expiration(new Date(System.currentTimeMillis()+3600*12*1000))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
        System.out.println("jwt:"+jwt);

    }

//    @Test
//    public void jwtParseTest(){
//        // 从 Base64 字符串还原密钥
//        SecretKey restoredKey = new SecretKeySpec(
//                Base64.getDecoder().decode("IEanhHAiBJTiGESdrN+BhBP5hNjodelMeqLy2qUQUeI="),
//                "HmacSHA256"
//        );
//        Claims claims=Jwts.parser().verifyWith(restoredKey)
//                .build()
//                .parseSignedClaims("eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwidXNlcm5hbWUiOiJhZG1pbiIsImV4cCI6MTc0Mzk1MzA4OX0.2Yl6-eQAkc3csBPGs6JfKtduD3nKgSJjzqqcFb_UQc0")
//                .getPayload();
//        System.out.println(claims);
//    }


}
