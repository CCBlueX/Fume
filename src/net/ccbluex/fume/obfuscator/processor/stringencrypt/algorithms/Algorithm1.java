package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class Algorithm1 implements IAlgorithm {

    @Override
    public boolean isSlow() {
        return false;
    }

    @Override
    public String encrypt(String input, String key) {
        long i = 0;
        for(final char c : key.toCharArray())
            i += c;

        i += key.length();

        final StringBuilder stringBuilder = new StringBuilder();

        for(final char c : input.toCharArray())
            stringBuilder.append((char) (c + i + key.length()));
        return stringBuilder.toString();
    }

    private static String decrypt(String input, String key) {
        long i = 0;
        for(char c : key.toCharArray())
            i += c;
        i += key.length();

        StringBuilder stringBuilder = new StringBuilder();

        for(char c : input.toCharArray())
            stringBuilder.append((char) (c - i - key.length()));

        return stringBuilder.toString();
    }
}
