package com.magickids.aistudio;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.Bitmap;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Build;
import android.content.ContentValues;
import android.provider.MediaStore;
import android.media.MediaScannerConnection;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.transformer.EditedMediaItem;
import androidx.media3.transformer.EditedMediaItemSequence;
import androidx.media3.transformer.Composition;
import androidx.media3.transformer.ExportResult;
import androidx.media3.transformer.ExportException;
import androidx.media3.transformer.Transformer;

@UnstableApi
public class StickmanActivity extends Activity {
    private LinearLayout root;

    private TextView status;

    private StickmanPreview preview;

    private String mode = "Comedy";
    private String visualMode = "CLASSIC";

    private String action = "Dance";

    private int people = 2;

    private String face = "Happy";

    private String hair = "Short";

    private String outfit = "T-Shirt";

    private int skinColor = Color.rgb(255, 205, 160);

    private int hairColor = Color.BLACK;

    private int outfitColor = Color.BLUE;

    private Button exportButton;

    private TextView exportSeconds;

    private boolean exportInProgress = false;

    private final Handler exportHandler = new Handler(Looper.getMainLooper());

    private ArrayList<EditedMediaItem> exportClips;

    private File exportFramesDir;

    private int exportFrameIndex;

    private int exportFrameCount;

    private int exportDuration;

    private long exportStamp;



