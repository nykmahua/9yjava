package com.vire.generator.v3;

import com.vire.generator.v2.Config;

public class ConfigV3 extends Config {

    /**
     * 设置实体模板路径
     */
    private String entityTemplate = "/templates/v3/entity.java";

    /**
     * 设置控制器模板路径
     */
    private String controllerTemplate = "/templates/v3/controller.java";

    /**
     * 设置Mapper模板路径
     */
    private String mapperTemplate = "/templates/v3/mapper.java";

    /**
     * 设置MapperXml模板路径
     */
    private String xmlTemplate = "/templates/v3/mapper.xml";

    /**
     * 设置Service模板路径
     */
    private String serviceTemplate = "/templates/v3/service.java";

    /**
     * 设置ServiceImpl模板路径
     */
    private String serviceImplTemplate = "/templates/v3/serviceImpl.java";

    /**
     * 设置Vo模板路径
     */
    private String voTemplate = "/templates/v3/vo.java.ftl";

    /**
     * 设置Vo模板路径
     */
    private String infoVOTemplate = "/templates/v3/infoVO.java.ftl";

    /**
     * 设置编辑表单模板路径
     */
    private String searchRequestTemplate = "/templates/v3/request.search.java.ftl";

    /**
     * 设置编辑表单模板路径
     */
    private String deleteRequestTemplate = "/templates/v3/request.delete.java.ftl";

    /**
     * 设置Convert模板路径
     */
    private String convertTemplate = "/templates/v3/convert.java.ftl";

    /**
     * 设置插入表单模板路径
     */
    private String createRequestTemplate = "/templates/v3/request.create.java.ftl";

    /**
     * 设置编辑表单模板路径
     */
    private String modifyRequestTemplate = "/templates/v3/request.modify.java.ftl";

    /**
     * XML生成路径
     */
    private String mapperXmlPath = "/src/main/resources/mappers";


    public String getDeleteRequestTemplate() {
        return deleteRequestTemplate;
    }

    public void setDeleteRequestTemplate(String deleteRequestTemplate) {
        this.deleteRequestTemplate = deleteRequestTemplate;
    }

    public String getSearchRequestTemplate() {
        return searchRequestTemplate;
    }

    public void setSearchRequestTemplate(String searchRequestTemplate) {
        this.searchRequestTemplate = searchRequestTemplate;
    }


    public String getInfoVOTemplate() {
        return infoVOTemplate;
    }

    public void setInfoVOTemplate(String infoVOTemplate) {
        this.infoVOTemplate = infoVOTemplate;
    }

    @Override
    public String getEntityTemplate() {
        return entityTemplate;
    }

    @Override
    public ConfigV3 setEntityTemplate(String entityTemplate) {
        this.entityTemplate = entityTemplate;
        return this;
    }

    @Override
    public String getControllerTemplate() {
        return controllerTemplate;
    }

    @Override
    public ConfigV3 setControllerTemplate(String controllerTemplate) {
        this.controllerTemplate = controllerTemplate;
        return this;
    }

    @Override
    public String getMapperTemplate() {
        return mapperTemplate;
    }

    @Override
    public ConfigV3 setMapperTemplate(String mapperTemplate) {
        this.mapperTemplate = mapperTemplate;
        return this;
    }

    @Override
    public String getXmlTemplate() {
        return xmlTemplate;
    }

    @Override
    public ConfigV3 setXmlTemplate(String xmlTemplate) {
        this.xmlTemplate = xmlTemplate;
        return this;
    }

    @Override
    public String getServiceTemplate() {
        return serviceTemplate;
    }

    @Override
    public ConfigV3 setServiceTemplate(String serviceTemplate) {
        this.serviceTemplate = serviceTemplate;
        return this;
    }

    @Override
    public String getServiceImplTemplate() {
        return serviceImplTemplate;
    }

    @Override
    public ConfigV3 setServiceImplTemplate(String serviceImplTemplate) {
        this.serviceImplTemplate = serviceImplTemplate;
        return this;
    }

    @Override
    public String getVoTemplate() {
        return voTemplate;
    }

    @Override
    public ConfigV3 setVoTemplate(String voTemplate) {
        this.voTemplate = voTemplate;
        return this;
    }

    @Override
    public String getConvertTemplate() {
        return convertTemplate;
    }

    @Override
    public ConfigV3 setConvertTemplate(String convertTemplate) {
        this.convertTemplate = convertTemplate;
        return this;
    }

    @Override
    public String getCreateRequestTemplate() {
        return createRequestTemplate;
    }

    @Override
    public ConfigV3 setCreateRequestTemplate(String createRequestTemplate) {
        this.createRequestTemplate = createRequestTemplate;
        return this;
    }

    @Override
    public String getModifyRequestTemplate() {
        return modifyRequestTemplate;
    }

    @Override
    public ConfigV3 setModifyRequestTemplate(String modifyRequestTemplate) {
        this.modifyRequestTemplate = modifyRequestTemplate;
        return this;
    }

    @Override
    public String getMapperXmlPath() {
        return mapperXmlPath;
    }

    @Override
    public ConfigV3 setMapperXmlPath(String mapperXmlPath) {
        this.mapperXmlPath = mapperXmlPath;
        return this;
    }
}
