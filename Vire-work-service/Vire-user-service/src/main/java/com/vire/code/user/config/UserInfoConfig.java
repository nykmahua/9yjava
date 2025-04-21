package com.vire.code.user.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 11:52
 */
@Component
@ConfigurationProperties(prefix = "user.info")
public class UserInfoConfig {

    private List<String> innerUser = Arrays.asList("vire");

    private List<String> innerRole = Arrays.asList("超级管理员", "有1");

    private String defaultRole = "游客";

    public List<String> getInnerUser() {
        return innerUser;
    }

    public void setInnerUser(List<String> innerUser) {
        this.innerUser = innerUser;
    }

    public List<String> getInnerRole() {
        return innerRole;
    }

    public void setInnerRole(List<String> innerRole) {
        this.innerRole = innerRole;
    }

    public boolean isInnerUser(String userName) {
        return this.innerUser.contains(userName);
    }

    public boolean isInnerRole(String roleName) {
        return this.innerRole.contains(roleName);
    }

    public String getDefaultRole() {
        return defaultRole;
    }

    public void setDefaultRole(String defaultRole) {
        this.defaultRole = defaultRole;
    }
}
