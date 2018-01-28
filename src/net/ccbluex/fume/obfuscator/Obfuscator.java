package net.ccbluex.fume.obfuscator;

import net.ccbluex.fume.Fume;
import net.ccbluex.fume.obfuscator.processor.IProcessor;
import net.ccbluex.fume.utils.Callback;
import net.ccbluex.fume.utils.ClassUtils;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;

import java.io.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class Obfuscator {

    private File fileInput;
    private File fileOutput;
    private List<IProcessor> processors = new ArrayList<>();
    private List<String> ignoredClasses = new ArrayList<>();
    private List<String> classOptions = new ArrayList<>();
    private List<File> libraries = new ArrayList<>();

    public Map<String, byte[]> files = new HashMap<>();
    public List<ClassNode> libraryClasses = new ArrayList<>();

    public Map<String, String> classTransforms = new HashMap<>();

    public void setInput(File fileInput) {
        this.fileInput = fileInput;
    }

    public File getInput() {
        return fileInput;
    }

    public void setOutput(File fileOutput) {
        this.fileOutput = fileOutput;
    }

    public File getOutput() {
        return fileOutput;
    }

    public void setProcessors(List<IProcessor> processors) {
        this.processors = processors;
    }

    public void addProcessors(IProcessor processor) {
        this.processors.add(processor);
    }

    public List<IProcessor> getProcessors() {
        return processors;
    }

    public void setIgnoredClasses(List<String> ignoredClasses) {
        this.ignoredClasses = ignoredClasses;
    }

    public void setClassOptions(List<String> classOptions) {
        this.classOptions = classOptions;
    }

    public void setLibraries(List<File> libraries) {
        this.libraries = libraries;
    }

    public void setClassTransforms(Map<String, String> classTransforms) {
        this.classTransforms = classTransforms;
    }

    public void load() throws IOException {
        Fume.LOGGER.info("(Fume) Loading files from " + fileInput.getPath());

        ZipInputStream inputStream = null;

        try{
            inputStream = new ZipInputStream(new BufferedInputStream(new FileInputStream(fileInput)));

            ZipEntry entry;
            while((entry = inputStream.getNextEntry()) != null) {
                if(entry.isDirectory())
                    continue;

                final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

                final byte[] buffer = new byte[4096];
                int lenght;
                do{
                    lenght = inputStream.read(buffer);

                    if(lenght > 0)
                        byteArrayOutputStream.write(buffer, 0, lenght);
                }while(lenght != -1);

                final byte[] entryData = byteArrayOutputStream.toByteArray();
                final String entryName = entry.getName();

                files.put(entryName, entryData);
                if(Fume.fume.ui.debugCheckBox.isSelected())
                    Fume.LOGGER.info("(Fume) Loaded file " + entryName + ".");
            }
        }finally{
            if(inputStream != null) {
                try{
                    inputStream.close();
                }catch(final Exception ignored) { }
            }
        }

        Fume.LOGGER.info("(Fume) Loaded jar.");

        for(final File file : libraries) {
            Fume.LOGGER.info("(Fume) Loading library: " + file.getPath());

            ZipInputStream stream = null;

            try{
                stream = new ZipInputStream(new BufferedInputStream(new FileInputStream(file)));

                ZipEntry entry;
                while((entry = stream.getNextEntry()) != null) {
                    if(entry.isDirectory())
                        continue;

                    final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

                    final byte[] buffer = new byte[4096];
                    int lenght;
                    do{
                        lenght = stream.read(buffer);

                        if(lenght > 0)
                            byteArrayOutputStream.write(buffer, 0, lenght);
                    }while(lenght != -1);

                    final byte[] entryData = byteArrayOutputStream.toByteArray();
                    final String entryName = entry.getName();

                    if(entryName.endsWith(".class"))
                        libraryClasses.add(ClassUtils.toNode(entryData));
                }
            }finally{
                if(stream != null) {
                    try{
                        stream.close();
                    }catch(final Exception ignored) { }
                }
            }
        }
    }

    public void save() throws IOException {
        Fume.LOGGER.info("(Fume) Saving jar...");
        ZipOutputStream outputStream = null;

        try{
            outputStream = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(fileOutput)));

            for(final String entryName : files.keySet()) {
                final ZipEntry newEntry = new ZipEntry(entryName);
                outputStream.putNextEntry(newEntry);
                outputStream.write(files.get(entryName));
                if(Fume.fume.ui.debugCheckBox.isSelected())
                    Fume.LOGGER.info("(Fume) Saved file " + entryName + ".");
            }
            Fume.LOGGER.info("(Fume) Saved jar to " + fileOutput.getPath() + ".");
        }finally{
            if(outputStream != null) {
                try{
                    outputStream.close();
                }catch(final Exception ignored) { }
            }
        }
    }

    public void obfuscate() throws Exception {
        processors.forEach(processor -> processor.transform(true));

        for(final String entryName : files.keySet()) {
            Fume.LOGGER.info("(Fume) Processing " + entryName);

            byte[] entryData = files.get(entryName);

            if(entryName.endsWith(".class")) {
                final ClassReader classReader = new ClassReader(entryData);
                final ClassNode classNode = new ClassNode();

                classReader.accept(classNode, 0);

                for(final IProcessor processor : processors) {
                    if(isIgnored(classNode.name, processor.getName())) {
                        Fume.LOGGER.info("(Fume) Skipped (" + classNode.name + (classTransforms.containsKey(classNode.name) ? " -> " + classTransforms.get(classNode.name) : "") + "): " + processor.getName());
                        continue;
                    }

                    Fume.LOGGER.info("(Fume) Processing (" + classNode.name + (classTransforms.containsKey(classNode.name) ? " -> " + classTransforms.get(classNode.name) : "") + "): " + processor.getName());
                    processor.processClass(classNode);
                }

                try{
                    final ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_MAXS);
                    classNode.accept(classWriter);

                    entryData = classWriter.toByteArray();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            final Callback<String> entryNameCallback = new Callback<>();
            final Callback<byte[]> entryDataCallback = new Callback<>();

            entryNameCallback.setObject(entryName);
            entryDataCallback.setObject(entryData);

            for(final IProcessor iProcessor : processors)
                iProcessor.processEntry(entryNameCallback, entryDataCallback);

            files.put(entryNameCallback.getObject(), entryDataCallback.getObject());
        }

        processors.forEach(processor -> processor.transform(false));
    }

    public List<ClassNode> getClasses() {
        final List<ClassNode> classes = new ArrayList<>();

        for(final String entryName : files.keySet()) {
            byte[] entryData = files.get(entryName);

            if(entryName.endsWith(".class")) {
                final ClassReader classReader = new ClassReader(entryData);
                final ClassNode classNode = new ClassNode();

                classReader.accept(classNode, 0);

                classes.add(classNode);
            }
        }

        return classes;
    }

    public boolean isIgnored(String path, final String processorName) {
        path = classTransforms.getOrDefault(path, path);

        for(final String ignoredClass : ignoredClasses) {
            if(ignoredClass == null)
                continue;

            final String[] strings = ignoredClass.split(" ");

            if((strings[0].endsWith("*") ? path.startsWith(strings[0].replace("*", "").replace('.', '/')) : path.equals(strings[0].replace('.', '/'))) && (strings[1].equals("*") || strings[1].equals(processorName)))
                return true;
        }

        return false;
    }

    public boolean isTagged(String path, final String tagName) {
        path = classTransforms.getOrDefault(path, path);

        for(final String s : classOptions) {
            if(!s.contains(" "))
                continue;

            final String[] strings = s.split(" ");

            if((strings[0].endsWith("*") ? path.startsWith(strings[0].replace("*", "").replace('.', '/')) : path.equals(strings[0].replace('.', '/'))) && strings[1].equalsIgnoreCase(tagName))
                return true;
        }
        return false;
    }

    public boolean hasProcessor(Class processorClass) {
        for(final IProcessor processor : processors)
            if(processor.getClass() == processorClass)
                return true;

        return false;
    }
}
