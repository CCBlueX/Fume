package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 * <p>
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class Algorithm12 implements IAlgorithm {

    @Override
    public boolean isSlow() {
        return false;
    }

    @Override
    public String encrypt(String input, String key) {
        final char[] chars = input.toCharArray();
        final char[] keyChars = key.toCharArray();
        final char[] data = new char[chars.length];

        for(int i = 0; i < chars.length; i++)
            data[i] = (char) (chars[i] ^ keyChars[i % keyChars.length]);

        return new String(data);
    }

    private static String decrypt(CharSequence input, CharSequence key) {
        final char[] chars = input.toString().toCharArray();
        final char[] keyChars = key.toString().toCharArray();
        final char[] data = new char[chars.length];

        for(int i = 0; i < chars.length; i++)
            data[i] = (char) (chars[i] ^ keyChars[i % keyChars.length]);

        return new String(data);
    }
}