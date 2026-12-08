package com.magickids.aistudio;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.SharedPreferences;

public class MainActivity extends Activity {
    private LinearLayout layout;
    private String language = "मराठी";
    private Uri selectedMedia;

    private int blue = Color.rgb(37, 99, 235);
    private int dark = Color.rgb(35, 45, 60);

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
        b.setClickable(true);
        b.setFocusable(true);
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
                " बहुत पसंद था। एक दिन उसने देखा कि उसके दोस्त को मदद की ज़रूरत है। उसने बिना देर किए मदद की।" +
                " सबने मिलकर समस्या हल की और खुशी से घर लौटे।\n\nसीख: मिल-जुलकर काम करने से हर मुश्किल आसान होती है।";
        }
        if (language.equals("English")) {
            return "🌟 A Little Story About " + topic + "\n\nOnce upon a time, a kind child loved " + topic +
                ". One day, a friend needed help. The child shared what they had and worked together with the friend." +
                " Soon the problem was solved and everyone smiled.\n\nMoral: Helping one another makes us stronger.";
        }
        return "🌟 " + topic + " ची सुंदर बालगोष्ट\n\nएका छोट्याशा गावात एक प्रेमळ मुलगा राहत होता. त्याला " + topic +
            " खूप आवडायचे. एके दिवशी त्याच्या मित्राला मदतीची गरज पडली. त्याने लगेच मदतीचा हात पुढे केला." +
            " दोघांनी मिळून अडचण सोडवली आणि आनंदाने घरी गेले.\n\nतात्पर्य: एकमेकांना मदत केली तर प्रत्येक अडचण सोपी होते.";
    }

    private void showHome() {
        layout.removeAllViews();
        addText("MAGIC KIDS AI STUDIO", 26, blue);
        addText("Create Amazing Kids Stories!\nभाषा: " + language, 17, dark);
        addButton("✨ AI Story Maker", this::openStoryMaker);
        addButton("🎬 Auto Video Maker", this::openAutoVideoMaker);
        addButton("🎨 Manual Video Editor", this::openManualEditor);
        addButton("🌍 Language Settings", this::openLanguageSettings);
        addText("पहिली आवृत्ती • मोफत ऑफलाइन साधने", 13, Color.GRAY);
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
            if (s.isEmpty()) s = language.equals("English") ? "Friendship" : (language.equals("हिंदी") ? "दोस्ती" : "मैत्री");
            result.setText(makeStory(s));
        });
        addButton("कथा शेअर करा / Share Story", () -> {
            String text = result.getText().toString();
            if (text.trim().isEmpty()) {
                Toast.makeText(this, "आधी कथा तयार करा", Toast.LENGTH_SHORT).show();
                return;
            }
            shareText(text);
        });
        addBack();
    }

    private void openAutoVideoMaker() {
        Intent video = new Intent(this, VideoMakerActivity.class);
        video.putExtra("mode", "cartoon");
        startActivity(video);
        return;
        /*
        layout.removeAllViews();
        addText("🎬 AUTO VIDEO MAKER", 24, blue);
        addText("व्हिडिओचा विषय लिहा. अ‍ॅप 5 सीनची स्क्रिप्ट तयार करेल.", 16, dark);
        EditText topic = addInput("उदा. हुशार ससा आणि कासव");
        TextView result = new TextView(this);
        result.setTextColor(dark);
        result.setTextSize(16);
        result.setPadding(8, 16, 8, 16);
        layout.addView(result);
        addButton("सीन तयार करा / Make Scenes", () -> {
            String s = topic.getText().toString().trim();
            if (s.isEmpty()) s = language.equals("English") ? "A Helpful Rabbit" : (language.equals("हिंदी") ? "समझदार खरगोश" : "हुशार ससा");
            String heading = language.equals("English") ? "VIDEO PLAN: " : (language.equals("हिंदी") ? "वीडियो योजना: " : "व्हिडिओ योजना: ");
            String scene = language.equals("English") ? "\nScene" : (language.equals("हिंदी") ? "\nदृश्य" : "\nसीन");
            StringBuilder b = new StringBuilder(heading).append(s);
            for (int i = 1; i <= 5; i++) {
                b.append(scene).append(" ").append(i).append(" (").append(i * 5).append(" sec): ")
                 .append(language.equals("English") ? "Show the story action and character expression." :
                         (language.equals("हिंदी") ? "कहानी की घटना और पात्रों के भाव दिखाएँ।" : "कथेतील प्रसंग आणि पात्रांचे हावभाव दाखवा."));
            }
            b.append("\n\n").append(language.equals("English") ? "Next: create/import visuals in a video editor, add voice and export MP4." :
                (language.equals("हिंदी") ? "अगला कदम: वीडियो एडिटर में चित्र जोड़ें, आवाज़ लगाएँ और MP4 एक्सपोर्ट करें।" :
                "पुढील टप्पा: व्हिडिओ एडिटरमध्ये चित्रे जोडा, आवाज द्या आणि MP4 Export करा."));
            result.setText(b.toString());
        });
        addButton("स्क्रिप्ट शेअर करा / Share Script", () -> {
            if (result.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, "आधी सीन तयार करा", Toast.LENGTH_SHORT).show();
                return;
            }
            shareText(result.getText().toString());
        });
        addBack();
        */
    }

    private void openManualEditor() {
        Intent video = new Intent(this, VideoMakerActivity.class);
        video.putExtra("mode", "photo");
        startActivity(video);
        return;
        /*
        layout.removeAllViews();
        addText("🎨 MANUAL VIDEO EDITOR", 24, blue);
        addText("फोनमधून फोटो किंवा व्हिडिओ निवडा. निवडलेली फाईल दुसऱ्या एडिटरमध्ये शेअर करता येईल.", 16, dark);
        TextView picked = new TextView(this);
        picked.setTextColor(dark);
        picked.setTextSize(15);
        picked.setPadding(8, 16, 8, 16);
        picked.setText("अजून फाईल निवडलेली नाही.");
        layout.addView(picked);
        addButton("📁 फोटो / व्हिडिओ निवडा", () -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, "फोटो किंवा व्हिडिओ निवडा"), 1001);
        });
        addButton("निवडलेली फाईल शेअर करा", () -> {
            if (selectedMedia == null) {
                Toast.makeText(this, "आधी फोटो किंवा व्हिडिओ निवडा", Toast.LENGTH_SHORT).show();
                return;
            }
            String type = getContentResolver().getType(selectedMedia);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType(type == null ? "*/*" : type);
            share.putExtra(Intent.EXTRA_STREAM, selectedMedia);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "एडिटर निवडा"));
        });
        addBack();
        */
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

    private void shareText(String text) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, "शेअर करा"));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK && data != null) {
            selectedMedia = data.getData();
            Toast.makeText(this, "फाईल निवडली", Toast.LENGTH_SHORT).show();
            openManualEditor();
            addText("निवडलेली फाईल: " + selectedMedia.getLastPathSegment(), 14, dark);
        }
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
