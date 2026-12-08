package io.github.rwml.android.ai;

import kim.der.relaycn.asm.api.annotation.AsmInject;
import kim.der.relaycn.asm.api.annotation.AsmMixin;
import kim.der.relaycn.asm.api.annotation.InjectionPoint;

/** Runs the controller on the game's simulation thread after each update. */
@AsmMixin("com/corrodinggames/rts/game/RWGameEngine")
public final class RustedAiTickMixin {
    private RustedAiTickMixin() { }

    @AsmInject(
        method = "updateAllGame(F)V",
        target = InjectionPoint.TAIL,
        require = 1,
        allow = 1
    )
    public static void rustedAi$afterGameUpdate() {
        RustedAiController.tick();
    }
}
