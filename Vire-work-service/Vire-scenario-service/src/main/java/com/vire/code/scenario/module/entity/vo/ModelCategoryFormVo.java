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
 * @since 2024-03-21 16:07:07
 */
@ApiModel(value = "ModelCategoryFormVo", description = "")
public class ModelCategoryFormVo extends BaseQueryVo {
    private static final long serialVersionUID = 1L;
    @ApiModelProperty("类型id")
    private Long categoryId;

    @ApiModelProperty("类型名称")
    private String categoryName;

    @ApiModelProperty("父级id")
    private Long parentId;

    @ApiModelProperty("当前层级")
    private Long currentCategory;

    @ApiModelProperty("描述")
    private String descrip;

    @ApiModelProperty("当前水平")
    private Long currentLevel;

    @ApiModelProperty("图标")
    private String icon;

    @ApiModelProperty("uuid")
    private String uuid;

    public Long getCategoryId() {
        return categoryId;
    }

    public ModelCategoryFormVo setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
        return this;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public ModelCategoryFormVo setCategoryName(String categoryName) {
        this.categoryName = categoryName;
        return this;
    }

    public Long getParentId() {
        return parentId;
    }

    public ModelCategoryFormVo setParentId(Long parentId) {
        this.parentId = parentId;
        return this;
    }

    public Long getCurrentCategory() {
        return currentCategory;
    }

    public ModelCategoryFormVo setCurrentCategory(Long currentCategory) {
        this.currentCategory = currentCategory;
        return this;
    }

    public String getDescrip() {
        return descrip;
    }

    public ModelCategoryFormVo setDescrip(String descrip) {
        this.descrip = descrip;
        return this;
    }

    public Long getCurrentLevel() {
        return currentLevel;
    }

    public ModelCategoryFormVo setCurrentLevel(Long currentLevel) {
        this.currentLevel = currentLevel;
        return this;
    }

    public String getIcon() {
        return icon;
    }

    public ModelCategoryFormVo setIcon(String icon) {
        this.icon = icon;
        return this;
    }

    public String getUuid() {
        return uuid;
    }

    public ModelCategoryFormVo setUuid(String uuid) {
        this.uuid = uuid;
        return this;
    }

    @Override
    public String toString() {
        return "ModelCategoryForm{" +
                "categoryId = " + categoryId +
                ", categoryName = " + categoryName +
                ", parentId = " + parentId +
                ", currentCategory = " + currentCategory +
                ", descrip = " + descrip +
                ", currentLevel = " + currentLevel +
                ", icon = " + icon +
                ", uuid = " + uuid +
                "}";
    }
}
