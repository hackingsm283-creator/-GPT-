package com.rustedai.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private static final int REQUEST_OVERLAY = 701;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 48, 32, 32);

        TextView title = new TextView(this);
        title.setText("RustedAI 第一版");
        title.setTextSize(26);
        root.addView(title);

        status = new TextView(this);
        status.setText("开启悬浮窗权限后，可在游戏上层显示单个控制按钮。\n\n当前版本包含策略核心与悬浮控制器；战场识别和自动操作尚未接入。");
        status.setTextSize(16);
        status.setPadding(0, 24, 0, 24);
        root.addView(status);

        Button start = new Button(this);
        start.setText("开启悬浮控制");
        start.setOnClickListener(v -> startOverlay());
        root.addView(start);
        setContentView(root);
    }

    private void startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            status.setText("请在系统设置中允许 RustedAI 显示在其他应用上层，然后返回本应用。");
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(i, REQUEST_OVERLAY);
            return;
        }
        Intent service = new Intent(this, OverlayService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(service);
        else startService(service);
        status.setText("悬浮控制器已启动。进入游戏后可使用屏幕上的按钮开关控制器。");
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_OVERLAY && Settings.canDrawOverlays(this)) {
            startOverlay();
        }
    }
}
