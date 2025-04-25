package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.scenario.module.entity.model.EvtResource;
import com.vire.code.scenario.module.mapper.EvtResourceMapper;
import com.vire.code.scenario.module.service.IEvtResourceService;
import com.vire.code.scenario.scenario.entity.pojo.EvtRow;
import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;
import com.vire.code.scenario.scenario.service.IEventService;
import com.vire.code.scenario.scenario.service.IEvtParesContentService;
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
public class EventServiceImpl extends ServiceImpl<EvtResourceMapper,EvtResource> implements IEventService {


}
