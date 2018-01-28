package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.Fume;
import net.ccbluex.fume.utils.Callback;
import net.ccbluex.fume.utils.ClassUtils;
import net.ccbluex.fume.utils.NameUtils;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.ClassNode;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import static org.objectweb.asm.Opcodes.*;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 * <p>
 * Fume - By CCBlueX(Izuna)
 */
public class Packager implements IProcessor {

    private final Map<String, byte[]> byteCodes = new HashMap<>();
    private String className;
    private String mainClass = null;
    
    @Override
    public String getName() {
        return "Packager";
    }

    @Override
    public void transform(boolean pre) {
        if(pre) {
            className = NameUtils.generateClassName();
            return;
        }

        Fume.LOGGER.info("Packaging classes...");

        if(mainClass == null)
            throw new NullPointerException("(Packager) Main-Class is null");

        for(Iterator<String> iterator = Fume.fume.obfuscator.files.keySet().iterator(); iterator.hasNext(); ) {
            final String entryName = iterator.next();

            if(entryName.endsWith(".class")) {
                // Read
                final ClassReader classReader = new ClassReader(Fume.fume.obfuscator.files.get(entryName));
                final ClassNode classNode = new ClassNode();

                classReader.accept(classNode, 0);

                iterator.remove();
            }
        }

        Fume.fume.obfuscator.files.put(className + ".class", getPackager(className, mainClass));

        final StringBuilder stringBuilder = new StringBuilder();

        byteCodes.forEach((s, bytes) -> {
            final StringBuilder byteBuilder = new StringBuilder();

            for(final byte b : bytes)
                byteBuilder.append(b).append(":");

            stringBuilder.append(s.replace('/', '.')).append(">").append(byteBuilder.toString().substring(0, byteBuilder.length() - 1)).append("\n");
        });

        try{
            Fume.fume.obfuscator.files.put("classes", stringBuilder.toString().getBytes("UTF-8"));
        }catch(UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        Fume.LOGGER.info("Done");
    }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) {
        final byte[] entryData = data.getObject();
        final String entryName = entryNameCallback.getObject();

        if(entryName.endsWith(".class")) {
            byteCodes.put(ClassUtils.getName(entryData), entryData);
        }else if(entryName.equals("META-INF/MANIFEST.MF")) {
            final String s = new String(entryData);
            final StringBuilder stringBuilder = new StringBuilder();

            for(final String line : s.split("\n")) {
                if(line.startsWith("Main-Class: ")) {
                    mainClass = line.replace("Main-Class: ", "").replace("\r", "");
                    stringBuilder.append("Main-Class: ").append(className).append("\n");
                    continue;
                }

                stringBuilder.append(line).append("\n");
            }

            try{
                data.setObject(stringBuilder.toString().getBytes("UTF-8"));
            }catch(UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void processClass(ClassNode classNode) { }

    private byte[] getPackager(final String className, final String mainClass) {
        final String loadMethodName = NameUtils.generateMethodName(className);
        final String getMethodName = NameUtils.generateMethodName(className);
        final String classMapName = NameUtils.generateFieldName(className);

        ClassWriter classWriter = new ClassWriter(0);
        FieldVisitor fieldVisitor;
        MethodVisitor methodVisitor;

        classWriter.visit(52, ACC_PUBLIC + ACC_SUPER, className, null, "java/lang/ClassLoader", null);

        {
            fieldVisitor = classWriter.visitField(ACC_PRIVATE, classMapName, "Ljava/util/Map;", "Ljava/util/Map;>;", null);
            fieldVisitor.visitEnd();
        }
        {
            methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
            methodVisitor.visitCode();
            methodVisitor.visitVarInsn(ALOAD, 0);
            methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/ClassLoader", "<init>", "()V", false);
            methodVisitor.visitVarInsn(ALOAD, 0);
            methodVisitor.visitTypeInsn(NEW, "java/util/HashMap");
            methodVisitor.visitInsn(DUP);
            methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/util/HashMap", "<init>", "()V", false);
            methodVisitor.visitFieldInsn(PUTFIELD, className, classMapName, "Ljava/util/Map;");
            methodVisitor.visitInsn(RETURN);
            methodVisitor.visitMaxs(3, 1);
            methodVisitor.visitEnd();
        }
        {
            methodVisitor = classWriter.visitMethod(ACC_PUBLIC + ACC_STATIC, "main", "([Ljava/lang/String;)V", null, new String[] { "java/io/IOException", "java/lang/IllegalAccessException", "java/lang/IllegalArgumentException", "java/lang/reflect/InvocationTargetException", "java/lang/NoSuchMethodException", "java/lang/SecurityException" });
            methodVisitor.visitCode();
            methodVisitor.visitTypeInsn(NEW, className);
            methodVisitor.visitInsn(DUP);
            methodVisitor.visitMethodInsn(INVOKESPECIAL, className, "<init>", "()V", false);
            methodVisitor.visitVarInsn(ASTORE, 1);
            methodVisitor.visitTypeInsn(NEW, "java/io/BufferedReader");
            methodVisitor.visitInsn(DUP);
            methodVisitor.visitTypeInsn(NEW, "java/io/InputStreamReader");
            methodVisitor.visitInsn(DUP);
            methodVisitor.visitLdcInsn(Type.getType("L" + className +";"));
            methodVisitor.visitLdcInsn("/classes");
            methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/Class", "getResourceAsStream", "(Ljava/lang/String;)Ljava/io/InputStream;", false);
            methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/io/InputStreamReader", "<init>", "(Ljava/io/InputStream;)V", false);
            methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/io/BufferedReader", "<init>", "(Ljava/io/Reader;)V", false);
            methodVisitor.visitVarInsn(ASTORE, 2);
            Label l0 = new Label();
            methodVisitor.visitLabel(l0);
            methodVisitor.visitFrame(Opcodes.F_APPEND,2, new Object[] {className, "java/io/BufferedReader"}, 0, null);
            methodVisitor.visitVarInsn(ALOAD, 2);
            methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/io/BufferedReader", "readLine", "()Ljava/lang/String;", false);
            methodVisitor.visitInsn(DUP);
            methodVisitor.visitVarInsn(ASTORE, 3);
            Label l1 = new Label();
            methodVisitor.visitJumpInsn(IFNULL, l1);
            methodVisitor.visitVarInsn(ALOAD, 3);
            methodVisitor.visitLdcInsn(">");
            methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "split", "(Ljava/lang/String;)[Ljava/lang/String;", false);
            methodVisitor.visitVarInsn(ASTORE, 4);
            methodVisitor.visitVarInsn(ALOAD, 4);
            methodVisitor.visitInsn(ICONST_0);
            methodVisitor.visitInsn(AALOAD);
            methodVisitor.visitVarInsn(ASTORE, 5);
            methodVisitor.visitVarInsn(ALOAD, 4);
            methodVisitor.visitInsn(ICONST_1);
            methodVisitor.visitInsn(AALOAD);
            methodVisitor.visitLdcInsn(":");
            methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "split", "(Ljava/lang/String;)[Ljava/lang/String;", false);
            methodVisitor.visitVarInsn(ASTORE, 6);
            methodVisitor.visitVarInsn(ALOAD, 6);
            methodVisitor.visitInsn(ARRAYLENGTH);
            methodVisitor.visitIntInsn(NEWARRAY, T_BYTE);
            methodVisitor.visitVarInsn(ASTORE, 7);
            methodVisitor.visitInsn(ICONST_0);
            methodVisitor.visitVarInsn(ISTORE, 8);
            Label l2 = new Label();
            methodVisitor.visitLabel(l2);
            methodVisitor.visitFrame(Opcodes.F_FULL, 9, new Object[] {"[Ljava/lang/String;", className, "java/io/BufferedReader", "java/lang/String", "[Ljava/lang/String;", "java/lang/String", "[Ljava/lang/String;", "[B", Opcodes.INTEGER}, 0, new Object[] {});
            methodVisitor.visitVarInsn(ILOAD, 8);
            methodVisitor.visitVarInsn(ALOAD, 6);
            methodVisitor.visitInsn(ARRAYLENGTH);
            Label l3 = new Label();
            methodVisitor.visitJumpInsn(IF_ICMPGE, l3);
            methodVisitor.visitVarInsn(ALOAD, 7);
            methodVisitor.visitVarInsn(ILOAD, 8);
            methodVisitor.visitVarInsn(ALOAD, 6);
            methodVisitor.visitVarInsn(ILOAD, 8);
            methodVisitor.visitInsn(AALOAD);
            methodVisitor.visitMethodInsn(INVOKESTATIC, "java/lang/Byte", "parseByte", "(Ljava/lang/String;)B", false);
            methodVisitor.visitInsn(BASTORE);
            methodVisitor.visitIincInsn(8, 1);
            methodVisitor.visitJumpInsn(GOTO, l2);
            methodVisitor.visitLabel(l3);
            methodVisitor.visitFrame(Opcodes.F_CHOP,1, null, 0, null);
            methodVisitor.visitVarInsn(ALOAD, 1);
            methodVisitor.visitVarInsn(ALOAD, 5);
            methodVisitor.visitVarInsn(ALOAD, 7);
            methodVisitor.visitMethodInsn(INVOKEVIRTUAL, className, loadMethodName, "(Ljava/lang/String;[B)V", false);
            methodVisitor.visitJumpInsn(GOTO, l0);
            methodVisitor.visitLabel(l1);
            methodVisitor.visitFrame(Opcodes.F_FULL, 4, new Object[] {"[Ljava/lang/String;", className, "java/io/BufferedReader", "java/lang/String"}, 0, new Object[] {});
            methodVisitor.visitVarInsn(ALOAD, 1);
            methodVisitor.visitLdcInsn(mainClass);
            methodVisitor.visitMethodInsn(INVOKEVIRTUAL, className, getMethodName, "(Ljava/lang/String;)Ljava/lang/Class;", false);
            methodVisitor.visitLdcInsn("main");
            methodVisitor.visitInsn(ICONST_1);
            methodVisitor.visitTypeInsn(ANEWARRAY, "java/lang/Class");
            methodVisitor.visitInsn(DUP);
            methodVisitor.visitInsn(ICONST_0);
            methodVisitor.visitLdcInsn(Type.getType("[Ljava/lang/String;"));
            methodVisitor.visitInsn(AASTORE);
            methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/Class", "getMethod", "(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;", false);
            methodVisitor.visitVarInsn(ALOAD, 2);
            methodVisitor.visitInsn(ICONST_1);
            methodVisitor.visitTypeInsn(ANEWARRAY, "java/lang/Object");
            methodVisitor.visitInsn(DUP);
            methodVisitor.visitInsn(ICONST_0);
            methodVisitor.visitVarInsn(ALOAD, 0);
            methodVisitor.visitInsn(AASTORE);
            methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/reflect/Method", "invoke", "(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;", false);
            methodVisitor.visitInsn(POP);
            methodVisitor.visitInsn(RETURN);
            methodVisitor.visitMaxs(6, 9);
            methodVisitor.visitEnd();
        }
        {
            methodVisitor = classWriter.visitMethod(ACC_PUBLIC, loadMethodName, "(Ljava/lang/String;[B)V", null, null);
            methodVisitor.visitCode();
            methodVisitor.visitVarInsn(ALOAD, 0);
            methodVisitor.visitFieldInsn(GETFIELD, className, classMapName, "Ljava/util/Map;");
            methodVisitor.visitVarInsn(ALOAD, 1);
            methodVisitor.visitVarInsn(ALOAD, 0);
            methodVisitor.visitVarInsn(ALOAD, 1);
            methodVisitor.visitVarInsn(ALOAD, 2);
            methodVisitor.visitInsn(ICONST_0);
            methodVisitor.visitVarInsn(ALOAD, 2);
            methodVisitor.visitInsn(ARRAYLENGTH);
            methodVisitor.visitMethodInsn(INVOKEVIRTUAL, className, "defineClass", "(Ljava/lang/String;[BII)Ljava/lang/Class;", false);
            methodVisitor.visitMethodInsn(INVOKEINTERFACE, "java/util/Map", "put", "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", true);
            methodVisitor.visitInsn(POP);
            methodVisitor.visitInsn(RETURN);
            methodVisitor.visitMaxs(7, 3);
            methodVisitor.visitEnd();
        }
        {
            methodVisitor = classWriter.visitMethod(ACC_PUBLIC, getMethodName, "(Ljava/lang/String;)Ljava/lang/Class;", "(Ljava/lang/String;)Ljava/lang/Class<*>;", null);
            methodVisitor.visitCode();
            methodVisitor.visitVarInsn(ALOAD, 0);
            methodVisitor.visitFieldInsn(GETFIELD, className, classMapName, "Ljava/util/Map;");
            methodVisitor.visitVarInsn(ALOAD, 1);
            methodVisitor.visitInsn(ACONST_NULL);
            methodVisitor.visitMethodInsn(INVOKEINTERFACE, "java/util/Map", "getOrDefault", "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", true);
            methodVisitor.visitTypeInsn(CHECKCAST, "java/lang/Class");
            methodVisitor.visitInsn(ARETURN);
            methodVisitor.visitMaxs(3, 2);
            methodVisitor.visitEnd();
        }
        classWriter.visitEnd();

        return classWriter.toByteArray();
    }
}