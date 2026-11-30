package com.yichacha.common.util;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;

public final class PinyinUtil {

    private static final HanyuPinyinOutputFormat FORMAT = new HanyuPinyinOutputFormat();

    static {
        FORMAT.setCaseType(HanyuPinyinCaseType.LOWERCASE);
        FORMAT.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
    }

    private PinyinUtil() {
    }

    /**
     * 提取中文拼音首字母 + 保留字母数字，例如："法式碎花连衣裙8821" -> "fsshlyq8821"
     */
    public static String toInitials(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : text.trim().toCharArray()) {
            if (Character.isLetterOrDigit(c) && c < 128) {
                sb.append(Character.toLowerCase(c));
            } else if (c >= 0x4E00 && c <= 0x9FA5) {
                try {
                    String[] pinyins = PinyinHelper.toHanyuPinyinStringArray(c, FORMAT);
                    if (pinyins != null && pinyins.length > 0 && !pinyins[0].isEmpty()) {
                        sb.append(pinyins[0].charAt(0));
                    }
                } catch (Exception ignored) {
                    // ignore non-convertible characters
                }
            }
        }
        return sb.length() > 120 ? sb.substring(0, 120) : sb.toString();
    }
}
