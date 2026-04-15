/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.asset.center.enums;

import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TutorialCenterEnum {

    QUICK_START_GUIDE("quick-start-guide", "quick_start_guide.pdf", "快速入门指南"),
    COMMON_SOFTWARE_PROBLEMS("common-software-problems", "common_software_problems.pdf", "软件常见问题"),
    SCENARIO_EDIT("scenario-edit", "scenario_edit.pdf", "想定编辑工具手册"),
    MODEL_MANAGER("model-manager", "model_manager.pdf", "模型管理工具手册"),
    BEHAVIOR_EDIT("behavior-edit", "behavior_edit.pdf", "行为编辑工具手册"),
    SIMULATION_OPERATION("simulation-operation", "simulation_operation.pdf", "仿真运行工具手册"),
    SIMULATION_PLAYBACK("simulation-playback", "simulation_playback.pdf", "仿真回放工具手册"),
    PERFORMANCE_EVALUATION("performance-evaluation", "performance_evaluation.pdf", "效能评估工具手册"),
    EXPERIMENTAL_DESIGN("experimental-design", "experimental_design.pdf", "实验设计工具手册"),
    ASSET_CENTER("asset-center", "asset_center.pdf", "资产中心使用手册"),

    ;

    private final String fileType;
    private final String fileName;
    private final String fileDescription;

    public static String getFileName(String keyword) {
        for (TutorialCenterEnum value : values()) {
            if (value.getFileType().equals(keyword)) {
                return value.getFileName();
            }
        }
        throw new ServiceException("文件不存在");
    }
}
