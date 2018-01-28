package net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 * <p>
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public interface IAlgorithm {
    boolean isSlow();
    String encrypt(final String input, final String key);
}
