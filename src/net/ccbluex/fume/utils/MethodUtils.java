package net.ccbluex.fume.utils;

import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Copyright © 2015 - 2017 | CCBlueX | All rights reserved.
 *
 * Fume - By CCBlueX(Izuna)
 */
public class MethodUtils {

    public static MethodNode getMethod(final ClassNode classNode, final String name) {
        for(final MethodNode method : classNode.methods)
            if(method.name.equals(name))
                return method;
        return null;
    }
}
