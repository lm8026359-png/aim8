package com.venice.aim8;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

public class AimService extends Service {
    private WindowManager wm;
    private DrawView view;
    private TextView btn;
    private WindowManager.LayoutParams lpView, lpBtn;
    private boolean calibrando = true;
    private float downX, downY;

    @Override
    public void onCreate() {
        super.onCreate();

        NotificationChannel ch = new NotificationChannel("aim", "Aim8", NotificationManager.IMPORTANCE_MIN);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        Notification n = new Notification.Builder(this, "aim")
                .setContentTitle("Aim8 activo")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build();
        startForeground(1, n);

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        float d = getResources().getDisplayMetrics().density;

        view = new DrawView(this);
        lpView = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        wm.addView(view, lpView);

        view.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    view.ox = e.getX();
                    view.oy = e.getY();
                    view.tx = e.getX();
                    view.ty = e.getY();
                    downX = e.getX();
                    downY = e.getY();
                    view.has = true;
                    view.invalidate();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    view.tx = e.getX();
                    view.ty = e.getY();
                    view.invalidate();
                    return true;
                case MotionEvent.ACTION_UP:
                    if (Math.hypot(e.getX() - downX, e.getY() - downY) > 8 * d) modo(false);
                    return true;
            }
            return false;
        });

        btn = new TextView(this);
        btn.setText("AIM");
        btn.setTextColor(0xFF00FFAA);
        btn.setTextSize(13);
        btn.setGravity(Gravity.CENTER);
        btn.setBackgroundColor(0xCC000000);

        lpBtn = new WindowManager.LayoutParams(
                (int) (56 * d), (int) (56 * d),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        lpBtn.gravity = Gravity.TOP | Gravity.START;
        lpBtn.x = (int) (12 * d);
        lpBtn.y = (int) (320 * d);
        wm.addView(btn, lpBtn);

        btn.setOnTouchListener(new View.OnTouchListener() {
            float sx, sy;
            int ox0, oy0;
            boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        sx = e.getRawX();
                        sy = e.getRawY();
                        ox0 = lpBtn.x;
                        oy0 = lpBtn.y;
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = e.getRawX() - sx, dy = e.getRawY() - sy;
                        if (Math.hypot(dx, dy) > 12 * d) moved = true;
                        if (moved) {
                            lpBtn.x = ox0 + (int) dx;
                            lpBtn.y = oy0 + (int) dy;
                            wm.updateViewLayout(btn, lpBtn);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!moved) modo(!calibrando);
                        return true;
                }
                return false;
            }
        });

        btn.setOnLongClickListener(v -> { stopSelf(); return true; });
    }

    private void modo(boolean cal) {
        calibrando = cal;
        lpView.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | (cal ? 0 : WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        wm.updateViewLayout(view, lpView);
        btn.setText(cal ? "SET" : "AIM");
        if (cal) {
            view.has = false;
            view.invalidate();
        }
    }

    @Override
    public void onDestroy() {
        if (view != null) wm.removeView(view);
        if (btn != null) wm.removeView(btn);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent i) { return null; }
}
