package com.vire.code.scenario.scenario.utils;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.mapstruct.ConvertMapper;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * @author vire
 * @description:
 * @date 2021/4/14/0014 17:06
 */
public class PageUtils {

	public static <E, T> Page<T> entityTransferVo(Page<E> page, ConvertMapper convertMapper) {
		List<E> entities = page.getRecords();
		List<T> vos = convertMapper.sourceToTarget(entities);
		Page<T> pageVo = new Page<>();
		BeanUtils.copyProperties(page, pageVo);
		pageVo.setRecords(vos);
		return pageVo;
	}
}
