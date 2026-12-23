package vn.huy.trolythi;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

public class BubbleService extends Service {
    private WindowManager windowManager;
    private View bubble;
    private WindowManager.LayoutParams params;
    private float downX, downY;
    private int startX, startY;
    private boolean moved;

    @Override
    public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        TextView button = new TextView(this);
        button.setText("AI");
        button.setTextColor(0xFFFFFFFF);
        button.setTextSize(17);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0xFF5E35B1);
        circle.setStroke(dp(2), 0xFFEDE7F6);
        button.setBackground(circle);
        button.setElevation(dp(8));
        button.setContentDescription("Mở Trợ Lý Thi. Nhấn giữ để tắt bong bóng.");

        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
                dp(54), dp(54), type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
        params.x = dp(10);
        params.y = 0;

        button.setOnTouchListener((view, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getRawX();
                    downY = event.getRawY();
                    startX = params.x;
                    startY = params.y;
                    moved = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - downX;
                    float dy = event.getRawY() - downY;
                    if (Math.abs(dx) > dp(5) || Math.abs(dy) > dp(5)) moved = true;
                    params.x = Math.max(0, startX - (int) dx);
                    params.y = startY + (int) dy;
                    try { windowManager.updateViewLayout(bubble, params); }
                    catch (Exception ignored) {}
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!moved) openApp();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    return true;
            }
            return false;
        });

        button.setOnLongClickListener(v -> {
            Toast.makeText(this, "Đã tắt bong bóng Trợ Lý Thi.", Toast.LENGTH_SHORT).show();
            stopSelf();
            return true;
        });

        bubble = button;
        try {
            windowManager.addView(bubble, params);
        } catch (Exception error) {
            Toast.makeText(this, "Không thể tạo bong bóng: " + error.getMessage(), Toast.LENGTH_LONG).show();
            stopSelf();
        }
    }

    private void openApp() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (windowManager != null && bubble != null) {
            try { windowManager.removeView(bubble); } catch (Exception ignored) {}
        }
        bubble = null;
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
