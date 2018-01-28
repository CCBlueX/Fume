package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.utils.Callback;
import net.ccbluex.fume.utils.MethodUtils;
import net.ccbluex.fume.utils.NameUtils;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.io.File;
import java.lang.reflect.Modifier;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class ExpiryTime implements IProcessor {

    private final String message;
    private final int days;

    public ExpiryTime(String message, int days) {
        this.message = message;
        this.days = days;
    }

    @Override
    public String getName() {
        return "ExpiryTime";
    }

    @Override
    public void transform(boolean pre) { }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) { }

    @Override
    public void processClass(ClassNode classNode) {
        if(classNode.methods.isEmpty())
            return;

        final String methodName = NameUtils.generateMethodName(classNode);

        final long currentTime = System.currentTimeMillis();
        final long endTime = currentTime + (86400000L * days);

        // Create method
        final MethodNode checkMethod = new MethodNode(Modifier.PRIVATE | Modifier.STATIC | Modifier.FINAL, methodName, "()V", null, null);

        final InsnList insnList = new InsnList();
        final LabelNode labelNode = new LabelNode();

        insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "java/lang/System", "currentTimeMillis", "()J", false));
        insnList.add(new LdcInsnNode(endTime));
        insnList.add(new InsnNode(Opcodes.LCMP));
        insnList.add(new JumpInsnNode(Opcodes.IFGE, labelNode));
        insnList.add(new InsnNode(Opcodes.RETURN));
        insnList.add(labelNode);
        insnList.add(new FrameNode(Opcodes.F_NEW, 0, new Object[]{}, 0, new Object[]{}));
        insnList.add(new TypeInsnNode(Opcodes.NEW, "java/lang/Throwable"));
        insnList.add(new InsnNode(Opcodes.DUP));
        insnList.add(new LdcInsnNode(message));
        insnList.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "java/lang/Throwable", "<init>", "(Ljava/lang/String;)V", false));
        insnList.add(new InsnNode(Opcodes.ATHROW));

        checkMethod.instructions = insnList;

        // Inject method call
        MethodNode method = MethodUtils.getMethod(classNode, "<clinit>");

        if(method == null) {
            method = new MethodNode(Modifier.STATIC, "<clinit>" , "()V", null, null);
            method.instructions.add(new InsnNode(Opcodes.RETURN));
            classNode.methods.add(method);
        }

        final MethodInsnNode methodInsnNode = new MethodInsnNode(Opcodes.INVOKESTATIC, classNode.name, checkMethod.name, checkMethod.desc, false);

        if(method.instructions.getFirst() == null)
            method.instructions.add(methodInsnNode);
        else
            method.instructions.insertBefore(method.instructions.getFirst(), methodInsnNode);

        // Inject method
        classNode.methods.add(checkMethod);
    }
}