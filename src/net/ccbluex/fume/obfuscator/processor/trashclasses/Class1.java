package net.ccbluex.fume.obfuscator.processor.trashclasses;

import net.ccbluex.fume.utils.NameUtils;
import org.objectweb.asm.*;

import static org.objectweb.asm.Opcodes.*;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 * <p>
 * Fume - By CCBlueX(Izuna)
 */
public class Class1 implements ITrashClass {

    @Override
    public byte[] generateClass(String className) {
        ClassWriter classWriter = new ClassWriter(0);
        MethodVisitor methodVisitor;

        classWriter.visit(52, ACC_PUBLIC + ACC_SUPER, className, null, "java/lang/Object", null);

        {
            methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
            methodVisitor.visitCode();
            methodVisitor.visitVarInsn(ALOAD, 0);
            methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
            methodVisitor.visitInsn(RETURN);
            methodVisitor.visitMaxs(1, 1);
            methodVisitor.visitEnd();
        }

        {
            methodVisitor = classWriter.visitMethod(ACC_PUBLIC, NameUtils.generateMethodName(className), "()[I", null, null);
            methodVisitor.visitCode();
            methodVisitor.visitInsn(ICONST_5);
            methodVisitor.visitVarInsn(ISTORE, 1);
            methodVisitor.visitInsn(ICONST_5);
            methodVisitor.visitVarInsn(ISTORE, 2);
            methodVisitor.visitVarInsn(ILOAD, 1);
            methodVisitor.visitInsn(ICONST_2);
            methodVisitor.visitInsn(IMUL);
            methodVisitor.visitVarInsn(ISTORE, 1);
            methodVisitor.visitVarInsn(ILOAD, 2);
            methodVisitor.visitInsn(ICONST_0);
            methodVisitor.visitInsn(IMUL);
            methodVisitor.visitVarInsn(ISTORE, 2);
            methodVisitor.visitInsn(ICONST_0);
            methodVisitor.visitVarInsn(ISTORE, 3);
            Label l0 = new Label();
            methodVisitor.visitLabel(l0);
            methodVisitor.visitFrame(Opcodes.F_APPEND, 3, new Object[]{Opcodes.INTEGER, Opcodes.INTEGER, Opcodes.INTEGER}, 0, null);
            methodVisitor.visitVarInsn(ILOAD, 3);
            methodVisitor.visitVarInsn(ILOAD, 1);
            Label l1 = new Label();
            methodVisitor.visitJumpInsn(IF_ICMPGE, l1);
            methodVisitor.visitIincInsn(2, 1);
            methodVisitor.visitIincInsn(3, 1);
            methodVisitor.visitJumpInsn(GOTO, l0);
            methodVisitor.visitLabel(l1);
            methodVisitor.visitFrame(Opcodes.F_CHOP, 1, null, 0, null);
            methodVisitor.visitVarInsn(ILOAD, 2);
            methodVisitor.visitInsn(ICONST_5);
            methodVisitor.visitInsn(IXOR);
            methodVisitor.visitVarInsn(ISTORE, 2);
            methodVisitor.visitVarInsn(ILOAD, 2);
            methodVisitor.visitVarInsn(ISTORE, 1);
            methodVisitor.visitIincInsn(1, -1);
            methodVisitor.visitIincInsn(1, 10);
            methodVisitor.visitVarInsn(ILOAD, 1);
            methodVisitor.visitVarInsn(ILOAD, 2);
            methodVisitor.visitInsn(IADD);
            methodVisitor.visitVarInsn(ISTORE, 1);
            methodVisitor.visitVarInsn(ILOAD, 2);
            methodVisitor.visitVarInsn(ILOAD, 1);
            methodVisitor.visitInsn(ISUB);
            methodVisitor.visitVarInsn(ISTORE, 2);
            methodVisitor.visitVarInsn(ILOAD, 2);
            methodVisitor.visitLdcInsn(2147483647);
            methodVisitor.visitInsn(IXOR);
            methodVisitor.visitVarInsn(ISTORE, 2);
            methodVisitor.visitIntInsn(BIPUSH, 50);
            methodVisitor.visitVarInsn(ISTORE, 3);
            Label l2 = new Label();
            methodVisitor.visitLabel(l2);
            methodVisitor.visitFrame(Opcodes.F_APPEND, 1, new Object[]{Opcodes.INTEGER}, 0, null);
            methodVisitor.visitVarInsn(ILOAD, 3);
            Label l3 = new Label();
            methodVisitor.visitJumpInsn(IFLE, l3);
            methodVisitor.visitIincInsn(2, -1);
            methodVisitor.visitIincInsn(3, -1);
            methodVisitor.visitJumpInsn(GOTO, l2);
            methodVisitor.visitLabel(l3);
            methodVisitor.visitFrame(Opcodes.F_CHOP, 1, null, 0, null);
            methodVisitor.visitVarInsn(ILOAD, 1);
            methodVisitor.visitVarInsn(ISTORE, 3);
            Label l4 = new Label();
            methodVisitor.visitLabel(l4);
            methodVisitor.visitFrame(Opcodes.F_APPEND, 1, new Object[]{Opcodes.INTEGER}, 0, null);
            methodVisitor.visitVarInsn(ILOAD, 3);
            methodVisitor.visitVarInsn(ILOAD, 2);
            Label l5 = new Label();
            methodVisitor.visitJumpInsn(IF_ICMPLE, l5);
            methodVisitor.visitVarInsn(ILOAD, 3);
            methodVisitor.visitVarInsn(ISTORE, 1);
            methodVisitor.visitIincInsn(3, -1);
            methodVisitor.visitJumpInsn(GOTO, l4);
            methodVisitor.visitLabel(l5);
            methodVisitor.visitFrame(Opcodes.F_CHOP, 1, null, 0, null);
            methodVisitor.visitInsn(ICONST_2);
            methodVisitor.visitIntInsn(NEWARRAY, T_INT);
            methodVisitor.visitInsn(DUP);
            methodVisitor.visitInsn(ICONST_0);
            methodVisitor.visitVarInsn(ILOAD, 1);
            methodVisitor.visitInsn(IASTORE);
            methodVisitor.visitInsn(DUP);
            methodVisitor.visitInsn(ICONST_1);
            methodVisitor.visitVarInsn(ILOAD, 2);
            methodVisitor.visitInsn(IASTORE);
            methodVisitor.visitInsn(ARETURN);
            methodVisitor.visitMaxs(4, 4);
            methodVisitor.visitEnd();
        }
        classWriter.visitEnd();

        return classWriter.toByteArray();
    }
}
