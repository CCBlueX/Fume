package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.Fume;
import net.ccbluex.fume.utils.*;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import javax.xml.bind.DatatypeConverter;
import java.lang.reflect.Modifier;
import java.security.MessageDigest;
import java.util.Random;

import static org.objectweb.asm.Opcodes.*;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class TamperProtection implements IProcessor {

    private String[] next = null;

    private final boolean systemExit;
    private final boolean throwException;

    public TamperProtection(boolean systemExit, boolean throwException) {
        this.systemExit = systemExit;
        this.throwException = throwException;
    }

    @Override
    public String getName() {
        return "TamperProtection";
    }

    @Override
    public void transform(boolean pre) { }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) {
        if(entryNameCallback.getObject().endsWith(".class")) {
            if(Fume.fume.obfuscator.isIgnored(entryNameCallback.getObject().replace(".class", ""), getName()))
                return;

            final ClassNode classNode = ClassUtils.toNode(data.getObject());

            if(Modifier.isInterface(classNode.access))
                return;

            if(Fume.fume.obfuscator.isIgnored(classNode.name, getName()))
                return;

            final String methodName = NameUtils.generateMethodName(classNode);

            // Inject method call
            if(next != null) {
                if(next[0].contains("$")) {
                    try{
                        next = new String[]{classNode.name, createChecksum(data.getObject())};
                    }catch(Exception e) {
                        e.printStackTrace();
                    }
                    return;
                }

                // Inject method call
                MethodNode method = MethodUtils.getMethod(classNode, "<clinit>");

                if(method == null) {
                    method = new MethodNode(Modifier.STATIC, "<clinit>", "()V", null, null);
                    method.instructions.add(new InsnNode(Opcodes.RETURN));
                    classNode.methods.add(method);
                }

                final MethodInsnNode methodInsnNode = new MethodInsnNode(Opcodes.INVOKESTATIC, classNode.name, methodName, "()V", false);

                if(method.instructions.getFirst() == null)
                    method.instructions.add(methodInsnNode);
                else
                    method.instructions.insertBefore(method.instructions.getFirst(), methodInsnNode);

                // Inject check method
                final MethodNode methodNode = new MethodNode(Modifier.PRIVATE | Modifier.STATIC, methodName, "()V", null, null);

                methodNode.visitCode();
                Label l0 = new Label();
                Label l1 = new Label();
                Label l2 = new Label();
                methodNode.visitTryCatchBlock(l0, l1, l2, "java/lang/Exception");
                methodNode.visitLabel(l0);
                methodNode.visitLdcInsn(Type.getType("L" + next[0] + ";"));
                methodNode.visitTypeInsn(NEW, "java/lang/StringBuilder");
                methodNode.visitInsn(DUP);
                methodNode.visitMethodInsn(INVOKESPECIAL, "java/lang/StringBuilder", "<init>", "()V", false);
                methodNode.visitLdcInsn("/");
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuilder", "append", "(Ljava/lang/String;)Ljava/lang/StringBuilder;", false);
                methodNode.visitLdcInsn(Type.getType("L" + next[0] + ";"));
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/lang/Class", "getName", "()Ljava/lang/String;", false);
                methodNode.visitIntInsn(BIPUSH, 46);
                methodNode.visitIntInsn(BIPUSH, 47);
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "replace", "(CC)Ljava/lang/String;", false);
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuilder", "append", "(Ljava/lang/String;)Ljava/lang/StringBuilder;", false);
                methodNode.visitLdcInsn(".class");
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuilder", "append", "(Ljava/lang/String;)Ljava/lang/StringBuilder;", false);
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuilder", "toString", "()Ljava/lang/String;", false);
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/lang/Class", "getResourceAsStream", "(Ljava/lang/String;)Ljava/io/InputStream;", false);
                methodNode.visitVarInsn(ASTORE, 0);
                methodNode.visitIntInsn(SIPUSH, 1024);
                methodNode.visitIntInsn(NEWARRAY, T_BYTE);
                methodNode.visitVarInsn(ASTORE, 1);
                methodNode.visitLdcInsn("MD5");
                methodNode.visitMethodInsn(INVOKESTATIC, "java/security/MessageDigest", "getInstance", "(Ljava/lang/String;)Ljava/security/MessageDigest;", false);
                methodNode.visitVarInsn(ASTORE, 2);
                Label l3 = new Label();
                methodNode.visitLabel(l3);
                methodNode.visitFrame(Opcodes.F_APPEND,3, new Object[] {"java/io/InputStream", "[B", "java/security/MessageDigest"}, 0, null);
                methodNode.visitVarInsn(ALOAD, 0);
                methodNode.visitVarInsn(ALOAD, 1);
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/io/InputStream", "read", "([B)I", false);
                methodNode.visitVarInsn(ISTORE, 3);
                methodNode.visitVarInsn(ILOAD, 3);
                Label l4 = new Label();
                methodNode.visitJumpInsn(IFLE, l4);
                methodNode.visitVarInsn(ALOAD, 2);
                methodNode.visitVarInsn(ALOAD, 1);
                methodNode.visitInsn(ICONST_0);
                methodNode.visitVarInsn(ILOAD, 3);
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/security/MessageDigest", "update", "([BII)V", false);
                methodNode.visitLabel(l4);
                methodNode.visitFrame(Opcodes.F_APPEND,1, new Object[] {Opcodes.INTEGER}, 0, null);
                methodNode.visitVarInsn(ILOAD, 3);
                methodNode.visitInsn(ICONST_M1);
                methodNode.visitJumpInsn(IF_ICMPNE, l3);
                methodNode.visitVarInsn(ALOAD, 0);
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/io/InputStream", "close", "()V", false);
                methodNode.visitVarInsn(ALOAD, 2);
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/security/MessageDigest", "digest", "()[B", false);
                methodNode.visitMethodInsn(INVOKESTATIC, "javax/xml/bind/DatatypeConverter", "printHexBinary", "([B)Ljava/lang/String;", false);
                methodNode.visitVarInsn(ASTORE, 4);
                methodNode.visitVarInsn(ALOAD, 4);
                methodNode.visitLdcInsn(next[1]);
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "equals", "(Ljava/lang/Object;)Z", false);
                methodNode.visitJumpInsn(IFNE, l1);

                if(systemExit) {
                    methodNode.visitInsn(ICONST_1);
                    methodNode.visitMethodInsn(INVOKESTATIC, "java/lang/System", "exit", "(I)V", false);
                }

                if(throwException) {
                    methodNode.visitTypeInsn(Opcodes.NEW, "java/lang/Throwable");
                    methodNode.visitInsn(Opcodes.DUP);
                    methodNode.visitLdcInsn(StringUtils.generateString(new Random().nextInt(10) + 1));
                    methodNode.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Throwable", "<init>", "(Ljava/lang/String;)V", false);
                    methodNode.visitInsn(Opcodes.ATHROW);
                }

                methodNode.visitLabel(l1);
                methodNode.visitFrame(Opcodes.F_FULL, 0, new Object[] {}, 0, new Object[] {});
                Label l5 = new Label();
                methodNode.visitJumpInsn(GOTO, l5);
                methodNode.visitLabel(l2);
                methodNode.visitFrame(Opcodes.F_SAME1, 0, null, 1, new Object[] {"java/lang/Exception"});
                methodNode.visitVarInsn(ASTORE, 0);
                methodNode.visitVarInsn(ALOAD, 0);
                methodNode.visitMethodInsn(INVOKEVIRTUAL, "java/lang/Exception", "printStackTrace", "()V", false);
                methodNode.visitLabel(l5);
                methodNode.visitFrame(Opcodes.F_SAME, 0, null, 0, null);
                methodNode.visitInsn(RETURN);
                methodNode.visitMaxs(4, 5);
                methodNode.visitEnd();

                MethodHider.hide(methodNode);
                FlowObfuscator.processMethod(methodNode, classNode);
                Crasher.processMethod(methodNode);

                classNode.methods.add(methodNode);
            }

            final ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            classNode.accept(classWriter);

            data.setObject(classWriter.toByteArray());

            try{
                next = new String[]{classNode.name, createChecksum(classWriter.toByteArray())};
            }catch(Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void processClass(ClassNode classNode) { }

    private String createChecksum(final byte[] buffer) throws Exception {
        final MessageDigest messageDigest = MessageDigest.getInstance("MD5");
        messageDigest.update(buffer, 0, buffer.length);
        return DatatypeConverter.printHexBinary(messageDigest.digest());
    }
}
