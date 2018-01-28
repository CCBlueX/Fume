package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class Algorithm5 implements IAlgorithm {

    @Override
    public boolean isSlow() {
        return true;
    }

    @Override
    public String encrypt(String input, String key) {
        if(input.isEmpty())
            return "";

        int cKey = 0;
        for(final char c : key.toCharArray())
            cKey += c;

        final StringBuilder stringEncryptBuilder = new StringBuilder();

        for(final char c : input.toCharArray())
            stringEncryptBuilder.append(c + cKey).append(";");

        final String s = stringEncryptBuilder.toString().substring(0, stringEncryptBuilder.length() - 1);

        final StringBuilder stringUnreadableBuilder = new StringBuilder();

        for(final char c : s.toCharArray())
            stringUnreadableBuilder.append((char) (c + 'ス'));

        return stringUnreadableBuilder.toString();
    }

    private static String decrypt(String input, String key) {
        if(input.isEmpty())
            return "";

        int cKey = 0;
        for(char c : key.toCharArray())
            cKey += c;

        StringBuilder readableBuilder = new StringBuilder();

        for(char c : input.toCharArray())
            readableBuilder.append((char) (c - 'ス'));

        StringBuilder decryptBuilder = new StringBuilder();

        for(String s : readableBuilder.toString().split(";"))
            decryptBuilder.append((char) (Integer.parseInt(s) - cKey));

        return decryptBuilder.toString();
    }
}