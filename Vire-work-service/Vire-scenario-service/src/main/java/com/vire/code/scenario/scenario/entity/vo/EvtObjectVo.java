package com.vire.code.scenario.scenario.entity.vo;

import com.vire.code.scenario.scenario.entity.pojo.EvtObjectAttribute;
import com.vire.code.scenario.scenario.entity.pojo.EvtRow;

import java.util.*;

public class EvtObjectVo {
    private String id;
    private String evtId;
    private String evtParesId;
    private String time;
    private String interactor;
    private String platform;
    private String status;
    private List<String> fieldList;
    private LinkedHashMap<String,String> evtObjectAttribute;

    private List<EvtRow> rows ;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<EvtRow> getRows() {
        if(this.rows == null){
            synchronized (this){
                if(this.rows == null){
                    this.rows = new ArrayList<>();
                }
            }
        }
        return this.rows;
    }

    public String getEvtId() {
        return evtId;
    }

    public void setEvtId(String evtId) {
        this.evtId = evtId;
    }

    public String getEvtParesId() {
        return evtParesId;
    }

    public void setEvtParesId(String evtParesId) {
        this.evtParesId = evtParesId;
    }

    public void setRows(List<EvtRow> rows) {
        this.rows = rows;
    }

    public List<String> getFieldList() {
        return fieldList;
    }

    public void setFieldList(List<String> fieldList) {
        this.fieldList = fieldList;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getInteractor() {
        return interactor;
    }

    public void setInteractor(String interactor) {
        this.interactor = interactor;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }


    public LinkedHashMap<String, String> getEvtObjectAttribute() {
        return evtObjectAttribute;
    }

    public void setEvtObjectAttribute(LinkedHashMap<String, String> evtObjectAttribute) {
        this.evtObjectAttribute = evtObjectAttribute;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
