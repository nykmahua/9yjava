package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.vire.code.base.entity.form.CurrentPasswordVerifyForm;
import com.vire.code.base.entity.req.RecycleAddForm;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.service.IRecycleService;
import com.vire.code.scenario.scenario.entity.form.GroupEditForm;
import com.vire.code.scenario.scenario.entity.model.Group;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.service.IRecentAccessScenarioService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import org.apache.ibatis.builder.MapperBuilderAssistant;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GroupPasswordConfirmationTest {

    private static final long USER_ID = 11L;
    private static final long GROUP_ID = 21L;
    private static final String PASSWORD = "dGVzdC3lr4bnoIE=";
    private GroupServiceImpl service;
    private InnerUserFeign userFeign;
    private IScenarioService scenarioService;
    private IRecycleService recycleService;
    private IRecentAccessScenarioService recentAccessService;
    private Group group;

    @BeforeAll
    static void initializeTableMetadata() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Scenario.class);
    }

    @BeforeEach
    void setUp() {
        LoginUtil.cacheUser(USER_ID);
        service = spy(new GroupServiceImpl());
        userFeign = mock(InnerUserFeign.class);
        scenarioService = mock(IScenarioService.class);
        recycleService = mock(IRecycleService.class);
        recentAccessService = mock(IRecentAccessScenarioService.class);
        ReflectionTestUtils.setField(service, "innerUserFeign", userFeign);
        ReflectionTestUtils.setField(service, "scenarioService", scenarioService);
        ReflectionTestUtils.setField(service, "recycleService", recycleService);
        ReflectionTestUtils.setField(service, "recentAccessScenarioService", recentAccessService);
        group = new Group();
        group.setId(GROUP_ID);
        group.setName("个人项目");
        group.setCreateBy(USER_ID);
        group.setIsCase(0);
        group.setIsDelete(0);
        doReturn(group).when(service).getById(GROUP_ID);
    }

    @AfterEach
    void clearUser() {
        LoginUtil.remove();
    }

    @Test
    void missingPasswordCannotEditOrDeleteThroughOldRequests() {
        assertRejected(null);
        verifyNoInteractions(userFeign);
    }

    @Test
    void anotherUserCannotEditOrDeleteEvenWithOwnersIdArgument() {
        LoginUtil.cacheUser(99L);
        assertRejected(PASSWORD);
        verifyNoInteractions(userFeign);
    }

    @Test
    void noSessionCannotEditOrDelete() {
        LoginUtil.remove();
        assertRejected(PASSWORD);
        verifyNoInteractions(userFeign);
    }

    @Test
    void defaultAndVirtualLabelsCannotEditOrDelete() {
        for (String name : Arrays.asList("我的项目", "全部")) {
            group.setName(name);
            assertRejected(PASSWORD);
        }
        assertThrows(ServiceException.class, () -> service.deleteById(USER_ID, 0L, PASSWORD));
        verifyNoInteractions(userFeign);
    }

    @Test
    void missingAndDeletedGroupsCannotEditOrDelete() {
        group.setIsDelete(1);
        assertRejected(PASSWORD);
        doReturn(null).when(service).getById(GROUP_ID);
        assertRejected(PASSWORD);
        verifyNoInteractions(userFeign);
    }

    @Test
    void wrongPasswordCannotChangeGroupOrScenarios() {
        when(userFeign.verifyCurrentPassword(any())).thenReturn(Result.success(false));
        assertRejected(PASSWORD);
    }

    @Test
    void failedOrUnavailablePasswordServiceCannotChangeData() {
        when(userFeign.verifyCurrentPassword(any())).thenReturn(null);
        assertRejected(PASSWORD);
        when(userFeign.verifyCurrentPassword(any())).thenReturn(Result.fail("校验不可用"));
        assertRejected(PASSWORD);
        when(userFeign.verifyCurrentPassword(any())).thenThrow(new IllegalStateException("unavailable"));
        assertRejected(PASSWORD);
    }

    @Test
    void correctPasswordAllowsOwnerToEdit() {
        when(userFeign.verifyCurrentPassword(any())).thenReturn(Result.success(true));
        doReturn(0).when(service).count(any(Wrapper.class));
        doReturn(true).when(service).updateById(any(Group.class));

        service.editGroup(editForm(PASSWORD));

        ArgumentCaptor<Group> update = ArgumentCaptor.forClass(Group.class);
        verify(service).updateById(update.capture());
        assertEquals("新标签", update.getValue().getName());
        assertEquals(GROUP_ID, update.getValue().getId());
        ArgumentCaptor<CurrentPasswordVerifyForm> password = ArgumentCaptor.forClass(CurrentPasswordVerifyForm.class);
        verify(userFeign).verifyCurrentPassword(password.capture());
        assertEquals(PASSWORD, password.getValue().getPassword());
    }

    @Test
    void deletingLabelRecyclesEveryActiveScenario() {
        when(userFeign.verifyCurrentPassword(any())).thenReturn(Result.success(true));
        doReturn(true).when(service).updateById(any(Group.class));
        Scenario first = new Scenario();
        first.setId(31L);
        Scenario second = new Scenario();
        second.setId(32L);
        when(scenarioService.list(any(Wrapper.class))).thenReturn(Arrays.asList(first, second));

        service.deleteById(USER_ID, GROUP_ID, PASSWORD);

        ArgumentCaptor<Group> update = ArgumentCaptor.forClass(Group.class);
        verify(service).updateById(update.capture());
        assertEquals(1, update.getValue().getIsDelete());
        ArgumentCaptor<Scenario> scenarioUpdate = ArgumentCaptor.forClass(Scenario.class);
        verify(scenarioService).update(scenarioUpdate.capture(), any(Wrapper.class));
        assertEquals(1, scenarioUpdate.getValue().getIsDelete());
        ArgumentCaptor<List<RecycleAddForm>> recycle = ArgumentCaptor.forClass(List.class);
        verify(recycleService).addBatch(recycle.capture());
        assertEquals(Arrays.asList(31L, 32L), recycle.getValue().stream()
                .map(RecycleAddForm::getSourceId).collect(Collectors.toList()));
        verify(recentAccessService).deleteScenarioAccess(USER_ID, Arrays.asList(31L, 32L));
    }

    @Test
    void caseLibraryKeepsExistingEditAndDeleteContract() {
        group.setIsCase(1);
        group.setCreateBy(99L);
        doReturn(0).when(service).count(any(Wrapper.class));
        doReturn(true).when(service).updateById(any(Group.class));
        when(scenarioService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());

        service.editGroup(editForm(null));
        service.deleteById(USER_ID, GROUP_ID, null);

        verify(service, times(2)).updateById(any(Group.class));
        verifyNoInteractions(userFeign);
    }

    @Test
    void clearingDefaultProjectKeepsExistingBehavior() {
        group.setName("我的项目");
        when(scenarioService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());
        service.deleteAllInGroup(USER_ID, GROUP_ID);
        verify(service, never()).updateById(any(Group.class));
        verifyNoInteractions(userFeign);
    }

    @Test
    void passwordIsExcludedFromFormToString() {
        CurrentPasswordVerifyForm form = new CurrentPasswordVerifyForm();
        form.setPassword(PASSWORD);
        assertFalse(form.toString().contains(PASSWORD));
        assertFalse(editForm(PASSWORD).toString().contains(PASSWORD));
    }

    private GroupEditForm editForm(String password) {
        GroupEditForm form = new GroupEditForm();
        form.setId(GROUP_ID);
        form.setName("新标签");
        form.setPassword(password);
        return form;
    }

    private void assertRejected(String password) {
        assertThrows(ServiceException.class, () -> service.editGroup(editForm(password)));
        assertThrows(ServiceException.class, () -> service.deleteById(USER_ID, GROUP_ID, password));
        verify(service, never()).updateById(any(Group.class));
        verifyNoInteractions(scenarioService, recycleService, recentAccessService);
    }
}
