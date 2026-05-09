package com.vire.code.base.utils;

import cn.hutool.core.util.ObjectUtil;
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

    private String prefixScript = "";

    private String lastScript = "";

    private boolean addPrefix = false;

    private boolean editPrefix = false;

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
        if (ObjectUtil.isNull(block)) {
            return;
        }
        subBlocks.add(block);
    }

    public String format(int indent) {
       return format(indent,false,false);
    }

    public String format(int indent,boolean addPrefix,boolean editPrefix) {
        StringBuilder sb = new StringBuilder();
        String prefix = repeat(" ",indent);
        String add = addPrefix ? "add " : "";
        String edit = editPrefix ? "edit " : "";

        sb.append(prefixScript).append(prefix).append(add).append(edit).append(name).append("\n");

        for (FieldItem entry : fieldList) {
            sb.append(prefix).append("    ")
                    .append(entry.getKey()).append(" ")
                    .append(entry.getValue()).append("\n");
        }

        for (DSLBlock sub : subBlocks) {
            sb.append(sub.format(indent + 4,sub.addPrefix,sub.editPrefix));
        }

        sb.append(lastScript);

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
