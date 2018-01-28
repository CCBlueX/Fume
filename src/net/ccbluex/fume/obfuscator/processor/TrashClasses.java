package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.Fume;
import net.ccbluex.fume.obfuscator.processor.trashclasses.Class2;
import net.ccbluex.fume.obfuscator.processor.trashclasses.ITrashClass;
import net.ccbluex.fume.obfuscator.processor.trashclasses.Class1;
import net.ccbluex.fume.utils.Callback;
import net.ccbluex.fume.utils.NameUtils;
import org.objectweb.asm.tree.ClassNode;

import java.io.File;
import java.util.Random;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class TrashClasses implements IProcessor {

    private final ITrashClass[] trashClasses = new ITrashClass[]{new Class1(), new Class2()};
    private final Random random = new Random();

    private final int CLASSES;

    public TrashClasses(int classes) {
        CLASSES = classes;
    }

    @Override
    public String getName() {
        return "TrashClasses";
    }

    @Override
    public void transform(boolean pre) {
        if(pre)
            return;

        for(int i = 0; i < CLASSES; i++) {
            final String className = NameUtils.generateClassName();

            Fume.fume.obfuscator.files.put(className, trashClasses[random.nextInt(trashClasses.length)].generateClass(className));
        }
    }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) { }

    @Override
    public void processClass(ClassNode classNode) { }
}
