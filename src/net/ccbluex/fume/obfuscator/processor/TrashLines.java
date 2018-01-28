package net.ccbluex.fume.obfuscator.processor;

import net.ccbluex.fume.utils.Callback;
import org.objectweb.asm.Label;
import org.objectweb.asm.tree.*;
import net.ccbluex.fume.Fume;

import java.util.Random;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class TrashLines implements IProcessor {

    private final Random random = new Random();
    private final int NODES;

    public TrashLines(final int nodes) {
        NODES = nodes;
    }

    @Override
    public String getName() {
        return "TrashLines";
    }

    @Override
    public void transform(boolean pre) { }

    @Override
    public void processEntry(Callback<String> entryNameCallback, Callback<byte[]> data) { }

    @Override
    public void processClass(final ClassNode classNode) {
        for(final MethodNode method : classNode.methods) {
            if(method.instructions.size() <= 0)
                continue;

            for(int i = 0; i < NODES; i++) {
                method.instructions.insertBefore(method.instructions.get(random.nextInt(method.instructions.size())), new LineNumberNode(NODES, new LabelNode(new Label())));

                if(Fume.fume.ui == null || Fume.fume.ui.debugCheckBox.isSelected())
                    Fume.LOGGER.info("(Fume) Insert LineNumberNode (" + i + " / " + NODES + ")");
            }
        }
    }
}
