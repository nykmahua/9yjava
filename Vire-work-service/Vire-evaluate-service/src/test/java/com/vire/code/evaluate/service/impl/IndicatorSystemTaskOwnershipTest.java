package com.vire.code.evaluate.service.impl;

import com.vire.code.base.utils.LoginUtil;
import com.vire.code.evaluate.entity.form.IndicatorSystemTaskDeleteRequest;
import com.vire.code.evaluate.entity.model.IndicatorSystemTask;
import com.vire.code.exception.ServiceException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

class IndicatorSystemTaskOwnershipTest {

    private final IndicatorSystemTaskServiceImpl service = spy(new IndicatorSystemTaskServiceImpl());

    @BeforeEach
    void login() {
        LoginUtil.cacheUser(10L);
    }

    @AfterEach
    void logout() {
        LoginUtil.remove();
    }

    @Test
    void rejectsAnotherTeachersTaskBeforeViewingOrRunningIt() {
        doReturn(task(2L, 20L)).when(service).getById(2L);

        assertThrows(ServiceException.class, () -> service.getInfo(2L));
        assertThrows(ServiceException.class, () -> service.runEvaluate(2));
    }

    @Test
    void rejectsMixedOwnershipBeforeDeletingAnyTask() {
        IndicatorSystemTaskDeleteRequest request = new IndicatorSystemTaskDeleteRequest();
        request.setIdList(Arrays.asList(1L, 2L));
        doReturn(Arrays.asList(task(1L, 10L), task(2L, 20L))).when(service).listByIds(request.getIdList());

        assertThrows(ServiceException.class, () -> service.deleteBatch(request));
        verify(service, never()).removeByIds(request.getIdList());
    }

    private IndicatorSystemTask task(Long id, Long userId) {
        IndicatorSystemTask task = new IndicatorSystemTask();
        task.setId(id);
        task.setUserId(userId);
        return task;
    }
}
