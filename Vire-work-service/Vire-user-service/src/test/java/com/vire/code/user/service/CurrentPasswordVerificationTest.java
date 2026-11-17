package com.vire.code.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.user.entity.model.User;
import com.vire.code.user.mapper.UserMapper;
import com.vire.code.user_auth_starter.utils.PwdUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import org.apache.ibatis.builder.MapperBuilderAssistant;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CurrentPasswordVerificationTest {

    private UserInfoService service;
    private UserMapper mapper;
    private User user;
    private String encodedPassword;

    @BeforeAll
    static void initializeTableMetadata() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), User.class);
    }

    @BeforeEach
    void setUp() {
        LoginUtil.cacheUser(11L);
        service = new UserInfoService();
        mapper = mock(UserMapper.class);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        encodedPassword = Base64.getEncoder().encodeToString("当前用户密码".getBytes(StandardCharsets.UTF_8));
        user = new User();
        user.setId(11L);
        user.setValid(1);
        user.setPassword(PwdUtil.md5Password(encodedPassword));
        when(mapper.selectOne(any())).thenReturn(user);
    }

    @AfterEach
    void clearUser() {
        LoginUtil.remove();
    }

    @Test
    void verifiesEncodedPasswordAgainstSessionUserWithoutWritingOrLoggingIn() {
        assertTrue(service.verifyCurrentPassword(encodedPassword));
        ArgumentCaptor<LambdaQueryWrapper<User>> queries = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(mapper, times(2)).selectOne(queries.capture());
        for (LambdaQueryWrapper<User> query : queries.getAllValues()) {
            query.getSqlSegment();
            assertTrue(query.getParamNameValuePairs().containsValue(11L));
        }
        verifyNoMoreInteractions(mapper);
    }

    @Test
    void incorrectOrPlaintextPasswordDoesNotMatch() {
        assertFalse(service.verifyCurrentPassword("wrong-password"));
        assertFalse(service.verifyCurrentPassword("当前用户密码"));
        verify(mapper, times(4)).selectOne(any());
        verifyNoMoreInteractions(mapper);
    }

    @Test
    void missingPasswordAndMissingSessionAreBusinessErrors() {
        assertThrows(ServiceException.class, () -> service.verifyCurrentPassword(null));
        assertThrows(ServiceException.class, () -> service.verifyCurrentPassword(" "));
        LoginUtil.remove();
        assertThrows(ServiceException.class, () -> service.verifyCurrentPassword(encodedPassword));
        verifyNoInteractions(mapper);
    }

    @Test
    void invalidOrMissingUserCannotConfirmPassword() {
        user.setValid(0);
        assertThrows(ServiceException.class, () -> service.verifyCurrentPassword(encodedPassword));
        when(mapper.selectOne(any())).thenReturn(null);
        assertThrows(ServiceException.class, () -> service.verifyCurrentPassword(encodedPassword));
        verify(mapper, times(2)).selectOne(any());
        verifyNoMoreInteractions(mapper);
    }
}
