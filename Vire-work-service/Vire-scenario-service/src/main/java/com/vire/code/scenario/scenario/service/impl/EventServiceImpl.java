package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.scenario.module.entity.model.EvtResource;
import com.vire.code.scenario.module.service.IEvtResourceService;
import com.vire.code.scenario.scenario.entity.pojo.EvtRow;
import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;
import com.vire.code.scenario.scenario.service.IEventService;
import com.vire.code.scenario.scenario.utils.EvtFieldUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
@Slf4j
@Service
public class EventServiceImpl implements IEventService {

    @Resource
    private IEvtResourceService iEvtResourceService;

    @Resource
    private MinioFeignClient minioFeignClient;

    @Override
    public List<EvtObjectVo> readEvtFromByFileId(String fileId)  {
        log.info("正在读取minio的evt文件,fileId:{}",fileId);
        InputStream inputStream = minioFeignClient.downloadFile(Long.parseLong(fileId));
        if(inputStream == null){
            log.info("读取minio的evt文件失败,fileId:{}",fileId);
            return new ArrayList<>();
        }
        log.info("正在解析evt事件文件，fileId:{}",fileId);
        return getEvtObjectVos(inputStream,fileId);
    }

    private List<EvtObjectVo> getEvtObjectVos(InputStream inputStream,String fileId) {

        Map<String, String> evtFieldMap = EvtFieldUtil.evtFieldMap;
        BufferedReader br = null;
        List<EvtObjectVo> evtObjectList = new ArrayList<>();
        try {
            br = new BufferedReader(new InputStreamReader(inputStream));
            String line = null;

            //正则过滤evt文件，AI 人肉检索的，不做多解释
            String regex= "(?:\\w[\\w_]*:)?(\\w[\\w_]*):\\s*((?:(?!\\s+\\w[\\w_]*:).)+)";  //可用需优化
            Set<String> keys = evtFieldMap.keySet();
            Pattern pattern = Pattern.compile(regex);
            //一次事件是一个对象
            EvtObjectVo evtObject = null;
            //每行是个row 是个 json对象，
            while ((line = br.readLine())!= null){
                if(StringUtils.isEmpty(line)){
                    continue;
                }

                //确认是否是事件的开始
                if(EvtFieldUtil.evtIsStart(line) && evtObject == null){ //判断是否开启新的事件，如果开启，首个事件不添加到事件list中
                    evtObject = new EvtObjectVo();
                    evtObject.setStatus(EvtFieldUtil.STATUS_1);
                    EvtFieldUtil.headerLinePare(line, evtObject);
                    continue;
                }else if(EvtFieldUtil.evtIsStart(line) && evtObject != null){ // 判断 是否开启新的事件，如果开启新的事件，将上一个事件添加到集合中，创建当前事件
                    evtObjectList.add(evtObject);
                    evtObject = new EvtObjectVo();
                    EvtFieldUtil.headerLinePare(line, evtObject);
                    continue;
                }

                //对有标头的事件进行解析
                String header = "";
                for (String key : keys) {
                    if( line.contains(key)){
                        int index = line.indexOf(key);
                        if(index != -1){
                            line = line.substring(index+key.length());
                            if(line.length()>0 && Character.isWhitespace(line.charAt(0))){
                                line=line.substring(1,line.length());
                            }
                        }
                        header = evtFieldMap.get(key);
                        break;
                    }
                }

                //取出事件集合
                List<EvtRow> rows = evtObject.getRows();
                //创建事件的最小记录单元
                EvtRow evtRowAtom = new EvtRow();

                // 对LLA 特殊行进行解析
                if(EvtFieldUtil.specialFieldLLAHandle( line,  header,  rows,  evtRowAtom))continue;

                //对事件进行匹配
                Matcher matcher = pattern.matcher(line);
                while (matcher.find()){
                    String key = matcher.group(1);
                    String value = matcher.group(2);
                    // 事件的value最后一行可能存在 \ ，过滤掉
                    if(value.length() >0 && value.charAt(value.length() -1)=='\\'){
                        value = value.substring(0,value.length()-1);
                    }
                    //事件保存
                    evtRowAtom.put(key,value);
                }

                EvtFieldUtil.addEvtRow(header, rows, evtRowAtom);
            }
        } catch (Exception e) {
            log.error("evt文件解析失败，失败原因：{}",e.getMessage());
            e.printStackTrace();
        }finally {
            try {
                if(br != null){
                    br.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        log.info("解析evt事件文件成功,文件id:{}",fileId);
        return evtObjectList;
    }




}
