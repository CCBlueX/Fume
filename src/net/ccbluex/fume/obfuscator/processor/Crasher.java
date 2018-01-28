package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.utils.Callback;
import net.ccbluex.fume.utils.NodeUtils;
import org.objectweb.asm.Label;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.io.File;
import java.lang.reflect.Modifier;
import java.util.Random;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 * <p>
 * Fume - By CCBlueX(Izuna)
 */
public class Crasher implements IProcessor {

    private static boolean advanced;

    private static Random random = new Random();

    public Crasher(boolean advanced) {
        Crasher.advanced = advanced;
    }

    @Override
    public String getName() {
        return "Crasher";
    }

    @Override
    public void transform(boolean pre) { }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) { }

    @Override
    public void processClass(ClassNode classNode) {
        if(Modifier.isInterface(classNode.access))
            return;

        classNode.methods.forEach(Crasher :: processMethod);
    }

    static void processMethod(final MethodNode method) {
        if(Modifier.isAbstract(method.access) || method.instructions.size() <= 0)
            return;

        final LabelNode labelNode0 = new LabelNode();
        final LabelNode labelNode1 = new LabelNode();
        final LabelNode labelNode2 = new LabelNode();
        final LabelNode labelNode3 = new LabelNode();
        final LabelNode labelNode4 = new LabelNode();
        final LabelNode labelNode5 = new LabelNode();

        method.tryCatchBlocks.add(new TryCatchBlockNode(labelNode1, labelNode4, labelNode0, "javax/crypto/BadPaddingException"));
        method.tryCatchBlocks.add(new TryCatchBlockNode(labelNode0, labelNode1, labelNode3, "java/lang/Throwable"));

        final InsnList insnList = new InsnList();

        insnList.add(new JumpInsnNode(Opcodes.GOTO, labelNode1));
        insnList.add(labelNode0);
        insnList.add(new FrameNode(Opcodes.F_SAME1, 0, null, 1, new Object[]{"javax/crypto/BadPaddingException"}));
        insnList.add(new InsnNode(Opcodes.ATHROW));
        insnList.add(labelNode1);
        insnList.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
        insnList.add(NodeUtils.generateIntPush(random.nextInt(9) + 1));
        insnList.add(new JumpInsnNode(Opcodes.IFGT, labelNode4));
        insnList.add(new InsnNode(Opcodes.ACONST_NULL));
        insnList.add(labelNode2);
        insnList.add(new FrameNode(Opcodes.F_SAME1, 0, null, 1, new Object[]{Opcodes.NULL}));
        insnList.add(new JumpInsnNode(Opcodes.GOTO, labelNode2));
        insnList.add(labelNode3);
        insnList.add(new FrameNode(Opcodes.F_SAME1, 0, null, 1, new Object[]{"java/lang/Throwable"}));
        insnList.add(new InsnNode(Opcodes.ATHROW));
        insnList.add(labelNode4);
        insnList.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));

        insnList.add(method.instructions);

        if(advanced)
            insnList.add(new JumpInsnNode(Opcodes.GOTO, labelNode5));

        insnList.add(labelNode5);

        method.instructions = insnList;
    }
}
