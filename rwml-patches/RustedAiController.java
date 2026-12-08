package io.github.rwml.android.ai;

import com.corrodinggames.rts.game.Team;
import com.corrodinggames.rts.game.units.Unit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.CommandControllerCommand;

/**
 * Local-client tactical controller.
 *
 * It only considers units currently visible to the player's own team and submits
 * ordinary CommandController commands through the game's network command queue.
 */
public final class RustedAiController {
    private static volatile boolean enabled;
    private static int lastDecisionTick = Integer.MIN_VALUE;
    private static final int DECISION_INTERVAL_TICKS = 90;

    private RustedAiController() { }

    public static boolean isEnabled() {
        return enabled;
    }

    public static boolean toggle() {
        setEnabled(!enabled);
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        lastDecisionTick = Integer.MIN_VALUE;
    }

    /** Called from the game's own simulation update, not from a background thread. */
    public static void tick() {
        if (!enabled) {
            return;
        }

        GameEngine engine = GameEngine.getInstance();
        if (engine == null || !engine.isGameActive() || engine.gamePaused
                || engine.networkEngine == null || !engine.networkEngine.networked) {
            return;
        }

        Team ownTeam = engine.playerTeam;
        if (ownTeam == null) {
            return;
        }

        int tick = engine.simulationTick;
        if (lastDecisionTick != Integer.MIN_VALUE
                && tick - lastDecisionTick < DECISION_INTERVAL_TICKS) {
            return;
        }
        lastDecisionTick = tick;

        Unit[] allUnits = Unit.unitList.items();
        if (allUnits == null || allUnits.length == 0) {
            return;
        }

        for (Unit raw : allUnits) {
            if (!(raw instanceof OrderableUnit)) {
                continue;
            }
            OrderableUnit ownUnit = (OrderableUnit) raw;
            if (ownUnit.dead || ownUnit.team != ownTeam || ownUnit.isBuilding()
                    || !ownUnit.canReceiveOrders() || !ownUnit.isIdle()) {
                continue;
            }

            Unit target = findNearestVisibleEnemy(ownUnit, ownTeam, allUnits);
            if (target == null || !ownUnit.canAttackUnit(target, false)) {
                continue;
            }

            try {
                CommandControllerCommand command =
                        engine.commandController.createCommandForTeam(ownTeam);
                command.addUnit(ownUnit);
                command.setAttackUnitWaypoint(target);
                // This is the normal game command path. In multiplayer the server validates
                // and distributes it exactly like a player's manual attack order.
                engine.networkEngine.queueCommand(command);
            } catch (Throwable ignored) {
                // One invalid/temporarily unavailable unit must not stop the remaining army.
            }
        }
    }

    private static Unit findNearestVisibleEnemy(
            OrderableUnit ownUnit, Team ownTeam, Unit[] allUnits) {
        Unit best = null;
        float bestDistance = Float.MAX_VALUE;

        for (Unit candidate : allUnits) {
            if (candidate == null || candidate.dead || candidate.team == null
                    || !candidate.team.isEnemy(ownTeam)
                    || !candidate.isVisibleToTeam(ownTeam)) {
                continue;
            }

            float dx = candidate.x - ownUnit.x;
            float dy = candidate.y - ownUnit.y;
            float distance = dx * dx + dy * dy;
            if (distance < bestDistance && ownUnit.canAttackUnit(candidate, false)) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }
}
