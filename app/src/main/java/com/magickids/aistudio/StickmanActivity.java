package com.magickids.aistudio;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class StickmanActivity extends Activity {
    private LinearLayout root;
    private TextView status;
    private StickmanPreview preview;
    private String mode = "Comedy";
    private int people = 2;

    private void addButton(String title, Runnable action) {
        Button button = new Button(this);
        button.setText(title);
        button.setAllCaps(false);
        root.addView(button);
        button.setOnClickListener(v -> action.run());
    }

    private void showChoice() {
        status.setText("निवड: " + mode + " | पात्रे: " + people);
        preview.setPeople(people);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(Color.rgb(245, 248, 255));
        scroll.addView(root);
        setContentView(scroll);

        TextView heading = new TextView(this);
        heading.setText("STICKMAN ANIMATION STUDIO");
        heading.setTextSize(23);
        heading.setTextColor(Color.rgb(37, 99, 235));
        root.addView(heading);

        TextView info = new TextView(this);
        info.setText("Comedy Animation - तुमची पहिली Stickman मजेशीर अ‍ॅनिमेशन");
        info.setTextSize(16);
        info.setTextColor(Color.DKGRAY);
        root.addView(info);

        preview = new StickmanPreview();
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(250));
        previewParams.topMargin = dp(12);
        previewParams.bottomMargin = dp(12);
        root.addView(preview, previewParams);

        addButton("😂 Comedy", () -> { mode = "Comedy"; showChoice(); });
        addButton("🥊 Fighting / Action", () -> { mode = "Fighting"; showChoice(); });
        addButton("🏃 Parkour", () -> { mode = "Parkour"; showChoice(); });
        addButton("🌳 Adventure", () -> { mode = "Adventure"; showChoice(); });
        addButton("एक पात्र", () -> { people = 1; showChoice(); });
        addButton("दोन पात्रे", () -> { people = 2; showChoice(); });

        status = new TextView(this);
        status.setTextSize(17);
        status.setTextColor(Color.DKGRAY);
        root.addView(status);
        showChoice();

        addButton("▶ Animation सुरू करा", () -> {
            preview.startAnimation();
            status.setText("Animation चालू आहे! | " + mode + " | पात्रे: " + people);
        });
        addButton("⏸ Animation थांबवा", () -> {
            preview.stopAnimation();
            status.setText("Animation थांबवले.");
        });
        addButton("⬅ Home", this::finish);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (preview != null) preview.stopAnimation();
    }

    private class StickmanPreview extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean running = false;
        private long startedAt = 0;
        private int count = 2;

        StickmanPreview() {
            super(StickmanActivity.this);
            setBackgroundColor(Color.WHITE);
        }

        void setPeople(int value) { count = value; invalidate(); }
        void startAnimation() {
            running = true;
            startedAt = System.currentTimeMillis();
            invalidate();
        }
        void stopAnimation() { running = false; invalidate(); }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w = getWidth(), h = getHeight();
            p.setColor(Color.rgb(232, 241, 255));
            c.drawRoundRect(new RectF(0, 0, w, h), 22, 22, p);
            p.setColor(Color.rgb(100, 160, 100));
            c.drawRect(0, h - 34, w, h, p);

            float t = running ? (System.currentTimeMillis() - startedAt) / 350.0f : 0;
            float bounce = running ? (float)Math.abs(Math.sin(t)) * 18 : 0;
            drawStickman(c, w * 0.34f, h - 42 - bounce, t, Color.rgb(30, 90, 210));
            if (count == 2) {
                drawStickman(c, w * 0.70f, h - 42 - (running ? (float)Math.abs(Math.cos(t)) * 16 : 0),
                    t + 1.5f, Color.rgb(230, 90, 70));
            }

            p.setColor(Color.rgb(25, 45, 80));
            p.setTextSize(17);
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText(running ? "अरे! पकड मला!" : "▶ Animation सुरू करा", w / 2, 28, p);
            if (running) postInvalidateDelayed(45);
        }

        private void drawStickman(Canvas c, float x, float floor, float t, int color) {
            float swing = running ? (float)Math.sin(t * 1.8f) * 24 : 0;
            p.setColor(color);
            p.setStrokeWidth(6);
            p.setStrokeCap(Paint.Cap.ROUND);
            c.drawCircle(x, floor - 125, 19, p);
            c.drawLine(x, floor - 105, x, floor - 55, p);
            c.drawLine(x, floor - 90, x - 25 - swing * 0.25f, floor - 70, p);
            c.drawLine(x, floor - 90, x + 25 + swing * 0.25f, floor - 70, p);
            c.drawLine(x, floor - 55, x - 20 - swing * 0.4f, floor, p);
            c.drawLine(x, floor - 55, x + 20 + swing * 0.4f, floor, p);
            p.setColor(Color.WHITE);
            c.drawCircle(x - 6, floor - 130, 3, p);
            c.drawCircle(x + 6, floor - 130, 3, p);
        }
    }
}
