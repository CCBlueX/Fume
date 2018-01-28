package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.utils.Callback;
import net.ccbluex.fume.utils.NodeUtils;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

/**
 * Copyright © 2015 - 2018 | CCBlueX | All rights reserved.
 * <p>
 * Fume - By CCBlueX(Izuna)
 */
public class Optimizer implements IProcessor {

    @Override
    public String getName() {
        return "Optimizer";
    }

    @Override
    public void transform(boolean pre) {

    }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) {

    }

    @Override
    public void processClass(ClassNode classNode) {
        for(final MethodNode methodNode : classNode.methods) {
            final AbstractInsnNode[] nodes = methodNode.instructions.toArray();

            for(int i = 0; i < nodes.length; i++) {
                try {
                    final AbstractInsnNode node = nodes[i];

                    if(nodes.length <= i + 1)
                        break;

                    if(node instanceof LdcInsnNode) {
                        final LdcInsnNode ldcInsnNode = (LdcInsnNode) node;
                        final AbstractInsnNode nextNode = nodes[i + 1];

                        if(ldcInsnNode.cst instanceof String) {
                            if(nextNode instanceof MethodInsnNode) {
                                final MethodInsnNode methodInsnNode = (MethodInsnNode) nextNode;

                                if(isMethod(methodInsnNode, Opcodes.INVOKEVIRTUAL, "java/lang/String", "toLowerCase", "()Ljava/lang/String;")) {
                                    ldcInsnNode.cst = ((String) ldcInsnNode.cst).toLowerCase();
                                    methodNode.instructions.remove(nextNode);
                                    i++;
                                }

                                if(isMethod(methodInsnNode, Opcodes.INVOKEVIRTUAL, "java/lang/String", "toUpperCase", "()Ljava/lang/String;")) {
                                    ldcInsnNode.cst = ((String) ldcInsnNode.cst).toUpperCase();
                                    methodNode.instructions.remove(nextNode);
                                    i++;
                                }

                                if(isMethod(methodInsnNode, Opcodes.INVOKEVIRTUAL, "java/lang/String", "length", "()I")) {
                                    methodNode.instructions.insert(node, NodeUtils.generateIntPush(((String) ldcInsnNode.cst).length()));
                                    methodNode.instructions.remove(node);
                                    methodNode.instructions.remove(nextNode);
                                    i++;
                                }

                                if(isMethod(methodInsnNode, Opcodes.INVOKESTATIC, "java/lang/Integer", "parseInt", "(Ljava/lang/String;)I")) {
                                    methodNode.instructions.insert(node, NodeUtils.generateIntPush(Integer.parseInt((String) ldcInsnNode.cst)));
                                    methodNode.instructions.remove(node);
                                    methodNode.instructions.remove(nextNode);
                                    i++;
                                }
                            }
                        }
                    }

                    if(NodeUtils.isIntegerNumber(node)) {
                        final int intValue = NodeUtils.getIntValue(node);
                        final AbstractInsnNode nextNode = nodes[i + 1];

                        if(nextNode instanceof MethodInsnNode) {
                            final MethodInsnNode methodInsnNode = (MethodInsnNode) nextNode;

                            if(isMethod(methodInsnNode, Opcodes.INVOKESTATIC, "java/lang/Integer", "toBinaryString", "(I)Ljava/lang/String;")) {
                                methodNode.instructions.insert(node, new LdcInsnNode(Integer.toBinaryString(intValue)));
                                methodNode.instructions.remove(node);
                                methodNode.instructions.remove(nextNode);
                                i++;
                            }

                            if(isMethod(methodInsnNode, Opcodes.INVOKESTATIC, "java/lang/Integer", "toHexString", "(I)Ljava/lang/String;")) {
                                methodNode.instructions.insert(node, new LdcInsnNode(Integer.toHexString(intValue)));
                                methodNode.instructions.remove(node);
                                methodNode.instructions.remove(nextNode);
                                i++;
                            }

                            if(isMethod(methodInsnNode, Opcodes.INVOKESTATIC, "java/lang/Integer", "toOctalString", "(I)Ljava/lang/String;")) {
                                methodNode.instructions.insert(node, new LdcInsnNode(Integer.toOctalString(intValue)));
                                methodNode.instructions.remove(node);
                                methodNode.instructions.remove(nextNode);
                                i++;
                            }

                            if(isMethod(methodInsnNode, Opcodes.INVOKESTATIC, "java/lang/Integer", "toString", "(I)Ljava/lang/String;")) {
                                methodNode.instructions.insert(node, new LdcInsnNode(Integer.toString(intValue)));
                                methodNode.instructions.remove(node);
                                methodNode.instructions.remove(nextNode);
                                i++;
                            }
                        }
                    }
                }catch(final Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private boolean isMethod(final MethodInsnNode node, final int opcode, final String owner, final String name, final String desc) {
        return node.getOpcode() == opcode && node.owner.equals(owner) && node.name.equals(name) && node.desc.equals(desc);
    }
}