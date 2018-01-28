package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.Fume;
import net.ccbluex.fume.obfuscator.Obfuscator;
import net.ccbluex.fume.utils.Callback;
import net.ccbluex.fume.utils.NameUtils;
import net.ccbluex.fume.utils.NodeUtils;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.io.File;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Random;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(superblaubeere27 / Izuna_MC)
 */
public class NumberObfuscator implements IProcessor {

    private final Random random = new Random();

    private final boolean lenghtMode;
    private final boolean xorMode;
    private final boolean simpleMathMode;

    private final boolean obfuInteger;
    private final boolean obfuFloats;
    private final boolean obfuDoubles;

    private final boolean extractToMethod;

    public NumberObfuscator(boolean lenghtMode, boolean xorMode, boolean simpleMathMode, boolean obfuInteger, boolean obfuFloats, boolean obfuDoubles, boolean extractToMethod) {
        this.lenghtMode = lenghtMode;
        this.xorMode = xorMode;
        this.simpleMathMode = simpleMathMode;
        this.obfuInteger = obfuInteger;
        this.obfuFloats = obfuFloats;
        this.obfuDoubles = obfuDoubles;
        this.extractToMethod = extractToMethod;
    }

    @Override
    public String getName() {
        return "NumberObfuscator";
    }

    @Override
    public void transform(boolean pre) { }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) { }

    @Override
    public void processClass(final ClassNode classNode) {
        for(final MethodNode method : new ArrayList<>(classNode.methods)) {
            for (final AbstractInsnNode node : method.instructions.toArray()) {
                if (node instanceof InsnNode) {
                    InsnNode insnNode = (InsnNode) node;
                    if(insnNode.getOpcode() == Opcodes.IMUL) {
                        if (!NodeUtils.isIntegerNumber(insnNode.getPrevious())) continue;

                        int multiplier = NodeUtils.getIntValue(insnNode.getPrevious());
                        if(isShiftable(multiplier)) {
                            method.instructions.set(insnNode.getPrevious(), NodeUtils.generateIntPush(getShifts(multiplier)));
                            method.instructions.set(insnNode, new InsnNode(Opcodes.ISHL));
                        }
                    }
                    if(insnNode.getOpcode() == Opcodes.IDIV) {
                        if (!NodeUtils.isIntegerNumber(insnNode.getPrevious())) continue;

                        int multiplier = NodeUtils.getIntValue(insnNode.getPrevious());
                        if(isShiftable(multiplier)) {
                            method.instructions.set(insnNode.getPrevious(), NodeUtils.generateIntPush(getShifts(multiplier)));
                            method.instructions.set(insnNode, new InsnNode(Opcodes.ISHR));
                        }
                    }
                }
            }

            for(final AbstractInsnNode node : method.instructions.toArray()) {
                if(node instanceof LdcInsnNode) {
                    final LdcInsnNode ldcInsnNode = (LdcInsnNode) node;

                    if(obfuFloats && ldcInsnNode.cst instanceof Float) {
                        if(Fume.fume.obfuscator.isTagged(classNode.name, "keepFloats"))
                            continue;

                        final float v = (float) ldcInsnNode.cst;
                        final int i = (int) v;

                        final InsnList methodInstructions = getInstructions(i);

                        methodInstructions.add(new InsnNode(Opcodes.I2F));

                        final float a = v - i;
                        if(a != 0F) {
                            methodInstructions.add(new LdcInsnNode(a));
                            methodInstructions.add(new InsnNode(Opcodes.FADD));
                        }

                        if(extractToMethod) {
                            // Add return
                            methodInstructions.add(new InsnNode(Opcodes.FRETURN));

                            // Creating integer get method
                            final MethodNode numberMethod = new MethodNode(Modifier.PRIVATE | Modifier.STATIC | Modifier.FINAL, NameUtils.generateMethodName(classNode), "()F", null, null);
                            numberMethod.instructions = methodInstructions;
                            classNode.methods.add(numberMethod);

                            MethodHider.hide(numberMethod);

                            // Replace integer get
                            method.instructions.insert(node, new MethodInsnNode(Opcodes.INVOKESTATIC, classNode.name, numberMethod.name, numberMethod.desc, false));
                        }else
                            method.instructions.insert(node, methodInstructions);

                        method.instructions.remove(node);
                        continue;
                    }

                    if(obfuDoubles && ldcInsnNode.cst instanceof Double) {
                        if(Fume.fume.obfuscator.isTagged(classNode.name, "keepDoubles"))
                            continue;

                        final double v = (double) ldcInsnNode.cst;
                        final int i = (int) v;

                        final InsnList methodInstructions = getInstructions(i);
                        methodInstructions.add(new InsnNode(Opcodes.I2D));

                        final double a = v - i;
                        if(a != 0D) {
                            methodInstructions.add(new LdcInsnNode(a));
                            methodInstructions.add(new InsnNode(Opcodes.DADD));
                        }

                        if(extractToMethod) {
                            // Add return
                            methodInstructions.add(new InsnNode(Opcodes.DRETURN));

                            // Creating integer get method
                            final MethodNode numberMethod = new MethodNode(Modifier.PRIVATE | Modifier.STATIC | Modifier.FINAL, NameUtils.generateMethodName(classNode), "()D", null, null);
                            numberMethod.instructions = methodInstructions;
                            classNode.methods.add(numberMethod);

                            MethodHider.hide(numberMethod);

                            // Replace integer get
                            method.instructions.insert(node, new MethodInsnNode(Opcodes.INVOKESTATIC, classNode.name, numberMethod.name, numberMethod.desc, false));
                        }else
                            method.instructions.insert(node, methodInstructions);

                        method.instructions.remove(node);
                        continue;
                    }
                }

                if(!obfuInteger)
                    continue;

                if(Fume.fume.obfuscator.isTagged(classNode.name, "keepIntegers"))
                    continue;

                if(Fume.fume.obfuscator.isTagged(classNode.name, "keepLongs"))
                    continue;

                int value;

                if(NodeUtils.isIntegerNumber(node)) {
                    value = NodeUtils.getIntValue(node);
                }else
                    continue;

                if(value != 0) {
                    // Building integer get method
                    final InsnList methodInstructions = getInstructions(value);

                    if(extractToMethod) {
                        // Add return
                        methodInstructions.add(new InsnNode(Opcodes.IRETURN));

                        // Creating integer get method
                        final MethodNode numberMethod = new MethodNode(Modifier.PRIVATE | Modifier.STATIC | Modifier.FINAL, NameUtils.generateMethodName(classNode), "()I", null, null);
                        numberMethod.instructions = methodInstructions;
                        classNode.methods.add(numberMethod);

                        MethodHider.hide(numberMethod);

                        // Replace integer get
                        method.instructions.insert(node, new MethodInsnNode(Opcodes.INVOKESTATIC, classNode.name, numberMethod.name, numberMethod.desc, false));
                    }else
                        method.instructions.insert(node, methodInstructions);

                    method.instructions.remove(node);
                }
            }
        }
    }

    private InsnList getInstructions(int value) {
        /*
         * Method 0: FASTEST, longer JIT (just in time) compiling, the length variable of string is predefined
         * Method 1: FAST, XOR is faster than ADD and SUB
         * Method 3: FAST
         */
        InsnList methodInstructions = new InsnList();
        int method;

        if (lenghtMode && (Math.abs(value) < 4 || (!xorMode && !simpleMathMode)))
            method = 0;
        else if (xorMode && (Math.abs(value) < Byte.MAX_VALUE || (!lenghtMode && !simpleMathMode)))
            method = 1;
        else
            method = 2;

        final boolean negative = value < 0;

        if (negative)
            value = -value;

        switch (method) {
            case 0:
                /*
                 * Generates a string.length() statement (e. 4 will be "kfjr".length())
                 */
                methodInstructions.add(new LdcInsnNode(NameUtils.generateSpaceString(value)));
                methodInstructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/String", "length", "()I", false));
                break;
            case 1:
                /*
                 * Generates a XOR statement 20 will be 29 ^ 9 <--- It's random that there a two 9s
                 */
                int A = value;
                int B = random.nextInt(200);
                A = A ^ B;
                methodInstructions.add(NodeUtils.generateIntPush(A));
                methodInstructions.add(NodeUtils.generateIntPush(B));
                methodInstructions.add(new InsnNode(Opcodes.IXOR));
                break;
            default:
                /*
                 * Generates a simple calculation e. 5 + 3 - 2 + 3 = 9
                 */
                final int ADD_1 = random.nextInt(value);
                final int ADD_2 = random.nextInt(value);
                final int ADD_3 = random.nextInt(value);
                final int SUB = (ADD_1 + ADD_2 + ADD_3) - value;

                methodInstructions.add(NodeUtils.generateIntPush(ADD_1));
                methodInstructions.add(NodeUtils.generateIntPush(ADD_2));
                methodInstructions.add(new InsnNode(Opcodes.IADD));
                methodInstructions.add(NodeUtils.generateIntPush(SUB));
                methodInstructions.add(new InsnNode(Opcodes.ISUB));
                methodInstructions.add(NodeUtils.generateIntPush(ADD_3));
                methodInstructions.add(new InsnNode(Opcodes.IADD));
                break;
        }
        if (negative)
            methodInstructions.add(new InsnNode(Opcodes.INEG));
        return methodInstructions;
    }

    public static boolean isShiftable(int i) {
        while (true) {
            if(i % 2 == 0) i /= 2;
            else return false;

            if(i == 1) return true;
        }
    }

    public static int getShifts(int i) {
        int i1 = 0;
        while (true) {
            if(i % 2 == 0) i /= 2;
            else return -1;
            i1++;
            if(i == 1) return i1;
        }
    }
}