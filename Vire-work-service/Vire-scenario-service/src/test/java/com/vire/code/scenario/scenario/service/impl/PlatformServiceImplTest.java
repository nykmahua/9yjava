package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.EditPlatOrTypeComponentPara;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;

class PlatformServiceImplTest {

    private final PlatformServiceImpl service = new PlatformServiceImpl();

    @Test
    void communicationAnglesShouldUseIncrementalUpdateWithoutPower() {
        for (String name : Arrays.asList("yaw", "pitch", "roll", "tilt", "azimuth_limits", "elevation_limits")) {
            Assertions.assertFalse(shouldUseCommunicationTemplate(component(param(name, "20 degrees"))), name);
        }
    }

    @Test
    void enablingCommunicationShouldUseIncrementalUpdateWithoutPower() {
        Assertions.assertFalse(shouldUseCommunicationTemplate(component(param("on", "on"))));
        Assertions.assertFalse(shouldUseCommunicationTemplate(component(param("operational", "operational"))));
    }

    @Test
    void disablingCommunicationShouldKeepTemplateSupport() {
        Assertions.assertTrue(shouldUseCommunicationTemplate(component(param("on", "off"))));
    }

    @Test
    void communicationLinkParametersShouldKeepTemplateValidation() {
        EditPlatOrTypeComponentPara.Component component = component(
                param("on", "on"), param("frequency", "1 GHz"), param("bandwidth", "2 GHz"));

        Assertions.assertTrue(shouldUseCommunicationTemplate(component));
        ServiceException exception = Assertions.assertThrows(
                ServiceException.class, () -> buildCommunicationBlock(component, null));
        Assertions.assertTrue(exception.getMessage().endsWith("power"));
    }

    @Test
    void completeCommunicationLinkShouldKeepTemplateSupportForBothTypeNames() {
        EditPlatOrTypeComponentPara.Component component = component(
                param("on", "on"), param("power", "10 watts"),
                param("frequency", "1 GHz"), param("bandwidth", "2 GHz"));

        Assertions.assertTrue(shouldUseCommunicationTemplate(component));
        component.setComponentType("通信");
        Assertions.assertTrue(shouldUseCommunicationTemplate(component));
        Assertions.assertTrue(buildCommunicationBlock(component, null).contains("power 10 w"));
    }

    @Test
    void linkTemplateShouldNotDiscardOtherComponentParameters() {
        EditPlatOrTypeComponentPara.Component component = component(
                param("on", "off"), param("yaw", "20 degrees"));

        Assertions.assertFalse(shouldUseCommunicationTemplate(component));
        component.setParamList(Arrays.asList(param("power", "10 w"), param("frequency", "1 GHz"),
                param("bandwidth", "2 GHz"), param("yaw", "20 degrees")));
        Assertions.assertFalse(shouldUseCommunicationTemplate(component));
    }

    @Test
    void nonCommunicationAndEmptyUpdatesShouldNotUseLinkTemplate() {
        Assertions.assertFalse(shouldUseCommunicationTemplate(null));
        Assertions.assertFalse(shouldUseCommunicationTemplate(component()));
        EditPlatOrTypeComponentPara.Component component = component(param("on", "off"));
        component.setComponentType("sensor");
        Assertions.assertFalse(shouldUseCommunicationTemplate(component));
    }

    @Test
    void disabledCommunicationShouldNotRequireLinkParameters() {
        EditPlatOrTypeComponentPara.Component component = component(
                param("on", "off"));
        String existingBlock = "   edit comm L_COMM\n"
                + "      on\n"
                + "      transmitter\n"
                + "         power 10 w\n"
                + "      end_transmitter\n"
                + "   end_comm";

        String result = buildCommunicationBlock(component, existingBlock);

        Assertions.assertTrue(result.contains("      off\n"));
        Assertions.assertTrue(result.contains("         power 10 w\n"));
        Assertions.assertFalse(result.contains("      on\n"));
    }

    @Test
    void disabledNewCommunicationShouldCreateMinimalBlock() {
        EditPlatOrTypeComponentPara.Component component = component(
                param("on", "off"));

        String result = buildCommunicationBlock(component, null);

        Assertions.assertEquals(
                "   edit comm L_COMM\n      off\n   end_comm",
                result);
    }

    @Test
    void enabledCommunicationShouldStillRequirePower() {
        EditPlatOrTypeComponentPara.Component component = component(
                param("on", "on"),
                param("frequency", "1 GHz"),
                param("bandwidth", "2 GHz"));

        ServiceException exception = Assertions.assertThrows(
                ServiceException.class,
                () -> buildCommunicationBlock(component, null));

        Assertions.assertTrue(exception.getMessage().endsWith("power"));
    }

    @Test
    void enabledCommunicationShouldGenerateParameterBlock() {
        EditPlatOrTypeComponentPara.Component component = component(
                param("on", "on"),
                param("power", "10 watts"),
                param("frequency", "1 GHz"),
                param("bandwidth", "2 GHz"));

        String result = buildCommunicationBlock(component, null);

        Assertions.assertTrue(result.contains("      on\n"));
        Assertions.assertTrue(result.contains("         power 10 w   # Exp\n"));
        Assertions.assertTrue(result.contains("         frequency 1 GHz   # Exp\n"));
        Assertions.assertTrue(result.contains("         bandwidth 2 GHz\n"));
    }

    private boolean shouldUseCommunicationTemplate(EditPlatOrTypeComponentPara.Component component) {
        return Boolean.TRUE.equals(ReflectionTestUtils.invokeMethod(service, "shouldUseCommunicationTemplate", component));
    }

    private String buildCommunicationBlock(
            EditPlatOrTypeComponentPara.Component component, String existingBlock) {
        return ReflectionTestUtils.invokeMethod(
                service, "buildCommunicationBlock", component, "\n", existingBlock);
    }

    private EditPlatOrTypeComponentPara.Component component(EditPlatOrTypeComponentPara.Param... params) {
        EditPlatOrTypeComponentPara.Component component = new EditPlatOrTypeComponentPara.Component();
        component.setComponentName("L_COMM");
        component.setComponentType("comm");
        component.setParamList(params.length == 0 ? Collections.emptyList() : Arrays.asList(params));
        return component;
    }

    private EditPlatOrTypeComponentPara.Param param(String name, String value) {
        EditPlatOrTypeComponentPara.Param param = new EditPlatOrTypeComponentPara.Param();
        param.setName(name);
        param.setValue(value);
        return param;
    }
}
