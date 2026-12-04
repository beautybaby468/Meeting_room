package com.example.meetingroom.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** MD5 工具类（用于密保答案脱敏存储，非密码场景） */
public class Md5Util {

    /** 对文本取 MD5（统一小写、去空格，方便密保答案模糊匹配） */
    public static String md5(String text) {
        if (text == null) {
            return null;
        }
        String normalized = text.trim().toLowerCase();
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(normalized.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("MD5 计算失败", e);
        }
    }
}
