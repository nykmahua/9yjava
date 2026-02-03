package com.vire.code.scenario.common.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.vo.PageResult;
import com.vire.code.base.utils.LockUtils;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.scenario.common.core.type.RecycleTypeFactory;
import com.vire.code.scenario.common.core.type.service.RecycleTypeService;
import com.vire.code.scenario.common.entity.convert.IRecycleConvert;
import com.vire.code.scenario.common.entity.form.RecycleSearchForm;
import com.vire.code.scenario.common.entity.model.Recycle;
import com.vire.code.scenario.common.entity.vo.RecycleVo;
import com.vire.code.scenario.common.mapper.RecycleMapper;
import com.vire.code.base.entity.req.RecycleAddForm;
import com.vire.code.scenario.common.service.IRecycleService;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:21
 */
@Service
@Slf4j
public class IRecycleServiceImpl extends ServiceImpl<RecycleMapper, Recycle> implements IRecycleService {

    @Autowired
    private IRecycleConvert recycleConvert;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private static final String RECYCLE_PREFIX = "recycle_lock_";

    /**
     * 搜索回收站记录
     *
     * @param form
     * @return
     */
    @Override
    public PageResult<RecycleVo> search(RecycleSearchForm form) {
        Integer type = form.getType();
        // 通过type获取到实际的执行service
        RecycleTypeService recycleTypeService = RecycleTypeFactory.getRecycleTypeService(type);

        Map<Long, String> sourceNameMap = new HashMap<>();
        Set<Long> querySourceIds = new HashSet<>();
        String keyword = form.getKeyword();
        if (StringUtils.isNotBlank(keyword)) {
            // 当搜索内容不为空时, 需要进行查询
            keyword = keyword.toLowerCase();
            Map<Long, String> tmpMap = recycleTypeService.searchSourceName(keyword);
            sourceNameMap.putAll(tmpMap);
            querySourceIds.addAll(tmpMap.keySet());
        }

        LambdaQueryWrapper<Recycle> queryWrapper = new LambdaQueryWrapper<Recycle>()
                .eq(Recycle::getType, type)
                .orderByDesc(Recycle::getDeletedTime, Recycle::getId);
        if (CollectionUtil.isNotEmpty(querySourceIds)) {
            queryWrapper.in(Recycle::getSourceId, querySourceIds);
        }
        //
        Page<Recycle> page = page(form.page(Recycle.class), queryWrapper);
        PageResult<RecycleVo> result = PageResult.fromPageGeneric(page, RecycleVo.class);
        List<Recycle> records = page.getRecords();
        if (CollectionUtil.isEmpty(records)) {
            return result;
        }

        List<RecycleVo> recycleVos = recycleConvert.toList(records);
        result.setRecords(recycleVos);

        List<Long> userIds = records.stream().map(Recycle::getUserId).distinct().collect(Collectors.toList());
        // userIds 不会为空
        Map<Long, String> userNameMap = recycleTypeService.getUserName(userIds);

        if (CollectionUtil.isEmpty(sourceNameMap)) {
            List<Long> sourceIds = records.stream().map(Recycle::getSourceId).distinct().collect(Collectors.toList());
            // sourceIds 不会为空
            sourceNameMap.putAll(recycleTypeService.getSourceName(sourceIds));
        }

        recycleVos.forEach(a -> {
            a.setSourceName(sourceNameMap.get(a.getSourceId()));
            a.setUserName(userNameMap.get(a.getUserId()));
        });

        //
        return result;
    }

    @Override
    public void add(RecycleAddForm form) {
        Recycle recycle = recycleConvert.toEntity(form);
        // 补充userId, deletedTime
        recycle.setUserId(LoginUtil.currentUserId());
        recycle.setDeletedTime(new Date());
        save(recycle);
    }

