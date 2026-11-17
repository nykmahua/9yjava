package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.controller.UavAirportController;
import com.vire.code.scenario.scenario.entity.form.UavAirportForm;
import com.vire.code.scenario.scenario.entity.form.UavAirportPointsForm;
import com.vire.code.scenario.scenario.entity.model.UavAirportPoint;
import com.vire.code.scenario.scenario.entity.vo.UavAirportVO;
import com.vire.code.scenario.scenario.mapper.UavAirportMapper;
import com.vire.code.scenario.scenario.mapper.UavAirportPointMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 显式设置UAV_AIRPORT_TEST_URL/USER/PASSWORD后运行，数据库应已执行本次迁移。
 * 只创建随机ID的测试机场；清理仅针对本测试创建的ID，不修改现存机场数据。
 */
@EnabledIfEnvironmentVariable(named = "UAV_AIRPORT_TEST_URL", matches = ".+")
class UavAirportServiceIntegrationTest {
    private static DriverManagerDataSource dataSource;
    private static UavAirportMapper airportMapper;
    private static UavAirportPointMapper pointMapper;
    private UavAirportService service;
    private final List<String> createdIds = new ArrayList<>();

    @BeforeAll
    static void connect() throws Exception {
        dataSource = new DriverManagerDataSource(System.getenv("UAV_AIRPORT_TEST_URL"),
                System.getenv("UAV_AIRPORT_TEST_USER"), System.getenv("UAV_AIRPORT_TEST_PASSWORD"));
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.addMapper(UavAirportMapper.class);
        configuration.addMapper(UavAirportPointMapper.class);
        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(dataSource);
        factory.setConfiguration(configuration);
        SqlSessionTemplate template = new SqlSessionTemplate(factory.getObject());
        airportMapper = template.getMapper(UavAirportMapper.class);
        pointMapper = template.getMapper(UavAirportPointMapper.class);
    }

    @BeforeEach
    void initialize() {
        service = transactionalService(pointMapper);
    }

