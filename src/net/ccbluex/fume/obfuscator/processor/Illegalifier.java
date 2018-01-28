package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.utils.Callback;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.File;
import java.lang.reflect.Modifier;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class Illegalifier implements IProcessor {

    @Override
    public String getName() {
        return "Illegalifier";
    }

    @Override
    public void transform(boolean pre) { }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) { }

    @Override
    public void processClass(ClassNode classNode) {
        if(Modifier.isInterface(classNode.access))
            return;

        for(final MethodNode method : classNode.methods) {
            if(method.name.equals("<clinit>") || method.name.equals("<init>"))
                return;

            final Type[] args = Type.getArgumentTypes(method.desc);

            if(args.length > 0 && args[args.length - 1].getSort() != Type.ARRAY)
                method.access = method.access | Opcodes.ACC_VARARGS;
        }
    }
}