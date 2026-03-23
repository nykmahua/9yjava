package com.vire.code.scenario.module.Listener;

import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.scenario.module.entity.model.EvtResource;
import com.vire.code.scenario.module.event.EvtFileParesEvent;
import com.vire.code.scenario.scenario.entity.model.EvtParesContent;
import com.vire.code.scenario.scenario.entity.pojo.EvtRow;
import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;
import com.vire.code.scenario.scenario.service.IEventService;
import com.vire.code.scenario.scenario.service.IEvtParesContentService;
import com.vire.code.scenario.scenario.utils.EvtReaderUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 事件阅读器的监听器
 */
@Slf4j
@Component
public class EvtFileParesEventListener {

    @Resource
    private IEvtParesContentService iEvtParesContentService;

    @Resource
    private IEventService iEventService;

    @Resource
    private MinioFeignClient minioFeignClient;

    @EventListener
    public void handleEvtFileParesEvent(EvtFileParesEvent event) {
        List<String> fileIds = event.getFileIds();
        for (String fileId : fileIds) {
            log.info("正在读取minio的evt文件,fileId:{}", fileId);
            InputStream inputStream = minioFeignClient.downloadFile(Long.parseLong(fileId));
            if (inputStream == null) {
                log.info("读取minio的evt文件失败,fileId:{}", fileId);
                continue;
            }
            log.info("正在解析evt事件文件，fileId:{}", fileId);
            List<EvtObjectVo> evtObjectVos = paresEvtFile(inputStream, fileId);
            log.info("evt文件解析完毕正在入库，fileId:{}", fileId);
            //先上传 再解析，正常流程，文件信息一定在表里存着
            //查询当前evt事件的文件信息
            LambdaQueryWrapper<EvtResource> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(EvtResource::getFileId, fileId);
            EvtResource evtResource = iEventService.getOne(queryWrapper);
            if (evtResource == null) { //没存 说明系统异常
                log.error("解析evt事件文件数据入库错误，文件id:{}", fileId);
                continue;
            }

            //先删除已经解析好的事件内容表数据，再插入新的
            LambdaQueryWrapper<EvtParesContent> paresContentWrapper = new LambdaQueryWrapper<>();
            paresContentWrapper.eq(EvtParesContent::getEvtId, evtResource.getId());
            iEvtParesContentService.remove(paresContentWrapper);
            List<EvtParesContent> evtParesContentList = new ArrayList<>();
            for (EvtObjectVo evtObjectVo : evtObjectVos) {
                EvtParesContent evtParesContent = new EvtParesContent();
                evtParesContent.setEvtId(evtResource.getId());
                evtParesContent.setStatus(evtObjectVo.getStatus());
                evtParesContent.setTime(evtObjectVo.getTime());
                evtParesContent.setPlatform(evtObjectVo.getPlatform());
                evtParesContent.setInteractor(evtObjectVo.getInteractor());
                evtParesContent.setCreateUserId(evtResource.getCreateUserId());
                List<EvtRow> rows = evtObjectVo.getRows();
                JSONArray jsonArray = new JSONArray();

                if (evtObjectVo.getFieldList() != null && !evtObjectVo.getFieldList().isEmpty()) {
                    jsonArray.add(EvtReaderUtil.FIELD_LIST);
                    EvtRow row = new EvtRow();
                    row.put(EvtReaderUtil.FIELD_LIST, evtObjectVo.getFieldList());
                    rows.add(row);
                }

                if (evtObjectVo.getEvtObjectAttribute() != null && !evtObjectVo.getEvtObjectAttribute().isEmpty()) {
                    jsonArray.add(EvtReaderUtil.ATTRIBUTE);
                    EvtRow row = new EvtRow();
                    row.put(EvtReaderUtil.ATTRIBUTE, evtObjectVo.getEvtObjectAttribute());
                    rows.add(row);
                }

                if (evtObjectVo.getRows() != null && !evtObjectVo.getRows().isEmpty()) {
                    evtParesContent.setEvtRows(JSONArray.toJSONString(evtObjectVo.getRows()));
                }
                if (!jsonArray.isEmpty()) {
                    evtParesContent.setRowKey(jsonArray.toJSONString());
                }
                evtParesContent.setCreateTime(new Date());
                evtParesContent.setUpdateTime(new Date());
                evtParesContentList.add(evtParesContent);
            }
            //数据入库了
            iEvtParesContentService.saveBatch(evtParesContentList);
        }

    }


