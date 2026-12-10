package com.magickids.aistudio;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends Activity {
    private LinearLayout layout;
    private String language = "मराठी";
    private final int blue = Color.rgb(37, 99, 235);
    private final int dark = Color.rgb(35, 45, 60);

    private void addText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(8, 12, 8, 12);
        layout.addView(t);
    }

    private Button addButton(String value, Runnable action) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 8, 0, 8);
        layout.addView(b, p);
        b.setOnClickListener(v -> {
            try {
                action.run();
            } catch (Exception e) {
                Toast.makeText(this, "Button error: " + e.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
            }
        });
        return b;
    }

    private EditText addInput(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(dark);
        e.setHintTextColor(Color.GRAY);
        layout.addView(e, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return e;
    }

    private void addBack() {
        addButton("⬅ मुख्यपृष्ठ / Home", this::showHome);
    }

    private String makeStory(String topic) {
        if (language.equals("हिंदी")) {
            return "🌟 " + topic + " की प्यारी कहानी\n\nएक छोटे से गाँव में एक बच्चा रहता था। उसे " + topic +
                " बहुत पसंद था। एक दिन उसके दोस्त को मदद की ज़रूरत पड़ी। उसने तुरंत मदद की। दोनों ने मिलकर समस्या हल की।\n\nसीख: मिल-जुलकर काम करने से हर मुश्किल आसान होती है।";
        }
        if (language.equals("English")) {
            return "🌟 A Little Story About " + topic + "\n\nOnce upon a time, a kind child loved " + topic +
                ". One day, a friend needed help. The child helped, and together they solved the problem.\n\nMoral: Helping one another makes us stronger.";
        }
        return "🌟 " + topic + " ची सुंदर बालगोष्ट\n\nएका छोट्याशा गावात एक प्रेमळ मुलगा राहत होता. त्याला " + topic +
            " खूप आवडायचे. एके दिवशी त्याच्या मित्राला मदतीची गरज पडली. त्याने लगेच मदतीचा हात पुढे केला. दोघांनी मिळून अडचण सोडवली.\n\nतात्पर्य: एकमेकांना मदत केली तर प्रत्येक अडचण सोपी होते.";
    }

    private void showHome() {
        layout.removeAllViews();
        addText("MAGIC KIDS AI STUDIO", 26, blue);
        addText("Create Amazing Kids Stories!\nभाषा: " + language, 17, dark);
        addButton("✨ AI Story Maker", this::openStoryMaker);
        addButton("🎬 Auto Video Maker", this::openAutoVideoMaker);
        addButton("🎬 AI Cinematic Video Maker", this::openCinematicStudio);
        addButton("🕺 Stickman Animation Studio", this::openStickmanStudio);
        addButton("🎨 Manual Video Editor", this::openManualEditor);
        addButton("🌍 Language Settings", this::openLanguageSettings);
        addText("पहिली आवृत्ती • मोफत साधने", 13, Color.GRAY);
    }

    private void openStoryMaker() {
        layout.removeAllViews();
        addText("✨ AI STORY MAKER", 24, blue);
        addText("कथेचा विषय / Story topic", 16, dark);
        EditText topic = addInput("उदा. मैत्री, जंगल, प्राणी...");
        TextView result = new TextView(this);
        result.setTextColor(dark);
        result.setTextSize(17);
        result.setPadding(8, 16, 8, 16);
        layout.addView(result);
        addButton("कथा तयार करा / Create Story", () -> {
            String s = topic.getText().toString().trim();
            if (s.isEmpty()) s = language.equals("English") ? "Friendship" :
                (language.equals("हिंदी") ? "दोस्ती" : "मैत्री");
            result.setText(makeStory(s));
        });
        addButton("कथा शेअर करा / Share Story", () -> {
            String value = result.getText().toString();
            if (value.trim().isEmpty()) {
                Toast.makeText(this, "आधी कथा तयार करा", Toast.LENGTH_SHORT).show();
                return;
            }
            shareText(value);
        });
        addBack();
    }

    private void openCinematicStudio() {
        Intent intent = new Intent(MainActivity.this, CinematicActivity.class);
        startActivity(intent);
    }

    private void openAutoVideoMaker() {
        Intent video = new Intent(this, VideoMakerActivity.class);
        video.putExtra("mode", "cartoon");
        startActivity(video);
    }

    private void openStickmanStudio() {
        Toast.makeText(this, "Stickman button clicked", Toast.LENGTH_SHORT).show();
        try {
            Intent intent = new Intent(MainActivity.this, StickmanActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Stickman open error: " + e.toString(), Toast.LENGTH_LONG).show();
        }
    }

    private void openManualEditor() {
        Intent video = new Intent(this, VideoMakerActivity.class);
        video.putExtra("mode", "photo");
        startActivity(video);
    }

    private void openLanguageSettings() {
        layout.removeAllViews();
        addText("🌍 LANGUAGE SETTINGS", 24, blue);
        addText("अ‍ॅपची भाषा निवडा / Choose app language", 16, dark);
        addButton("मराठी", () -> setLanguage("मराठी"));
        addButton("हिंदी", () -> setLanguage("हिंदी"));
        addButton("English", () -> setLanguage("English"));
        addBack();
    }

    private void setLanguage(String value) {
        language = value;
        getSharedPreferences("magic_kids", MODE_PRIVATE).edit().putString("language", value).apply();
        Toast.makeText(this, "भाषा बदलली: " + value, Toast.LENGTH_SHORT).show();
        showHome();
    }

    private void shareText(String value) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, value);
        startActivity(Intent.createChooser(send, "शेअर करा"));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        language = getSharedPreferences("magic_kids", MODE_PRIVATE).getString("language", "मराठी");
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setPadding(24, 32, 24, 32);
        layout.setBackgroundColor(Color.WHITE);
        scroll.addView(layout);
        showHome();
        setContentView(scroll);
    }
}
