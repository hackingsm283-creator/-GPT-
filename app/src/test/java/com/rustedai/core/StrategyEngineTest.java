package com.rustedai.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class StrategyEngineTest {
    @Test public void openingBuildsFactoryFirst() {
        StrategyEngine.Snapshot s=new StrategyEngine.Snapshot();
        s.availableActions.add("build:landFactory");
        assertEquals("landFactory",StrategyEngine.plan(s).get(0).target);
    }
    @Test public void upgradesBeforePlasma() {
        StrategyEngine.Snapshot s=new StrategyEngine.Snapshot();
        s.ownLandFactoryCount=1;
        s.availableActions.add("upgrade:landFactory:T2");
        assertEquals(StrategyEngine.Kind.UPGRADE,StrategyEngine.plan(s).get(0).kind);
    }
    @Test public void airThreatGetsPriority() {
        StrategyEngine.Snapshot s=new StrategyEngine.Snapshot();
        s.ownLandFactoryCount=1; s.ownT2LandFactoryCount=1; s.enemyAirThreat=1;
        s.availableActions.add("counter:air");
        assertEquals("air",StrategyEngine.plan(s).get(0).target);
    }
}
