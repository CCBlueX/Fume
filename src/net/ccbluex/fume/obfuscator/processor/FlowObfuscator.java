package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.utils.Callback;
import net.ccbluex.fume.utils.NameUtils;
import net.ccbluex.fume.utils.NodeUtils;
import org.objectweb.asm.Label;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.HashMap;
import java.util.Random;

import static org.objectweb.asm.Opcodes.*;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume-Obfuscator - By CCBlueX(Izuna / superblaubeere27)
 */
public class FlowObfuscator implements IProcessor {

    private static final Random random = new Random();

    private static boolean gotoIfs = true;
    private static boolean swapPop = true;
    private static boolean stringPush = true;
    private static boolean intPush = true;
    private static boolean badPop = true;
    private static boolean forFucker = true;
    private static boolean nullify = true;
    private static boolean slotWork = true;

    public FlowObfuscator(boolean gotoIfs, boolean swapPop, boolean stringPush, boolean intPush, boolean badPop, boolean forFucker, boolean nullify, boolean slotWork) {
        FlowObfuscator.gotoIfs = gotoIfs;
        FlowObfuscator.swapPop = swapPop;
        FlowObfuscator.stringPush = stringPush;
        FlowObfuscator.intPush = intPush;
        FlowObfuscator.badPop = badPop;
        FlowObfuscator.forFucker = forFucker;
        FlowObfuscator.nullify = nullify;
        FlowObfuscator.slotWork = slotWork;
    }

    @Override
    public String getName() {
        return "FlowObfuscator";
    }

