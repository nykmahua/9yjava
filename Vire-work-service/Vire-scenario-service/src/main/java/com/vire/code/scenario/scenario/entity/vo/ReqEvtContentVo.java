package com.vire.code.scenario.scenario.entity.vo;

import lombok.ToString;

import java.util.List;
import java.util.Map;

@ToString
public class ReqEvtContentVo {
    private int pageSize = 10;
    private int pageNum = 1;

    private String evtId;
    private String time;
    private String interactor;
    private String platform;
    private String noPlatform;
    private String noTime;
    private String noInteractor;
    private List<String> keywords;
    private List<String> notContainKeywords;
    private List<String> filterIds;

    public List<String> getNotContainKeywords() {
        return notContainKeywords;
    }

    public void setNotContainKeywords(List<String> notContainKeywords) {
        this.notContainKeywords = notContainKeywords;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }


    public String getNoPlatform() {
        return noPlatform;
    }

    public void setNoPlatform(String noPlatform) {
        this.noPlatform = noPlatform;
    }

    public String getNoTime() {
        return noTime;
    }

    public void setNoTime(String noTime) {
        this.noTime = noTime;
    }

    public String getNoInteractor() {
        return noInteractor;
    }

    public void setNoInteractor(String noInteractor) {
        this.noInteractor = noInteractor;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public String getEvtId() {
        return evtId;
    }

    public void setEvtId(String evtId) {
        this.evtId = evtId;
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

    public List<String> getFilterIds() {
        return filterIds;
    }

    public void setFilterIds(List<String> filterIds) {
        this.filterIds = filterIds;
    }
}
