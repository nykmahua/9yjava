package com.vire.generator.v2;


public class Config {
    /**
     * 代码父包路径
     */
    private String parentPackage = "com.vire.code.scenario.core";

    /**
     * 代码生成路径
     */
    private String srcMainJavaPath = "/src/main/java";

    /**
     * XML生成路径
     */
    private String mapperXmlPath = "/src/main/resources/mappers";

    /**
     * 作者
     */
    private String author = "vire";

    /**
     * 数据库连接
     */
    private String jdbcUrl = "jdbc:mysql://192.168.0.10:3306/c220830";

    /**
     * 数据库连接参数
     */
    private String jdbcUrlParam = "?serverTimezone=GMT%2B8&useUnicode=true&characterEncoding=utf8&useInformationSchema=true";

    /**
     * 数据库用户名
     */
    private String jdbcUserName = "root";

    /**
     * 数据库密码
     */
    private String jdbcPassword = "123456";

    /**
     * Boolean类型字段是否移除is前缀（默认 false）<br>
     * 比如 : 数据库字段名称 : 'is_xxx',类型为 : tinyint. 在映射实体的时候则会去掉is,在实体类中映射最终结果为 xxx
     */
    private Boolean booleanColumnRemoveIsPrefix = Boolean.FALSE;

    /**
     * 注释时间格式
     */
    private String commentDatePattern = "yyyy-MM-dd HH:mm:ss";

    /**
     * 设置实体模板路径
     */
    private String entityTemplate = "/templates/entity.java";

    /**
     * 设置控制器模板路径
     */
    private String controllerTemplate = "/templates/controller.java";

    /**
     * 设置Mapper模板路径
     */
    private String mapperTemplate = "/templates/mapper.java";

    /**
     * 设置MapperXml模板路径
     */
    private String xmlTemplate = "/templates/mapper.xml";

    /**
     * 设置Service模板路径
     */
    private String serviceTemplate = "/templates/service.java";

    /**
     * 设置ServiceImpl模板路径
     */
    private String serviceImplTemplate = "/templates/serviceImpl.java";

    /**
     * 设置Vo模板路径
     */
    private String voTemplate = "/templates/vo.java.ftl";

    /**
     * 设置Convert模板路径
     */
    private String convertTemplate = "/templates/convert.java.ftl";

    /**
     * 设置插入表单模板路径
     */
    private String createRequestTemplate = "/templates/request.create.java.ftl";

    /**
     * 设置编辑表单模板路径
     */
    private String modifyRequestTemplate = "/templates/request.modify.java.ftl";


    public String getParentPackage() {
        return parentPackage;
    }

    public Config setParentPackage(String parentPackage) {
        this.parentPackage = parentPackage;
        return this;
    }

    public String getSrcMainJavaPath() {
        return srcMainJavaPath;
    }

    public Config setSrcMainJavaPath(String srcMainJavaPath) {
        this.srcMainJavaPath = srcMainJavaPath;
        return this;
    }

    public String getMapperXmlPath() {
        return mapperXmlPath;
    }

    public Config setMapperXmlPath(String mapperXmlPath) {
        this.mapperXmlPath = mapperXmlPath;
        return this;
    }

    public String getAuthor() {
        return author;
    }

    public Config setAuthor(String author) {
        this.author = author;
        return this;
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public Config setJdbcUrl(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
        return this;
    }

    public String getJdbcUserName() {
        return jdbcUserName;
    }

    public Config setJdbcUserName(String jdbcUserName) {
        this.jdbcUserName = jdbcUserName;
        return this;
    }

    public String getJdbcPassword() {
        return jdbcPassword;
    }

    public Config setJdbcPassword(String jdbcPassword) {
        this.jdbcPassword = jdbcPassword;
        return this;
    }

    public Boolean getBooleanColumnRemoveIsPrefix() {
        return booleanColumnRemoveIsPrefix;
    }

    public void setBooleanColumnRemoveIsPrefix(Boolean booleanColumnRemoveIsPrefix) {
        this.booleanColumnRemoveIsPrefix = booleanColumnRemoveIsPrefix;
    }

    /**
     * 开启Boolean类型字段移除is前缀
     */
    public Config enableRemoveIsPrefix() {
        this.booleanColumnRemoveIsPrefix = true;
        return this;
    }

    public String getCommentDatePattern() {
        return commentDatePattern;
    }

    public Config setCommentDatePattern(String commentDatePattern) {
        this.commentDatePattern = commentDatePattern;
        return this;
    }

    public String getEntityTemplate() {
        return entityTemplate;
    }

    public Config setEntityTemplate(String entityTemplate) {
        this.entityTemplate = entityTemplate;
        return this;
    }

    public String getControllerTemplate() {
        return controllerTemplate;
    }

    public Config setControllerTemplate(String controllerTemplate) {
        this.controllerTemplate = controllerTemplate;
        return this;
    }

    public String getMapperTemplate() {
        return mapperTemplate;
    }

    public Config setMapperTemplate(String mapperTemplate) {
        this.mapperTemplate = mapperTemplate;
        return this;
    }

    public String getXmlTemplate() {
        return xmlTemplate;
    }

    public Config setXmlTemplate(String xmlTemplate) {
        this.xmlTemplate = xmlTemplate;
        return this;
    }

    public String getServiceTemplate() {
        return serviceTemplate;
    }

    public Config setServiceTemplate(String serviceTemplate) {
        this.serviceTemplate = serviceTemplate;
        return this;
    }

    public String getServiceImplTemplate() {
        return serviceImplTemplate;
    }

    public Config setServiceImplTemplate(String serviceImplTemplate) {
        this.serviceImplTemplate = serviceImplTemplate;
        return this;
    }

    public String getVoTemplate() {
        return voTemplate;
    }

    public Config setVoTemplate(String voTemplate) {
        this.voTemplate = voTemplate;
        return this;
    }

    public String getConvertTemplate() {
        return convertTemplate;
    }

    public Config setConvertTemplate(String convertTemplate) {
        this.convertTemplate = convertTemplate;
        return this;
    }

    public String getCreateRequestTemplate() {
        return createRequestTemplate;
    }

    public Config setCreateRequestTemplate(String createRequestTemplate) {
        this.createRequestTemplate = createRequestTemplate;
        return this;
    }

    public String getModifyRequestTemplate() {
        return modifyRequestTemplate;
    }

    public Config setModifyRequestTemplate(String modifyRequestTemplate) {
        this.modifyRequestTemplate = modifyRequestTemplate;
        return this;
    }

    public String getJdbcUrlParam() {
        return jdbcUrlParam;
    }

    public Config setJdbcUrlParam(String jdbcUrlParam) {
        this.jdbcUrlParam = jdbcUrlParam;
        return this;
    }
}
