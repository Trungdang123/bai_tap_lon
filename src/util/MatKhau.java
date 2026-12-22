package util;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Băm mật khẩu bằng PBKDF2 (có sẵn trong Java). Chuỗi lưu: salt:hash
public class MatKhau {
    public static String bam(String matKhau) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);   // salt ngẫu nhiên cho mỗi người
        return ma(salt) + ":" + ma(tinh(matKhau, salt));
    }

    public static boolean kiemTra(String matKhau, String daLuu) {
        String[] p = daLuu.split(":");
        if (p.length != 2) return false;
        byte[] salt = Base64.getDecoder().decode(p[0]);
        return MessageDigest.isEqual(tinh(matKhau, salt), Base64.getDecoder().decode(p[1]));
    }

    private static byte[] tinh(String mk, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(mk.toCharArray(), salt, 100000, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String ma(byte[] b) {
        return Base64.getEncoder().encodeToString(b);
    }
}
