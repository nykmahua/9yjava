package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.model.EvtParesContent;
import com.vire.code.scenario.scenario.entity.pojo.EvtRow;
import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;
import com.vire.code.scenario.scenario.entity.vo.ReqEvtContentVo;
import com.vire.code.scenario.scenario.mapper.EvtParesContentMapper;
import com.vire.code.scenario.scenario.service.IEvtParesContentService;
import com.vire.code.scenario.scenario.utils.EvtReaderUtil;
import org.apache.commons.lang.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
                String query=EvtReaderUtil.VALUE_SEPARATOR+keyword+EvtReaderUtil.VALUE_SEPARATOR;
                queryWrapper.like(EvtParesContent::getEvtRows,query);
            }
        }

        if(evtContentVo.getNotContainKeywords() != null &&!evtContentVo.getNotContainKeywords().isEmpty()){
            List<String> notContainKeywords = evtContentVo.getNotContainKeywords();
            for (String notContainKeyword : notContainKeywords) {
            String query=EvtReaderUtil.VALUE_SEPARATOR+notContainKeyword+EvtReaderUtil.VALUE_SEPARATOR;
                queryWrapper.notLike(EvtParesContent::getEvtRows,query);
            }
        }
        queryWrapper.orderByAsc(EvtParesContent::getTime);
        Page<EvtParesContent> evtParesContentPage = evtParesContentMapper.selectPage(page, queryWrapper);
        Page<EvtObjectVo> resultPage = getEvtObjectVoPage(evtParesContentPage);
        return resultPage;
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
                    String evtRowsStr = evtParesContent.getEvtRows().replace(EvtReaderUtil.VALUE_SEPARATOR,"");

                    List<EvtRow> evtRows = JSONArray.parseArray(evtRowsStr).toJavaList(EvtRow.class);
                    String rowKey = evtParesContent.getRowKey();

                    boolean attribute = rowKey.contains(EvtReaderUtil.ATTRIBUTE);
                    boolean fieldList = rowKey.contains(EvtReaderUtil.FIELD_LIST);

                    if(!StringUtils.isEmpty(rowKey)){

                        EvtRow evtRow1 = evtRows.remove(evtRows.size() - 1);

                        if( attribute && fieldList){

                            EvtRow evtRow2 = evtRows.remove(evtRows.size() - 1);
                            if(evtRow1.containsKey(EvtReaderUtil.FIELD_LIST) ){
                                evtObjectVo.setFieldList(JSONArray.parseArray( JSONObject.toJSONString(evtRow1.get(EvtReaderUtil.FIELD_LIST))).toJavaList(String.class));
                                evtObjectVo.setEvtObjectAttribute(JSONObject.parseObject(JSONObject.toJSONString(evtRow2.getJSONObject(EvtReaderUtil.ATTRIBUTE))).toJavaObject(Map.class));
                            }else {

                                evtObjectVo.setFieldList(JSONArray.parseArray(JSONObject.toJSONString(evtRow2.get(EvtReaderUtil.FIELD_LIST))).toJavaList(String.class));
                                evtObjectVo.setEvtObjectAttribute(JSONObject.parseObject(JSONObject.toJSONString(evtRow1.getJSONObject(EvtReaderUtil.ATTRIBUTE))).toJavaObject(Map.class));
                            }
                        }else {

                            if(evtRow1.containsKey(EvtReaderUtil.FIELD_LIST)){
                                evtObjectVo.setFieldList(JSONArray.parseArray(JSONObject.toJSONString(evtRow1.get(EvtReaderUtil.FIELD_LIST))).toJavaList(String.class));
                            }

                            if(evtRow1.containsKey(EvtReaderUtil.ATTRIBUTE)){
                                evtObjectVo.setEvtObjectAttribute(JSONObject.parseObject(JSONObject.toJSONString(evtRow1.getJSONObject(EvtReaderUtil.ATTRIBUTE))).toJavaObject(Map.class));
                            }
                        }
                    }
                    evtObjectVo.setRows(evtRows);
                }
            }catch (Exception e){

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
