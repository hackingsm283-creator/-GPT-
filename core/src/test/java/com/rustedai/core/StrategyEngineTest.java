package com.rustedai.core;

import java.util.*;

public final class StrategyEngineTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        StrategyEngine.Snapshot s = new StrategyEngine.Snapshot();
        s.availableActions.add("build:landFactory");
        check(StrategyEngine.plan(s).get(0).target.equals("landFactory"),
                "must build land factory first");

        s.ownLandFactoryCount = 1;
        s.availableActions.clear();
        s.availableActions.add("upgrade:landFactory:T2");
        check(StrategyEngine.plan(s).get(0).kind == StrategyEngine.Kind.UPGRADE,
                "must upgrade factory before plasma production");

        s.ownT2LandFactoryCount = 1;
        s.availableActions.clear();
        s.availableActions.add("produce:plasmaTank");
        s.credits = 3000;
        s.incomePerMinute = 1000;
        check(StrategyEngine.plan(s).get(0).target.equals("plasmaTank"),
                "must produce plasma tank after T2");

        s.enemyAirThreat = 2;
        s.availableActions.add("counter:air");
        check(StrategyEngine.plan(s).get(0).target.equals("air"),
                "air threat must trigger anti-air response");

        List<String> candidates = StrategyEngine.filterProductionCandidates(
                Arrays.asList("plasmaTank", "c_artillery", "experimentalSpider", "c_helicopter"),
                Collections.singleton("c_helicopter"));
        check(candidates.equals(Arrays.asList("plasmaTank", "c_helicopter")),
                "discouraged units should be skipped except explicit emergency counters");
        System.out.println("PASS: 5 strategy assertions");
    }
}
