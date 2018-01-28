package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.utils.Callback;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.File;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class InformationRemover implements IProcessor {

    private final boolean renameSourceFile;
    private final String sourceFileName;
    private final boolean removeLines;

    public InformationRemover(boolean renameSourceFile, String sourceFileName, boolean removeLines) {
        this.renameSourceFile = renameSourceFile;
        this.sourceFileName = sourceFileName;
        this.removeLines = removeLines;
    }

    @Override
    public String getName() {
        return "InformationRemover";
    }

    @Override
    public void transform(boolean pre) { }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) { }

    @Override
    public void processClass(final ClassNode classNode) {
        if(renameSourceFile)
            classNode.sourceFile = sourceFileName;

        if(removeLines)
            for(final MethodNode method : classNode.methods)
                for(final AbstractInsnNode abstractNode : method.instructions.toArray())
                    if(abstractNode instanceof LineNumberNode)
                        method.instructions.remove(abstractNode);
    }
}