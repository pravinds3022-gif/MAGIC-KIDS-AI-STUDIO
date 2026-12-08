package com.magickids.aistudio;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class StickmanActivity extends Activity {
    private LinearLayout root;
    private TextView status;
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
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        android.widget.Toast.makeText(this, "Stickman screen started", android.widget.Toast.LENGTH_LONG).show();
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(Color.WHITE);
        scroll.addView(root);
        setContentView(scroll);

        TextView heading = new TextView(this);
        heading.setText("STICKMAN ANIMATION STUDIO");
        heading.setTextSize(23);
        heading.setTextColor(Color.rgb(37, 99, 235));
        root.addView(heading);

        TextView info = new TextView(this);
        info.setText("Stickman Studio स्क्रीन सुरू झाली आहे.");
        info.setTextSize(17);
        info.setTextColor(Color.DKGRAY);
        root.addView(info);

        addButton("Comedy", () -> { mode = "Comedy"; showChoice(); });
        addButton("Fighting / Action", () -> { mode = "Fighting"; showChoice(); });
        addButton("Parkour", () -> { mode = "Parkour"; showChoice(); });
        addButton("Adventure", () -> { mode = "Adventure"; showChoice(); });
        addButton("एक पात्र", () -> { people = 1; showChoice(); });
        addButton("दोन पात्रे", () -> { people = 2; showChoice(); });

        status = new TextView(this);
        status.setTextSize(18);
        status.setTextColor(Color.DKGRAY);
        root.addView(status);
        showChoice();

        addButton("⬅ Home", this::finish);
    }
}