    private int dp(float value) {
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

        addLabel("🎨 VISUAL ANIMATION MODE", 20, Color.rgb(37, 99, 235));
        addButton("⚫ Classic Stickman", () -> {
            visualMode = "CLASSIC";
            preview.invalidate();
            status.setText("Classic Stickman Mode निवडला.");
        });
        addButton("🌈 Color Story Animation", () -> {
            visualMode = "COLOR";
            preview.invalidate();
            status.setText("Color Story Mode निवडला.");
        });

        addLabel("Animation प्रकार", 18, Color.BLACK);

        addButton("😂 Comedy", () -> selectMode("Comedy", "Dance"));

        addButton("🥊 Fighting / Action", () -> selectMode("Fighting", "Punch"));

        addButton("🏃 Parkour", () -> selectMode("Parkour", "Run"));

        addButton("🌳 Adventure", () -> selectMode("Adventure", "Walk"));

        addLabel("पात्रांची कृती", 18, Color.BLACK);

        addButton("💃 Dance", () -> { action = "Dance";
 updateSelection();
 });

        addButton("🤣 Laugh", () -> { action = "Laugh";
 updateSelection();
 });

        addButton("🤸 Jump", () -> { action = "Jump";
 updateSelection();
 });

        addButton("🍌 Slip", () -> { action = "Slip";
 updateSelection();
 });

        addButton("👊 Punch", () -> { action = "Punch";
 updateSelection();
 });

        addButton("🦵 Kick", () -> { action = "Kick";
 updateSelection();
 });

        addButton("🏃 Run", () -> { action = "Run";
 updateSelection();
 });

        addButton("🚶 Walk", () -> { action = "Walk";
 updateSelection();
 });

        addLabel("पात्रांची संख्या", 18, Color.BLACK);

        addButton("👤 एक पात्र", () -> { people = 1;
 updateSelection();
 });

        addButton("👥 दोन पात्रे", () -> { people = 2;
 updateSelection();
 });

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

        addLabel("🎥 MP4 VIDEO EXPORT", 20, Color.rgb(37, 99, 235));

        exportSeconds = new TextView(this);

        exportSeconds.setText("व्हिडिओ लांबी: 5 सेकंद");

        exportSeconds.setTextSize(16);

        root.addView(exportSeconds);

        addButton("5 सेकंदांचा MP4 तयार करा", () -> exportAnimation(5));

        addButton("10 सेकंदांचा MP4 तयार करा", () -> exportAnimation(10));

        addButton("15 सेकंदांचा MP4 तयार करा", () -> exportAnimation(15));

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


    private void exportAnimation(int seconds) {
        if (exportInProgress) {
            Toast.makeText(this, "Export आधीच सुरू आहे.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (preview == null || preview.getWidth() <= 0 || preview.getHeight() <= 0) {
            status.setText("Preview तयार नाही. पुन्हा प्रयत्न करा.");
            return;
        }

        exportInProgress = true;
        preview.stopAnimation();

        exportDuration = seconds;
        exportFrameIndex = 0;
        exportFrameCount = seconds * 30;
        exportStamp = System.currentTimeMillis();
        exportClips = new ArrayList<>();

        exportFramesDir = new File(getCacheDir(), "stickman_" + exportStamp);

        if (!exportFramesDir.mkdirs()) {
            if (!exportFramesDir.exists()) {
                exportInProgress = false;
                status.setText("Frames folder तयार करता आला नाही.");
                return;
            }
        }

        exportSeconds.setText("व्हिडिओ लांबी: " + seconds + " सेकंद");
        status.setText("Frames तयार होत आहेत... 0%");
        exportNextFrame();
    }

    private void exportNextFrame() {
        if (!exportInProgress) return;

        try {
            int width = preview.getWidth();
            int height = preview.getHeight();

            Bitmap bitmap = Bitmap.createBitmap(
                    width, height, Bitmap.Config.ARGB_8888);

            Canvas canvas = new Canvas(bitmap);

            long timeMs = exportFrameIndex * 1000L / 30L;
            preview.renderExportFrame(canvas, width, height, timeMs);

            File frameFile = new File(
                    exportFramesDir,
                    String.format(Locale.US, "frame_%04d.png", exportFrameIndex));

            try (FileOutputStream out = new FileOutputStream(frameFile)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                out.flush();
            }

            bitmap.recycle();

            MediaItem item = new MediaItem.Builder()
                    .setUri(Uri.fromFile(frameFile))
                    .setImageDurationMs(33)
                    .build();

            exportClips.add(
                    new EditedMediaItem.Builder(item)
                            .setFrameRate(30)
                            .build());

            exportFrameIndex++;

            int percent = exportFrameIndex * 100 / exportFrameCount;
            status.setText("Frames तयार होत आहेत... " + percent + "%");

            if (exportFrameIndex >= exportFrameCount) {
                startStickmanMp4Export();
            } else {
                exportHandler.postDelayed(this::exportNextFrame, 5);
            }

        } catch (Exception e) {
            exportInProgress = false;
            exportHandler.removeCallbacksAndMessages(null);
            status.setText("Frame तयार करताना त्रुटी: " + e.getMessage());
        }
    }


    private void startStickmanMp4Export() {
        try {
            status.setText("MP4 व्हिडिओ तयार होत आहे... कृपया थांबा.");

            EditedMediaItemSequence videoSequence =
                    EditedMediaItemSequence.withVideoFrom(exportClips);

            ArrayList<EditedMediaItemSequence> sequences = new ArrayList<>();
            sequences.add(videoSequence);

            Composition composition =
                    new Composition.Builder(sequences).build();

            File dir = getExternalFilesDir(Environment.DIRECTORY_MOVIES);
            if (dir == null) dir = getCacheDir();
            if (!dir.exists()) dir.mkdirs();

            File output = new File(
                    dir, "MagicKids_Stickman_" + exportStamp + ".mp4");

            Transformer transformer = new Transformer.Builder(this)
                    .addListener(new Transformer.Listener() {
                        @Override
                        public void onCompleted(Composition c, ExportResult result) {
                            try {
                                Uri saved = saveStickmanToGallery(output);

                                finishStickmanExport(
                                        true,
                                        "✅ Stickman MP4 Gallery मध्ये सेव्ह झाला!",
                                        saved);
                            } catch (Exception e) {
                                finishStickmanExport(
                                        false,
                                        "Gallery Save त्रुटी: " + e.getMessage(),
                                        null);
                            }
                        }

                        @Override
                        public void onError(
                                Composition c,
                                ExportResult result,
                                ExportException e) {

                            finishStickmanExport(
                                    false,
                                    "MP4 Export त्रुटी: " + e.getMessage(),
                                    null);
                        }
                    })
                    .build();

            transformer.start(composition, output.getAbsolutePath());

        } catch (Exception e) {
            finishStickmanExport(
                    false, "Export त्रुटी: " + e.getMessage(), null);
        }
    }

    private Uri saveStickmanToGallery(File source) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Video.Media.DISPLAY_NAME, source.getName());
            values.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
            values.put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_MOVIES + "/Magic Kids AI Studio");
            values.put(MediaStore.Video.Media.IS_PENDING, 1);

