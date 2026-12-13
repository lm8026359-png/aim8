package com.venice.aim8;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

public class DrawView extends View {
    public float ox = -1, oy = -1, tx = -1, ty = -1;
    public boolean has = false;
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float d;

    public DrawView(Context c) {
        super(c);
        d = getResources().getDisplayMetrics().density;
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(3f * d);
        line.setColor(0xFF00FFAA);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(2f * d);
        ring.setColor(0xFFFFFFFF);
        setClickable(true);
    }

    @Override
    protected void onDraw(Canvas c) {
        if (!has) return;
        double dx = tx - ox, dy = ty - oy;
        double len = Math.hypot(dx, dy);
        if (len < 1) return;
        double ux = dx / len, uy = dy / len;
        float px = ox, py = oy;

        for (int i = 0; i < 5; i++) {
            double best = 1e9;
            int eje = 0;
            if (ux > 0) { double k = (getWidth() - px) / ux; if (k > 0 && k < best) { best = k; eje = 1; } }
            if (ux < 0) { double k = (0 - px) / ux; if (k > 0 && k < best) { best = k; eje = 1; } }
            if (uy > 0) { double k = (getHeight() - py) / uy; if (k > 0 && k < best) { best = k; eje = 2; } }
            if (uy < 0) { double k = (0 - py) / uy; if (k > 0 && k < best) { best = k; eje = 2; } }
            if (best >= 1e9) break;

            float nx = (float) (px + ux * best), ny = (float) (py + uy * best);
            line.setAlpha((int) (255 * (1 - i * 0.17)));
            c.drawLine(px, py, nx, ny, line);
            px = nx; py = ny;
            if (eje == 1) ux = -ux; else uy = -uy;
        }

        c.drawCircle(tx, ty, 11 * d, ring);
        c.drawCircle(ox, oy, 5 * d, ring);
    }
}
