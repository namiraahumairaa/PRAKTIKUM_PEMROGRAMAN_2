package Modul_7.util;

public class Validasi {

    private Validasi() {
    }

    public static boolean kosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }

    public static boolean emailValid(String email) {
        return email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    }

    public static boolean teleponValid(String telepon) {
        return telepon.matches("^\\+?[0-9]{8,15}$");
    }

    public static Integer keInteger(String teks) {
        if (teks == null) {
            return null;
        }
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Double keDouble(String teks) {
        if (teks == null) {
            return null;
        }
        try {
            return Double.parseDouble(teks.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}