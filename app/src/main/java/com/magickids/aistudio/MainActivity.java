package com.magickids.aistudio;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

public class MainActivity extends Activity {

    LinearLayout layout;

    void addButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(37,99,235)));
        layout.addView(b);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(28,28,28,28);
        layout.setBackgroundColor(Color.WHITE);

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

        setContentView(layout);
    }
}
