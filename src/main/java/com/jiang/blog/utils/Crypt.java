package com.jiang.blog.utils;

import cn.dev33.satoken.secure.SaSecureUtil;
import com.jiang.blog.common.Constant;

// 密码 AES 加解密工具（密钥复用 jwt.secret）
public class Crypt {

    // 获取 AES 密钥，未初始化时快速失败
    private static String getKey() {
        String key = Constant.SECRET;
        if (key == null || key.isEmpty()) {
            throw new IllegalStateException("JWT/AES 密钥 Constant.SECRET 尚未初始化");
        }
        return key;
    }

    // 加密明文密码
    public static String encrypt(String password) {
        return SaSecureUtil.aesEncrypt(getKey(), password);
    }

    // 解密密文密码
    public static String decrypt(String encryptText) {
        return SaSecureUtil.aesDecrypt(getKey(), encryptText);
    }
}
