package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.utils.Callback;
import org.objectweb.asm.tree.ClassNode;

import java.io.File;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public interface IProcessor {

    String getName();

    void transform(boolean pre);
    void processEntry(final Callback<String> entryNameCallback, final Callback<byte[]> data);
    void processClass(final ClassNode classNode);
}