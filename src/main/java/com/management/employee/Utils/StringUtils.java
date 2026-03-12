package com.management.employee.Utils;

import java.text.Normalizer;
import java.util.regex.Pattern;

public class StringUtils {
    public static String removeAccents(String str) {
        if (str == null) return null;
        // Bỏ dấu tiếng Việt thông thường
        String temp = Normalizer.normalize(str, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        String result = pattern.matcher(temp).replaceAll("");
        // Xử lý riêng chữ Đ
        return result.replace("Đ", "D").replace("đ", "d");
    }
}
