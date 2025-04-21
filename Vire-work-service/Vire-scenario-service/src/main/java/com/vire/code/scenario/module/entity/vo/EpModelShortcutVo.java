package com.vire.code.scenario.module.entity.vo;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-04-09 17:12:41
 */
@ApiModel(value = "EpModelShortcutVo", description = "")
public class EpModelShortcutVo extends BaseQueryVo {

    private Long id;
    @ApiModelProperty("分类id")
    private Long categoryId;

    private Long userId;
    @ApiModelProperty("图标")
    private String icon;

    public Long getId() {
        return id;
    }

    public EpModelShortcutVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public EpModelShortcutVo setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
        return this;
    }

    public Long getUserId() {
        return userId;
    }

    public EpModelShortcutVo setUserId(Long userId) {
        this.userId = userId;
        return this;
    }

    @Override
    public String toString() {
        return "EpModelShortcut{" +
                "id = " + id +
                ", categoryId = " + categoryId +
                ", userId = " + userId +
                "}";
    }

    public String getIcon() {
        return icon;
    }

    public EpModelShortcutVo setIcon(String icon) {
        this.icon = icon;
        return this;
    }
}
