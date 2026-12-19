package com.jiang.blog.utils;

import cn.dev33.satoken.secure.SaSecureUtil;
import com.jiang.blog.common.Constant;

public class Crypt {

    private static String getKey() {
        String key = Constant.SECRET;
        if (key == null || key.isEmpty()) {
            throw new IllegalStateException("JWT/AES 密钥 Constant.SECRET 尚未初始化");
        }
        return key;
    }

    public static String encrypt(String password) {
        return SaSecureUtil.aesEncrypt(getKey(), password);
    }

    public static String decrypt(String encryptText) {
        // 解密
        return SaSecureUtil.aesDecrypt(getKey(), encryptText);
    }
}
