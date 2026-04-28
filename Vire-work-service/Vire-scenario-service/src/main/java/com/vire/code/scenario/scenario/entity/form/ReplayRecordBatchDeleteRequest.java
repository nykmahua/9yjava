package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import java.util.List;


@Data
public class ReplayRecordBatchDeleteRequest {

    private List<Long> ids;

}
