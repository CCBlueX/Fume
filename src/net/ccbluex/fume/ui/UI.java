package net.ccbluex.fume.ui;

import net.ccbluex.fume.Fume;
import net.ccbluex.fume.obfuscator.Obfuscator;
import net.ccbluex.fume.obfuscator.processor.*;
import net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms.Algorithms;
import net.ccbluex.fume.obfuscator.processor.stringencrypt.algorithms.IAlgorithm;
import net.ccbluex.fume.utils.FileUtils;
import net.ccbluex.fume.utils.NameUtils;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.ListDataListener;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.List;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class UI extends JFrame {

    private List<String> ignoredClassesList = new ArrayList<>();
    private List<String> classOptionsList = new ArrayList<>();
    private final List<File> libraries = new ArrayList<>();
    private final List<IAlgorithm> enabledAlgorithms = new ArrayList<>();
    public JTextArea logPane;
    public JCheckBox debugCheckBox;
    private JPanel panel;
    private JTextField inputField;
    private JButton selectInputButton;
    private JTextField outputField;
    private JButton selectOutputButton;
    private JCheckBox stringEncryptCheckBox;
    private JCheckBox numberObufscatorCheckBox;
    private JCheckBox invokeObfuscatorCheckBox;
    private JCheckBox informationRemoverCheckBox;
    private JCheckBox methodHiderCheckBox;
    private JCheckBox trashLinesCheckBox;
    private JButton obfuscateButton;
    private JCheckBox autoScrollCheckBox;
    private JSpinner nodesSpinner;
    private JButton classAddButton;
    private JButton classRemoveButton;
    private JCheckBox extractToMethodCheckBox;
    private JList ignoredClasses;
    private JCheckBox methodHiderMethodsCheckBox;
    private JCheckBox methodHiderFieldsCheckBox;
    private JCheckBox trashClassesCheckBox;
    private JSpinner classesSpinner;
    private JTextField classCharField;
    private JCheckBox nameObfuscationCheckBox;
    private JButton loadButton;
    private JButton saveButton;
    private JTextArea configArea;
    private JButton buildButton;
    private JCheckBox classesCheckBox;
    private JCheckBox fieldsCheckBox;
    private JCheckBox methodsCheckBox;
    private JCheckBox localVariablesCheckBox;
    private JCheckBox packagerCheckBox;
    private JCheckBox flowObfuscatorCheckBox;
    private JCheckBox expiryTimeCheckBox;
    private JSpinner expiryTimeSpinner;
    private JTextField expiryTimeMessageTextField;
    private JCheckBox tamperProtectionCheckBox;
    private JTextField methodCharField;
    private JTextField fieldCharField;
    private JList algorithmsList;
    private JButton toggleButton;
    private JCheckBox renameSourceFileCheckBox;
    private JTextField sourceFileField;
    private JCheckBox removeLinesCheckBox;
    private JList librariesList;
    private JButton addLibraryButton;
    private JButton removeLibraryButton;
    private JCheckBox gotoIfsCheckBox;
    private JCheckBox hideStringsCheckBox;
    private JCheckBox stringPushCheckBox;
    private JCheckBox intPushCheckBox;
    private JCheckBox jahhCheckBox;
    private JCheckBox stringLenghtCheckBox;
    private JCheckBox XORMathCheckBox;
    private JCheckBox simpleMathCheckBox;
    private JCheckBox crasherCheckBox;
    private JList classOptions;
    private JTextField optionField;
    private JButton addOptionButton;
    private JCheckBox invokeDynamifierCheckBox;
    private JCheckBox illegalifierCheckBox;
    private JButton loadMappingsButton;
    private JCheckBox advancedCheckBox;
    private JCheckBox badPopCheckBox;
    private JCheckBox integersLongsCheckBox;
    private JCheckBox floatsCheckBox;
    private JCheckBox doublesCheckBox;
    private JCheckBox syntheticCheckBox;
    private JCheckBox bridgeCheckBox;
    private JCheckBox systemExitCheckBox;
    private JCheckBox throwExceptionCheckBox;
    private JCheckBox forFuckerCheckBox;
    private JButton alphabeticButton;
    private JButton unicodeButton;
    private JList nameList;
    private JButton clearButton;
    private JCheckBox reflectionCheckBox;
    private JCheckBox reverseCheckBox;
    private JCheckBox JSEncryptCheckBox;
    private JCheckBox nullifyCheckBox;
    private JCheckBox slotWorkCheckBox;
    private JCheckBox iLNames;
    private JCheckBox mixInModeCheckBox;
    private JCheckBox optimizerCheckBox;
    private JCheckBox extractToClassCheckBox;
    private Map<String, String> nameMap = new HashMap<>();

    public UI() throws HeadlessException {
        super("Fume");

        setContentPane(panel);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        try{
            setIconImage(ImageIO.read(getClass().getResourceAsStream("/icon.png")));
        }catch(IOException e) {
            e.printStackTrace();
        }

        nodesSpinner.setValue(10000);
        classesSpinner.setValue(10);
        Arrays.stream(Algorithms.algorithms).filter(iAlgorithm -> !iAlgorithm.isSlow()).forEach(iAlgorithm -> enabledAlgorithms.add(iAlgorithm));
//        enabledAlgorithms.addAll(Arrays.asList(Algorithms.algorithms));
        classCharField.setText(NameUtils.CLASS_CHARACTERS);
        methodCharField.setText(NameUtils.METHOD_CHARACTERS);
        fieldCharField.setText(NameUtils.FIELD_CHARACTERS);

        selectInputButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

                if(fileChooser.showOpenDialog(UI.this) == JFileChooser.APPROVE_OPTION) {
                    inputField.setText(fileChooser.getSelectedFile().getPath());
                }
            }
        });

        selectOutputButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

                if(fileChooser.showSaveDialog(UI.this) == JFileChooser.APPROVE_OPTION) {
                    outputField.setText(fileChooser.getSelectedFile().getPath());
                }
            }
        });

        obfuscateButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new Thread(() -> obfuscate()).start();
            }
        });

        // AutoScroll
        final DefaultCaret caret = (DefaultCaret) logPane.getCaret();
        caret.setUpdatePolicy(autoScrollCheckBox.isSelected() ? DefaultCaret.ALWAYS_UPDATE : DefaultCaret.NEVER_UPDATE);

        autoScrollCheckBox.addActionListener(e -> {
            final DefaultCaret caret1 = (DefaultCaret) logPane.getCaret();
            caret1.setUpdatePolicy(autoScrollCheckBox.isSelected() ? DefaultCaret.ALWAYS_UPDATE : DefaultCaret.NEVER_UPDATE);
        });

        classAddButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final String path = JOptionPane.showInputDialog(UI.this, "Ignore path", "");

                if(path == null || path.isEmpty())
                    return;

                final String processors = JOptionPane.showInputDialog(UI.this, "Ignore processors", "*");

                ignoredClassesList.add(path + " " + processors);
                ignoredClasses.updateUI();
            }
        });

        classRemoveButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(ignoredClasses.getSelectedIndex() < 0 || ignoredClasses.getSelectedIndex() > ignoredClasses.getModel().getSize())
                    return;

                try{
                    ignoredClassesList.remove(ignoredClasses.getSelectedIndex());
                    ignoredClasses.updateUI();
                }catch(IndexOutOfBoundsException ignored) { }
            }
        });

        ignoredClasses.setModel(new ListModel() {

            @Override
            public int getSize() {
                return ignoredClassesList.size();
            }

            @Override
            public Object getElementAt(int index) {
                return ignoredClassesList.get(index);
            }

            @Override
            public void addListDataListener(ListDataListener l) {

            }

            @Override
            public void removeListDataListener(ListDataListener l) {

            }
        });

        addOptionButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                classOptionsList.add(optionField.getText());
                optionField.setText("");
                classOptions.updateUI();
            }
        });

        classOptions.setModel(new ListModel() {

            @Override
            public int getSize() {
                return classOptionsList.size();
            }

            @Override
            public Object getElementAt(int index) {
                return classOptionsList.get(index);
            }

            @Override
            public void addListDataListener(ListDataListener l) {

            }

            @Override
            public void removeListDataListener(ListDataListener l) {

            }
        });

        algorithmsList.setModel(new ListModel() {
            @Override
            public int getSize() {
                return Algorithms.algorithms.length;
            }

            @Override
            public Object getElementAt(int index) {
                final IAlgorithm algorithm = Algorithms.algorithms[index];

                return algorithm.getClass().getSimpleName() + " (" + (enabledAlgorithms.contains(algorithm) ? "Enabled" : "Disabled") + ")";
            }

            @Override
            public void addListDataListener(ListDataListener l) { }

            @Override
            public void removeListDataListener(ListDataListener l) { }
        });

        toggleButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final IAlgorithm algorithm = Algorithms.algorithms[algorithmsList.getSelectedIndex()];

                if(algorithm == null)
                    return;

                if(enabledAlgorithms.contains(algorithm))
                    enabledAlgorithms.remove(algorithm);
                else
                    enabledAlgorithms.add(algorithm);
                algorithmsList.updateUI();
            }
        });

        algorithmsList.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(e.getClickCount() == 2) {
                    final IAlgorithm algorithm = Algorithms.algorithms[algorithmsList.getSelectedIndex()];

                    if(algorithm == null)
                        return;

                    if(enabledAlgorithms.contains(algorithm))
                        enabledAlgorithms.remove(algorithm);
                    else
                        enabledAlgorithms.add(algorithm);
                    algorithmsList.updateUI();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {

            }

            @Override
            public void mouseReleased(MouseEvent e) {

            }

            @Override
            public void mouseEntered(MouseEvent e) {

            }

            @Override
            public void mouseExited(MouseEvent e) {

            }
        });

        librariesList.setModel(new ListModel() {
            @Override
            public int getSize() {
                return libraries.size();
            }

            @Override
            public Object getElementAt(int index) {
                return libraries.get(index).getPath();
            }

            @Override
            public void addListDataListener(ListDataListener l) {

            }

            @Override
            public void removeListDataListener(ListDataListener l) {

            }
        });

        addLibraryButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final JFileChooser fileChooser = new JFileChooser();

                fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);

                if(fileChooser.showOpenDialog(UI.this) == JFileChooser.APPROVE_OPTION) {
                    final File file = fileChooser.getSelectedFile();

                    if(!file.isDirectory())
                        libraries.add(file);
                    else
                        libraries.addAll(FileUtils.filterFiles(FileUtils.listFiles(file), "jar"));

                    librariesList.updateUI();
                }
            }
        });

        removeLibraryButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(librariesList.getSelectedIndex() < 0 || librariesList.getSelectedIndex() > librariesList.getModel().getSize())
                    return;

                try{
                    libraries.remove(librariesList.getSelectedIndex());
                    librariesList.updateUI();
                }catch(IndexOutOfBoundsException ignored) { }
            }
        });

        buildButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try{
                    configArea.setText(buildConfig());
                }catch(final Exception exception) {
                    JOptionPane.showMessageDialog(UI.this, exception.getClass().getName() + ": " + exception.getMessage(), "Fume", JOptionPane.ERROR_MESSAGE);
                    exception.printStackTrace();
                }
            }
        });

        saveButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

                if(fileChooser.showSaveDialog(UI.this) == JFileChooser.APPROVE_OPTION) {
                    final File file = fileChooser.getSelectedFile();

                    try{
                        if(!file.exists())
                            file.createNewFile();

                        final FileWriter fileWriter = new FileWriter(file);
                        fileWriter.write(buildConfig());
                        fileWriter.flush();
                        fileWriter.close();
                        JOptionPane.showMessageDialog(UI.this, "Configuration saved successfully.", "Fume", JOptionPane.INFORMATION_MESSAGE);
                    }catch(final Exception exception) {
                        JOptionPane.showMessageDialog(UI.this, exception.getClass().getName() + ": " + exception.getMessage(), "Fume", JOptionPane.ERROR_MESSAGE);
                        exception.printStackTrace();
                    }
                }
            }
        });

        loadButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

                if(fileChooser.showOpenDialog(UI.this) == JFileChooser.APPROVE_OPTION) {
                    final File file = fileChooser.getSelectedFile();

                    try{
                        loadConfig(file);
                        JOptionPane.showMessageDialog(UI.this, "Configuration loaded successfully.", "Fume", JOptionPane.INFORMATION_MESSAGE);
                    }catch(final Exception exception) {
                        JOptionPane.showMessageDialog(UI.this, exception.getClass().getName() + ": " + exception.getMessage(), "Fume", JOptionPane.ERROR_MESSAGE);
                        exception.printStackTrace();
                    }
                }
            }
        });

        loadMappingsButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

                if(fileChooser.showOpenDialog(UI.this) == JFileChooser.APPROVE_OPTION) {
                    final File file = fileChooser.getSelectedFile();

                    try{
                        final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file)));

                        nameMap.clear();

                        String line;
                        while((line = bufferedReader.readLine()) != null) {
                            if(line.startsWith(" ") || !line.contains(" -> "))
                                continue;

                            final String[] split = line.split(" -> ");

                            final String oldName = split[0];
                            final String newName = split[1].substring(0, split[1].length() - 1);

                            if(oldName.equals(newName))
                                continue;

                            nameMap.put(newName.replace('.', '/'), oldName.replace('.', '/'));
                        }

                        nameList.updateUI();

                        JOptionPane.showMessageDialog(UI.this, "Mappings loaded successfully.", "Fume", JOptionPane.INFORMATION_MESSAGE);
                    }catch(Exception exception) {
                        JOptionPane.showMessageDialog(UI.this, exception.getClass().getName() + ": " + exception.getMessage(), "Fume", JOptionPane.ERROR_MESSAGE);
                        exception.printStackTrace();
                    }
                }
            }
        });

        clearButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                nameMap.clear();
                nameList.updateUI();
            }
        });

        nameList.setModel(new ListModel() {
            @Override
            public int getSize() {
                return nameMap.size();
            }

            @Override
            public Object getElementAt(int index) {
                final String key = nameMap.keySet().toArray(new String[]{})[index];

                return key + " -> " + nameMap.get(key);
            }

            @Override
            public void addListDataListener(ListDataListener l) {

            }

            @Override
            public void removeListDataListener(ListDataListener l) {

            }
        });

        alphabeticButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                classCharField.setText("AaBbCcDdEeFfGgHhIiJjKkLlMmNnOoPpQqRrSsTtUuVvWwXxYyZz");
                methodCharField.setText("AaBbCcDdEeFfGgHhIiJjKkLlMmNnOoPpQqRrSsTtUuVvWwXxYyZz");
                fieldCharField.setText("AaBbCcDdEeFfGgHhIiJjKkLlMmNnOoPpQqRrSsTtUuVvWwXxYyZz");
            }
        });

        unicodeButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final StringBuilder stringBuilder = new StringBuilder();
                for(int i = 1000; i < 9000; ++i)
                    stringBuilder.append((char) i);

                final String output = stringBuilder.toString();

                classCharField.setText(output);
                methodCharField.setText(output);
                fieldCharField.setText(output);
            }
        });

        try{
            configArea.setText(buildConfig());
        }catch(final Exception exception) {
            exception.printStackTrace();
        }

        pack();
        setLocationRelativeTo(null);
    }

    public void obfuscate() {
        final File inputFile = new File(inputField.getText());
        final File outputFile = new File(outputField.getText());

        final List<IProcessor> processors = new ArrayList<>();

        if(optimizerCheckBox.isEnabled() && optimizerCheckBox.isSelected())
            processors.add(new Optimizer());

        if (nameObfuscationCheckBox.isEnabled() && nameObfuscationCheckBox.isSelected())
            processors.add(new NameObfuscation(classesCheckBox.isSelected(), methodsCheckBox.isSelected(), fieldsCheckBox.isSelected(), localVariablesCheckBox.isSelected(), mixInModeCheckBox.isSelected()));

        if (invokeObfuscatorCheckBox.isEnabled() && invokeObfuscatorCheckBox.isSelected())
            processors.add(new InvokeObfuscator());

        if (expiryTimeCheckBox.isEnabled() && expiryTimeCheckBox.isSelected())
            processors.add(new ExpiryTime(expiryTimeMessageTextField.getText(), (int) expiryTimeSpinner.getValue()));

        if (stringEncryptCheckBox.isEnabled() && stringEncryptCheckBox.isSelected())
            processors.add(new StringEncrypt(hideStringsCheckBox.isSelected(), reverseCheckBox.isSelected(), JSEncryptCheckBox.isSelected(), enabledAlgorithms.toArray(new IAlgorithm[enabledAlgorithms.size()])));

        if (numberObufscatorCheckBox.isEnabled() && numberObufscatorCheckBox.isSelected())
            processors.add(new NumberObfuscator(stringLenghtCheckBox.isSelected(), XORMathCheckBox.isSelected(), simpleMathCheckBox.isSelected(), integersLongsCheckBox.isSelected(), floatsCheckBox.isSelected(), doublesCheckBox.isSelected(), extractToMethodCheckBox.isSelected()));

        if (flowObfuscatorCheckBox.isEnabled() && flowObfuscatorCheckBox.isSelected())
            processors.add(new FlowObfuscator(gotoIfsCheckBox.isSelected(), jahhCheckBox.isSelected(), stringPushCheckBox.isSelected(), intPushCheckBox.isSelected(), badPopCheckBox.isSelected(), forFuckerCheckBox.isSelected(), nullifyCheckBox.isSelected(), slotWorkCheckBox.isSelected()));

        if (invokeDynamifierCheckBox.isEnabled() && invokeDynamifierCheckBox.isSelected())
            processors.add(new InvokeDynamifier());

        if (illegalifierCheckBox.isEnabled() && illegalifierCheckBox.isSelected())
            processors.add(new Illegalifier());

        if (informationRemoverCheckBox.isEnabled() && informationRemoverCheckBox.isSelected())
            processors.add(new InformationRemover(!(stringEncryptCheckBox.isSelected() && hideStringsCheckBox.isSelected()) && renameSourceFileCheckBox.isSelected(), sourceFileField.getText(), removeLinesCheckBox.isSelected()));

        if (methodHiderCheckBox.isEnabled() && methodHiderCheckBox.isSelected())
            processors.add(new MethodHider(methodHiderMethodsCheckBox.isSelected(), methodHiderFieldsCheckBox.isSelected(), syntheticCheckBox.isSelected(), bridgeCheckBox.isSelected()));

        if (trashLinesCheckBox.isEnabled() && trashLinesCheckBox.isSelected())
            processors.add(new TrashLines((Integer) nodesSpinner.getValue()));

        if (tamperProtectionCheckBox.isEnabled() && tamperProtectionCheckBox.isSelected())
            processors.add(new TamperProtection(systemExitCheckBox.isSelected(), throwExceptionCheckBox.isSelected()));

        if (packagerCheckBox.isEnabled() && packagerCheckBox.isSelected())
            processors.add(new Packager());

        if (trashClassesCheckBox.isEnabled() && trashClassesCheckBox.isSelected())
            processors.add(new TrashClasses((Integer) classesSpinner.getValue()));

        if (crasherCheckBox.isEnabled() && crasherCheckBox.isSelected())
            processors.add(new Crasher(advancedCheckBox.isSelected()));

        obfuscateButton.setEnabled(false);

        NameUtils.setup(classCharField.getText(), methodCharField.getText(), fieldCharField.getText(), iLNames.isSelected());

        try{
            final Obfuscator obfuscator = new Obfuscator();
            Fume.fume.obfuscator = obfuscator;

            Fume.LOGGER.info("Starting obfuscating...");

            obfuscator.setInput(inputFile);
            Fume.LOGGER.info("Set input to " + inputFile.getPath());
            obfuscator.setOutput(outputFile);
            Fume.LOGGER.info("Set output to " + outputFile.getPath());

            obfuscator.setIgnoredClasses(ignoredClassesList);
            obfuscator.setClassOptions(classOptionsList);
            obfuscator.setProcessors(processors);
            obfuscator.setLibraries(libraries);
            obfuscator.setClassTransforms(nameMap);

            obfuscator.load();
            obfuscator.obfuscate();
            obfuscator.save();
        } catch (final Exception exception) {
            exception.printStackTrace();
            Fume.LOGGER.info(exception.getClass().getName() + " >> " + exception.getMessage());
        }

        obfuscateButton.setEnabled(true);
    }

    private String buildConfig() throws IllegalAccessException {
        final StringBuilder stringBuilder = new StringBuilder();

        for(final Field field : getClass().getDeclaredFields()) {
            final Object o = field.get(this);

            if(o instanceof JTextField)
                stringBuilder.append(field.getName()).append(": ").append(((JTextField) o).getText()).append("\n");

            if(o instanceof JSpinner)
                stringBuilder.append(field.getName()).append(": ").append(((JSpinner) o).getValue()).append("\n");

            if(o instanceof JCheckBox)
                stringBuilder.append(field.getName()).append(": ").append(((JCheckBox) o).isSelected()).append("\n");

            if (o instanceof JComboBox)
                stringBuilder.append(field.getName()).append(": ").append(((JComboBox) o).getSelectedIndex()).append("\n");
        }

        stringBuilder.append("ignoredClasses: ").append(String.join("-", ignoredClassesList)).append("\n");
        stringBuilder.append("classOptions: ").append(String.join("-", classOptionsList)).append("\n");

        return stringBuilder.toString();
    }

    public void loadConfig(final File file) throws Exception {
        final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
        final Map<String, String> valueMap = new HashMap<>();

        String line;
        while((line = bufferedReader.readLine()) != null) {
            final String[] args = line.split(": ");

            if(args.length > 1)
                valueMap.put(args[0], args[1]);
        }

        for(final Field field : getClass().getDeclaredFields()) {
            final Object o = field.get(this);

            if(!valueMap.containsKey(field.getName()))
                continue;

            if(o instanceof JTextField)
                ((JTextField) o).setText(valueMap.get(field.getName()));

            if(o instanceof JSpinner)
                ((JSpinner) o).setValue(Integer.parseInt(valueMap.get(field.getName())));

            if(o instanceof JCheckBox)
                ((JCheckBox) o).setSelected(Boolean.parseBoolean(valueMap.get(field.getName())));

            if (o instanceof JComboBox)
                ((JComboBox) o).setSelectedIndex(Integer.parseInt(valueMap.get(field.getName())));
        }

        if(valueMap.containsKey("ignoredClasses"))
            ignoredClassesList = new ArrayList<>(Arrays.asList(valueMap.get("ignoredClasses").split("-")));
        ignoredClasses.updateUI();
        if(valueMap.containsKey("classOptions"))
            classOptionsList = new ArrayList<>(Arrays.asList(valueMap.get("classOptions").split("-")));
        classOptions.updateUI();
    }
}
