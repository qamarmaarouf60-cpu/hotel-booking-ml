/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : data/MotDePasse.java
 * Responsable : CHEIKH Mahmoud
 * Rôle        : hachage des mots de passe (PBKDF2 + sel aléatoire). On ne stocke jamais le mot de passe.
 */
package com.emsi.smartbooking.data;

import android.util.Base64;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class MotDePasse {

    private static final int ITERATIONS = 60000;
    private static final int LONGUEUR = 256;

    private MotDePasse() {
    }

    /** Renvoie "sel:hash" (les deux en Base64). */
    public static String hacher(String motDePasse) {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        return b64(sel) + ":" + b64(pbkdf2(motDePasse, sel));
    }

    public static boolean verifier(String motDePasse, String stocke) {
        if (stocke == null || !stocke.contains(":")) return false;
        String[] p = stocke.split(":");
        byte[] sel = Base64.decode(p[0], Base64.NO_WRAP);
        byte[] attendu = Base64.decode(p[1], Base64.NO_WRAP);
        return MessageDigest.isEqual(attendu, pbkdf2(motDePasse, sel));
    }

    /** Au moins 8 caractères, avec au moins une lettre et un chiffre. */
    public static boolean assezFort(String motDePasse) {
        return motDePasse.length() >= 8 && motDePasse.matches(".*[A-Za-z].*") && motDePasse.matches(".*\\d.*");
    }

    private static byte[] pbkdf2(String motDePasse, byte[] sel) {
        try {
            KeySpec spec = new PBEKeySpec(motDePasse.toCharArray(), sel, ITERATIONS, LONGUEUR);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String b64(byte[] octets) {
        return Base64.encodeToString(octets, Base64.NO_WRAP);
    }
}
