package com.magickids.aistudio;

import android.app.Activity;
import android.os.Bundle;
import android.os.Environment;
import android.content.Intent;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Color;
import android.os.Build;
import android.media.MediaScannerConnection;
import java.io.*;
import java.util.*;
import androidx.annotation.OptIn;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.transformer.*;

@UnstableApi
public class VideoMakerActivity extends Activity {
    private static final int PICK_IMAGES = 201;
    private static final int PICK_VOICE = 202;
    private static final int PICK_MUSIC = 203;
    private final ArrayList<Uri> images = new ArrayList<>();
    private Uri voiceUri, musicUri;
    private LinearLayout root;
    private TextView status, selected;
    private EditText secondsInput;
    private Button exportButton;
    private boolean isExporting = false;
    private String mode = "photo";
    private int blue = Color.rgb(37, 99, 235);

    private void text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(Color.rgb(35,45,60));
        t.setPadding(6,10,6,10); root.addView(t);
    }
    private Button button(String s, Runnable r) {
        Button b = new Button(this); b.setText(s); b.setAllCaps(false);
        b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,6,0,6);
        root.addView(b,p); b.setOnClickListener(v -> r.run());
        return b;
    }
    private void updateSelected() {
        selected.setText("निवडलेले फोटो: " + images.size() +
            "\nVoice: " + (voiceUri == null ? "नाही" : "निवडले") +
            "\nMusic: " + (musicUri == null ? "नाही" : "निवडले"));
    }
    private void pickImages() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("image/*"); i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, PICK_IMAGES);
    }
    private void pickAudio(int request) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("audio/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, request);
    }
    private void buildUi() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22,24,22,24); root.setBackgroundColor(Color.WHITE);
        ScrollView scroll = new ScrollView(this); scroll.addView(root); setContentView(scroll);
        text(mode.equals("cartoon") ? "🎬 3D CARTOON STORY VIDEO MAKER" : "🎞 PHOTO VIDEO MAKER", 23);
        text("फोटो/सीन निवडा, आवाज किंवा संगीत जोडा आणि फोनवर MP4 तयार करा.", 16);
        if (mode.equals("cartoon")) {
            text("3D Cartoon सीन तयार करण्यासाठी AI चित्रनिर्मिती अ‍ॅपमधून प्रत्येक सीनची चित्रे तयार करून येथे निवडा. या आवृत्तीत चित्रे स्वतः AI ने तयार होत नाहीत.", 14);
        }
        button("🖼 अनेक फोटो / Cartoon Scenes निवडा", this::pickImages);
        button("🎙 Voice narration निवडा", () -> pickAudio(PICK_VOICE));
        button("🎵 Background music निवडा", () -> pickAudio(PICK_MUSIC));
        text("प्रत्येक फोटो किती सेकंद दाखवायचा? (3 ते 15)", 15);
        secondsInput = new EditText(this); secondsInput.setSingleLine(true);
        secondsInput.setInputType(2); secondsInput.setText("5"); root.addView(secondsInput);
        selected = new TextView(this); selected.setTextColor(Color.DKGRAY); selected.setPadding(4,12,4,12); root.addView(selected);
        updateSelected();
        exportButton = button("▶ MP4 VIDEO तयार करा", this::exportVideo);
        status = new TextView(this); status.setTextColor(blue); status.setTextSize(16); status.setPadding(4,16,4,16); root.addView(status);
        button("⬅ Home", this::finish);
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        mode = getIntent().getStringExtra("mode");
        if (mode == null) mode = "photo";
        buildUi();
    }
    @Override protected void onActivityResult(int req, int result, Intent data) {
        super.onActivityResult(req,result,data);
        if (result != RESULT_OK || data == null) return;
        if (req == PICK_IMAGES) {
            images.clear();
            if (data.getClipData() != null) {
                int n = Math.min(data.getClipData().getItemCount(), 20);
                for (int x=0; x<n; x++) images.add(data.getClipData().getItemAt(x).getUri());
            } else if (data.getData() != null) images.add(data.getData());
            for (Uri u : images) try { getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch(Exception ignored) {}
        } else if (req == PICK_VOICE) {
            voiceUri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(
                    voiceUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {}
        } else if (req == PICK_MUSIC) {
            musicUri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(
                    musicUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {}
        }
        updateSelected();
    }

    private void exportVideo() {
        if (isExporting) return;
        if (images.isEmpty()) { status.setText("कृपया आधी किमान एक फोटो निवडा."); return; }
        isExporting = true;
        exportButton.setEnabled(false);
        exportButton.setText("⏳ VIDEO तयार होत आहे...");
        int seconds = 5;
        try { seconds = Integer.parseInt(secondsInput.getText().toString()); } catch(Exception ignored) {}
        seconds = Math.max(3, Math.min(15, seconds));
        try {
            ArrayList<EditedMediaItem> clips = new ArrayList<>();
            for (Uri uri : images) {
                MediaItem item = new MediaItem.Builder().setUri(uri).setImageDurationMs(seconds * 1000L).build();
                clips.add(new EditedMediaItem.Builder(item).setFrameRate(30).build());
            }
            EditedMediaItemSequence videoSequence = EditedMediaItemSequence.withVideoFrom(clips);
            ArrayList<EditedMediaItemSequence> sequences = new ArrayList<>();
            sequences.add(videoSequence);
            if (voiceUri != null) {
                EditedMediaItem voice = new EditedMediaItem.Builder(MediaItem.fromUri(voiceUri)).build();
                sequences.add(EditedMediaItemSequence.withAudioFrom(Collections.singletonList(voice)));
            }
            if (musicUri != null) {
                EditedMediaItem music = new EditedMediaItem.Builder(MediaItem.fromUri(musicUri)).build();
                sequences.add(EditedMediaItemSequence.withAudioFrom(Collections.singletonList(music)).buildUpon().setIsLooping(true).build());
            }
            Composition composition = new Composition.Builder(sequences).build();
            File dir = getExternalFilesDir(Environment.DIRECTORY_MOVIES);
            if (dir == null) dir = getCacheDir();
            if (!dir.exists()) dir.mkdirs();
            File output = new File(dir, "MagicKids_" + System.currentTimeMillis() + ".mp4");
            status.setText("व्हिडिओ तयार होत आहे... कृपया App बंद करू नका.");
            Transformer transformer = new Transformer.Builder(this).addListener(new Transformer.Listener() {
                @Override public void onCompleted(Composition c, ExportResult result) {
                    try {
                        Uri saved = copyToMovies(output);
                        status.setText("✅ MP4 तयार झाला! Movies/Magic Kids AI Studio मध्ये सेव्ह केला.");
                        Toast.makeText(VideoMakerActivity.this, "MP4 तयार झाला आणि Gallery मध्ये सेव्ह केला", Toast.LENGTH_LONG).show();
                        if (saved != null) {
                            Intent view = new Intent(Intent.ACTION_VIEW);
                            view.setDataAndType(saved, "video/mp4");
                            view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            // Keep the export screen open; user can open the saved file from Gallery.
                        }
                    } catch(Exception e) {
                        status.setText("Export झाला; पण Gallery मध्ये सेव्ह करताना अडचण: " + e.getMessage() + "\nफाईल: " + output.getAbsolutePath());
                    }
                    isExporting = false;
                    exportButton.setEnabled(true);
                    exportButton.setText("▶ MP4 VIDEO तयार करा");
                }
                @Override public void onError(Composition c, ExportResult result, ExportException e) {
                    status.setText("व्हिडिओ तयार झाला नाही: " + e.getMessage());
                    Toast.makeText(VideoMakerActivity.this, "Export Error: " + e.getErrorCodeName(), Toast.LENGTH_LONG).show();
                    isExporting = false;
                    exportButton.setEnabled(true);
                    exportButton.setText("▶ MP4 VIDEO तयार करा");
                }
            }).build();
            transformer.start(composition, output.getAbsolutePath());
        } catch(Exception e) {
            status.setText("Error: " + e.getMessage());
            isExporting = false;
            exportButton.setEnabled(true);
            exportButton.setText("▶ MP4 VIDEO तयार करा");
        }
    }

    private Uri copyToMovies(File source) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Video.Media.DISPLAY_NAME, source.getName());
            values.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
            values.put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/Magic Kids AI Studio");
            values.put(MediaStore.Video.Media.IS_PENDING, 1);
            Uri uri = getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IOException("MediaStore insert failed");
            try (InputStream in = new FileInputStream(source); OutputStream out = getContentResolver().openOutputStream(uri)) {
                byte[] buf = new byte[8192]; int len;
                while ((len = in.read(buf)) > 0) out.write(buf,0,len);
            }
            ContentValues done = new ContentValues(); done.put(MediaStore.Video.Media.IS_PENDING, 0);
            getContentResolver().update(uri, done, null, null);
            return uri;
        } else {
            File publicDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "Magic Kids AI Studio");
            if (!publicDir.exists()) publicDir.mkdirs();
            File dest = new File(publicDir, source.getName());
            try (InputStream in = new FileInputStream(source); OutputStream out = new FileOutputStream(dest)) {
                byte[] buf = new byte[8192]; int len; while ((len=in.read(buf))>0) out.write(buf,0,len);
            }
            MediaScannerConnection.scanFile(this, new String[]{dest.getAbsolutePath()}, new String[]{"video/mp4"}, null);
            return Uri.fromFile(dest);
        }
    }
}
