package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 * <p>
 * Fume - By CCBlueX(Izuna)
 */
public class Algorithm14 implements IAlgorithm {

    @Override
    public boolean isSlow() {
        return true;
    }

    @Override
    public String encrypt(String input, String key) {
        final int hashCode = key.hashCode();
        final char[] chars = new char[input.length()];

        for(int index = 0; index < input.length(); index++)
            chars[index] = (char) (input.charAt(index) - hashCode);

        return String.valueOf(chars);
    }

    private static String decrypt(String input, String key) {
        final int hashCode = key.hashCode();
        final char[] chars = new char[input.length()];

        for(int index = 0; index < input.length(); index++)
            chars[index] = (char) (input.charAt(index) + hashCode);

        return String.valueOf(chars);
    }
}