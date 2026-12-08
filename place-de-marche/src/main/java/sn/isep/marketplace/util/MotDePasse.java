package sn.isep.marketplace.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class MotDePasse {

    // 1) Fabrique un sel : 16 octets au hasard, transformés en texte
    public static String genererSel() {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        return Base64.getEncoder().encodeToString(sel);
    }

    // 2) Mot de passe + sel -> haché (texte de 44 caractères)
    public static String hacher(String motDePasse, String sel) {
        PBEKeySpec spec = new PBEKeySpec(motDePasse.toCharArray(),
                Base64.getDecoder().decode(sel), 600_000, 256);
        try {
            byte[] hache = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hache);
        } catch (GeneralSecurityException e) {
            // n'arrive que si le JDK ne connaît pas PBKDF2 : jamais en pratique
            throw new IllegalStateException("PBKDF2 indisponible", e);
        }
    }

    // 3) Connexion : on re-hache ce que l'utilisateur tape et on compare
    public static boolean verifier(String motDePasse, String sel, String hacheAttendu) {
        String hacheCalcule = hacher(motDePasse, sel);
        return MessageDigest.isEqual(hacheCalcule.getBytes(), hacheAttendu.getBytes());
    }
}