package com.vire.code.scenario.module.utils.script;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vire.code.scenario.common.utils.TreeNode;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@EqualsAndHashCode
@Data
public class ScriptTreeNode implements TreeNode<String, ScriptTreeNode>, Comparable<ScriptTreeNode> {
    private String name;
    private boolean dir;
    private String content;
    private List<ScriptTreeNode> children;
    @JsonIgnore
    private String parent;

    @JsonIgnore
    @Override
    public String getId() {
        return name;
    }

    @JsonIgnore
    @Override
    public String getParentId() {
        return parent;
    }

    @Override
    public void setChildren(List<ScriptTreeNode> children) {
        this.children = children;
    }

    @Override
    public int compareTo(@NotNull ScriptTreeNode o) {
        if (dir && !o.dir) {
            return -1;
        } else if (!dir && o.dir) {
            return 1;
        }
        if (name == null) {
            return 1;
        }
        return name.compareTo(o.name);
    }
}
