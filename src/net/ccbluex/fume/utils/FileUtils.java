package net.ccbluex.fume.utils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume-Obfuscator - By CCBlueX(Izuna)
 */
public class FileUtils {

    public static List<File> listFiles(final File file) {
        final List<File> files = new ArrayList<>();

        for(final File f : file.listFiles()) {
            if(f.isDirectory())
                files.addAll(listFiles(f));
            else
                files.add(f);
        }

        return files;
    }

    public static List<File> filterFiles(final List<File> files, final String extension) {
        files.removeIf(file -> !file.getPath().endsWith("." + extension));
        return files;
    }
}
