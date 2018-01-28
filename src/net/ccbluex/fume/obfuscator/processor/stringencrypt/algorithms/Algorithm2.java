package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Arrays;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class Algorithm2 implements IAlgorithm {

    @Override
    public boolean isSlow() {
        return true; // Uses AES need much CPU (NOT SLOW ON FAST MACHINES)
    }

    @Override
    public String encrypt(String input, String key) {
        try{
            final SecretKeySpec secretKeySpec = new SecretKeySpec(Arrays.copyOf(MessageDigest.getInstance("SHA-256").digest(key.getBytes("UTF-8")), 16), "AES");

            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
            input = new BASE64Encoder().encode(cipher.doFinal(input.getBytes()));

            final StringBuilder stringBuilder = new StringBuilder();
            for(final char c : input.toCharArray())
                stringBuilder.append((char) (c + '水'));
            return stringBuilder.toString();
        }catch(final Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    private static String decrypt(String input, String key) {
        try{
            final SecretKeySpec secretKeySpec = new SecretKeySpec(Arrays.copyOf(MessageDigest.getInstance("SHA-256").digest(key.getBytes("UTF-8")), 16), "AES");

            final StringBuilder stringBuilder = new StringBuilder();
            for(final char c : input.toCharArray())
                stringBuilder.append((char) (c - '水'));
            input = stringBuilder.toString();

            final Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
            return new String(cipher.doFinal(new BASE64Decoder().decodeBuffer(input)));
        }catch(final Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
