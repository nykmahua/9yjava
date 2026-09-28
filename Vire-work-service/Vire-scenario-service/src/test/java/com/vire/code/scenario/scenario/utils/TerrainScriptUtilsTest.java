package com.vire.code.scenario.scenario.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TerrainScriptUtilsTest {

    @Test
    void shouldAppendTerrainBlockWhenMissing() {
        String script = "random_seed_time\r\nstart_time 18:00:00\r\n";

        String result = TerrainScriptUtils.setGeotiffPath(script, "D:\\terr\\duoge");

        Assertions.assertEquals(
                "random_seed_time\r\nstart_time 18:00:00\r\n\r\n"
                        + "terrain\r\n   geotiff D:\\terr\\duoge\r\nend_terrain",
                result);
    }

    @Test
    void shouldOnlyReplacePathWhenTerrainBlockExists() {
        String script = "terrain\n"
                + "   geotiff D:\\terr\\old\n"
                + "   other_setting keep\n"
                + "end_terrain\n"
                + "end_time 4 h";

        String result = TerrainScriptUtils.setGeotiffPath(script, "E:\\new terrain\\data$1");

        Assertions.assertEquals(
                "terrain\n"
                        + "   geotiff E:\\new terrain\\data$1\n"
                        + "   other_setting keep\n"
                        + "end_terrain\n"
                        + "end_time 4 h",
                result);
    }

    @Test
    void shouldInsertGeotiffLineWhenTerrainBlockDoesNotContainIt() {
        String script = "terrain\n   other_setting keep\nend_terrain";

        String result = TerrainScriptUtils.setGeotiffPath(script, "D:\\terr\\duoge");

        Assertions.assertEquals(
                "terrain\n   geotiff D:\\terr\\duoge\n   other_setting keep\nend_terrain",
                result);
    }

    @Test
    void shouldGetConfiguredPath() {
        String script = "terrain\n   geotiff D:\\terr\\duoge\nend_terrain";

        Assertions.assertEquals("D:\\terr\\duoge", TerrainScriptUtils.getGeotiffPath(script));
    }

    @Test
    void shouldReturnEmptyPathWhenTerrainBlockIsMissing() {
        Assertions.assertEquals("", TerrainScriptUtils.getGeotiffPath("end_time 4 h"));
    }

    @Test
    void shouldRemoveEmptyTerrainBlock() {
        String script = "random_seed_time\r\n\r\n"
                + "terrain\r\n   geotiff D:\\terr\\duoge\r\nend_terrain";

        String result = TerrainScriptUtils.removeGeotiffPath(script);

        Assertions.assertEquals("random_seed_time\r\n", result);
    }

    @Test
    void shouldKeepOtherTerrainSettingsWhenRemovingGeotiff() {
        String script = "terrain\n"
                + "   geotiff D:\\terr\\duoge\n"
                + "   other_setting keep\n"
                + "end_terrain";

        String result = TerrainScriptUtils.removeGeotiffPath(script);

        Assertions.assertEquals(
                "terrain\n   other_setting keep\nend_terrain",
                result);
    }
}
