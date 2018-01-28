package net.ccbluex.fume.utils;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.lang.reflect.Modifier;

import static org.objectweb.asm.Opcodes.*;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class NodeUtils {

    public static boolean isIntegerNumber(AbstractInsnNode ain) {
        if (ain.getOpcode() == BIPUSH || ain.getOpcode() == SIPUSH) {
            return true;
        }
        if (ain.getOpcode() >= ICONST_M1 && ain.getOpcode() <= ICONST_5) {
            return true;
        }
        if (ain instanceof LdcInsnNode) {
            LdcInsnNode ldc = (LdcInsnNode) ain;
            if (ldc.cst instanceof Integer || ldc.cst instanceof Long) {
                return true;
            }
        }
        return false;
    }

    public static AbstractInsnNode generateIntPush(int i) {
        if (i <= 5 && i >= -1) {
            return new InsnNode(i + 3); //iconst_i
        }
        if (i >= -128 && i <= 127) {
            return new IntInsnNode(BIPUSH, i);
        }

        if (i >= -32768 && i <= 32767) {
            return new IntInsnNode(SIPUSH, i);
        }
        return new LdcInsnNode(i);
    }

    public static int getIntValue(AbstractInsnNode node) {
        if (node.getOpcode() >= ICONST_M1 && node.getOpcode() <= ICONST_5) {
            return node.getOpcode() - 3;
        }
        if (node.getOpcode() == SIPUSH || node.getOpcode() == BIPUSH) {
            return ((IntInsnNode) node).operand;
        }
        return 0;
    }

    public static MethodInsnNode toCallNode(final MethodNode method, final ClassNode classNode) {
        return new MethodInsnNode(Modifier.isStatic(method.access) ? Opcodes.INVOKESTATIC : Opcodes.INVOKEVIRTUAL, classNode.name, method.name, method.desc, false);
    }

    public static InsnList removeFromOpcode(InsnList insnList, int code) {
        for (AbstractInsnNode node :
                insnList.toArray().clone()) {
            if (node.getOpcode() == code) {
                insnList.remove(node);
            }
        }
        return insnList;
    }

    public static boolean isConditionalGoto(AbstractInsnNode abstractInsnNode) {
        return abstractInsnNode.getOpcode() >= Opcodes.IFEQ && abstractInsnNode.getOpcode() <= Opcodes.IF_ACMPNE;
    }

    public static int getFreeSlot(MethodNode method) {
        int max = 0;
        for (AbstractInsnNode ain :
             method.instructions.toArray()) {
            if(ain instanceof VarInsnNode){
                if(((VarInsnNode) ain).var > max) {
                    max = ((VarInsnNode) ain).var;
                }
            }
        }
        return max + 1;
    }
}