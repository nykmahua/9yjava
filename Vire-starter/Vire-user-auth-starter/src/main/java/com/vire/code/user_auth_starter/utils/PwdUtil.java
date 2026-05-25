package com.vire.code.user_auth_starter.utils;

import cn.hutool.core.codec.Base64Encoder;
import cn.hutool.core.lang.UUID;
import cn.hutool.crypto.SecureUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.Verification;
import com.vire.code.constants.AuthCommonConstant;
import com.vire.code.constants.EsConstant;
import com.vire.code.utils.AuthJwtUtils;

import javax.xml.crypto.Data;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author liaojc
 * @date 2024/8/23 9:53
 */
public class PwdUtil {

    private static final String salt = "vire.com";
    private static final String issuer = "vire";

    // 过期时长, 3600s, 1h
    private static final long EXPIRE_TIME = 60 * 60 * 1000;

    // 临时过期前10分钟, 进行刷新
    private static final long TIME_REFRESH_MIN = 10 * 60 * 1000;

    /**
     * 加盐的MD5
     *
     * @param data
     * @return java.lang.String
     * @author tangfh
     * @date 2024/8/23 10:04
     */
    public static String md5Password(String data) {
        return SecureUtil.hmacMd5(data + salt).digestHex(salt);
    }

    public static String creteJwtToken(Long userId) {
        HashMap<String, Object> data = new HashMap<>();
        data.put(AuthCommonConstant.JWT_USER_ID_KEY, userId);
        return buildJWT(issuer, data).sign(Algorithm.HMAC512(salt));
    }

    public static JWTCreator.Builder buildJWT(String issuer, Map<String, Object> payloadClaims) {
        long currentTimeMillis = System.currentTimeMillis();
        Date nowTime = new Date(currentTimeMillis);
//        Date expireTime = new Date(currentTimeMillis + expire);
        return JWT.create()
                .withJWTId(UUID.randomUUID().toString(Boolean.TRUE))
                .withPayload(payloadClaims)
                .withIssuer(issuer)
                .withIssuedAt(nowTime);
//                .withExpiresAt(expireTime);
    }

    public static boolean verityToken(String token) {
        boolean isValid = false;
        try {
            JWT.decode(token);
            isValid = true;
        } catch (Exception e) {
            isValid = false;
        }

        return isValid;
    }

    public static boolean isExpire(String token) {
        Date expiresAt = AuthJwtUtils.getExpiresAt(token);
        if (Objects.isNull(expiresAt)) {
            return true;
        }

        return new Date().compareTo(expiresAt) > 0;
    }

    public static boolean isApproachExpire(String token) {
        Date expiresAt = AuthJwtUtils.getExpiresAt(token);
        if (Objects.isNull(expiresAt)) {
            return true;
        }

        long remainMillions = expiresAt.getTime()- new Date().getTime();
        return remainMillions <= TIME_REFRESH_MIN;
    }

    public static Long getUserId(String token) {
        return AuthJwtUtils.getUserId(token);
    }

    public static void main(String[] args) {
        String userName = "admin";
        System.out.println(Base64Encoder.encode("admin"));
        String md5Password = md5Password(Base64Encoder.encode("admin"));
        System.out.println(md5Password);
    }

}
