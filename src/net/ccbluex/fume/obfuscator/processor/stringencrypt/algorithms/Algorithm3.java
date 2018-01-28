package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Arrays;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 * <p>
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class Algorithm3 implements IAlgorithm {

    @Override
    public boolean isSlow() {
        return true; // BLOWFISH IS THE SECOND NAME FOR THE WORD SLOW
    }

    @Override
    public String encrypt(String input, String key) {
        try {
            final SecretKeySpec secretKeySpec = new SecretKeySpec(Arrays.copyOf(MessageDigest.getInstance("SHA-256").digest(key.getBytes("UTF-8")), 16), "Blowfish");

            Cipher cipher = Cipher.getInstance("Blowfish");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
            input = new BASE64Encoder().encode(cipher.doFinal(input.getBytes()));

            final StringBuilder stringBuilder = new StringBuilder();
            for(final char c : input.toCharArray())
                stringBuilder.append((char) (c + 'ア'));
            return stringBuilder.toString();
        }catch(final Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    private static String decrypt(String input, String key) {
        try {
            final SecretKeySpec secretKeySpec = new SecretKeySpec(Arrays.copyOf(MessageDigest.getInstance("SHA-256").digest(key.getBytes("UTF-8")), 16), "Blowfish");

            final StringBuilder stringBuilder = new StringBuilder();
            for(final char c : input.toCharArray())
                stringBuilder.append((char) (c - 'ア'));
            input = stringBuilder.toString();

            final Cipher cipher = Cipher.getInstance("Blowfish");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
            return new String(cipher.doFinal(new BASE64Decoder().decodeBuffer(input)));
        }catch(final Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}