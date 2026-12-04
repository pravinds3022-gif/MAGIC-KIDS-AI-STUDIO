package com.magickids.aistudio;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.view.View;

public class MainActivity extends Activity {

    LinearLayout layout;

    void addButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(37,99,235)));
        layout.addView(b);

        b.setOnClickListener(v -> {
            if (text.contains("AI Story")) {
                openStoryMaker();
            } else {
                Toast.makeText(this, "हे Feature लवकरच सुरू होईल!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void openStoryMaker() {
        layout.removeAllViews();

        TextView title = new TextView(this);
        title.setText("✨ AI STORY MAKER");
        title.setTextSize(24);
        title.setTextColor(Color.rgb(37,99,235));
        layout.addView(title);

        EditText topic = new EditText(this);
        topic.setHint("कथेचा विषय लिहा");
        layout.addView(topic);

        Button create = new Button(this);
        create.setText("Create Story");
        layout.addView(create);

        TextView result = new TextView(this);
        result.setTextSize(18);
        result.setTextColor(Color.BLACK);
        layout.addView(result);

        create.setOnClickListener(v -> {
            String subject = topic.getText().toString().trim();
            if (subject.isEmpty()) subject = "मैत्री";

            result.setText("🌟 " + subject + " वर नवीन बालकथा तयार करण्यासाठी AI सेवा जोडणे बाकी आहे.");
        });

        Button back = new Button(this);
        back.setText("⬅ Home");
        layout.addView(back);
        back.setOnClickListener(v -> showHome());
    }

    void showHome() {
        layout.removeAllViews();

        TextView title = new TextView(this);
        title.setText("MAGIC KIDS AI STUDIO");
        title.setTextSize(25);
        title.setTextColor(Color.rgb(37,99,235));
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Create Amazing Kids Stories!");
        subtitle.setTextSize(16);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        addButton("✨ AI Story Maker");
        addButton("🎬 Auto Video Maker");
        addButton("🎨 Manual Video Editor");
        addButton("🌍 Language Settings");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(28,28,28,28);
        layout.setBackgroundColor(Color.WHITE);

        showHome();
        setContentView(layout);
    }
}