    @AfterEach
    void cleanup() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        for (String id : createdIds) {
            jdbc.update("DELETE FROM SXD_UAV_AIRPORT_POINT WHERE AIRPORT_ID = ?", id);
            jdbc.update("DELETE FROM SXD_UAV_AIRPORT WHERE ID = ?", id);
        }
    }

    @Test
    void roundTripPreservesIndependentPositionsIdsAndAirportIsolation() {
        UavAirportVO airport = createAirport();
        UavAirportVO another = createAirport();
        UavAirportVO.Point first = point(1);
        first.setGroundStation(groundStation());
        UavAirportVO saved = save(airport.getId(), first, point(2));
        assertNotNull(saved.getPoints().get(0).getId());
        assertNull(saved.getPoints().get(1).getGroundStation());
        assertEquals(20.0, saved.getPoints().get(0).getGroundStation().getLongitude());
        save(another.getId(), point(1));

        UavAirportVO.Point one = saved.getPoints().get(0);
        UavAirportVO.Point two = saved.getPoints().get(1);
        String firstId = one.getId();
        one.setPointNo(2);
        two.setPointNo(1);
        one.setLongitude(120.0);
        UavAirportVO reordered = save(airport.getId(), one, two);
        assertEquals(firstId, reordered.getPoints().get(1).getId());
        assertEquals(30.0, reordered.getPoints().get(1).getImagePosition().getX());
        one.getImagePosition().setX(80.0);
        save(airport.getId(), one, two);
        assertEquals(120.0, service.get(airport.getId()).getPoints().get(1).getLongitude());
        assertEquals(80.0, service.get(airport.getId()).getPoints().get(1).getImagePosition().getX());
        one.setPointNo(1);
        assertEquals(1, save(airport.getId(), one).getPoints().size());
        assertEquals(firstId, service.get(airport.getId()).getPoints().get(0).getId());
        assertEquals(1, service.get(another.getId()).getPoints().size());
        assertTrue(save(airport.getId()).getPoints().isEmpty());
        assertTrue(service.list().stream().anyMatch(a -> a.getId().equals(another.getId())));
    }

    @Test
    void deletingAirportThroughHttpRemovesOnlyItsOwnPointsAndCanBeRetried() throws Exception {
        UavAirportVO airport = createAirport();
        UavAirportVO another = createAirport();
        save(airport.getId(), point(1), point(2));
        String otherPointId = save(another.getId(), point(1)).getPoints().get(0).getId();
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new UavAirportController(service)).build();

        String endpoint = "/uav-airport/" + airport.getId();
        mvc.perform(delete(endpoint)).andExpect(status().isOk());
        mvc.perform(delete(endpoint)).andExpect(status().isOk());

        assertNull(airportMapper.selectById(airport.getId()));
        assertEquals(0, new JdbcTemplate(dataSource).queryForObject(
                "SELECT COUNT(*) FROM SXD_UAV_AIRPORT_POINT WHERE AIRPORT_ID = ?", Integer.class, airport.getId()));
        assertEquals(otherPointId, service.get(another.getId()).getPoints().get(0).getId());
        assertThrows(ServiceException.class, () -> save(airport.getId(), point(1)));
    }

    @Test
    void failedAirportDeleteRestoresItsPoints() {
        UavAirportVO airport = createAirport();
        String pointId = save(airport.getId(), point(1)).getPoints().get(0).getId();
        UavAirportMapper failingMapper = mock(UavAirportMapper.class, delegatesTo(airportMapper));
        doReturn(0).when(failingMapper).deleteById(airport.getId());

        assertThrows(ServiceException.class,
                () -> transactionalService(failingMapper, pointMapper).delete(airport.getId()));
        assertEquals(pointId, service.get(airport.getId()).getPoints().get(0).getId());
    }

    @Test
    void failedInsertRollsBackDeletionAndEarlierInserts() {
        UavAirportVO airport = createAirport();
        String originalId = save(airport.getId(), point(1)).getPoints().get(0).getId();
        UavAirportPointMapper failingMapper = mock(UavAirportPointMapper.class, delegatesTo(pointMapper));
        AtomicInteger insertCount = new AtomicInteger();
        doAnswer(invocation -> {
            if (insertCount.incrementAndGet() == 2) {
                throw new IllegalStateException("模拟第二个点入库失败");
            }
            return pointMapper.insert(invocation.getArgument(0));
        }).when(failingMapper).insert(any(UavAirportPoint.class));
        UavAirportPointsForm form = form(point(1), point(2));
        assertThrows(IllegalStateException.class,
                () -> transactionalService(failingMapper).savePoints(airport.getId(), form));
        UavAirportVO restored = service.get(airport.getId());
        assertEquals(1, restored.getPoints().size());
        assertEquals(originalId, restored.getPoints().get(0).getId());
    }

    @Test
    void validationRejectsInvalidNumbersMissingFieldsAndForeignIdsBeforeWriting() {
        UavAirportVO airport = createAirport();
        String originalId = save(airport.getId(), point(1)).getPoints().get(0).getId();
        UavAirportVO other = createAirport();
        String foreignId = save(other.getId(), point(1)).getPoints().get(0).getId();
        List<Consumer<UavAirportVO.Point>> invalidChanges = Arrays.asList(
                p -> p.setLongitude(180.1), p -> p.setLatitude(-90.1), p -> p.setAltitude(Double.NaN),
                p -> p.setLongitude(Double.POSITIVE_INFINITY), p -> p.setHeading(360.0),
                p -> p.setHeading(-1.0), p -> p.setAltitude(null), p -> p.setAltitudeReference("bad"),
                p -> p.setName("  "), p -> p.setImagePosition(null),
                p -> p.getImagePosition().setX(100.1), p -> p.getImagePosition().setY(null),
                p -> p.getImagePosition().setY(Double.NEGATIVE_INFINITY),
                p -> p.setGroundStation(new UavAirportVO.PlatformPosition()),
                p -> p.setPointNo(0), p -> p.setPointNo(2), p -> p.setId(foreignId),
                p -> p.setId("unknown"), p -> p.setId(""));
        for (Consumer<UavAirportVO.Point> change : invalidChanges) {
            UavAirportVO.Point invalid = point(1);
            change.accept(invalid);
            assertThrows(ServiceException.class, () -> save(airport.getId(), invalid));
        }
        UavAirportVO.Point a = point(1);
        UavAirportVO.Point b = point(2);
        a.setId(originalId);
        b.setId(originalId);
        assertThrows(ServiceException.class, () -> save(airport.getId(), a, b));
        assertThrows(ServiceException.class, () -> save(airport.getId(), point(1), point(1)));
        assertThrows(ServiceException.class, () -> save(airport.getId(), (UavAirportVO.Point) null));
        assertThrows(ServiceException.class, () -> service.savePoints(airport.getId(), new UavAirportPointsForm()));
        assertThrows(ServiceException.class, () -> service.get("unknown"));
        assertThrows(ServiceException.class, () -> save("unknown", point(1)));
        assertEquals(originalId, service.get(airport.getId()).getPoints().get(0).getId());
        UavAirportVO.Point boundary = point(1);
        boundary.setLongitude(-180.0);
        boundary.setLatitude(90.0);
        boundary.setHeading(359.999);
        boundary.getImagePosition().setX(0.0);
        boundary.getImagePosition().setY(100.0);
        assertEquals(1, save(airport.getId(), boundary).getPoints().size());
    }

    @Test
    void httpContractReturnsArraysFullAirportAndPermanentImageAddress() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new UavAirportController(service)).build();
        ObjectMapper json = new ObjectMapper();
        String body = mvc.perform(post("/uav-airport").contentType("application/json")
                        .content("{\"name\":\"测试机场\",\"nameEn\":\"Test Airport\",\"image\":\"/minioFile/scenario-image/test.png\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode created = json.readTree(body).get("data");
        String id = created.get("id").asText();
        createdIds.add(id);
        assertTrue(created.get("id").isTextual());
        assertTrue(created.get("points").isArray());
        assertEquals("/minioFile/scenario-image/test.png", created.get("image").asText());
        assertEquals("scenario-image/test.png", new JdbcTemplate(dataSource).queryForObject(
                "SELECT IMAGE FROM SXD_UAV_AIRPORT WHERE ID=?", String.class, id));
        String saved = mvc.perform(put("/uav-airport/" + id + "/points").contentType("application/json")
                        .content(json.writeValueAsString(form(point(1)))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode result = json.readTree(saved).get("data");
        assertEquals(1, result.get("points").get(0).get("pointNo").asInt());
        assertTrue(result.get("points").get(0).get("groundStation").isNull());
        assertEquals(30.0, result.get("points").get(0).get("imagePosition").get("x").asDouble());
        mvc.perform(get("/uav-airport/" + id)).andExpect(status().isOk());
        String list = mvc.perform(get("/uav-airport")).andReturn().getResponse().getContentAsString();
        assertTrue(json.readTree(list).get("data").isArray());
        // 图片由MinIO公开代理提供，服务不再提供classpath图片接口。
        mvc.perform(get("/uav-airport/images/airport-4.png")).andExpect(status().isNotFound());
        mvc.perform(get("/uav-airport/images/airport-1.png")).andExpect(status().isNotFound());
        UavAirportForm imageForm = new UavAirportForm();
        imageForm.setName("图片存储测试");
        imageForm.setNameEn("Image Storage Test");
        for (String path : Arrays.asList("scenario-image/test.png", "/scenario-image/test.png",
                "/minioFile/scenario-image/test.png")) {
            imageForm.setImage(path);
            UavAirportVO airport = service.create(imageForm);
            createdIds.add(airport.getId());
            assertEquals("/minioFile/scenario-image/test.png", airport.getImage());
            assertEquals("scenario-image/test.png", new JdbcTemplate(dataSource).queryForObject(
                    "SELECT IMAGE FROM SXD_UAV_AIRPORT WHERE ID=?", String.class, airport.getId()));
        }
        imageForm.setImage("/minioFile/custom-bucket/custom.png");
        UavAirportVO custom = service.create(imageForm);
        createdIds.add(custom.getId());
        assertEquals(imageForm.getImage(), service.get(custom.getId()).getImage());
        for (String path : Arrays.asList("https://example.com/image.png?X-Amz-Signature=temporary",
                "/scenario-service/uav-airport/images/airport-4.png")) {
            imageForm.setImage(path);
            assertThrows(ServiceException.class, () -> service.create(imageForm));
        }
    }

    private UavAirportService transactionalService(UavAirportPointMapper points) {
        return transactionalService(airportMapper, points);
    }

    private UavAirportService transactionalService(UavAirportMapper airports, UavAirportPointMapper points) {
        UavAirportService target = new UavAirportService(airports, points);
        ProxyFactory proxy = new ProxyFactory(target);
        proxy.setProxyTargetClass(true);
        proxy.addAdvice(new TransactionInterceptor(new DataSourceTransactionManager(dataSource),
                new AnnotationTransactionAttributeSource()));
        return (UavAirportService) proxy.getProxy();
    }

    private UavAirportVO createAirport() {
        UavAirportForm form = new UavAirportForm();
        form.setName("自动测试机场");
        form.setNameEn("Integration Test");
        form.setImage("scenario-image/test.png");
        UavAirportVO airport = service.create(form);
        createdIds.add(airport.getId());
        return airport;
    }

    private UavAirportVO save(String id, UavAirportVO.Point... points) {
        return service.savePoints(id, form(points));
    }

    private UavAirportPointsForm form(UavAirportVO.Point... points) {
        UavAirportPointsForm form = new UavAirportPointsForm();
        form.setPoints(Arrays.asList(points));
        return form;
    }

    private UavAirportVO.Point point(int number) {
        UavAirportVO.Point point = new UavAirportVO.Point();
        point.setPointNo(number);
        point.setName("点位" + number);
        point.setLongitude(110.0);
        point.setLatitude(40.0);
        point.setAltitude(5.0);
        point.setAltitudeReference("msl");
        point.setHeading(90.0);
        UavAirportVO.ImagePosition image = new UavAirportVO.ImagePosition();
        image.setX(30.0);
        image.setY(70.0);
        point.setImagePosition(image);
        return point;
    }

    private UavAirportVO.PlatformPosition groundStation() {
        UavAirportVO.PlatformPosition ground = new UavAirportVO.PlatformPosition();
        ground.setLongitude(20.0);
        ground.setLatitude(10.0);
        ground.setAltitude(100.0);
        ground.setAltitudeReference("agl");
        ground.setHeading(270.0);
        return ground;
    }
}