    @Override
    public void addBatch(List<RecycleAddForm> forms) {
        List<Recycle> recycles = recycleConvert.toEntities(forms);
        recycles.forEach(recycle -> {
            recycle.setUserId(LoginUtil.currentUserId());
            recycle.setDeletedTime(new Date());
        });
        saveBatch(recycles);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void clear(Long recycleId) {
        syncRecover(recycleId, () -> {
            Recycle recycle = getById(recycleId);
            if (Objects.isNull(recycle)) {
                throw new ServiceException("未找到对应回收站记录");
            }
            clear(recycle);
        });
    }

    private void clearInternal(Long recycleId) {
        syncRecover(recycleId, () -> {
            Recycle recycle = getById(recycleId);
            if (Objects.isNull(recycle)) {
                log.warn("未找到对应回放记录, {}", recycleId);
            } else {
                clear(recycle);
            }
        });
    }

    private void clear(Recycle recycle) {
        Long recycleId = recycle.getId();
        log.debug("正在清除记录:{}", recycleId);

        Long sourceId = recycle.getSourceId();
        Integer type = recycle.getType();
        RecycleTypeService recycleTypeService = RecycleTypeFactory.getRecycleTypeService(type);
        recycleTypeService.clear(sourceId);

        removeById(recycleId);
    }

    @Override
    public List<String> clearAll(int type) {
        return batchOperate(type, true, this::clearInternal);
    }

    @Override
    public List<String> batchClear(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        List<Recycle> recycles = listByIds(ids);
        if (CollectionUtil.isEmpty(recycles)) {
            return Collections.emptyList();
        }

        Recycle one = recycles.get(0);
        Integer type = one.getType();
        return batchOperateByItems(type, true, this::clearInternal, recycles);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recover(Long recycleId) {
        syncRecover(recycleId, () -> {
            Recycle recycle = getById(recycleId);
            if (Objects.isNull(recycle)) {
                throw new ServiceException("未找到对应回收站记录");
            }
            recover(recycle);

            completeForRecover(recycle.getType(), Collections.singletonList(recycle.getSourceId()));
        });
    }

    private void recoverInternal(Long recycleId) {
        syncRecover(recycleId, () -> {
            log.debug("正在还原记录:{}", recycleId);
            Recycle recycle = getById(recycleId);
            if (Objects.isNull(recycle)) {
                throw new ServiceException("未找到对应回收站记录");
            }
            recover(recycle);
        });
    }

    private void recover(Recycle recycle) {
        Long sourceId = recycle.getSourceId();
        Integer type = recycle.getType();
        RecycleTypeService recycleTypeService = RecycleTypeFactory.getRecycleTypeService(type);
        recycleTypeService.recover(sourceId);
        Long recycleId = recycle.getId();
        removeById(recycleId);
    }

    private void completeForRecover(int type, List<Long> sourceIds) {
        RecycleTypeService recycleTypeService = RecycleTypeFactory.getRecycleTypeService(type);
        recycleTypeService.completeAfterRecover(sourceIds);

    }

    @Override
    public List<String> recoverAll(int type) {
        return batchOperate(type, false, this::recoverInternal);
    }

    @Override
    public List<String> batchRecover(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        List<Recycle> recycles = listByIds(ids);
        if (CollectionUtil.isEmpty(recycles)) {
            return Collections.emptyList();
        }

        Recycle one = recycles.get(0);
        Integer type = one.getType();
        return batchOperateByItems(type, false, this::recoverInternal, recycles);
    }

    private List<String> batchOperate(int type, boolean isClear, Consumer<Long> consumer) {
        LambdaQueryWrapper<Recycle> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Recycle::getType, type);
        List<Recycle> waitDeleteRecycles = list(queryWrapper);
        if (CollectionUtil.isEmpty(waitDeleteRecycles)) {
            return Collections.emptyList();
        }
        List<String> strings = batchOperateByItems(type, isClear, consumer, waitDeleteRecycles);
        if (!isClear) {
            // 进行completed
            completeForRecover(type, waitDeleteRecycles.stream().map(Recycle::getSourceId).collect(Collectors.toList()));
        }
        return strings;
    }

    private List<String> batchOperateByItems(int type, boolean isClear, Consumer<Long> consumer, List<Recycle> waitDeleteRecycles) {
        List<String> errorList = new ArrayList<>();

        RecycleTypeService recycleTypeService = RecycleTypeFactory.getRecycleTypeService(type);
        Map<Long, String> sourceNameMap = recycleTypeService.getSourceName(
                waitDeleteRecycles.stream().map(Recycle::getSourceId).distinct().collect(Collectors.toList()));
        for (Recycle recycle : waitDeleteRecycles) {
            Long recycleId = recycle.getId();
            Long sourceId = recycle.getSourceId();
            String sourceName = sourceNameMap.get(sourceId);
            try {
                // 进行事务调用, 自动处理回滚，并向外抛异常
                transactionTemplate.execute(transactionStatus -> {
                    consumer.accept(recycleId);
                    return null;
                });
            } catch (Exception e) {
                if (isClear) {
                    log.error("清除回收站记录异常, recycleId:{}, sourceName:{}", recycleId, sourceName, e);
                } else {
                    log.error("恢复回收站记录异常, recycleId:{}, sourceName:{}", recycleId, sourceName, e);
                }
                errorList.add(sourceName);
            }
        }
        return errorList;
    }

    /**
     * 删除旧的回收站中的想定场景
     *
     * @param expireDate
     */
    @Override
    public void deleteExpiredPermanently(Date expireDate) {
        // 分页查询
        int pageNum = 1;
        int pageSize = 1;

        List<Long> ids = Collections.emptyList();
        Long currentMaxId = 0L;
        do {
            try {
                ids = Collections.emptyList();
                Page<Recycle> page = new Page<Recycle>(pageNum, pageSize);
                Page<Recycle> tmp = page(page, new LambdaQueryWrapper<Recycle>()
                        .le(Recycle::getDeletedTime, expireDate)
                        .gt(Recycle::getId, currentMaxId)
                        .orderByAsc(Recycle::getId));
                List<Recycle> data = tmp.getRecords();
                if (CollectionUtil.isNotEmpty(data)) {
                    ids = data.stream().map(Recycle::getId).collect(Collectors.toList());
                    currentMaxId = ids.get(ids.size() - 1);
                    for (Recycle recycle : data) {
                        Long id = recycle.getId();
                        Long sourceId = recycle.getSourceId();
                        Integer type = recycle.getType();
                        log.trace("当前处理的回收站记录, id:{}, sourceId:{}, type:{}", id, sourceId, type);
                        // 做事务
                        IRecycleService bean = SpringContextUtils.getBean(IRecycleService.class);
                        try {
                            bean.clear(recycle.getId());
                        } catch (Exception e) {
                            log.error("后台任务清除过期回收站记录失败, id:{}, sourceId:{}, type:{}", id, sourceId, type, e);
                        }
                    }
                } else {
                    log.trace("当前处理结果集为空, 退出处理任务");
                }
            } catch (Exception e) {
                log.error(String.format("后台任务获取过期回收站记录失败, maxId:%s", currentMaxId), e);
            }
        } while (CollectionUtil.isNotEmpty(ids));
    }

    public static void syncRecover(Long id, Runnable scenarioConsumer) {
        String originKey = RECYCLE_PREFIX + id.toString();
        LockUtils.sync(originKey, scenarioConsumer);
    }
}
