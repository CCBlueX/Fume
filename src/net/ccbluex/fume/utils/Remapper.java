package net.ccbluex.fume.utils;

import java.util.HashMap;
import java.util.Map;

public class Remapper extends org.objectweb.asm.commons.Remapper {

    private Map<String, String> map = new HashMap<>();
    private Map<String, Map<String, String>> mapField = new HashMap<>();
    private Map<String, Map<String, String>> mapMethod = new HashMap<>();

    public String map(String in) {
        return map.getOrDefault(in, in);
    }

    public boolean map(String old, String newName) {
        map.put(old, newName);
        return true;
    }

    public String mapMethodName(String owner, String name, String desc) {
        final Map<String, String> map = mapMethod.get(map(owner));

        if(map != null) {
            final String data = map.get(name + mapDesc(desc));

            if(data != null)
                return data;
        }
        return name;
    }

    public boolean mapMethodName(String owner, String oldName, String oldDesc, String newName) {
        final Map<String, String> methods = mapMethod.computeIfAbsent(map(owner), k -> new HashMap<>());

        if(!methods.containsKey(newName +  mapDesc(oldDesc))) {
            methods.put(oldName + mapDesc(oldDesc), newName);
            mapMethod.put(map(owner), methods);
            return true;
        }
        return false;
    }

    public boolean methodMappingExists(String owner, String oldName, String oldDesc) {
        return mapMethod.containsKey(map(owner)) && mapMethod.get(map(owner)).containsKey(oldName + mapDesc(oldDesc));
    }

    public String mapFieldName(String owner, String name, String desc) {
        final Map<String, String> map = mapField.get(map(owner));

        if(map != null) {
            final String data = map.get(name + mapDesc(desc));

            if(data != null)
                return data;
        }

        return name;
    }

    public boolean mapFieldName(String owner, String oldName, String oldDesc, String newName) {
        final Map<String, String> fields = mapField.computeIfAbsent(map(owner), k -> new HashMap<>());

        if(!fields.containsKey(newName + mapDesc(oldDesc))) {
            fields.put(oldName + mapDesc(oldDesc), newName);
            mapField.put(map(owner), fields);
            return true;
        }

        return false;
    }

    public boolean fieldMappingExists(String owner, String oldName, String oldDesc) {
        return mapField.containsKey(map(owner)) && mapField.get(map(owner)).containsKey(oldName + mapDesc(oldDesc));
    }
}