package com.vire.code.scenario.module.utils.script;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Component extends BaseType {
    private Component parentType;
}
