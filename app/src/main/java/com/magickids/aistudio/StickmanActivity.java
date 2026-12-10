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
import android.widget.Toast;

public class StickmanActivity extends Activity {
    private LinearLayout root;
    private TextView status;
    private StickmanPreview preview;
    private String mode = "Comedy";
    private String action = "Dance";
    private int people = 2;
    private String face = "Happy";
    private String hair = "Short";
    private String outfit = "T-Shirt";
    private int skinColor = Color.rgb(255, 205, 160);
    private int hairColor = Color.BLACK;
    private int outfitColor = Color.BLUE;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void addLabel(String value, int size, int color) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(color);
        label.setPadding(0, dp(6), 0, dp(6));
        root.addView(label);
    }

    private void addButton(String title, Runnable task) {
        Button button = new Button(this);
        button.setText(title);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(Color.rgb(37, 99, 235)));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(4), 0, dp(4));
        root.addView(button, params);

        // Use the normal click listener so Android handles touch, accessibility
        // and pressed-state feedback consistently.
        button.setOnClickListener(view -> {
            try {
                task.run();
            } catch (Exception error) {
                Toast.makeText(this, "त्रुटी: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateSelection() {
        if (preview != null) {
            preview.setMode(mode);
            preview.setAction(action);
            preview.setPeople(people);
        }
        if (status != null) {
            status.setText("निवड: " + mode + "  |  कृती: " + action
                    + "  |  पात्रे: " + people);
        }
    }

    private void changeFace(String value) {
        face = value;
        preview.invalidate();
        status.setText("Face: " + face);
    }

    private void changeHair(String value) {
        hair = value;
        preview.invalidate();
        status.setText("Hair: " + hair);
    }

    private void changeOutfit(String value) {
        outfit = value;
        preview.invalidate();
        status.setText("Outfit: " + outfit);
    }

    private void changeColor(int value) {
        outfitColor = value;
        preview.invalidate();
        status.setText("Outfit Color बदलला.");
    }

    private void selectMode(String selectedMode, String defaultAction) {
        mode = selectedMode;
        action = defaultAction;
        updateSelection();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Toast.makeText(this, "DEBUG: NEW STICKMAN ACTIVITY", Toast.LENGTH_LONG).show();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(20));
        root.setBackgroundColor(Color.rgb(245, 248, 255));
        scroll.addView(root);
        setContentView(scroll);

        addLabel("🎬 STICKMAN ANIMATION STUDIO", 23, Color.rgb(37, 99, 235));
        addLabel("प्रकार आणि कृती निवडा. खालील Preview मध्ये बदल दिसतील.",
                15, Color.DKGRAY);

        preview = new StickmanPreview();
        preview.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(280));
        previewParams.setMargins(0, dp(8), 0, dp(8));
        root.addView(preview, previewParams);

        status = new TextView(this);
        status.setTextSize(15);
        status.setTextColor(Color.rgb(25, 55, 95));
        status.setPadding(0, dp(8), 0, dp(8));
        root.addView(status);

        addLabel("Animation प्रकार", 18, Color.BLACK);
        addButton("😂 Comedy", () -> selectMode("Comedy", "Dance"));
        addButton("🥊 Fighting / Action", () -> selectMode("Fighting", "Punch"));
        addButton("🏃 Parkour", () -> selectMode("Parkour", "Run"));
        addButton("🌳 Adventure", () -> selectMode("Adventure", "Walk"));

        addLabel("पात्रांची कृती", 18, Color.BLACK);
        addButton("💃 Dance", () -> { action = "Dance"; updateSelection(); });
        addButton("🤣 Laugh", () -> { action = "Laugh"; updateSelection(); });
        addButton("🤸 Jump", () -> { action = "Jump"; updateSelection(); });
        addButton("🍌 Slip", () -> { action = "Slip"; updateSelection(); });
        addButton("👊 Punch", () -> { action = "Punch"; updateSelection(); });
        addButton("🦵 Kick", () -> { action = "Kick"; updateSelection(); });
        addButton("🏃 Run", () -> { action = "Run"; updateSelection(); });
        addButton("🚶 Walk", () -> { action = "Walk"; updateSelection(); });

        addLabel("पात्रांची संख्या", 18, Color.BLACK);
        addButton("👤 एक पात्र", () -> { people = 1; updateSelection(); });
        addButton("👥 दोन पात्रे", () -> { people = 2; updateSelection(); });

        addLabel("🎨 CHARACTER CREATOR", 21, Color.rgb(37, 99, 235));
        addLabel("चेहऱ्याचे Expressions", 17, Color.BLACK);
        addButton("😊 Happy", () -> changeFace("Happy"));
        addButton("😠 Angry", () -> changeFace("Angry"));
        addButton("😢 Sad", () -> changeFace("Sad"));
        addButton("😲 Shocked", () -> changeFace("Shocked"));

        addLabel("💇 Hair Style", 17, Color.BLACK);
        addButton("Short Hair", () -> changeHair("Short"));
        addButton("Spiky Hair", () -> changeHair("Spiky"));

        addLabel("👕 Outfit", 17, Color.BLACK);
        addButton("T-Shirt", () -> changeOutfit("T-Shirt"));
        addButton("Jacket", () -> changeOutfit("Jacket"));

        addLabel("🎨 Outfit Color", 17, Color.BLACK);
        addButton("Blue", () -> changeColor(Color.BLUE));
        addButton("Red", () -> changeColor(Color.RED));
        addButton("Green", () -> changeColor(Color.rgb(0, 150, 70)));

        addButton("▶ Animation सुरू करा", () -> {
            preview.startAnimation();
            status.setText("▶ Animation सुरू आहे — " + mode + " / " + action);
        });
        addButton("⏸ Animation थांबवा", () -> {
            preview.stopAnimation();
            updateSelection();
            status.setText("⏸ Animation थांबवले.");
        });
        addButton("⬅ Home", this::finish);
        Toast.makeText(this, "TOTAL UI VIEWS: " + root.getChildCount(), Toast.LENGTH_LONG).show();

        updateSelection();
    }

    @Override
    protected void onPause() {
        if (preview != null) preview.stopAnimation();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (preview != null) preview.stopAnimation();
        super.onDestroy();
    }

    private class StickmanPreview extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean running = false;
        private long startTime = 0L;
        private int count = 2;
        private String selectedAction = "Dance";
        private String selectedMode = "Comedy";

        StickmanPreview() {
            super(StickmanActivity.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        void setMode(String value) {
            selectedMode = value;
            invalidate();
        }

        void setAction(String value) {
            selectedAction = value;
            invalidate();
        }

        void setPeople(int value) {
            count = value;
            invalidate();
        }

        void startAnimation() {
            running = true;
            startTime = System.currentTimeMillis();
            invalidate();
        }

        void stopAnimation() {
            running = false;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width <= 0 || height <= 0) return;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(225, 240, 255));
            canvas.drawRoundRect(new RectF(0, 0, width, height), dp(14), dp(14), paint);

            paint.setColor(Color.rgb(90, 170, 90));
            canvas.drawRect(0, height - dp(28), width, height, paint);

            float time = running ? (System.currentTimeMillis() - startTime) / 180f : 0f;
            float bounce = 0f;
            if (running && "Jump".equals(selectedAction))
                bounce = Math.abs((float) Math.sin(time)) * dp(55);
            else if (running && "Dance".equals(selectedAction))
                bounce = Math.abs((float) Math.sin(time * 2f)) * dp(18);

            float floor = height - dp(28);
            float firstX = width * (count == 1 ? 0.5f : 0.32f);
            drawStickman(canvas, firstX, floor - bounce, time, Color.BLUE, 1);

            if (count == 2) {
                float secondBounce = "Jump".equals(selectedAction)
                        ? Math.abs((float) Math.cos(time)) * dp(55) : bounce;
                drawStickman(canvas, width * 0.70f, floor - secondBounce,
                        time + 1.5f, Color.RED, -1);
            }

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.BLACK);
            paint.setTextSize(dp(14));
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(selectedMode + " • " + selectedAction,
                    width / 2f, dp(22), paint);
            if (!running) {
                paint.setTextSize(dp(12));
                canvas.drawText("▶ Animation सुरू करा",
                        width / 2f, height - dp(42), paint);
            } else {
                postInvalidateDelayed(33);
            }
        }

        private void drawStickman(Canvas canvas, float x, float floor,
                                  float time, int color, int facing) {
            float swing = running ? (float) Math.sin(time) * dp(28) : 0f;
            float arm = 0f;
            float leg = swing;

            if (running && "Dance".equals(selectedAction))
                arm = (float) Math.sin(time * 2f) * dp(38);
            if (running && "Laugh".equals(selectedAction))
                arm = (float) Math.sin(time * 4f) * dp(32);
            if (running && "Punch".equals(selectedAction))
                arm = (float) Math.sin(time * 3f) * dp(50);
            if (running && "Kick".equals(selectedAction))
                leg = (float) Math.sin(time * 3f) * dp(60);
            if (running && "Slip".equals(selectedAction))
                leg = (float) Math.cos(time * 2f) * dp(48);
            if (running && "Run".equals(selectedAction))
                arm = (float) Math.sin(time * 3f) * dp(32);
            if (running && "Walk".equals(selectedAction))
                arm = (float) Math.sin(time) * dp(20);

            // Body and limbs
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(5));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(color);
            canvas.drawLine(x, floor - dp(100), x, floor - dp(52), paint);

            paint.setColor(outfitColor);
            paint.setStrokeWidth(dp(13));
            canvas.drawLine(x, floor - dp(96), x, floor - dp(55), paint);

            paint.setStrokeWidth(dp(5));
            if ("Jacket".equals(outfit)) {
                canvas.drawLine(x, floor - dp(95), x, floor - dp(57), paint);
            }

            if (running && "Punch".equals(selectedAction)) {
                canvas.drawLine(x, floor - dp(86), x + facing * (dp(55) + arm),
                        floor - dp(86), paint);
                canvas.drawLine(x, floor - dp(86), x - dp(22),
                        floor - dp(62), paint);
            } else {
                canvas.drawLine(x, floor - dp(86), x - facing * (dp(23) + arm * 0.3f),
                        floor - dp(67), paint);
                canvas.drawLine(x, floor - dp(86), x + facing * (dp(23) + arm * 0.3f),
                        floor - dp(67), paint);
            }

            canvas.drawLine(x, floor - dp(52), x - facing * (dp(18) + leg * 0.4f),
                    floor, paint);
            canvas.drawLine(x, floor - dp(52), x + facing * (dp(18) + leg * 0.4f),
                    floor, paint);

            // Face
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(skinColor);
            canvas.drawCircle(x, floor - dp(118), dp(18), paint);

            // Hair
            paint.setColor(hairColor);
            if ("Spiky".equals(hair)) {
                for (int i = -2; i <= 2; i++) {
                    canvas.drawLine(x + dp(i * 6), floor - dp(132),
                            x + dp(i * 7), floor - dp(143 + Math.abs(i) * -2), paint);
                }
            } else {
                canvas.drawArc(x - dp(18), floor - dp(140),
                        x + dp(18), floor - dp(105), 180, 180, true, paint);
            }

            // Eyes
            paint.setColor(Color.BLACK);
            float eyeY = floor - dp(123);
            if ("Angry".equals(face)) {
                canvas.drawLine(x - dp(10), eyeY - dp(3), x - dp(3), eyeY, paint);
                canvas.drawLine(x + dp(3), eyeY, x + dp(10), eyeY - dp(3), paint);
            }
            canvas.drawCircle(x - dp(6), eyeY, dp(2), paint);
            canvas.drawCircle(x + dp(6), eyeY, dp(2), paint);

            // Mouth expression
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            if ("Sad".equals(face)) {
                canvas.drawArc(x - dp(7), floor - dp(109),
                        x + dp(7), floor - dp(101), 200, 140, false, paint);
            } else if ("Shocked".equals(face)) {
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(x, floor - dp(106), dp(4), paint);
            } else if ("Angry".equals(face)) {
                canvas.drawLine(x - dp(6), floor - dp(105),
                        x + dp(6), floor - dp(105), paint);
            } else {
                canvas.drawArc(x - dp(7), floor - dp(114),
                        x + dp(7), floor - dp(104), 10, 160, false, paint);
            }
            paint.setStyle(Paint.Style.FILL);
        }
    }
}
