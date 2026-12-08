# DEX reverse-engineering findings (Rusted Warfare 1.15)

These are structural findings from parsing the DEX tables and locating const-string references. They are not a full decompilation.

## Confirmed
- APK contains one DEX: classes.dex (DEX 035).
- DEX class definitions: 1,641.
- AI-related log strings include getRandomUnitType, rebuildUnitMix, Using basic AI, and waking up AI.
- The unit-mix diagnostic references point to:
  - com.corrodinggames.rts.game.a.q.a(...) for getRandomUnitType
  - com.corrodinggames.rts.game.a.a.U() for rebuildUnitMix
- waking up AI points to com.corrodinggames.rts.game.a.a.K().
- com.corrodinggames.rts.game.a.a is the strongest identified candidate for the core AI-team controller; game.a.q participates in unit-mix selection.

## Limits
- Class and method names are obfuscated.
- Full control-flow decompilation and difficulty comparison are not complete.
- These findings do not prove that U() is the entire AI or that the highest difficulty has been fully understood.
