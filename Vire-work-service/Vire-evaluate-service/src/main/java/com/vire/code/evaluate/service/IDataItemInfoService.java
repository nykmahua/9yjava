package com.vire.code.evaluate.service;

import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.model.DataItemInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 评估数据项信息 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
public interface IDataItemInfoService extends IService<DataItemInfo> {

    Result<String> addDataItemInfo(DataItemInfo info);

    Result<String> updataItemInfo(DataItemInfo info);

    Result<String> deleteDataItemById(String id);
}
