package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.utils.Callback;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.File;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class MethodHider implements IProcessor {

    private final boolean methods;
    private final boolean fields;

    private static boolean synthetic;
    private static boolean bridge;

    public MethodHider(boolean methods, boolean fields, boolean synthetic, boolean bridge) {
        this.methods = methods;
        this.fields = fields;
        MethodHider.synthetic = synthetic;
        MethodHider.bridge = bridge;
    }

    @Override
    public String getName() {
        return "MethodHider";
    }

    @Override
    public void transform(boolean pre) { }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) { }

    @Override
    public void processClass(final ClassNode classNode) {
        if(methods)
            for(final MethodNode method : classNode.methods)
                hide(method);

        if(fields)
            for(final FieldNode field : classNode.fields)
                hide(field);
    }

    static void hide(final MethodNode method) {
        if(method.name.equals("<clinit>") || method.name.equals("<init>"))
            return;

        if(synthetic)
            method.access = method.access | Opcodes.ACC_SYNTHETIC;

        if(bridge)
            method.access = method.access | Opcodes.ACC_BRIDGE;
    }

    static void hide(final FieldNode field) {
        if(synthetic)
            field.access = field.access | Opcodes.ACC_SYNTHETIC;
    }
}