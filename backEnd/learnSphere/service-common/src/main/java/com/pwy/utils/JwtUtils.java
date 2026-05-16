package com.pwy.utils;

import cn.hutool.json.JSONUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Verification;
import com.pwy.common.CustomException;
import com.pwy.entity.SystemRole;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtUtils {
    //accessKey过期时间为90分钟
    private static final long expireTime = 60*1000*90;
    private static final String key = "LearnSphere";
    public static boolean verify(String token){ //验证token是否有效
        Verification require = JWT.require(Algorithm.HMAC256(key));
        try {
            require.build().verify(token);
            return true;
        } catch (JWTVerificationException e) {
            return false;
        }
    }
    public static SystemRole getUserInfo(String token){
        JWTVerifier build = JWT.require(Algorithm.HMAC256(key)).build();
        String userInfoJson= build.verify(token).getClaim("userInfo").asString();
        return JSONUtil.toBean(userInfoJson, SystemRole.class);
    }


    public static String createToken(SystemRole systemRole) {
        if(systemRole==null){
            throw new CustomException("用户不能为空，创建token失败！");
        }
        String userJson= JSONUtil.toJsonStr(systemRole);
        Map<String, Object> header = new HashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");
        return JWT.create()
                .withHeader(header)
                .withIssuedAt(new Date()) //设置发布时期
                .withExpiresAt(new Date(System.currentTimeMillis() + expireTime)) // 设置过期时间
                .withClaim("userInfo", userJson)  // 封装信息
                .sign(Algorithm.HMAC256(key));

    }
}
