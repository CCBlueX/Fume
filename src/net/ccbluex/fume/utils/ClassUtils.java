package net.ccbluex.fume.utils;

import net.ccbluex.fume.Fume;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.objectweb.asm.Opcodes.*;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class ClassUtils {

    public static ClassNode toNode(final byte[] bytes) {
        final ClassReader classReader = new ClassReader(bytes);
        final ClassNode classNode = new ClassNode();

        classReader.accept(classNode, 0);

        return classNode;
    }

    public static ClassNode toNode(final String className) throws IOException {
        final ClassReader classReader = new ClassReader(Fume.class.getResourceAsStream("/" + className.replace('.', '/') + ".class"));
        final ClassNode classNode = new ClassNode();

        classReader.accept(classNode, 0);

        return classNode;
    }

    public static byte[] toBytes(final ClassNode classNode) {
        final ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        classNode.accept(classWriter);

        return classWriter.toByteArray();
    }

    public static List<AnnotationNode> getAnnotations(final ClassNode classNode) {
        final List<AnnotationNode> annotationNodes = new ArrayList<>();
        if(classNode.visibleAnnotations != null)
            annotationNodes.addAll(classNode.visibleAnnotations);
        if(classNode.invisibleAnnotations != null)
            annotationNodes.addAll(classNode.invisibleAnnotations);
        if(classNode.visibleTypeAnnotations != null)
            annotationNodes.addAll(classNode.visibleTypeAnnotations);
        if(classNode.invisibleTypeAnnotations != null)
            annotationNodes.addAll(classNode.invisibleTypeAnnotations);
        return annotationNodes;
    }

    public static List<AnnotationNode> getAnnotations(final FieldNode classNode) {
        final List<AnnotationNode> annotationNodes = new ArrayList<>();
        if(classNode.visibleAnnotations != null)
            annotationNodes.addAll(classNode.visibleAnnotations);
        if(classNode.invisibleAnnotations != null)
            annotationNodes.addAll(classNode.invisibleAnnotations);
        if(classNode.visibleTypeAnnotations != null)
            annotationNodes.addAll(classNode.visibleTypeAnnotations);
        if(classNode.invisibleTypeAnnotations != null)
            annotationNodes.addAll(classNode.invisibleTypeAnnotations);
        return annotationNodes;
    }
    public static List<AnnotationNode> getAnnotations(final MethodNode classNode) {
        final List<AnnotationNode> annotationNodes = new ArrayList<>();
        if(classNode.visibleAnnotations != null)
            annotationNodes.addAll(classNode.visibleAnnotations);
        if(classNode.invisibleAnnotations != null)
            annotationNodes.addAll(classNode.invisibleAnnotations);
        if(classNode.visibleTypeAnnotations != null)
            annotationNodes.addAll(classNode.visibleTypeAnnotations);
        if(classNode.invisibleTypeAnnotations != null)
            annotationNodes.addAll(classNode.invisibleTypeAnnotations);
        return annotationNodes;
    }

    public static boolean hasStaticMethod(final ClassNode classNode) {
        for(final MethodNode method : classNode.methods)
            if(Modifier.isStatic(method.access))
                return true;

        return false;
    }

    public static String getName(final byte[] bytes) {
        return toNode(bytes).name;
    }

    public static boolean hasFieldName(final ClassNode classNode, final String name) {
        for(final FieldNode fieldNode : classNode.fields)
            if(fieldNode.name.equals(name))
                return true;
        return false;
    }

    public static boolean hasMethodName(final ClassNode classNode, final String name) {
        for(final MethodNode methodNode : classNode.methods)
            if(methodNode.name.equals(name))
                return true;
        return false;
    }

    public static byte[] createClassLoader(final String className) {
        ClassWriter classWriter = new ClassWriter(0);
        MethodVisitor methodVisitor;

        classWriter.visit(52, ACC_PUBLIC + ACC_SUPER, className, null, "java/lang/ClassLoader", null);

        {
            methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
            methodVisitor.visitCode();
            methodVisitor.visitVarInsn(ALOAD, 0);
            methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/ClassLoader", "<init>", "()V", false);
            methodVisitor.visitInsn(RETURN);
            methodVisitor.visitMaxs(1, 1);
            methodVisitor.visitEnd();
        }
        classWriter.visitEnd();

        return classWriter.toByteArray();
    }

    public static boolean hasAnnotationStart(ClassNode classNode, String s) {
        for (AnnotationNode annotation :
                getAnnotations(classNode)) {
            if(annotation.desc.startsWith("L" + s)) return true;
        }
        return false;
    }

    public static boolean hasAnnotationStart(FieldNode classNode, String s) {
        for (AnnotationNode annotation :
                getAnnotations(classNode)) {
            if(annotation.desc.startsWith("L" + s)) return true;
        }
        return false;
    }
    public static boolean hasAnnotationStart(MethodNode classNode, String s) {
        for (AnnotationNode annotation :
                getAnnotations(classNode)) {
            if(annotation.desc.startsWith("L" + s)) return true;
        }
        return false;
    }

}
