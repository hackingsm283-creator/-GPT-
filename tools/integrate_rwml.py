#!/usr/bin/env python3
from pathlib import Path

ROOT = Path("rwml/android/src/main/java/io/github/rwml/android")
FILES = {
    "RustedAiController.java": ROOT / "ai/RustedAiController.java",
    "RustedAiTickMixin.java": ROOT / "ai/RustedAiTickMixin.java",
}
for name, target in FILES.items():
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text((Path("rwml-patches") / name).read_text(encoding="utf-8"), encoding="utf-8")

bootstrap = ROOT / "AndroidBootstrap.java"
s = bootstrap.read_text(encoding="utf-8")
if "import io.github.rwml.android.ai.RustedAiTickMixin;" not in s:
    marker = "import io.github.rwml.android.builtin.AndroidExtension;"
    if marker not in s:
        raise SystemExit("AndroidBootstrap import anchor changed")
    s = s.replace(marker, marker + "\nimport io.github.rwml.android.ai.RustedAiTickMixin;")
if "RustedAiTickMixin.class" not in s:
    marker = "List<Class<?>> carried = Arrays.<Class<?>>asList("
    if marker not in s:
        raise SystemExit("AndroidBootstrap carried-mixin anchor changed")
    s = s.replace(marker, marker + "\n                RustedAiTickMixin.class,")
bootstrap.write_text(s, encoding="utf-8")

activity = ROOT / "builtin/InGameActivity.java"
s = activity.read_text(encoding="utf-8")
imports = [
    ("import android.view.KeyEvent;", "import android.view.Gravity;\nimport android.view.KeyEvent;"),
    ("import android.widget.EditText;", "import android.widget.Button;\nimport android.widget.EditText;"),
    ("import android.widget.TextView;", "import android.widget.TextView;\nimport android.graphics.Color;\nimport android.graphics.drawable.GradientDrawable;"),
    ("import io.github.rwml.android.AndroidGameSurface;", "import io.github.rwml.android.AndroidGameSurface;\nimport io.github.rwml.android.ai.RustedAiController;"),
]
for old, new in imports:
    if new not in s:
        if old not in s:
            raise SystemExit("InGameActivity import anchor changed: " + old)
        s = s.replace(old, new)

field_anchor = "    private FrameLayout gameRoot;"
if "private Button rustedAiButton;" not in s:
    if field_anchor not in s:
        raise SystemExit("InGameActivity field anchor changed")
    s = s.replace(field_anchor, field_anchor + "\n    private Button rustedAiButton;")

call_anchor = "        registerSystemBackCallback();"
if "installRustedAiButton();" not in s:
    if call_anchor not in s:
        raise SystemExit("InGameActivity onCreate anchor changed")
    s = s.replace(call_anchor, "        installRustedAiButton();\n" + call_anchor, 1)

method = '''
    /** A small in-game toggle; the AI runs inside the local game process. */
    private void installRustedAiButton() {
        rustedAiButton = new Button(this);
        rustedAiButton.setText(RustedAiController.isEnabled() ? "AI: ON" : "AI: OFF");
        rustedAiButton.setTextSize(12f);
        rustedAiButton.setAllCaps(false);
        rustedAiButton.setTextColor(Color.WHITE);
        rustedAiButton.setPadding(14, 5, 14, 5);
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.argb(220, 38, 45, 54));
        background.setCornerRadius(18f);
        rustedAiButton.setBackground(background);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP | Gravity.END);
        params.setMargins(12, 12, 12, 12);
        gameRoot.addView(rustedAiButton, params);
        rustedAiButton.setOnClickListener(view -> {
            boolean active = RustedAiController.toggle();
            rustedAiButton.setText(active ? "AI: ON" : "AI: OFF");
            background.setColor(active
                ? Color.argb(230, 25, 115, 75)
                : Color.argb(220, 38, 45, 54));
        });
    }

'''
method_anchor = "    @Override\n    protected void onResume()"
if "private void installRustedAiButton()" not in s:
    if method_anchor not in s:
        raise SystemExit("InGameActivity method anchor changed")
    s = s.replace(method_anchor, method + method_anchor, 1)

if "RustedAiController.setEnabled(false);" not in s:
    anchor = "    protected void onDestroy() {"
    if anchor not in s:
        raise SystemExit("InGameActivity onDestroy anchor changed")
    s = s.replace(anchor, anchor + "\n        RustedAiController.setEnabled(false);", 1)

activity.write_text(s, encoding="utf-8")
print("RWML AI integration patch applied")
