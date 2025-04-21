package com.vire.code.scenario.common.core.type;

import com.vire.code.scenario.common.core.type.service.RecycleTypeService;
import com.vire.code.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:27
 */
@Component
public class RecycleTypeFactory {

    private static Map<Integer, RecycleTypeService> typeServiceMap;

    @Autowired
    public RecycleTypeFactory(List<RecycleTypeService> serviceList) {
        typeServiceMap = serviceList.stream()
                .collect(Collectors.toMap(RecycleTypeService::getType, a -> a, (a1, a2) -> a2));
    }

    public static RecycleTypeService getRecycleTypeService(int type) {
        RecycleTypeService recycleTypeService = typeServiceMap.get(type);
        if (Objects.isNull(recycleTypeService)) {
            throw new ServiceException("未找到对应的类型");
        }
        return recycleTypeService;
    }

}
