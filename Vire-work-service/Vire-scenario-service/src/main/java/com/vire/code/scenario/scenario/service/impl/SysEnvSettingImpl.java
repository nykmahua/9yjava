package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.file.FileSystemUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.text.csv.CsvUtil;
import cn.hutool.core.text.csv.CsvWriter;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.lock.LockInfo;
import com.baomidou.lock.LockTemplate;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.common.InputStreamMultipartFile;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.base.entity.form.TaskResultNotifyForm;
import com.vire.code.base.entity.req.RecycleAddForm;
import com.vire.code.base.enums.FileTypeEnum;
import com.vire.code.base.enums.TaskStatusEnum;
import com.vire.code.base.enums.TaskTypeEnum;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.TaskFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.minio.XMinioClient;
import com.vire.code.base.utils.*;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.aspect.DownloadsCounter;
import com.vire.code.scenario.common.entity.form.RatingSaveRequest;
import com.vire.code.scenario.common.entity.vo.AvgRatingsGetResp;
import com.vire.code.scenario.common.license.ActivationCodeUtil;
import com.vire.code.scenario.common.license.ScenarioCrypt;
import com.vire.code.scenario.common.license.SerialNumberUtil;
import com.vire.code.scenario.common.mapper.GlobalConfigMapper;
import com.vire.code.scenario.common.service.IDownloadsCounterService;
import com.vire.code.scenario.common.service.IRatingService;
import com.vire.code.scenario.common.service.IRecycleService;
import com.vire.code.scenario.config.CustomerLockExecutor;
import com.vire.code.scenario.config.ScenarioConfig;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.enums.ParaModuleIsDeletedEnum;
import com.vire.code.scenario.module.mapper.ModelLibraryMapper;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.module.service.VcsService;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.module.utils.ZipUtil;
import com.vire.code.scenario.scenario.config.ScenarioModeConfig;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.convert.IScenarioConvert;
import com.vire.code.scenario.scenario.entity.convert.IScenarioCustomConvert;
import com.vire.code.scenario.scenario.entity.dto.SetMulitSampleParamDto;
import com.vire.code.scenario.scenario.entity.dto.TerrainDTO;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.*;
import com.vire.code.scenario.scenario.entity.vo.*;
import com.vire.code.scenario.scenario.enums.scenario.MonteCarloRandomSeedTypeEnum;
import com.vire.code.scenario.scenario.mapper.MetricsInfoMapper;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.scenario.mapper.ScenarioMapper;
import com.vire.code.scenario.scenario.mapper.SysEnvSettingMapper;
import com.vire.code.scenario.scenario.service.*;
import com.vire.code.scenario.scenario.service.provider.ExperimentDesignProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentSimpleSetProvider;
import com.vire.code.scenario.scenario.utils.*;
import com.vire.code.scenario.scenario.utils.EarthPositionCalculateUtil;
import com.vire.code.scenario.scenario.utils.StrUtils;
import com.vire.code.scenario.version.constant.VersionConstant;
import com.vire.code.scenario.version.entity.form.ScenarioVersionCreateRequest;
import com.vire.code.scenario.version.entity.vo.VersionVo;
import com.vire.code.scenario.version.service.VersionService;
import com.vire.code.utils.BaseUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.FileSystem;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.vire.code.scenario.common.constant.Constant.DOWNLOADS_COUNTER_SCENARIO;
import static com.vire.code.scenario.common.constant.Constant.RATING_TYPE_SCENARIO;

/**
 * <p>
 * 仿真想定表 服务实现类
 * </p>
 *
 * @author vire
 * @date 2024-05-13 08:55:09
 */
@Slf4j
@Service
public class SysEnvSettingImpl extends ServiceImpl<SysEnvSettingMapper, SysEnvSetting> implements ISysEnvSettingService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SysEnvSettingImpl.class);

    @Override
    public SysEnvSetting qury(String scenarioId) {
        LambdaQueryWrapper<SysEnvSetting> wrapper = new LambdaQueryWrapper<SysEnvSetting>()
                .eq(SysEnvSetting::getScenarioId, scenarioId);
        return getOne(wrapper);
    }

    @Override
    public void addOrUpdate(SysEnvSetting data) {
        String scenarioId = data.getScenarioId();
        SysEnvSetting qury = this.qury(scenarioId);
        if (qury == null) {
            SysEnvSetting sysEnvSetting = new SysEnvSetting();
            sysEnvSetting.setScenarioId(scenarioId);
            sysEnvSetting.setTemplate(data.getTemplate());
            save(sysEnvSetting);
        } else {
            Long id = qury.getId();
            data.setId(id);
            updateById(data);
        }

    }


}
