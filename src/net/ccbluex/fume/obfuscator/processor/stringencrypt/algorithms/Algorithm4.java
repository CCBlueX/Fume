package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 * <p>
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class Algorithm4 implements IAlgorithm {

    @Override
    public boolean isSlow() {
        return false;
    }

    @Override
    public String encrypt(String input, String key) {
        char[] chars = key.toCharArray();
        StringBuilder stringBuilder = new StringBuilder();

        for(int i = 0; i < input.length(); i++)
            stringBuilder.append((char) (input.charAt(i) ^ chars[i % chars.length]));

        return stringBuilder.toString();
    }

    private static String decrypt(String input, String key) {
        char[] chars = key.toCharArray();
        StringBuilder stringBuilder = new StringBuilder();

        for(int i = 0; i < input.length(); i++)
            stringBuilder.append((char) (input.charAt(i) ^ chars[i % chars.length]));

        return stringBuilder.toString();
    }
}