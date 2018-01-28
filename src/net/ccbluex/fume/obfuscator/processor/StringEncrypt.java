package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.Fume;
import net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms.IAlgorithm;
import net.ccbluex.fume.obfuscator.processor.stringencrypt.ObfuscatedString;
import net.ccbluex.fume.utils.*;
import org.objectweb.asm.Label;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.util.*;

import static org.objectweb.asm.Opcodes.*;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class StringEncrypt implements IProcessor {

    private final boolean hideStrings;
    private final boolean reverse;
    private final boolean jsEncrypt;

    private final IAlgorithm[] algorithms;

    private final Random random = new Random();

    public StringEncrypt(boolean hideStrings, boolean reverse, boolean jsEncrypt, final IAlgorithm[] algorithms) {
        this.hideStrings = hideStrings;
        this.reverse = reverse;
        this.jsEncrypt = jsEncrypt;
        this.algorithms = algorithms;
    }

    @Override
    public String getName() {
        return "StringEncrypt";
    }

    @Override
    public void transform(boolean pre) { }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) { }

    @Override
    public void processClass(final ClassNode classNode) {
        if(Modifier.isInterface(classNode.access))
            return;

        // Extract final static strings to method
        extractStringFields(classNode);

        // List of the obfuscated strings
        final List<ObfuscatedString> strings = new ArrayList<>();

        // Creating array
        final FieldNode arrayNode = new FieldNode(Modifier.PRIVATE | Modifier.STATIC, NameUtils.generateFieldName(classNode), "[Ljava/lang/String;", null, null);

        // List of the algorithms
        final Map<IAlgorithm, MethodNode> algorithmMethodsMap = new HashMap<>();

        // Generating class key
        final int jKey = random.nextInt(10);

        // Encrypt strings
        for(final MethodNode method : classNode.methods) {
            for(final AbstractInsnNode node : method.instructions.toArray()) {
                if(node instanceof LdcInsnNode) {
                    final LdcInsnNode ldcNode = (LdcInsnNode) node;

                    if(!(ldcNode.cst instanceof String))
                        continue;

                    final String key = StringUtils.makeUnreadable(StringUtils.generateString(random.nextInt(5) + 1));
                    final String rawString = ldcNode.cst.toString();
                    final IAlgorithm algorithm = algorithms[random.nextInt(algorithms.length)];

                    if(rawString.isEmpty())
                        continue;

                    final InsnList insnList = new InsnList();

                    if(Fume.fume.obfuscator.isTagged(classNode.name, "livedecrypt")) {
                        final String encrypted = algorithm.encrypt(rawString, key);

                        if(!algorithmMethodsMap.containsKey(algorithm)) {
                            try {
                                algorithmMethodsMap.put(algorithm, generateMethod(algorithm, classNode.name ,classNode));
                            }catch(final Exception e) {
                                e.printStackTrace();
                            }
                        }

                        final MethodNode decryptMethod = algorithmMethodsMap.get(algorithm);

                        insnList.add(new LdcInsnNode(encrypted));
                        insnList.add(new LdcInsnNode(key));
                        insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, classNode.name, decryptMethod.name, decryptMethod.desc, false));

                        method.instructions.insert(node, insnList);
                        method.instructions.remove(node);
                    }else{
                        final String encrypted = algorithm.encrypt(jsEncrypt ? encrypt(rawString, jKey) : rawString, key);
                        final int arrayKey = strings.size();

                        insnList.add(new FieldInsnNode(Opcodes.GETSTATIC, classNode.name, arrayNode.name, arrayNode.desc));
                        insnList.add(NodeUtils.generateIntPush(arrayKey));
                        insnList.add(new InsnNode(Opcodes.AALOAD));

                        if(method.name.equals("<clinit>")) {
                            insnList.add(new FieldInsnNode(Opcodes.GETSTATIC, classNode.name, arrayNode.name, arrayNode.desc));
                            insnList.add(NodeUtils.generateIntPush(arrayKey));
                            insnList.add(new InsnNode(Opcodes.ACONST_NULL));
                            insnList.add(new InsnNode(Opcodes.AASTORE));
                        }

                        method.instructions.insert(node, insnList);
                        method.instructions.remove(node);

                        strings.add(new ObfuscatedString(key, encrypted, algorithm));
                    }
                }
            }
        }

        // Add decrypt algorithm methods
        classNode.methods.addAll(algorithmMethodsMap.values());
        algorithmMethodsMap.clear();

        // Remove source file name
        if(hideStrings)
            classNode.sourceFile = "";

        // Check has strings
        if(strings.size() > 0) {
            // Add array to class
            if(!Fume.fume.obfuscator.hasProcessor(MethodHider.class))
                MethodHider.hide(arrayNode);
            classNode.fields.add(arrayNode);

            // Create decrypting of the strings
            final MethodNode method = new MethodNode(Modifier.PRIVATE | Modifier.STATIC, NameUtils.generateMethodName(classNode), "()V", null, null);

            int i = reverse ? strings.size() - 1 : 0;
            for(final ObfuscatedString string : strings) {
                final IAlgorithm algorithm = string.getAlgorithm();

                if(!algorithmMethodsMap.containsKey(algorithm)) {
                    try{
                        algorithmMethodsMap.put(algorithm, generateMethod(algorithm, classNode.name, classNode));
                    }catch(final Exception e) {
                        e.printStackTrace();
                    }
                }

                final String key = string.getKey();
                final String value = string.getValue();

                final MethodNode decryptMethod = algorithmMethodsMap.get(algorithm);

                method.instructions.add(new FieldInsnNode(Opcodes.GETSTATIC, classNode.name, arrayNode.name, arrayNode.desc));
                method.instructions.add(NodeUtils.generateIntPush(i));
                method.instructions.add(new LdcInsnNode(value));
                method.instructions.add(new LdcInsnNode(key));
                method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC, classNode.name, decryptMethod.name, decryptMethod.desc, false));
                method.instructions.add(new InsnNode(Opcodes.AASTORE));

                i += reverse ? -1 : 1;
            }

            method.instructions.add(new InsnNode(Opcodes.RETURN));

            // Add decrypt method
            if(!Fume.fume.obfuscator.hasProcessor(MethodHider.class))
                MethodHider.hide(method);

            classNode.methods.add(method);

            // Add algorithms
            classNode.methods.addAll(algorithmMethodsMap.values());

            // Add methods to static initializing
            MethodNode initMethod = MethodUtils.getMethod(classNode, "<clinit>");

            if(initMethod == null) {
                initMethod = new MethodNode(Modifier.STATIC, "<clinit>", "()V", null, null);
                initMethod.instructions.add(new InsnNode(Opcodes.RETURN));
                classNode.methods.add(initMethod);
            }

            final InsnList insnList = new InsnList();

            insnList.add(NodeUtils.generateIntPush(strings.size()));
            insnList.add(new TypeInsnNode(Opcodes.ANEWARRAY, "java/lang/String"));
            insnList.add(new FieldInsnNode(Opcodes.PUTSTATIC, classNode.name, arrayNode.name, arrayNode.desc));
            insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, classNode.name, method.name, method.desc, false));

            if(reverse) {
                final MethodNode reverseMethod = new MethodNode(ACC_PUBLIC + ACC_STATIC, NameUtils.generateMethodName(classNode), "()V", null, null);
                reverseMethod.visitCode();
                reverseMethod.visitFieldInsn(GETSTATIC, classNode.name, arrayNode.name, arrayNode.desc);
                reverseMethod.visitInsn(ARRAYLENGTH);
                reverseMethod.visitTypeInsn(ANEWARRAY, "java/lang/String");
                reverseMethod.visitVarInsn(ASTORE, 0);
                reverseMethod.visitInsn(ICONST_0);
                reverseMethod.visitVarInsn(ISTORE, 1);
                reverseMethod.visitFieldInsn(GETSTATIC, classNode.name, arrayNode.name, arrayNode.desc);
                reverseMethod.visitInsn(ARRAYLENGTH);
                reverseMethod.visitInsn(ICONST_1);
                reverseMethod.visitInsn(ISUB);
                reverseMethod.visitVarInsn(ISTORE, 2);
                Label l0 = new Label();
                reverseMethod.visitLabel(l0);
                reverseMethod.visitFrame(Opcodes.F_APPEND,3, new Object[] {"[Ljava/lang/String;", Opcodes.INTEGER, Opcodes.INTEGER}, 0, null);
                reverseMethod.visitVarInsn(ILOAD, 2);
                Label l1 = new Label();
                reverseMethod.visitJumpInsn(IFLT, l1);
                reverseMethod.visitVarInsn(ALOAD, 0);
                reverseMethod.visitVarInsn(ILOAD, 1);
                reverseMethod.visitFieldInsn(GETSTATIC, classNode.name, arrayNode.name, arrayNode.desc);
                reverseMethod.visitVarInsn(ILOAD, 2);
                reverseMethod.visitInsn(AALOAD);
                reverseMethod.visitInsn(AASTORE);
                reverseMethod.visitIincInsn(1, 1);
                reverseMethod.visitIincInsn(2, -1);
                reverseMethod.visitJumpInsn(GOTO, l0);
                reverseMethod.visitLabel(l1);
                reverseMethod.visitFrame(Opcodes.F_CHOP,1, null, 0, null);
                reverseMethod.visitVarInsn(ALOAD, 0);
                reverseMethod.visitFieldInsn(PUTSTATIC, classNode.name, arrayNode.name, arrayNode.desc);
                reverseMethod.visitInsn(RETURN);
                reverseMethod.visitMaxs(4, 3);
                reverseMethod.visitEnd();

                if(!Fume.fume.obfuscator.hasProcessor(MethodHider.class))
                    MethodHider.hide(reverseMethod);

                if(!Fume.fume.obfuscator.hasProcessor(FlowObfuscator.class))
                    FlowObfuscator.processMethod(reverseMethod, classNode, true, false, true, true, true, false, true, true);

                classNode.methods.add(reverseMethod);

                insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, classNode.name, reverseMethod.name, reverseMethod.desc, false));
            }

            if(jsEncrypt) {
                final String functionName = StringUtils.generateString(4);

                final MethodNode javaScriptDecrypt = new MethodNode(ACC_PRIVATE + ACC_STATIC, NameUtils.generateMethodName(classNode), "([Ljava/lang/String;)[Ljava/lang/String;", null, null);
                javaScriptDecrypt.visitCode();
                javaScriptDecrypt.visitTypeInsn(NEW, "javax/script/ScriptEngineManager");
                javaScriptDecrypt.visitInsn(DUP);
                javaScriptDecrypt.visitMethodInsn(INVOKESPECIAL, "javax/script/ScriptEngineManager", "<init>", "()V", false);
                javaScriptDecrypt.visitLdcInsn("JavaScript");
                javaScriptDecrypt.visitMethodInsn(INVOKEVIRTUAL, "javax/script/ScriptEngineManager", "getEngineByName", "(Ljava/lang/String;)Ljavax/script/ScriptEngine;", false);
                javaScriptDecrypt.visitVarInsn(ASTORE, 1);
                javaScriptDecrypt.visitVarInsn(ALOAD, 1);
                javaScriptDecrypt.visitLdcInsn("var StringArray = Java.type(\"java.lang.String[]\");" +
                        "function " + functionName + "(strings) {" +
                        "var output = new StringArray(strings.length);" +
                        "for (var i = 0; i < strings.length; i++) {" +
                        "var string = strings[i];" +
                        "var stringLenght = string.length;" +
                        "var stringOutput = \"\";" +
                        "for (var charIndex = 0; charIndex < stringLenght; charIndex++) stringOutput += String.fromCharCode(string.charAt(charIndex).charCodeAt() ^ " + jKey + ");" +
                        "output[i] = stringOutput;" +
                        "}" +
                        "return output;" +
                        "}");
                javaScriptDecrypt.visitMethodInsn(INVOKEINTERFACE, "javax/script/ScriptEngine", "eval", "(Ljava/lang/String;)Ljava/lang/Object;", true);
                javaScriptDecrypt.visitInsn(POP);
                javaScriptDecrypt.visitVarInsn(ALOAD, 1);
                javaScriptDecrypt.visitTypeInsn(CHECKCAST, "javax/script/Invocable");
                javaScriptDecrypt.visitLdcInsn(functionName);
                javaScriptDecrypt.visitInsn(ICONST_1);
                javaScriptDecrypt.visitTypeInsn(ANEWARRAY, "java/lang/Object");
                javaScriptDecrypt.visitInsn(DUP);
                javaScriptDecrypt.visitInsn(ICONST_0);
                javaScriptDecrypt.visitVarInsn(ALOAD, 0);
                javaScriptDecrypt.visitInsn(AASTORE);
                javaScriptDecrypt.visitMethodInsn(INVOKEINTERFACE, "javax/script/Invocable", "invokeFunction", "(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;", true);
                javaScriptDecrypt.visitTypeInsn(CHECKCAST, "[Ljava/lang/String;");
                javaScriptDecrypt.visitTypeInsn(CHECKCAST, "[Ljava/lang/String;");
                javaScriptDecrypt.visitInsn(ARETURN);
                javaScriptDecrypt.visitMaxs(6, 2);
                javaScriptDecrypt.visitEnd();

                if(!Fume.fume.obfuscator.hasProcessor(MethodHider.class))
                    MethodHider.hide(javaScriptDecrypt);

                if(!Fume.fume.obfuscator.hasProcessor(FlowObfuscator.class))
                    FlowObfuscator.processMethod(javaScriptDecrypt, classNode, true, false, true, true, true, false, true, true);

                classNode.methods.add(javaScriptDecrypt);

                insnList.add(new FieldInsnNode(Opcodes.GETSTATIC, classNode.name, arrayNode.name, arrayNode.desc));
                insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, classNode.name, javaScriptDecrypt.name, javaScriptDecrypt.desc, false));
                insnList.add(new FieldInsnNode(Opcodes.PUTSTATIC, classNode.name, arrayNode.name, arrayNode.desc));
            }

            initMethod.instructions.insertBefore(initMethod.instructions.getFirst(), insnList);

            if(hideStrings)
                hideStrings(classNode, method);
        }
    }

    private void hideStrings(final ClassNode classNode, final MethodNode methodNode) {
        final StringBuilder stringBuilder = new StringBuilder();
        int index = 0;

        final String fieldName = NameUtils.generateFieldName(classNode);

        final FieldNode arrayNode = new FieldNode(Modifier.PRIVATE | Modifier.STATIC, fieldName, "[Ljava/lang/String;", null, null);
        if(!Fume.fume.obfuscator.hasProcessor(MethodHider.class))
            MethodHider.hide(arrayNode);
        classNode.fields.add(arrayNode);

        for(final AbstractInsnNode node : methodNode.instructions.toArray()) {
            if(node instanceof LdcInsnNode) {
                final LdcInsnNode ldcNode = (LdcInsnNode) node;

                if(!(ldcNode.cst instanceof String))
                    continue;

                final String value = ldcNode.cst.toString();

                if(value.isEmpty())
                    continue;

                final InsnList insnList = new InsnList();

                insnList.add(new FieldInsnNode(Opcodes.GETSTATIC, classNode.name, arrayNode.name, arrayNode.desc));
                insnList.add(NodeUtils.generateIntPush(index));
                insnList.add(new InsnNode(Opcodes.AALOAD));

                insnList.add(new FieldInsnNode(Opcodes.GETSTATIC, classNode.name, arrayNode.name, arrayNode.desc));
                insnList.add(NodeUtils.generateIntPush(index));
                insnList.add(new InsnNode(Opcodes.ACONST_NULL));
                insnList.add(new InsnNode(Opcodes.AASTORE));

                methodNode.instructions.insert(node, insnList);
                methodNode.instructions.remove(node);

                stringBuilder.append(value).append(" ");
                index++;
            }
        }

        MethodNode initMethod = MethodUtils.getMethod(classNode, "<clinit>");

        if(initMethod == null) {
            initMethod = new MethodNode(Modifier.STATIC, "<clinit>", "()V", null, null);
            initMethod.instructions.add(new InsnNode(Opcodes.RETURN));
            classNode.methods.add(initMethod);
        }

        final InsnList insnList = new InsnList();

        insnList.add(new TypeInsnNode(Opcodes.NEW, "java/lang/Exception"));
        insnList.add(new InsnNode(Opcodes.DUP));
        insnList.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "java/lang/Exception", "<init>", "()V", false));
        insnList.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/Exception", "getStackTrace", "()[Ljava/lang/StackTraceElement;", false));
        insnList.add(new InsnNode(Opcodes.ICONST_0));
        insnList.add(new InsnNode(Opcodes.AALOAD));
        insnList.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/StackTraceElement", "getFileName", "()Ljava/lang/String;", false));
        insnList.add(new LdcInsnNode(" "));
        insnList.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/String", "split", "(Ljava/lang/String;)[Ljava/lang/String;", false));
        insnList.add(new FieldInsnNode(Opcodes.PUTSTATIC, classNode.name, fieldName, "[Ljava/lang/String;"));

        initMethod.instructions.insertBefore(initMethod.instructions.getFirst(), insnList);

        classNode.sourceFile = stringBuilder.toString().substring(0, (stringBuilder.length() > 0 ? stringBuilder.length() - 1 : stringBuilder.length()));
    }

    private void extractStringFields(final ClassNode classNode) {
        for(final FieldNode fieldNode : classNode.fields) {
            if(fieldNode.value == null || !(fieldNode.value instanceof String))
                continue;

            final String rawString = (String) fieldNode.value;

            if(rawString.isEmpty())
                continue;

            if(!(Modifier.isStatic(fieldNode.access) && Modifier.isFinal(fieldNode.access)))
                return;

            // Add to static method
            MethodNode initMethod = MethodUtils.getMethod(classNode, "<clinit>");

            if(initMethod == null) {
                initMethod = new MethodNode(Modifier.STATIC, "<clinit>", "()V", null, null);
                initMethod.instructions.add(new InsnNode(Opcodes.RETURN));
                classNode.methods.add(initMethod);
            }

            final InsnList initList = new InsnList();

            initList.add(new LdcInsnNode(fieldNode.value));
            initList.add(new FieldInsnNode(Opcodes.PUTSTATIC, classNode.name, fieldNode.name, fieldNode.desc));

            if(initMethod.instructions.getFirst() == null)
                initMethod.instructions.add(initList);
            else
                initMethod.instructions.insertBefore(initMethod.instructions.getFirst(), initList);

            // Remove field object
            fieldNode.value = null;
        }
    }

    private MethodNode generateMethod(final IAlgorithm algorithm, final String className, ClassNode clazz) throws IOException {
        final MethodNode method = MethodUtils.getMethod(ClassUtils.toNode(algorithm.getClass().getName()), "decrypt");

        if(method == null)
            return null;

        method.name = NameUtils.generateMethodName(className);

        if(!Fume.fume.obfuscator.hasProcessor(MethodHider.class))
            MethodHider.hide(method);

        if(!Fume.fume.obfuscator.hasProcessor(FlowObfuscator.class))
            FlowObfuscator.processMethod(method, clazz, true, false, true, true, true, false, true, true);

        method.localVariables.forEach(localVariableNode -> localVariableNode.name = NameUtils.generateLocalVariableName(className, method.name));
        return method;
    }

    private String encrypt(final String input, final int jKey) {
        final char[] data = input.toCharArray();
        final char[] chars = new char[input.length()];

        for(int i = 0; i < data.length; i++)
            chars[i] = (char) (data[i] ^ jKey);

        return new String(chars);
    }
}