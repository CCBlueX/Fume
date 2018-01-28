package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.utils.Callback;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.io.File;
import java.lang.reflect.Modifier;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class InvokeObfuscator implements IProcessor {

    @Override
    public String getName() {
        return "InvokeObfuscator";
    }

    @Override
    public void transform(boolean pre) { }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) { }

    @Override
    public void processClass(final ClassNode classNode) {
        for(final MethodNode method : classNode.methods) {
            for(int index = 0; index < method.instructions.size(); index++) {
                final AbstractInsnNode abstractNode = method.instructions.get(index);

                if(abstractNode instanceof MethodInsnNode) {
                    final MethodInsnNode methodNode = (MethodInsnNode) abstractNode;

                    // TODO: Add support for nonstatic methods in other classes
                    // TODO: Add support for methods with arguments

                    if(Modifier.isStatic(method.access) || !methodNode.desc.equals("()V") || (!methodNode.owner.equals(classNode.name) && methodNode.getOpcode() != Opcodes.INVOKESTATIC))
                        continue;

                    final InsnList list = new InsnList();
                    if(!methodNode.owner.equals(classNode.name)) {
                        list.add(new LdcInsnNode(methodNode.owner.replace('/', '.')));
                        list.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "java/lang/Class", "forName", "(Ljava/lang/String;)Ljava/lang/Class;", false));
                    }else{
                        list.add(new VarInsnNode(Opcodes.ALOAD, 0));
                        list.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/Object", "getClass", "()Ljava/lang/Class;", false));
                    }

                    list.add(new LdcInsnNode(methodNode.name));
                    list.add(new InsnNode(Opcodes.ICONST_0));
                    list.add(new TypeInsnNode(Opcodes.ANEWARRAY, "java/lang/Class"));
                    list.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/Class", "getDeclaredMethod", "(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;", false));
                    list.add(new VarInsnNode(Opcodes.ALOAD, 0));
                    list.add(new InsnNode(Opcodes.ICONST_0));
                    list.add(new TypeInsnNode(Opcodes.ANEWARRAY, "java/lang/Object"));
                    list.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/reflect/Method", "invoke", "(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;", false));
                    list.add(new InsnNode(Opcodes.POP));

                    method.instructions.insert(abstractNode, list);
                    method.instructions.remove(abstractNode);

                    final AbstractInsnNode prevNode = method.instructions.get(index - 1);

                    if(prevNode instanceof VarInsnNode)
                        method.instructions.remove(prevNode);
                }
            }
        }
    }
}