            Uri uri = getContentResolver().insert(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);

            if (uri == null) throw new IOException("MediaStore insert failed");

            try (InputStream in = new FileInputStream(source);
                 OutputStream out = getContentResolver().openOutputStream(uri)) {

                if (out == null) throw new IOException("Gallery output stream failed");

                byte[] buffer = new byte[8192];
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
            }

            ContentValues done = new ContentValues();
            done.put(MediaStore.Video.Media.IS_PENDING, 0);
            getContentResolver().update(uri, done, null, null);

            return uri;

        } else {
            File publicDir = new File(
                    Environment.getExternalStoragePublicDirectory(
                            Environment.DIRECTORY_MOVIES),
                    "Magic Kids AI Studio");

            if (!publicDir.exists()) publicDir.mkdirs();

            File destination = new File(publicDir, source.getName());

            try (InputStream in = new FileInputStream(source);
                 OutputStream out = new FileOutputStream(destination)) {

                byte[] buffer = new byte[8192];
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
            }

            MediaScannerConnection.scanFile(
                    this,
                    new String[]{destination.getAbsolutePath()},
                    new String[]{"video/mp4"},
                    null);

            return Uri.fromFile(destination);
        }
    }

    private void finishStickmanExport(
            boolean success, String message, Uri savedUri) {

        exportHandler.removeCallbacksAndMessages(null);
        exportInProgress = false;

        if (exportFramesDir != null && exportFramesDir.exists()) {
            File[] files = exportFramesDir.listFiles();
            if (files != null) {
                for (File file : files) file.delete();
            }
            exportFramesDir.delete();
        }

        if (exportClips != null) exportClips.clear();

        if (status != null) status.setText(message);

        Toast.makeText(
                this,
                success ? "MP4 Gallery मध्ये सेव्ह झाला" : message,
                Toast.LENGTH_LONG).show();
    }

    private class StickmanPreview extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private boolean running = false;

        private long startTime = 0L;

        private long exportTimeMs = -1L;

        private boolean exportRendering = false;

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

            drawBackground(canvas, width, height);

            float time = exportTimeMs >= 0
                    ? exportTimeMs / 180f
                    : (running ? (System.currentTimeMillis() - startTime) / 180f : 0f);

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

            } else if (!exportRendering) {
                postInvalidateDelayed(33);

            }
        }

        void renderExportFrame(Canvas canvas, int width, int height, long timeMs) {
            exportRendering = true;

            exportTimeMs = timeMs;

            boolean oldRunning = running;

            running = true;

            try {
                drawExportScene(canvas, width, height);

            } finally {
                running = oldRunning;

                exportTimeMs = -1L;

                exportRendering = false;

            }
        }

        private void drawExportScene(Canvas canvas, int width, int height) {
            float time = exportTimeMs / 180f;

            float floor = height - dp(28);

            paint.setStyle(Paint.Style.FILL);

            drawBackground(canvas, width, height);

            float bounce = 0f;

            if ("Jump".equals(selectedAction))
                bounce = Math.abs((float) Math.sin(time)) * dp(55);

            else if ("Dance".equals(selectedAction))
                bounce = Math.abs((float) Math.sin(time * 2f)) * dp(18);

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

        }

        private void drawBackground(Canvas canvas, float width, float height) {
            paint.setStyle(Paint.Style.FILL);

            if ("COLOR".equals(visualMode)) {
                paint.setColor(Color.rgb(135, 206, 250));
                canvas.drawRoundRect(
                        new RectF(0, 0, width, height),
                        dp(14), dp(14), paint);

                paint.setColor(Color.rgb(65, 160, 75));
                canvas.drawRect(0, height - dp(28), width, height, paint);

                paint.setColor(Color.YELLOW);
                canvas.drawCircle(width - dp(38), dp(42), dp(20), paint);
            } else {
                paint.setColor(Color.WHITE);
                canvas.drawRoundRect(
                        new RectF(0, 0, width, height),
                        dp(14), dp(14), paint);

                paint.setColor(Color.BLACK);
                canvas.drawRect(0, height - dp(28), width, height, paint);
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

            // Cartoon Face
            paint.setStyle(Paint.Style.FILL);
            paint.setStrokeWidth(dp(2));

            // Face outline and skin
            paint.setColor(Color.rgb(65, 45, 35));
            canvas.drawCircle(x, floor - dp(118), dp(20), paint);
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

            // Cartoon eyes
            float eyeY = floor - dp(123);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x - dp(6), eyeY, dp(4), paint);
            canvas.drawCircle(x + dp(6), eyeY, dp(4), paint);

            paint.setColor(Color.rgb(35, 25, 20));
            canvas.drawCircle(x - dp(6), eyeY, dp(2), paint);
            canvas.drawCircle(x + dp(6), eyeY, dp(2), paint);

            // Eyebrows
            paint.setColor(Color.rgb(45, 30, 25));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2.5f));

            if ("Angry".equals(face)) {
                canvas.drawLine(x - dp(11), floor - dp(132),
                        x - dp(3), floor - dp(128), paint);
                canvas.drawLine(x + dp(3), floor - dp(128),
                        x + dp(11), floor - dp(132), paint);
            } else if ("Sad".equals(face)) {
                canvas.drawLine(x - dp(11), floor - dp(130),
                        x - dp(4), floor - dp(128), paint);
                canvas.drawLine(x + dp(4), floor - dp(128),
                        x + dp(11), floor - dp(130), paint);
            } else {
                canvas.drawLine(x - dp(10), floor - dp(132),
                        x - dp(3), floor - dp(132), paint);
                canvas.drawLine(x + dp(3), floor - dp(132),
                        x + dp(10), floor - dp(132), paint);
            }

            // Nose
            paint.setStrokeWidth(dp(1.5f));
            canvas.drawLine(x, floor - dp(119),
                    x - dp(1), floor - dp(114), paint);

            // Cute pink cheeks
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(245, 145, 145));
            canvas.drawCircle(x - dp(12), floor - dp(113), dp(2), paint);
            canvas.drawCircle(x + dp(12), floor - dp(113), dp(2), paint);

            // Expressions
            paint.setColor(Color.rgb(75, 25, 25));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2.5f));

            if ("Sad".equals(face)) {
                canvas.drawArc(x - dp(7), floor - dp(108),
                        x + dp(7), floor - dp(100), 200, 140, false, paint);
            } else if ("Shocked".equals(face)) {
                paint.setStyle(Paint.Style.FILL);
                canvas.drawOval(new RectF(x - dp(4), floor - dp(110),
                        x + dp(4), floor - dp(101)), paint);
            } else if ("Angry".equals(face)) {
                canvas.drawLine(x - dp(6), floor - dp(105),
                        x + dp(6), floor - dp(105), paint);
            } else {
                canvas.drawArc(x - dp(8), floor - dp(115),
                        x + dp(8), floor - dp(102), 15, 150, false, paint);
            }

            paint.setStyle(Paint.Style.FILL);

        }
    }
}
