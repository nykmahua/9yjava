package com.vire.code.scenario.scenario.enums.scenario;

import com.vire.code.base.utils.DSLBlock;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 蒙特卡洛随机种子类型
 * @author xk
 */

@Getter
@AllArgsConstructor
public enum MonteCarloRandomSeedTypeEnum {

    NO_RANDOM_SEED(0,"不指定随机种子",""),
    AUTO_GENERATE_RANDOM_SEED(1,"自动生成种子序列","generate_random_seeds %s"),
    FIXED_RANDOM_SEED(2,"固定随机种子","random_seed %s"),
    MANUAL_RANDOM_SEED(3,"手动种子列表","random_seeds"),
    USE_SYSTEM_TIME(4,"使用系统时间","random_seed_time")
    ;

    private final Integer type;
    private final String description;
    private final String script;

    public static String getScript(Integer type,Integer randomSeedGenerator,Integer randomSeed, List<Integer> randomSeeds) {
        if (AUTO_GENERATE_RANDOM_SEED.type.equals(type)) {
            return String.format(AUTO_GENERATE_RANDOM_SEED.script, randomSeedGenerator);
        } else if (FIXED_RANDOM_SEED.type.equals(type)) {
            return String.format(FIXED_RANDOM_SEED.script,randomSeed);
        } else if (MANUAL_RANDOM_SEED.type.equals(type)) {
            DSLBlock block = new DSLBlock();
            block.setName(MANUAL_RANDOM_SEED.script);
            for (Integer seed : randomSeeds) {
                block.addField(seed.toString());
            }
            return block.format(0);
        } else if (USE_SYSTEM_TIME.type.equals(type)) {
            return USE_SYSTEM_TIME.getScript();
        }
        return null;
    }
}
