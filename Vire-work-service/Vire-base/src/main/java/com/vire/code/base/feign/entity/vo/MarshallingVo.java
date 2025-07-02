package com.vire.code.base.feign.entity.vo;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 想定编组管理表 VO 实体类
 * </p>
 *
 * @author vire.cn
 * @since 2025-03-04 17:01:08
 */
@ApiModel(value = "想定编组管理表Vo对象", description = "想定编组管理表")
public class MarshallingVo extends BaseQueryVo {

    private Long id;

    /**
     * 想定id
     */
    @ApiModelProperty("想定id")
    private Long scenarioId;

    /**
     * 编组名称
     */
    @ApiModelProperty("编组名称")
    private String name;

    /**
     * 编组描述
     */
    @ApiModelProperty("编组描述")
    private String describe;

    /**
     * 编组阵营
     */
    @ApiModelProperty("编组阵营")
    private Integer camp;

    /**
     * 编组成员
     */
    @ApiModelProperty("编组成员")
    private List<MarshallingPlatVo> childList;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    private Long createBy;

    /**
     * 更新人
     */
    @ApiModelProperty("更新人")
    private Long updateBy;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public MarshallingVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public MarshallingVo setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
        return this;
    }

    public String getName() {
        return name;
    }

    public MarshallingVo setName(String name) {
        this.name = name;
        return this;
    }

    public String getDescribe() {
        return describe;
    }

    public MarshallingVo setDescribe(String describe) {
        this.describe = describe;
        return this;
    }

    public Integer getCamp() {
        return camp;
    }

    public MarshallingVo setCamp(Integer camp) {
        this.camp = camp;
        return this;
    }

    public Long getCreateBy() {
        return createBy;
    }

    public MarshallingVo setCreateBy(Long createBy) {
        this.createBy = createBy;
        return this;
    }

    public Long getUpdateBy() {
        return updateBy;
    }

    public MarshallingVo setUpdateBy(Long updateBy) {
        this.updateBy = updateBy;
        return this;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public MarshallingVo setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public MarshallingVo setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    public List<MarshallingPlatVo> getChildList() {
        return childList;
    }

    public void setChildList(List<MarshallingPlatVo> childList) {
        this.childList = childList;
    }

    @Override
    public String toString() {
        return "MarshallingVo{" +
                "id=" + id +
                ", scenarioId=" + scenarioId +
                ", name='" + name + '\'' +
                ", describe='" + describe + '\'' +
                ", camp=" + camp +
                ", childList=" + childList +
                ", createBy=" + createBy +
                ", updateBy=" + updateBy +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}
