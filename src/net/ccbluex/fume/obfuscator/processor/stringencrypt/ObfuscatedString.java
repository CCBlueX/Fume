package net.ccbluex.fume.obfuscator.processor.stringencrypt;

import net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms.IAlgorithm;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 * <p>
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class ObfuscatedString {

    public ObfuscatedString(String key, String value, IAlgorithm algorithm) {
        this.key = key;
        this.value = value;
        this.algorithm = algorithm;
    }

    private final String key;
    private final String value;
    private final IAlgorithm algorithm;

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public IAlgorithm getAlgorithm() {
        return algorithm;
    }
}
