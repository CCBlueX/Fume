package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

import java.io.UnsupportedEncodingException;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class Algorithm6 implements IAlgorithm {

    @Override
    public boolean isSlow() {
        return true;
    }

    @Override
    public String encrypt(String input, String key) {
        final int charKey = 'ヒ' + 'ュ' + 'ー' + 'ム';
        final StringBuilder stringBuilder = new StringBuilder();

        for(char c : input.toCharArray())
            try{
                stringBuilder.append((char) (c + charKey + key.getBytes("UTF-8").length));
            }catch(UnsupportedEncodingException e) {
                e.printStackTrace();
            }

        return stringBuilder.reverse().toString();
    }

    private static String decrypt(String input, String key) {
        final int charKey = 'ヒ' + 'ュ' + 'ー' + 'ム';
        final StringBuilder stringBuilder = new StringBuilder();

        for(char c : input.toCharArray())
            try{
                stringBuilder.append((char) (c - charKey - key.getBytes("UTF-8").length));
            }catch(UnsupportedEncodingException e) {
                e.printStackTrace();
            }

        return stringBuilder.reverse().toString();
    }
}