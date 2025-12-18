package com.vire.code.scenario.scenario.utils.script;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DSLBlock {

    @Data
    static class FieldItem {

        private String key;

        private String value;
    }

    private String name;

    private boolean addPrefix = false;

    private List<FieldItem> fieldList = new ArrayList<>();

    private List<DSLBlock> subBlocks = new ArrayList<>();

    public DSLBlock() {
    }

    public DSLBlock(String name) {
        this.name = name;
    }

    public void addField(String key,String value) {
        FieldItem fieldItem = new FieldItem();
        fieldItem.setKey(key);
        fieldItem.setValue(value);
        fieldList.add(fieldItem);
    }

    public void addField(String key) {
        FieldItem fieldItem = new FieldItem();
        fieldItem.setKey(key);
        fieldItem.setValue("");
        fieldList.add(fieldItem);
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

        for (FieldItem entry : fieldList) {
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
