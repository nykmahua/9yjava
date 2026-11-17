package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.model.WorkoutLog;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

class WorkoutLogOwnershipTest {

    private final IReplayRecordService replayService = mock(IReplayRecordService.class);
    private final WorkoutLogServiceImpl service = spy(new WorkoutLogServiceImpl());

    @AfterEach
    void logout() {
        LoginUtil.remove();
    }

    @Test
    void rejectsReadAndDeleteWhenNoOwnedReplayMatches() {
        LoginUtil.cacheUser(10L);
        ReflectionTestUtils.setField(service, "replayRecordService", replayService);
        WorkoutLog record = new WorkoutLog();
        record.setId(1L);
        record.setUniqueId("another-teachers-replay");
        doReturn(record).when(service).getById(1L);

        assertThrows(ServiceException.class, () -> service.getInfo(1L));
        assertThrows(ServiceException.class, () -> service.delete(1L));
        verify(replayService, never()).remove(any(Wrapper.class));
        verify(service, never()).removeById(1L);
    }

    @Test
    void emptyReplayIdsNeverReturnAllTrainingRecords() {
        assertTrue(service.listByUniqueIds(Collections.emptyList()).isEmpty());
        verify(service, never()).list(any(Wrapper.class));
    }
}