    @Override
    public void transform(boolean pre) { }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) { }

    @Override
    public void processClass(ClassNode classNode) {
        for(final MethodNode method : classNode.methods)
            processMethod(method, classNode);
    }

    static void processMethod(MethodNode method, ClassNode clazz) {
        processMethod(method, clazz, gotoIfs, swapPop, stringPush, intPush, badPop, forFucker, nullify, slotWork);
    }

    static void processMethod(MethodNode method, ClassNode clazz, boolean gotoIfs, boolean swapPop, boolean stringPush, boolean intPush, boolean badPop, boolean forFucker, boolean nullify, boolean slotWork) {
        LabelNode startLabel = null;
        LabelNode endLabel = null;
        int slot = 0;

        for(final AbstractInsnNode abstractInsnNode : method.instructions.toArray().clone()) {
            if(abstractInsnNode instanceof LabelNode) {
                LabelNode insnNode = (LabelNode) abstractInsnNode;
                if(startLabel == null)
                    startLabel = insnNode;
                endLabel = insnNode;
            }

            if(abstractInsnNode instanceof VarInsnNode) {
                VarInsnNode insnNode = (VarInsnNode) abstractInsnNode;

                if(insnNode.var >= slot)
                    slot = insnNode.var;
            }
        }
        slot += 1;

        final boolean slotWorks = startLabel != null && endLabel != null && slotWork;

        if(slotWorks)
            method.localVariables.add(new LocalVariableNode(NameUtils.generateLocalVariableName(clazz.name, method.name), "I", null, startLabel, endLabel, slot));

        for(final AbstractInsnNode abstractInsnNode : method.instructions.toArray().clone()) {
            final int opcode = abstractInsnNode.getOpcode();

            if(NodeUtils.isIntegerNumber(abstractInsnNode) && !(abstractInsnNode instanceof LdcInsnNode) && slotWorks) {
                final InsnList toAdd = new InsnList();
                toAdd.add(abstractInsnNode.clone(new HashMap<>()));
                toAdd.add(new VarInsnNode(ISTORE, slot));
                toAdd.add(new VarInsnNode(ILOAD, slot));
                method.instructions.insert(abstractInsnNode, toAdd);
                method.instructions.remove(abstractInsnNode);
            }

            if(abstractInsnNode instanceof JumpInsnNode) {
                if(forFucker && abstractInsnNode.getOpcode() >= Opcodes.IFEQ && abstractInsnNode.getOpcode() <= Opcodes.IF_ICMPLE) { //TODO Add GUI options
                    final LabelNode start = new LabelNode(new Label());
                    final LabelNode end = new LabelNode(new Label());

                    final InsnList toAdd = new InsnList();
                    toAdd.add(start);
                    toAdd.add(getRequiredStatements(abstractInsnNode) == 1 ? new FrameNode(Opcodes.F_SAME1, 0, null, 1, new Object[]{Opcodes.INTEGER}) : new FrameNode(Opcodes.F_SAME1, 0, null, 2, new Object[]{Opcodes.INTEGER, Opcodes.INTEGER}));
                    toAdd.add(NodeUtils.removeFromOpcode(ifGoto(end), Opcodes.ATHROW));
                    toAdd.add(new InsnNode(Opcodes.POP));
                    toAdd.add(new JumpInsnNode(Opcodes.GOTO, start));
                    toAdd.add(end);
                    toAdd.add(getRequiredStatements(abstractInsnNode) == 1 ? new FrameNode(Opcodes.F_SAME1, 0, null, 1, new Object[]{Opcodes.INTEGER}) : new FrameNode(Opcodes.F_SAME1, 0, null, 2, new Object[]{Opcodes.INTEGER, Opcodes.INTEGER}));
                    method.instructions.insertBefore(abstractInsnNode, toAdd);
                }

                if(gotoIfs) {
                    final JumpInsnNode jumpInsnNode = (JumpInsnNode) abstractInsnNode;

                    if(jumpInsnNode.getOpcode() == Opcodes.GOTO) {
                        final InsnList insnList = new InsnList();
                        insnList.add(ifGoto(jumpInsnNode.label));
                        method.instructions.insert(jumpInsnNode, insnList);
                        method.instructions.remove(jumpInsnNode);
                    }
                }
            }

            if(badPop && abstractInsnNode instanceof VarInsnNode && (opcode == Opcodes.ALOAD || opcode == ILOAD || opcode == Opcodes.FLOAD)) {
                final VarInsnNode varInsnNode = (VarInsnNode) abstractInsnNode;

                method.instructions.insert(varInsnNode, new InsnNode(Opcodes.POP2));
                method.instructions.insertBefore(varInsnNode, new VarInsnNode(opcode, varInsnNode.var));
                method.instructions.insertBefore(varInsnNode, new VarInsnNode(opcode, varInsnNode.var));
            }

            if(swapPop && NodeUtils.isIntegerNumber(abstractInsnNode)) {
                final InsnList insnList = new InsnList();
                insnList.add(abstractInsnNode.clone(new HashMap<>()));
                insnList.add(abstractInsnNode.clone(new HashMap<>()));
                if(random.nextBoolean())
                    insnList.add(new InsnNode(Opcodes.SWAP));
                insnList.add(new InsnNode(Opcodes.POP));
                method.instructions.insert(abstractInsnNode, insnList);
                method.instructions.remove(abstractInsnNode);
            }

            if((stringPush || intPush) && (abstractInsnNode instanceof FieldInsnNode || abstractInsnNode instanceof MethodInsnNode)) {
                final InsnList toAdd = new InsnList();

                if(stringPush)
                    toAdd.add(generateStringPush());

                if(intPush)
                    toAdd.add(generateIntPushStatement());

                toAdd.add(new InsnNode(stringPush && intPush ? Opcodes.POP2 : Opcodes.POP));

                if(slotWorks) {
                    toAdd.add(NodeUtils.generateIntPush(random.nextInt(6) - 1));
                    toAdd.add(new VarInsnNode(ISTORE, slot));
                }

                toAdd.add(abstractInsnNode.clone(new HashMap<>()));
                method.instructions.insert(abstractInsnNode, toAdd);
                method.instructions.remove(abstractInsnNode);
            }

            if(nullify && (opcode >= Opcodes.IRETURN && opcode <= Opcodes.RETURN)) {
                final InsnList insnList = new InsnList();

                for(final LocalVariableNode localVariableNode : method.localVariables) {
                    insnList.add(new InsnNode(Opcodes.ACONST_NULL));
                    insnList.add(new VarInsnNode(Opcodes.ASTORE, localVariableNode.index));
                }

                method.instructions.insertBefore(abstractInsnNode, insnList);
            }
        }
    }

    private static int getRequiredStatements(AbstractInsnNode abstractInsnNode) {
        if (abstractInsnNode.getOpcode() >= Opcodes.IF_ICMPEQ && abstractInsnNode.getOpcode() <= Opcodes.IF_ACMPNE)
            return 2;
        return 1;
    }

    private static InsnList generateIntPushStatement() {
        InsnList list = new InsnList();
        list.add(NodeUtils.generateIntPush(random.nextInt(7)));
        return list;
    }

    private static InsnList generateStringPush() {
        InsnList list = new InsnList();
        list.add(new LdcInsnNode(NameUtils.generateSpaceString(random.nextInt(3) + 1)));
        list.add(new MethodInsnNode(INVOKEVIRTUAL, "java/lang/String", "length", "()I", false));
        return list;
    }

    private static InsnList ifGoto(LabelNode label) {
        final InsnList insnList = new InsnList();

        int i = random.nextInt(5);

        switch(i) {
            case 0: {
                int first;
                int second;

                do{
                    first = random.nextInt(6) - 1;
                    second = random.nextInt(6) - 1;
                }while(second == first);

                insnList.add(NodeUtils.generateIntPush(first));
                insnList.add(NodeUtils.generateIntPush(second));
                insnList.add(new JumpInsnNode(Opcodes.IF_ICMPNE, label));
                insnList.add(new InsnNode(Opcodes.ACONST_NULL));
                insnList.add(new InsnNode(Opcodes.ATHROW));
                break;
            }
            case 1: {
                int first;
                int second;

                do{
                    first = random.nextInt(6) - 1;
                    second = random.nextInt(6) - 1;
                }while(second != first);

                insnList.add(NodeUtils.generateIntPush(first));
                insnList.add(NodeUtils.generateIntPush(second));
                insnList.add(new JumpInsnNode(Opcodes.IF_ICMPEQ, label));
                insnList.add(new InsnNode(Opcodes.ACONST_NULL));
                insnList.add(new InsnNode(Opcodes.ATHROW));
                break;
            }
            case 2: {
                int first;
                int second;

                do{
                    first = random.nextInt(6) - 1;
                    second = random.nextInt(6) - 1;
                }while(first >= second);

                insnList.add(NodeUtils.generateIntPush(first));
                insnList.add(NodeUtils.generateIntPush(second));
                insnList.add(new JumpInsnNode(Opcodes.IF_ICMPLT, label));
                insnList.add(new InsnNode(Opcodes.ACONST_NULL));
                insnList.add(new InsnNode(Opcodes.ATHROW));
                break;
            }
            case 3: {
                int first;
                int second;

                do{
                    first = random.nextInt(6) - 1;
                    second = random.nextInt(6) - 1;
                }while(first < second);

                insnList.add(NodeUtils.generateIntPush(first));
                insnList.add(NodeUtils.generateIntPush(second));
                insnList.add(new JumpInsnNode(Opcodes.IF_ICMPGE, label));
                insnList.add(new InsnNode(Opcodes.ACONST_NULL));
                insnList.add(new InsnNode(Opcodes.ATHROW));
                break;
            }
            case 4: {
                int first;
                int second;

                do{
                    first = random.nextInt(6) - 1;
                    second = random.nextInt(6) - 1;
                }while(first <= second);

                insnList.add(NodeUtils.generateIntPush(first));
                insnList.add(NodeUtils.generateIntPush(second));
                insnList.add(new JumpInsnNode(Opcodes.IF_ICMPGT, label));
                insnList.add(new InsnNode(Opcodes.ACONST_NULL));
                insnList.add(new InsnNode(Opcodes.ATHROW));
                break;
            }
            case 5: {
                int first;
                int second;

                do{
                    first = random.nextInt(6) - 1;
                    second = random.nextInt(6) - 1;
                }while(first > second);

                insnList.add(NodeUtils.generateIntPush(first));
                insnList.add(NodeUtils.generateIntPush(second));
                insnList.add(new JumpInsnNode(Opcodes.IF_ICMPLE, label));
                insnList.add(new InsnNode(Opcodes.ACONST_NULL));
                insnList.add(new InsnNode(Opcodes.ATHROW));
                break;
            }
        }
        return insnList;
    }
}
