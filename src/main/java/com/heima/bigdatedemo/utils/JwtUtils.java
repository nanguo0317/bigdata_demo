package com.heima.bigdatedemo.utils;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.StrUtil;
import cn.hutool.jwt.JWT;


public class JwtUtils {
    public static String createJWT(String name) {
        byte[] key = "1234567890".getBytes();
        String token = JWT.create()
                .setPayload("name", name)
                .setKey(key)
                .setExpiresAt(DateTime.now().offsetNew(DateField.MINUTE, 10))
                .sign();
        System.out.println(token);
        System.out.println("现在：" + DateTime.now() + "\n" + "失效时间：" + DateTime.now().offsetNew(DateField.MINUTE, 10));
        return token;
    }
    public static String parseJWT(String token) throws Exception {
        byte[] key = "1234567890".getBytes();
        JWT jwt = JWT.of(token);
        if(jwt.setKey(key).validate(0)){
            if(StrUtil.isNotBlank((String)jwt.getPayload("name"))){
                return (String)jwt.getPayload("name");
            }
        }
        System.out.println("token无效");
        throw new Exception();
    }
}
