package com.vire.code.task.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.form.NodeHeartBeatForm;
import com.vire.code.task.entity.model.Node;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:51
 */
public interface INodeService extends IService<Node> {

    void heartbeat(NodeHeartBeatForm heartBeatForm);


    /**
     * 移除小于指定时间戳的节点
     *
     * @param time
     */
    void removeTimeoutNode(Long time);

    List<Node> getAvailableNodes(Integer type);
}
