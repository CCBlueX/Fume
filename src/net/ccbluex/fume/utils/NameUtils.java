package net.ccbluex.fume.utils;

import net.ccbluex.fume.Fume;
import org.objectweb.asm.tree.ClassNode;

import java.util.*;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class NameUtils {

    private static List<String> USED_CLASSNAMES =  new ArrayList<>();
    private static Map<String, List<String>> USED_METHODNAMES = new HashMap<>();
    private static Map<String, List<String>> USED_FIELDNAMES = new HashMap<>();

    public static String CLASS_CHARACTERS = "AaBbCcDdEeFfGgHhIiJjKkLlMmNnOoPpQqRrSsTtUuVvWwXxYyZz";
    public static String METHOD_CHARACTERS = "AaBbCcDdEeFfGgHhIiJjKkLlMmNnOoPpQqRrSsTtUuVvWwXxYyZz";
    public static String FIELD_CHARACTERS = "AaBbCcDdEeFfGgHhIiJjKkLlMmNnOoPpQqRrSsTtUuVvWwXxYyZz";

    private static boolean iL;

    private static int iL_int = 0;

    public static void setup(final String classCharacters, final String methodCharacters, final String fieldCharacters, boolean iL) {
        USED_CLASSNAMES.clear();
        USED_METHODNAMES.clear();
        USED_FIELDNAMES.clear();

        CLASS_CHARACTERS = classCharacters;
        METHOD_CHARACTERS = methodCharacters;
        FIELD_CHARACTERS = fieldCharacters;
        NameUtils.iL = iL;
    }

    public static String generateSpaceString(int length) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < length; i++) {
            stringBuilder.append(" ");
        }
        return stringBuilder.toString();
    }

    public static String generateClassName() {
        if(iL) {
            return Integer.toBinaryString(iL_int++).replace('0', 'I').replace('0', 'l');
        }
        final StringBuilder stringBuilder = new StringBuilder();
        final int lenght = getLenght();
        while(stringBuilder.length() < lenght || USED_CLASSNAMES.contains(stringBuilder.toString()) || Fume.fume.obfuscator.files.containsKey(stringBuilder.toString() + ".class")) {
            final int randIndex = (int)(Math.random() * CLASS_CHARACTERS.length());
            stringBuilder.append(CLASS_CHARACTERS.charAt(randIndex));
        }
        USED_CLASSNAMES.add(stringBuilder.toString());
        return stringBuilder.toString();
    }

    public static String generateMethodName(final String className) {
        if(iL) {
            return Integer.toBinaryString(iL_int++).replace('0', 'I').replace('0', 'l');
        }
        final List<String> used = USED_METHODNAMES.getOrDefault(className, new ArrayList<>());

        final StringBuilder stringBuilder = new StringBuilder();
        final int lenght = getLenght();
        while(stringBuilder.length() < lenght || used.contains(stringBuilder.toString())) {
            final int randIndex = (int)(Math.random() * METHOD_CHARACTERS.length());
            stringBuilder.append(METHOD_CHARACTERS.charAt(randIndex));
        }

        used.add(stringBuilder.toString());

        USED_METHODNAMES.put(className, used);

        return stringBuilder.toString();
    }

    public static String generateMethodName(final ClassNode classNode) {
        return generateMethodName(classNode.name);
    }

    public static String generateFieldName(final String className) {
        if(iL) {
            return Integer.toBinaryString(iL_int++).replace('0', 'I').replace('0', 'l');
        }
        final List<String> used = USED_FIELDNAMES.getOrDefault(className, new ArrayList<>());

        final StringBuilder stringBuilder = new StringBuilder();
        final int lenght = getLenght();
        while(stringBuilder.length() < lenght || used.contains(stringBuilder.toString())) {
            final int randIndex = (int)(Math.random() * FIELD_CHARACTERS.length());
            stringBuilder.append(FIELD_CHARACTERS.charAt(randIndex));
        }

        used.add(stringBuilder.toString());

        USED_FIELDNAMES.put(className, used);

        return stringBuilder.toString();
    }

    public static String generateFieldName(final ClassNode classNode) {
        return generateFieldName(classNode.name);
    }

    public static String generateLocalVariableName(final String className, final String methodName) {
        if(iL) {
            return Integer.toBinaryString(iL_int++).replace('0', 'I').replace('0', 'l');
        }
        final StringBuilder stringBuilder = new StringBuilder();
        final int lenght = getLenght();
        while(stringBuilder.length() < lenght) {
            final int randIndex = (int)(Math.random() * FIELD_CHARACTERS.length());
            stringBuilder.append(FIELD_CHARACTERS.charAt(randIndex));
        }
        return stringBuilder.toString();
    }

    private static int getLenght() {
        return new Random().nextInt(20) + 6;
    }
}
