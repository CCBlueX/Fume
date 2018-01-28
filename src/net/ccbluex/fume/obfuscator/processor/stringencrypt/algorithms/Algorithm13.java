package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

import java.io.UnsupportedEncodingException;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class Algorithm13 implements IAlgorithm {

    @Override
    public boolean isSlow() {
        return true;
    }

    @Override
    public String encrypt(String input, String key) {
        final int hashCode = key.hashCode();
        final StringBuilder stringBuilder = new StringBuilder();

        for(int index = 0; index < input.length(); index++)
            try{
                stringBuilder.append((char) (input.charAt(index) - hashCode - key.getBytes("UTF-8").length));
            }catch(UnsupportedEncodingException e) {
                e.printStackTrace();
            }

        return stringBuilder.reverse().toString();
    }

    private static String decrypt(CharSequence input, CharSequence key) {
        final int hashCode = key.toString().hashCode();
        final StringBuilder stringBuilder = new StringBuilder();

        for(int index = 0; index < input.length(); index++)
            try{
                stringBuilder.append((char) (input.charAt(index) + hashCode + key.toString().getBytes("UTF-8").length));
            }catch(UnsupportedEncodingException e) {
                e.printStackTrace();
            }

        return stringBuilder.reverse().toString();
    }
}