package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson.*;

import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.vire.code.scenario.scenario.entity.model.EvtParesContent;
import com.vire.code.scenario.scenario.entity.pojo.EvtRow;
import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;
import com.vire.code.scenario.scenario.entity.vo.EvtPlatVo;
import com.vire.code.scenario.scenario.entity.vo.ReqEvtContentVo;
import com.vire.code.scenario.scenario.mapper.EvtParesContentMapper;
import com.vire.code.scenario.scenario.service.IEvtParesContentService;
import com.vire.code.scenario.scenario.utils.EvtReaderUtil;
import org.apache.commons.lang.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.StringReader;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EvtParesContentServiceImpl extends ServiceImpl<EvtParesContentMapper,EvtParesContent> implements IEvtParesContentService {

    @Resource
    private EvtParesContentMapper evtParesContentMapper;

    @Override
    public  Page<EvtObjectVo> getEvtContent(ReqEvtContentVo evtContentVo) {

        Page<EvtParesContent> page = new Page<>(evtContentVo.getPageNum(),evtContentVo.getPageSize());
        LambdaQueryWrapper<EvtParesContent> queryWrapper = new LambdaQueryWrapper <>();

        queryWrapper.eq(EvtParesContent::getEvtId,evtContentVo.getEvtId());

        if(!StringUtils.isEmpty(evtContentVo.getTime())){
            queryWrapper.eq(EvtParesContent::getTime,evtContentVo.getTime());
        }

        if(!StringUtils.isEmpty(evtContentVo.getNoTime())){
            queryWrapper.ne(EvtParesContent::getTime,evtContentVo.getNoTime());
        }

        if(!StringUtils.isEmpty(evtContentVo.getInteractor())){
            queryWrapper.eq(EvtParesContent::getInteractor,evtContentVo.getInteractor());
        }

        if(!StringUtils.isEmpty(evtContentVo.getNoInteractor())){
            queryWrapper.ne(EvtParesContent::getInteractor,evtContentVo.getNoInteractor());
        }

        if(!StringUtils.isEmpty(evtContentVo.getPlatform())){
            queryWrapper.eq(EvtParesContent::getPlatform,evtContentVo.getPlatform());
        }

        if(!StringUtils.isEmpty(evtContentVo.getNoPlatform())){
            queryWrapper.ne(EvtParesContent::getPlatform,evtContentVo.getNoPlatform());
        }

        if(evtContentVo.getFilterIds() != null && !evtContentVo.getFilterIds().isEmpty()){
            queryWrapper.notIn(EvtParesContent::getId,evtContentVo.getFilterIds());
        }

        if(evtContentVo.getKeywords() != null &&!evtContentVo.getKeywords().isEmpty()){
            List<String> keywords = evtContentVo.getKeywords();
            for (String keyword : keywords) {
                queryWrapper.like(EvtParesContent::getEvtRows,keyword);
            }
        }

        if(evtContentVo.getNotContainKeywords() != null &&!evtContentVo.getNotContainKeywords().isEmpty()){
            List<String> notContainKeywords = evtContentVo.getNotContainKeywords();
            for (String notContainKeyword : notContainKeywords) {
                queryWrapper.notLike(EvtParesContent::getEvtRows,notContainKeyword);
            }
        }
        queryWrapper.orderByAsc(EvtParesContent::getTime);
        Page<EvtParesContent> evtParesContentPage = evtParesContentMapper.selectPage(page, queryWrapper);

        return getEvtObjectVoPage(evtParesContentPage);
    }

    @Override
    public List<EvtPlatVo> getEvtPlatList(ReqEvtContentVo evtContentVo) {
        List<EvtPlatVo> evtPlatVos = new ArrayList<>();

        List<EvtParesContent> evtParesContents = evtParesContentMapper.selectList(new LambdaQueryWrapper<EvtParesContent>()
                .eq(EvtParesContent::getEvtId, evtContentVo.getEvtId())
                .eq(!StringUtils.isEmpty(evtContentVo.getInteractor()), EvtParesContent::getInteractor, evtContentVo.getInteractor())
                .eq(!StringUtils.isEmpty(evtContentVo.getPlatform()), EvtParesContent::getPlatform, evtContentVo.getPlatform()));

        List<String> platFormList = evtParesContents.stream().map(EvtParesContent::getPlatform).collect(Collectors.toList());
        Map<String, Integer> map = new HashMap<>();
        for (String platForm : platFormList) {
            map.put(platForm, map.getOrDefault(platForm, 0) + 1);
        }

        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            EvtPlatVo evtPlatVo = new EvtPlatVo();
            evtPlatVo.setPlatName(entry.getKey());
            evtPlatVo.setPlatTotal(entry.getValue());
            evtPlatVos.add(evtPlatVo);
        }
        return evtPlatVos;
    }

    @NotNull
    private Page<EvtObjectVo> getEvtObjectVoPage(Page<EvtParesContent> evtParesContentPage) {
        List<EvtParesContent> evtParesContents = evtParesContentPage.getRecords();
        List<EvtObjectVo> evtObjectVos = new ArrayList<>();
        for (EvtParesContent evtParesContent : evtParesContents) {

            EvtObjectVo evtObjectVo = new EvtObjectVo();
            evtObjectVo.setEvtId(evtParesContent.getEvtId());
            evtObjectVo.setEvtParesId(evtParesContent.getId());
            evtObjectVo.setId(evtParesContent.getId());

            try {
                if(evtParesContent.getEvtRows() != null && evtParesContent.getEvtRows().length() != 0){
//                    String evtRowsStr = evtParesContent.getEvtRows().replaceAll("<\\d+>","");
                    String evtRowsStr = evtParesContent.getEvtRows();
                    List<EvtRow> evtRows = JSON.parseArray(evtRowsStr, EvtRow.class, Feature.OrderedField);
                    String rowKey = evtParesContent.getRowKey();
                    boolean attribute = rowKey.contains(EvtReaderUtil.ATTRIBUTE);
                    boolean fieldList = rowKey.contains(EvtReaderUtil.FIELD_LIST);

                    if(!StringUtils.isEmpty(rowKey)){
                        EvtRow evtRow1 = evtRows.remove(evtRows.size() - 1);
                        if( attribute && fieldList){
                            EvtRow evtRow2 = evtRows.remove(evtRows.size() - 1);
                            if(evtRow1.containsKey(EvtReaderUtil.FIELD_LIST) ){
                                evtObjectVo.setFieldList(JSON.parseArray( JSONObject.toJSONString(evtRow1.get(EvtReaderUtil.FIELD_LIST))  , String.class, Feature.OrderedField));
                                evtObjectVo.setEvtObjectAttribute(JSON.parseObject(JSONObject.toJSONString(evtRow1.getJSONObject(EvtReaderUtil.ATTRIBUTE)),LinkedHashMap.class,Feature.OrderedField));
                            }else {
                                evtObjectVo.setFieldList(JSON.parseArray( JSONObject.toJSONString(evtRow1.get(EvtReaderUtil.FIELD_LIST))  , String.class, Feature.OrderedField));
                                evtObjectVo.setEvtObjectAttribute(JSON.parseObject(JSONObject.toJSONString(evtRow1.getJSONObject(EvtReaderUtil.ATTRIBUTE)),LinkedHashMap.class,Feature.OrderedField));
                            }
                        }else {
                            if(evtRow1.containsKey(EvtReaderUtil.FIELD_LIST)){
                                evtObjectVo.setFieldList(JSON.parseArray( JSONObject.toJSONString(evtRow1.get(EvtReaderUtil.FIELD_LIST))  , String.class, Feature.OrderedField));
                            }
                            if(evtRow1.containsKey(EvtReaderUtil.ATTRIBUTE)){
                                evtObjectVo.setEvtObjectAttribute(JSON.parseObject(JSONObject.toJSONString(evtRow1.getJSONObject(EvtReaderUtil.ATTRIBUTE)),LinkedHashMap.class,Feature.OrderedField));
                            }
                        }
                    }
                    evtObjectVo.setRows(evtRows);
                }
            }catch (Exception e){
                log.error(e.getMessage());
            }

            evtObjectVo.setTime(evtParesContent.getTime());
            evtObjectVo.setPlatform(evtParesContent.getPlatform());
            evtObjectVo.setInteractor(evtParesContent.getInteractor());
            evtObjectVo.setStatus(evtParesContent.getStatus());
            evtObjectVos.add(evtObjectVo);
        }
        Page<EvtObjectVo> resultPage = new Page<>();
        BeanUtils.copyProperties(evtParesContentPage,resultPage);
        resultPage.setRecords(evtObjectVos);
        return resultPage;
    }
}
