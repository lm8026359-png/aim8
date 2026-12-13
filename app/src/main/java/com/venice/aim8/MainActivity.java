package com.venice.aim8;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(60, 120, 60, 60);

        TextView t = new TextView(this);
        t.setTextSize(16);
        t.setText("Aim8\n\n1. Concede el permiso de superposición.\n2. Pulsa INICIAR y vuelve al juego.\n3. Toca AIM: toca la bola blanca y arrastra para apuntar.\n4. Al soltar, la línea queda fija y el toque vuelve al juego.\n5. Mantén pulsado AIM para cerrar.");
        ll.addView(t);

        Button p = new Button(this);
        p.setText("Permiso de superposición");
        p.setOnClickListener(v -> startActivity(new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()))));
        ll.addView(p);

        Button s = new Button(this);
        s.setText("INICIAR");
        s.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Falta el permiso", Toast.LENGTH_SHORT).show();
                return;
            }
            startForegroundService(new Intent(this, AimService.class));
            finish();
        });
        ll.addView(s);

        setContentView(ll);
    }
}
