package com.vire.code.scenario.module.constant;

import com.vire.code.scenario.module.entity.vo.ModelCategoryFormTreeVo;
import org.apache.commons.lang3.StringUtils;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/20 9:13
 */
public interface ModelCategoryConstant {
    String NO_CLASSIFICATION = "暂不分类";
    String OTHER = "其他";


    /**
     * 使用引擎用的分类进行排序
     */
    Map<String, Integer> CATEGORY_SORT = new HashMap<String, Integer>() {
        {
            put("空中平台", 1);
            put("水面平台", 2);
            put("水下平台", 3);
            put("地面平台", 4);
            put("太空平台", 5);
            put("武器平台", 6);

            put("运动组件", 7);
            put("传感器组件", 8);
            put("通信组件", 9);
            put("武器组件", 10);
            put("处理器组件", 11);
            put("其他组件", 12);
        }
    };

    /**
     * 使用分类名称排序
     */
    Map<String, Integer> CATEGORY_NAME_SORT = new HashMap<String, Integer>() {
        {
            put("侦察监视机", 1);
            put("反潜机", 2);
            put("预警机", 3);
            put("巡逻机", 4);
            put("电子战飞机", 5);
        }
    };

    /**
     * 根据什么规则来排序呢
     */
    Comparator<ModelCategoryFormTreeVo> comparator = (node1, node2) -> {
        // 比较
        String path1 = node1.getPath();
        String path2 = node2.getPath();
        if (StringUtils.isBlank(path1) && StringUtils.isBlank(path2)) {
            return 0;
        }
        if (StringUtils.isBlank(path1)) {
            return 1;
        }
        if (StringUtils.isBlank(path2)) {
            return -1;
        }

        String[] length1 = path1.split("\\.");
        String[] length2 = path2.split("\\.");
        if (length2.length == length1.length) {
            String name1 = length1[length1.length - 1];
            Integer num1 = ModelCategoryConstant.CATEGORY_SORT.get(name1);
            String name2 = length2[length2.length - 1];
            Integer num2 = ModelCategoryConstant.CATEGORY_SORT.get(name2);

            if (Objects.nonNull(num1) && Objects.nonNull(num2)) {
                return num1.compareTo(num2);
            }
            if (Objects.nonNull(num1)) {
                return -1;
            }
            if (Objects.nonNull(num2)) {
                return 1;
            }
            return name1.compareTo(name2);
        } else {
            return length1.length - length2.length;
        }
    };


    /**
     * 根据分类名称自定义顺序排序
     */
    Comparator<ModelCategoryFormTreeVo> categoryNameComparator = (node1, node2) -> {
        // 比较
        String name1 = node1.getName();
        String name2 = node2.getName();
        if (StringUtils.isBlank(name1) && StringUtils.isBlank(name2)) {
            return 0;
        }
        if (StringUtils.isBlank(name1)) {
            return 1;
        }
        if (StringUtils.isBlank(name2)) {
            return -1;
        }

        Integer node1Order = CATEGORY_NAME_SORT.get(name1);
        Integer node2Order = CATEGORY_NAME_SORT.get(name2);

        if (node1Order == null && node2Order == null) {
            return 0;
        }
        if (node1Order == null) {
            return 1;
        }
        if (node2Order == null) {
            return -1;
        }

        if (node1Order > node2Order) {
            return 1;
        } else if (node1Order < node2Order) {
            return -1;
        }

        return 0;
    };
}
