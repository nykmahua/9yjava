package com.vire.code.base.feign.entity.form.diff;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author vire
 * @date 2022/8/11 9:02
 */
public class PropMatchInput {

    @JsonProperty("TranmodelType")
    private TranmodelType tranmodelType;


    @JsonProperty("RecvmodelType")
    private RecvmodelType recvmodelType;

    public TranmodelType getTranmodelType() {
        return tranmodelType;
    }

    public void setTranmodelType(TranmodelType tranmodelType) {
        this.tranmodelType = tranmodelType;
    }

    public RecvmodelType getRecvmodelType() {
        return recvmodelType;
    }

    public void setRecvmodelType(RecvmodelType recvmodelType) {
        this.recvmodelType = recvmodelType;
    }
}
