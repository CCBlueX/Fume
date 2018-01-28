package net.ccbluex.fume;

import de.javasoft.plaf.synthetica.SyntheticaPlainLookAndFeel;
import net.ccbluex.fume.obfuscator.Obfuscator;
import net.ccbluex.fume.ui.UI;

import javax.swing.*;
import java.io.File;
import java.text.ParseException;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class Fume {

    public static final Logger LOGGER = Logger.getLogger("Fume");
    private static final String VERSION = "1.0-SNAPSHOT";
    public static Fume fume;

    static {
        LOGGER.addHandler(new Handler() {

            private final StringBuilder logCache = new StringBuilder();

            @Override
            public void publish(LogRecord record) {
                if(Fume.fume.ui == null || Fume.fume.ui.logPane == null) {
                    logCache.append(String.format("[%s] %s\n", record.getLevel(), record.getMessage()));
                    return;
                }else if(logCache.length() > 0) {
                    Fume.fume.ui.logPane.append(logCache.toString());
                    logCache.setLength(0);
                }

                Fume.fume.ui.logPane.append(String.format("[%s] %s\n", record.getLevel(), record.getMessage()));
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() throws SecurityException {
            }
        });

    }

    public Obfuscator obfuscator;
    public UI ui;

    public Fume() {
        fume = this;
    }

    public void run(final String[] args) {
        LOGGER.info("Starting Fume...");

        if (args.length > 0) {
            if (args[0].startsWith("@")) {
                if (args[0].length() != 1) {
                    File file = new File(args[0].substring(1));
                    if (file.exists()) {
                        try {
                            ui = new UI();
                            ui.loadConfig(file);
                            ui.obfuscate();
                            System.exit(0);
                        } catch (Exception e) {
                            System.err.println("ERROR: " + e.getLocalizedMessage());
                            e.printStackTrace();
                        }
                    } else {
                        System.err.println("The specified file could not be found");
                    }
                } else {
                    System.err.println("No input file specified!");
                }
            } else if (args[0].equalsIgnoreCase("version")) {
                System.out.println(VERSION + ", Copyright 2017 CCBlueX");
            } else {
                printHelp();
            }
            return;
        }

        if (!System.getProperty("os.name").toLowerCase().contains("linux")) {
            try {
                UIManager.setLookAndFeel(new SyntheticaPlainLookAndFeel());
            } catch (UnsupportedLookAndFeelException | ParseException e) {
                e.printStackTrace();
            }
        }

        ui = new UI();
        ui.setVisible(true);

        LOGGER.info("Started Fume.");
    }

    private void printHelp() {
        System.err.println("<program> @<config> (ex: java -jar Fume.jar @config.txt) - Loads and executes the config");
        System.err.println("<program> version - Prints the version");
        System.err.println("<program> help - Prints this help page");
    }
}
