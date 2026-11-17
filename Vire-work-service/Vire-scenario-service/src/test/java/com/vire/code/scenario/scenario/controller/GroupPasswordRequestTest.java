package com.vire.code.scenario.scenario.controller;

import com.vire.code.base.utils.LoginUtil;
import com.vire.code.scenario.scenario.entity.form.GroupEditForm;
import com.vire.code.scenario.scenario.service.IGroupService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GroupPasswordRequestTest {

    private IGroupService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        LoginUtil.cacheUser(11L);
        service = mock(IGroupService.class);
        GroupController controller = new GroupController();
        ReflectionTestUtils.setField(controller, "groupService", service);
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @AfterEach
    void clearUser() {
        LoginUtil.remove();
    }

    @Test
    void editReadsPasswordFromJson() throws Exception {
        mvc.perform(post("/scenario/group/edit").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":21,\"name\":\"项目\",\"password\":\"encoded\",\"userId\":99}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(1));
        ArgumentCaptor<GroupEditForm> form = ArgumentCaptor.forClass(GroupEditForm.class);
        verify(service).editGroup(form.capture());
        assertEquals("encoded", form.getValue().getPassword());
        assertEquals(21L, form.getValue().getId());
    }

    @Test
    void deleteReadsPasswordFromJsonAndUsesSessionUser() throws Exception {
        mvc.perform(delete("/scenario/group/delete").param("id", "21")
                .param("userId", "99").contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\":\"encoded\",\"userId\":99}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(1));
        verify(service).deleteById(11L, 21L, "encoded");
    }

    @Test
    void queryPasswordCannotReplaceJsonBody() throws Exception {
        mvc.perform(delete("/scenario/group/delete").param("id", "21")
                .param("password", "encoded"))
                .andExpect(status().isOk());
        verify(service).deleteById(11L, 21L, null);
    }

    @Test
    void clearProjectKeepsOriginalRequestContract() throws Exception {
        mvc.perform(delete("/scenario/group/deleteAll").param("id", "21"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(1));
        verify(service).deleteAllInGroup(11L, 21L);
    }
}
