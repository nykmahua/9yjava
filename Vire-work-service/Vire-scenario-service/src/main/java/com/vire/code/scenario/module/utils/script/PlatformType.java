package com.vire.code.scenario.module.utils.script;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class PlatformType extends BaseType {
    private PlatformType parentType;
    private List<PlatformTypeComponent> components;
}
