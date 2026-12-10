package com.magickids.aistudio;

import android.app.Activity;
import android.os.Bundle;
import android.os.Environment;
import android.content.Intent;
import android.content.ContentValues;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Color;
import android.os.Build;
import android.media.MediaScannerConnection;
import java.io.*;
import java.util.*;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.transformer.*;

@UnstableApi
public class CinematicActivity extends Activity {

    private static final int PICK_IMAGES = 301;
    private static final int PICK_VOICE = 302;
    private static final int PICK_MUSIC = 303;

    private final ArrayList<Uri> images = new ArrayList<>();
    private Uri voiceUri, musicUri;
    private LinearLayout root;
    private TextView selected, status;
    private EditText prompt, secondsInput;
    private Button exportButton;
    private boolean exporting = false;
    private final int blue = Color.rgb(37, 99, 235);

    private void addText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(6, 10, 6, 10);
        root.addView(t);
    }

    private Button addButton(String value, Runnable action) {
        Button b = new Button(this);
        b.setText(value);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(blue));
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 7, 0, 7);
        root.addView(b, p);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private EditText addInput(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(Color.DKGRAY);
        e.setHintTextColor(Color.GRAY);
        root.addView(e, new LinearLayout.LayoutParams(-1, -2));
        return e;
    }

    private void updateSelected() {
        selected.setText(
            "🖼 फोटो / Scenes: " + images.size() +
            "\n🎙 Voice: " + (voiceUri == null ? "निवडलेला नाही" : "निवडला") +
            "\n🎵 Music: " + (musicUri == null ? "निवडलेले नाही" : "निवडले"));
    }

    private void pickImages() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("image/*");
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, PICK_IMAGES);
    }

    private void pickAudio(int request) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("audio/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, request);
    }

    private void buildScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 24, 22, 24);
        root.setBackgroundColor(Color.WHITE);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);

        addText("🎬 AI CINEMATIC VIDEO STUDIO", 23, blue);
        addText("Create • Animate • Edit • Export", 15, Color.DKGRAY);

        addText("1. Cinematic Video Brief", 18, blue);
        prompt = addInput(
            "उदा. Miniature wooden house निर्माण होताना दाखवा...");
        prompt.setMinLines(3);
        prompt.setGravity(Gravity.TOP);

        addText("2. फोटो / Cinematic Scenes निवडा", 18, blue);
        addButton("🖼 SELECT IMAGES", this::pickImages);

        addText("3. Voice आणि Background Music", 18, blue);
        addButton("🎙 SELECT VOICE", () -> pickAudio(PICK_VOICE));
        addButton("🎵 SELECT BACKGROUND MUSIC",
            () -> pickAudio(PICK_MUSIC));

        addText("4. प्रत्येक फोटोचा कालावधी (3 ते 15 सेकंद)", 15, Color.DKGRAY);
        secondsInput = addInput("5");
        secondsInput.setText("5");
        secondsInput.setInputType(2);

        selected = new TextView(this);
        selected.setTextColor(Color.DKGRAY);
        selected.setTextSize(15);
        selected.setPadding(6, 16, 6, 16);
        root.addView(selected);
        updateSelected();

        exportButton = addButton(
            "▶ CREATE CINEMATIC MP4", this::exportVideo);

        status = new TextView(this);
        status.setTextColor(blue);
        status.setTextSize(15);
        status.setPadding(6, 15, 6, 15);
        root.addView(status);

        addText(
            "टीप: सध्या फोटो, Voice आणि Music वापरून MP4 तयार होतो. " +
            "Prompt आधारित AI Generation आणि Dynamic Camera Effects " +
            "पुढील टप्प्यात जोडले जातील.",
            13, Color.GRAY);

        addButton("⬅ HOME", this::finish);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        buildScreen();
    }

    @Override
    protected void onActivityResult(int req, int result, Intent data) {
        super.onActivityResult(req, result, data);
        if (result != RESULT_OK || data == null) return;

        if (req == PICK_IMAGES) {
            images.clear();
            if (data.getClipData() != null) {
                int count = Math.min(data.getClipData().getItemCount(), 20);
                for (int i = 0; i < count; i++) {
                    Uri u = data.getClipData().getItemAt(i).getUri();
                    images.add(u);
                    try {
                        getContentResolver().takePersistableUriPermission(
                            u, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {}
                }
            } else if (data.getData() != null) {
                Uri u = data.getData();
                images.add(u);
                try {
                    getContentResolver().takePersistableUriPermission(
                        u, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception ignored) {}
            }
        } else if (req == PICK_VOICE) {
            voiceUri = data.getData();
            takePermission(voiceUri);
        } else if (req == PICK_MUSIC) {
            musicUri = data.getData();
            takePermission(musicUri);
        }
        updateSelected();
    }

    private void takePermission(Uri uri) {
        if (uri == null) return;
        try {
            getContentResolver().takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) {}
    }

    private void exportVideo() {
        if (exporting) return;

        if (images.isEmpty()) {
            status.setText("आधी किमान एक फोटो निवडा.");
            return;
        }

        int seconds = 5;
        try {
            seconds = Integer.parseInt(secondsInput.getText().toString());
        } catch (Exception ignored) {}
        seconds = Math.max(3, Math.min(15, seconds));

        exporting = true;
        exportButton.setEnabled(false);
        exportButton.setText("⏳ EXPORTING...");

        try {
            ArrayList<EditedMediaItem> clips = new ArrayList<>();

            for (Uri uri : images) {
                MediaItem item = new MediaItem.Builder()
                    .setUri(uri)
                    .setImageDurationMs(seconds * 1000L)
                    .build();

                clips.add(new EditedMediaItem.Builder(item)
                    .setFrameRate(30)
                    .build());
            }

            EditedMediaItemSequence videoSequence =
                EditedMediaItemSequence.withVideoFrom(clips);

            ArrayList<EditedMediaItemSequence> sequences =
                new ArrayList<>();
            sequences.add(videoSequence);

            if (voiceUri != null) {
                EditedMediaItem voice =
                    new EditedMediaItem.Builder(
                        MediaItem.fromUri(voiceUri)).build();
                sequences.add(
                    EditedMediaItemSequence.withAudioFrom(
                        Collections.singletonList(voice)));
            }

            if (musicUri != null) {
                EditedMediaItem music =
                    new EditedMediaItem.Builder(
                        MediaItem.fromUri(musicUri)).build();
                sequences.add(
                    EditedMediaItemSequence.withAudioFrom(
                        Collections.singletonList(music))
                        .buildUpon().setIsLooping(true).build());
            }

            Composition composition =
                new Composition.Builder(sequences).build();

            File dir = getExternalFilesDir(Environment.DIRECTORY_MOVIES);
            if (dir == null) dir = getCacheDir();
            if (!dir.exists()) dir.mkdirs();

            File output = new File(dir,
                "Cinematic_" + System.currentTimeMillis() + ".mp4");

            status.setText("व्हिडिओ तयार होत आहे. App बंद करू नका.");

            Transformer transformer = new Transformer.Builder(this)
                .addListener(new Transformer.Listener() {
                    @Override
                    public void onCompleted(
                        Composition c, ExportResult r) {
                        try {
                            Uri saved = saveToGallery(output);
                            status.setText(
                                "✅ Cinematic MP4 तयार झाला!\n" +
                                "Movies/Magic Kids AI Studio मध्ये तपासा.");
                            Toast.makeText(
                                CinematicActivity.this,
                                "Video Gallery मध्ये सेव्ह झाला",
                                Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            status.setText(
                                "Export झाला; Gallery Save Error: " +
                                e.getMessage() +
                                "\nफाईल: " + output.getAbsolutePath());
                        }
                        resetExport();
                    }

                    @Override
                    public void onError(
                        Composition c, ExportResult r, ExportException e) {
                        status.setText("Export Error: " + e.getMessage());
                        resetExport();
                    }
                }).build();

            transformer.start(composition, output.getAbsolutePath());

        } catch (Exception e) {
            status.setText("Error: " + e.getMessage());
            resetExport();
        }
    }

    private void resetExport() {
        exporting = false;
        runOnUiThread(() -> {
            exportButton.setEnabled(true);
            exportButton.setText("▶ CREATE CINEMATIC MP4");
        });
    }

    private Uri saveToGallery(File source) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Video.Media.DISPLAY_NAME, source.getName());
            values.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
            values.put(MediaStore.Video.Media.RELATIVE_PATH,
                Environment.DIRECTORY_MOVIES + "/Magic Kids AI Studio");
            values.put(MediaStore.Video.Media.IS_PENDING, 1);

            Uri uri = getContentResolver().insert(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IOException("Gallery insert failed");

            try (InputStream in = new FileInputStream(source);
                 OutputStream out = getContentResolver().openOutputStream(uri)) {
                byte[] buffer = new byte[8192];
                int n;
                while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            }

            ContentValues done = new ContentValues();
            done.put(MediaStore.Video.Media.IS_PENDING, 0);
            getContentResolver().update(uri, done, null, null);
            return uri;
        }

        File folder = new File(
            Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_MOVIES),
            "Magic Kids AI Studio");
        if (!folder.exists()) folder.mkdirs();

        File dest = new File(folder, source.getName());
        try (InputStream in = new FileInputStream(source);
             OutputStream out = new FileOutputStream(dest)) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
        }

        MediaScannerConnection.scanFile(this,
            new String[]{dest.getAbsolutePath()},
            new String[]{"video/mp4"}, null);
        return Uri.fromFile(dest);
    }
}
