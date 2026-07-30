package org.example.util;

public class ValidationUtil {

    // TC: 11 haneli sadece rakam
    public static boolean isValidTc(String tc) {
        if (tc == null) return false;
        String s = tc.trim();
        return s.matches("\\d{11}");
    }

    // Telefon: 10-11 haneli sadece rakam
    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String s = phone.trim();
        return s.matches("\\d{10,11}");
    }

    // isim kontrolğ
    public static boolean isValidName(String name) {
        if (name == null) return false;
        String s = name.trim();
        if (s.length() < 3 || s.length() > 60) return false;
        return s.matches("[a-zA-ZçÇğĞıİöÖşŞüÜ\\.\\s]+");
    }

    // branş hastane kontrol
    public static boolean isValidText(String s, int min, int max) {
        if (s == null) return false;
        String t = s.trim();
        return t.length() >= min && t.length() <= max;
    }
}
