package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class Algorithm11 implements IAlgorithm {

    @Override
    public boolean isSlow() {
        return true;
    }

    @Override
    public String encrypt(String input, String key) {
        final int hashCode = key.hashCode();
        char[] data = input.toCharArray();
        char[] chars = new char[data.length];
        for(int index = 0; index < data.length; index++)
            chars[index] = (char) (data[index] + hashCode);
        return new String(chars);
    }

    private static String decrypt(CharSequence input, CharSequence key) {
        final int hashCode = key.toString().hashCode();
        final char[] data = input.toString().toCharArray();
        final char[] chars = new char[data.length];
        for(int index = 0; index < data.length; index++)
            chars[index] = (char) (data[index] - hashCode);
        return new String(chars);
    }
}
