package com.vire.code.scenario.module.event;

import org.springframework.context.ApplicationEvent;

import java.io.Serializable;
import java.util.List;

/**
 * 事件阅读器解析监听
 */
public class EvtFileParesEvent  extends ApplicationEvent  {

    private static final long serialVersionUID = 1L;
    private List<String> fileIds; //文件id
    public EvtFileParesEvent(Object source,List<String> aliasList) {
        super(source);
        this.fileIds = aliasList;
    }
    public List<String> getFileIds() {
        return fileIds;
    }

    public void setFileIds(List<String> fileIds) {
        this.fileIds = fileIds;
    }
}
