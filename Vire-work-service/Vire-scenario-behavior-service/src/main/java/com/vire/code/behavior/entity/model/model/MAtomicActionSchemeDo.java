package com.vire.code.behavior.entity.model.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.behavior.entity.model.BaseDo;
import lombok.Data;

import java.io.Serializable;

/**
 * 原子行为树方案表
 *
 * @author vire
 * @email vire
 * @date 2024-12-05 16:43:42
 */
@Data
@TableName("m_atomic_action_scheme")
public class MAtomicActionSchemeDo extends BaseDo implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@TableId(value = "BEHAVIOR_ID")
	private Long id;

	/**
	 * 来源id，复制的哪个id
	 *
	 */
	@TableField("source_id")
	private Long sourceId;
	/**
	 * 名称
	 */
	@TableField("name")
	private String name;
	/**
	 * 图类型
	 */
	@TableField("type")
	private String type;

	@TableField(value = "SCHEME_TYPE")
	private Integer schemeType;

	/**
	 * 业务流程描述
	 */
	@TableField("\"DESC\"")
	private String desc;
	/**
	 * 方案json
	 */
	@TableField("scheme_json")
	private String schemeJson;
	/**
	 * 传入c++的json
	 */
	@TableField("action_json")
	private String actionJson;
	/**
	 * 解析后的txt文件地址
	 */
	@TableField("file_url")
	private String fileUrl;
	/**
	 * 是否可编辑，1：可，0：不可
	 */
	@TableField(exist = false)
	private Integer isEdit;

	/**
	 * zip文件地址
	 */
	@TableField("ZIP_URL")
	private String zipUrl;

	@TableField("FILE_ID")
	private Long fileId;

}
