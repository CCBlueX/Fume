package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.Fume;
import net.ccbluex.fume.utils.Callback;
import net.ccbluex.fume.utils.ClassUtils;
import net.ccbluex.fume.utils.Remapper;
import net.ccbluex.fume.utils.NameUtils;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.tree.*;

import java.io.UnsupportedEncodingException;
import java.util.*;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class NameObfuscation implements IProcessor {

    private final boolean classes;
    private final boolean methods;
    private final boolean fields;
    private final boolean localVariables;
    private final boolean mixinMode;

//    private static final String[] MIXIN_ANNOTATIONS = new String[] { "org/spongepowered/asm/mixin/Mixin", "org/spongepowered/asm/mixin/Mixin" };

    public NameObfuscation(boolean classes, boolean methods, boolean fields, boolean localVariables, boolean mixinMode) {
        this.classes = classes;
        this.methods = methods;
        this.fields = fields;
        this.localVariables = localVariables;
        this.mixinMode = mixinMode;
    }

    @Override
    public String getName() {
        return "NameObfuscating";
    }

    @Override
    public void transform(boolean pre) {
        if(!pre)
            return;

        if(classes || methods || fields) {
            final List<ClassNode> classNodes = Fume.fume.obfuscator.getClasses();
            final Map<String, ClassNode> updatedClasses = new HashMap<>();
            final Remapper remapper = new Remapper();


            for(final ClassNode classNode : classNodes) {
                if(Fume.fume.obfuscator.isIgnored(classNode.name, getName()))
                    continue;

                if(mixinMode && classNode.superName != null && classNode.superName.equals("net/minecraftforge/fml/relauncher/IFMLLoadingPlugin")) continue;

                if(classes) {
                    OuterLabel: {
                        if (mixinMode && ClassUtils.hasAnnotationStart(classNode, "org/spongepowered/asm/mixin")) break OuterLabel;
                        String mappedName;
                        do {
                            mappedName = NameUtils.generateClassName();
                        } while (!remapper.map(classNode.name, mappedName));
                    }
                }

                if(fields) {
                    // TODO: Library checking

                    for(final FieldNode fieldNode : classNode.fields) {
                        if(mixinMode && ClassUtils.hasAnnotationStart(fieldNode, "org/spongepowered/asm/mixin")) continue;

                        if(!remapper.fieldMappingExists(classNode.name, fieldNode.name, fieldNode.desc)) {
                            while(true) {
                                final String newName = NameUtils.generateFieldName(classNode);

                                if(remapper.mapFieldName(classNode.name, fieldNode.name, fieldNode.desc, newName))
                                    break;
                            }
                        }
                    }
                }

                if(methods) {
                    // TODO: Library checking

                    for(final MethodNode methodNode : classNode.methods) {
                        if(methodNode.name.startsWith("<") || methodNode.name.equals("main"))
                            continue;

                        if(mixinMode && ClassUtils.hasAnnotationStart(methodNode, "org/spongepowered/asm/mixin")) continue;

                        if(!remapper.methodMappingExists(classNode.name, methodNode.name, methodNode.desc)) {
                            while(true) {
                                final String name = NameUtils.generateMethodName(classNode);

                                if(remapper.mapMethodName(classNode.name, methodNode.name, methodNode.desc, name))
                                    break;
                            }
                        }
                    }
                }
            }

            for(final ClassNode classNode : classNodes) {
                Fume.fume.obfuscator.files.remove(classNode.name + ".class");

                ClassNode newNode = new ClassNode();
                ClassRemapper classRemapper = new ClassRemapper(newNode, remapper);
                classNode.accept(classRemapper);

                if(classes && !classNode.name.equals(newNode.name))
                    Fume.fume.obfuscator.classTransforms.put(classNode.name, newNode.name);

                updatedClasses.put(newNode.name + ".class", newNode);
            }

            updatedClasses.forEach((s, classNode) -> {
                final ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_MAXS);
                classNode.accept(classWriter);

                Fume.fume.obfuscator.files.put(s, classWriter.toByteArray());
            });
        }
    }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) {
        final byte[] entryData = data.getObject();
        final String entryName = entryNameCallback.getObject();

        if(entryName.equals("META-INF/MANIFEST.MF")) {
            final String s = new String(entryData);
            final StringBuilder stringBuilder = new StringBuilder();

            for(final String line : s.split("\n")) {
                if(line.startsWith("Main-Class: ")) {
                    final String oldClass = line.replace("Main-Class: ", "").replace("\r", "").replace('.', '/');

                    if(Fume.fume.obfuscator.classTransforms.containsKey(oldClass))
                        stringBuilder.append("Main-Class: ").append(Fume.fume.obfuscator.classTransforms.get(oldClass.replace('.', '/')).replace('/', '.')).append("\n");
                    else
                        stringBuilder.append(line);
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
    public void processClass(final ClassNode classNode) {
        for(final MethodNode method : classNode.methods)
            if(localVariables && method.localVariables != null && !method.localVariables.isEmpty())
                method.localVariables.forEach(localVariableNode -> localVariableNode.name = NameUtils.generateLocalVariableName(classNode.name, method.name));
    }
}
