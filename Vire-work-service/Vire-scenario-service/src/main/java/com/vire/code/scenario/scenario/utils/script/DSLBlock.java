package com.vire.code.scenario.scenario.utils.script;

import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
public class DSLBlock {

    private String name;

    private boolean addPrefix = false;

    private Map<String,String> fields = new LinkedHashMap<>();

    private List<DSLBlock> subBlocks = new ArrayList<>();

    public DSLBlock() {
    }

    public DSLBlock(String name) {
        this.name = name;
    }

    public void addField(String key,String value) {
        fields.put(key,value);
    }

    public void addSubBlock(DSLBlock block) {
        subBlocks.add(block);
    }

    public String format(int indent) {
       return format(indent,false);
    }

    public String format(int indent,boolean addPrefix) {
        StringBuilder sb = new StringBuilder();
        String prefix = repeat(" ",indent);
        String namePrefix = addPrefix ? "add " : "";

        sb.append(prefix).append(namePrefix).append(name).append("\n");
        for(Map.Entry<String,String> entry : fields.entrySet()) {
            sb.append(prefix).append("    ")
                    .append(entry.getKey()).append(" ")
                    .append(entry.getValue()).append("\n");
        }

        for (DSLBlock sub : subBlocks) {
            sb.append(sub.format(indent + 4,sub.addPrefix));
        }

        String endName = name.contains(" ") ? name.split(" ")[0] : name;
        sb.append(prefix).append("end_").append(endName).append("\n");
        return sb.toString();
    }
    private static String repeat(String s,int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(s);
        }
        return sb.toString();
    }

}
