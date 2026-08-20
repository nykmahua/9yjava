package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.feign.entity.form.EvaluationReplayImportRequest;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.service.IGroupService;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class TrainingEvaluationReplayImportTest {

    @InjectMocks
    private WorkoutLogServiceImpl workoutLogService;

    @Mock
    private InnerUserFeign userFeign;

    @Mock
    private IReplayRecordService replayRecordService;

    @Mock
    private IScenarioService scenarioService;

    @Mock
    private IGroupService groupService;

    @Test
    void shouldReuseExistingScenarioAndGenerateUniqueReplayName() {
        Scenario scenario = new Scenario();
        scenario.setId(234L);
        scenario.setIsDelete(0);
        Mockito.when(scenarioService.getById(234L)).thenReturn(scenario);
        Mockito.when(replayRecordService.save(Mockito.any(ReplayRecord.class))).thenAnswer(invocation -> {
            ReplayRecord replayRecord = invocation.getArgument(0);
            replayRecord.setId(999L);
            return true;
        });

        EvaluationReplayImportRequest request = new EvaluationReplayImportRequest();
        com.vire.code.base.feign.entity.model.ReplayRecord sourceReplay =
                new com.vire.code.base.feign.entity.model.ReplayRecord();
        sourceReplay.setSourceId(234L);
        sourceReplay.setName("same-replay-name");
        request.setReplayRecord(sourceReplay);

        Long replayId = workoutLogService.importEvaluationReplay(request, 2L);

        ArgumentCaptor<ReplayRecord> captor = ArgumentCaptor.forClass(ReplayRecord.class);
        Mockito.verify(replayRecordService).save(captor.capture());
        ReplayRecord importedReplay = captor.getValue();
        Assertions.assertEquals(999L, replayId);
        Assertions.assertEquals(234L, importedReplay.getSourceId());
        Assertions.assertTrue(importedReplay.getName().startsWith("same-replay-name_导入_"));
        Assertions.assertTrue(importedReplay.getName().length() <= 100);
    }

    @Test
    void shouldRejectImportWhenScenarioDoesNotExist() {
        Mockito.when(scenarioService.getById(234L)).thenReturn(null);
        EvaluationReplayImportRequest request = new EvaluationReplayImportRequest();
        com.vire.code.base.feign.entity.model.ReplayRecord sourceReplay =
                new com.vire.code.base.feign.entity.model.ReplayRecord();
        sourceReplay.setSourceId(234L);
        sourceReplay.setName("replay");
        request.setReplayRecord(sourceReplay);

        Assertions.assertThrows(ServiceException.class,
                () -> workoutLogService.importEvaluationReplay(request, 2L));
        Mockito.verify(replayRecordService, Mockito.never()).save(Mockito.any());
    }

    @Test
    void shouldResolveSameScenarioFromHistoricalDuplicateReplayNames() {
        ReplayRecord original = replayRecord(310L, 234L);
        ReplayRecord imported = replayRecord(311L, null);

        Long scenarioId = new ReplayRecordServiceImpl()
                .resolveScenarioId(Arrays.asList(original, imported));

        Assertions.assertEquals(234L, scenarioId);
    }

    @Test
    void shouldRejectDuplicateReplayNamesLinkedToDifferentScenarios() {
        ReplayRecord first = replayRecord(310L, 234L);
        ReplayRecord second = replayRecord(311L, 235L);

        Assertions.assertThrows(ServiceException.class, () -> new ReplayRecordServiceImpl()
                .resolveScenarioId(Arrays.asList(first, second)));
    }

    @Test
    void shouldRejectReplayWithoutScenario() {
        ReplayRecord replayRecord = replayRecord(311L, null);

        Assertions.assertThrows(ServiceException.class, () -> new ReplayRecordServiceImpl()
                .resolveScenarioId(Collections.singletonList(replayRecord)));
    }

    private ReplayRecord replayRecord(Long id, Long sourceId) {
        ReplayRecord replayRecord = new ReplayRecord();
        replayRecord.setId(id);
        replayRecord.setSourceId(sourceId);
        return replayRecord;
    }
}