    public List<EvtObjectVo> paresEvtFile(InputStream inputStream, String fileId, String... eventNames) {
        HashSet<String> filteredEventNames = new HashSet<>(Arrays.asList(eventNames));

        BufferedReader br = null;
        List<EvtObjectVo> evtObjectList = new ArrayList<>();
        try {
            br = new BufferedReader(new InputStreamReader(inputStream));
            String line = null;

            //正则过滤evt文件，AI 人肉检索的，不做多解释
            String regex = "(?:\\w[\\w_]*:)?(\\w[\\w_]*):\\s*((?:(?!\\s+\\w[\\w_]*:).)+)";  //

            Pattern pattern = Pattern.compile(regex);
            //一次事件是一个对象
            EvtObjectVo evtObject = null;
            //每行是个row 是个 json对象，
            int column = 0;
            while ((line = br.readLine()) != null) {
                if (StringUtils.isEmpty(line)) {
                    continue;
                }
                //确认是否是事件的开始
                if (EvtReaderUtil.evtIsStart(line) && evtObject == null) { //判断是否开启新的事件，如果开启，首个事件不添加到事件list中
                    column = 0;
                    evtObject = new EvtObjectVo();
                    evtObject.setStatus(EvtReaderUtil.STATUS_1);
                    column = EvtReaderUtil.headerLinePare(line, evtObject, column);
                    continue;
                } else if (EvtReaderUtil.evtIsStart(line) && evtObject != null) { // 判断 是否开启新的事件，如果开启新的事件，将上一个事件添加到集合中，创建当前事件
                    column = 0;
                    if (eventNames.length == 0 || filteredEventNames.contains(evtObject.getPlatform())) {
                        evtObjectList.add(evtObject);
                    }
                    evtObject = new EvtObjectVo();
                    evtObject.setStatus(EvtReaderUtil.STATUS_1);
                    column = EvtReaderUtil.headerLinePare(line, evtObject, column);
                    continue;
                }

                //对有标头的事件进行解析
                String header = "";

                Pattern patternMark = Pattern.compile("^\\s*([^:\\s]+:)(\\s+)([^:\\s]+:)(\\s+)[^:\\s].*$");
                Matcher matcherMark = patternMark.matcher(line);
                if (matcherMark.find()) {
                    header = matcherMark.group(1);
                    line = line.substring(line.indexOf(header) + header.length());
                    header = header.substring(0, header.length() - 1) + "_" + column;
                }

                if (evtObject == null) {
                    evtObject = new EvtObjectVo();
                }
                //取出事件集合
                List<EvtRow> rows = evtObject.getRows();
                //创建事件的最小记录单元
                EvtRow evtRowAtom = new EvtRow();

                // 对LLA 特殊行进行解析
                int offset = EvtReaderUtil.specialFieldLLAHandle(line, header, rows, evtRowAtom, column);
                if (offset > column) {
                    column = offset;
                    continue;
                }

                //对事件进行匹配
                Matcher matcher = pattern.matcher(line);
                while (matcher.find()) {
                    ++column;
                    String key = matcher.group(1);
                    String value = matcher.group(2);
                    // 事件的value最后一行可能存在 \ ，过滤掉
                    if (value.length() > 0 && value.charAt(value.length() - 1) == '\\') {
                        value = value.substring(0, value.length() - 1);
                    }
                    value = EvtReaderUtil.seqNum(column) + value.trim() + EvtReaderUtil.seqNum(column);
                    //事件保存
                    if (evtRowAtom.containsKey(key)) {
                        evtRowAtom.put(key + "_" + column, value);
                    } else {
                        evtRowAtom.put(key, value);
                    }
                }

                EvtReaderUtil.addEvtRow(header, rows, evtRowAtom);
            }
        } catch (Exception e) {
            log.error("evt文件解析失败，失败原因：{}", e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (br != null) {
                    br.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        log.info("解析evt事件文件成功,文件id:{}", fileId);
        return evtObjectList;
    }
}
