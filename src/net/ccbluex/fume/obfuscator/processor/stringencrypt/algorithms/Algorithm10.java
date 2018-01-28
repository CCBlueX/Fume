package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

import java.io.UnsupportedEncodingException;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class Algorithm10 implements IAlgorithm {

    @Override
    public boolean isSlow() {
        return true;
    }

    @Override
    public String encrypt(String input, String key) {
        final int hashCode = key.hashCode();
        final char[] chars = new char[input.length()];
        byte[] bytes = null;

        try{
            bytes = key.getBytes("UTF-8");
        }catch(UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        for(int index = 0; index < input.length(); index++)
            chars[index] = (char) (input.charAt(index) - hashCode - (bytes == null ? 88 : bytes.length));
        return new String(chars);
    }

    private static String decrypt(String input, String key) {
        final int hashCode = key.hashCode();
        final char[] chars = new char[input.length()];
        byte[] bytes = null;

        try{
            bytes = key.getBytes("UTF-8");
        }catch(UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        for(int index = 0; index < input.length(); index++)
            chars[index] = (char) (input.charAt(index) + hashCode + (bytes == null ? 88 : bytes.length));
        return new String(chars);
    }
}