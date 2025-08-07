package com.vire.code.scenario.scenario.entity.vo;

import lombok.Data;

import java.util.List;

@Data
public class LcForceOrgVo {

    private Long relId;

    private Long forceId;

    private String forceName;

    private Long parentId;

    private String lon;

    private String lat;

    private String type;

    private String forceLevel;

    /**
     * 军兵种
     */
    private String forceArms;

    /**
     * 战区方向
     */
    private String theater;

    /**
     * 驻地类型
     */
    private String locationType;

    private List<Radius> radiusList;

    //private List<LcForceOrgVo> children;

    @Data
    public static class Radius {

        /**
         * 装备ID
         */
        private Long moduleId;

        /**
         * 装备名称
         */
        private String moduleName;

        /**
         * 发现距离
         */
        private Float scoutRadius;

        /**
         * 作战半径
         */
        private Float combatRadius;

        private List<LcForcePayloadListVo> payloadMountingList;
    }

}
