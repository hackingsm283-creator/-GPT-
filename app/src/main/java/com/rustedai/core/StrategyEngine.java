package com.rustedai.core;

import java.util.*;

/** Deterministic planner only. It does not observe the display or inject touches. */
public final class StrategyEngine {
    private StrategyEngine() {}
    public enum Kind { BUILD, UPGRADE, PRODUCE, DEFEND, ATTACK_MOVE, SCOUT, HOLD }
    public static final class Action {
        public final Kind kind; public final String target; public final int priority; public final String reason;
        public Action(Kind kind, String target, int priority, String reason) {
            this.kind=kind; this.target=target; this.priority=priority; this.reason=reason;
        }
    }
    public static final class Snapshot {
        public double credits, incomePerMinute;
        public int techLevel, ownLandFactoryCount, ownT2LandFactoryCount, ownPlasmaTankCount;
        public int ownAntiAirCount, ownBuilderCount, enemyAirThreat, enemyGroundThreat;
        public int enemyNavalThreat, visibleEnemyCount;
        public boolean underAttack, baseDamaged, mapIsNaval, openingFactoryAlreadyQueued;
        public boolean t2UpgradeAlreadyQueued, plasmaAlreadyQueued;
        public String safestRallyPoint="base", enemyRallyPoint="enemy_base";
        public final Set<String> availableActions=new HashSet<>();
        public final Map<String,Integer> ownCounts=new HashMap<>();
    }
    private static boolean discouraged(String id) {
        String s=id.toLowerCase(Locale.ROOT);
        return s.contains("artillery") || s.contains("experimental") || s.contains("experiemental")
                || s.contains("helicopter") || s.contains("heavyhovertank")
                || s.contains("heavy_hover") || s.contains("heavyhover");
    }
    private static boolean has(Snapshot s,String id){return s.availableActions.contains(id);}
    public static List<Action> plan(Snapshot s) {
        List<Action> out=new ArrayList<>(); if(s==null)return out;
        if(s.ownLandFactoryCount==0&&!s.openingFactoryAlreadyQueued&&has(s,"build:landFactory")){
            out.add(new Action(Kind.BUILD,"landFactory",100,"Opening: build land factory first."));return out;}
        if(s.ownLandFactoryCount>0&&s.ownT2LandFactoryCount==0&&!s.t2UpgradeAlreadyQueued&&has(s,"upgrade:landFactory:T2")){
            out.add(new Action(Kind.UPGRADE,"landFactory:T2",96,"Upgrade land factory to T2."));return out;}
        if(s.enemyAirThreat>0&&has(s,"counter:air")){
            out.add(new Action(Kind.DEFEND,"air",95,"Air threat: plasma tanks cannot attack aircraft."));return out;}
        if(s.ownT2LandFactoryCount>0&&!s.plasmaAlreadyQueued&&has(s,"produce:plasmaTank")){
            double reserve=Math.max(500.0,s.incomePerMinute*0.35);
            if(s.credits>=reserve&&s.ownPlasmaTankCount<12){
                out.add(new Action(Kind.PRODUCE,"plasmaTank",90,"Produce plasma tanks while preserving reserves."));return out;}}
        if((s.underAttack||s.baseDamaged)&&has(s,"defend:base")){
            out.add(new Action(Kind.DEFEND,"base",88,"Defend the base first."));return out;}
        if(!s.underAttack&&has(s,"build:extractorT1")&&s.credits>=Math.max(700.0,s.incomePerMinute*0.5)){
            out.add(new Action(Kind.BUILD,"extractorT1",70,"Expand income when safe."));return out;}
        if(s.ownBuilderCount==0&&has(s,"produce:builder")){
            out.add(new Action(Kind.PRODUCE,"builder",68,"Restore construction capacity."));return out;}
        if(s.enemyGroundThreat>0&&has(s,"counter:ground")){
            out.add(new Action(Kind.DEFEND,"ground",65,"Respond to ground pressure."));return out;}
        if(!s.underAttack&&s.ownPlasmaTankCount>=5&&s.visibleEnemyCount>0&&has(s,"attack:enemy")){
            out.add(new Action(Kind.ATTACK_MOVE,s.enemyRallyPoint,55,"Attack-move with a formed group."));return out;}
        if(s.mapIsNaval&&s.enemyNavalThreat>0&&has(s,"counter:naval")){
            out.add(new Action(Kind.DEFEND,"naval",60,"Counter observed naval threat."));return out;}
        out.add(new Action(Kind.HOLD,s.safestRallyPoint,10,"No verified high-priority action available."));
        return out;
    }
    public static List<String> filterProductionCandidates(List<String> ids,Set<String> emergencyCounters) {
        List<String> result=new ArrayList<>(); if(ids==null)return result;
        for(String id:ids) if(id!=null&&(!discouraged(id)||(emergencyCounters!=null&&emergencyCounters.contains(id)))) result.add(id);
        return result;
    }
}
