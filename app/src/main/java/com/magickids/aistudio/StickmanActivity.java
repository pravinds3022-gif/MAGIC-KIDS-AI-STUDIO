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
    LinearLayout root;
    TextView status;
    StickmanPreview preview;
    String mode = "Comedy";
    String action = "Dance";
    int people = 2;

    int dp(int v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    void addButton(String title, Runnable task) {
        Button b = new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        root.addView(b);

        b.setOnTouchListener((v, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                Toast.makeText(this, "CLICK OK: " + title, Toast.LENGTH_SHORT).show();
                task.run();
            }
            return true;
        });
    }

    void update() {
        preview.setMode(mode);
        preview.setAction(action);
        preview.setPeople(people);
        status.setText("प्रकार: " + mode + " | कृती: " + action +
                " | पात्रे: " + people);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20,20,20,20);
        root.setBackgroundColor(Color.rgb(245,248,255));
        scroll.addView(root);
        setContentView(scroll);

        TextView heading = new TextView(this);
        heading.setText("🎬 STICKMAN ANIMATION STUDIO");
        heading.setTextSize(23);
        heading.setTextColor(Color.BLUE);
        root.addView(heading);

        TextView info = new TextView(this);
        info.setText("तुमचा स्वतःचा Stickman Animation तयार करा!");
        info.setTextSize(16);
        root.addView(info);

        preview = new StickmanPreview();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                -1, dp(280));
        params.setMargins(0,dp(12),0,dp(12));
        root.addView(preview,params);

        status = new TextView(this);
        status.setTextSize(16);
        root.addView(status);

        addButton("😂 Comedy", () -> { mode="Comedy"; action="Dance"; update(); });
        addButton("🥊 Fighting / Action", () -> { mode="Fighting"; action="Punch"; update(); });
        addButton("🏃 Parkour", () -> { mode="Parkour"; action="Run"; update(); });
        addButton("🌳 Adventure", () -> { mode="Adventure"; action="Walk"; update(); });

        addButton("💃 Dance", () -> { action="Dance"; update(); });
        addButton("🤣 Laugh", () -> { action="Laugh"; update(); });
        addButton("🤸 Jump", () -> { action="Jump"; update(); });
        addButton("🍌 Slip", () -> { action="Slip"; update(); });
        addButton("👊 Punch", () -> { action="Punch"; update(); });
        addButton("🦵 Kick", () -> { action="Kick"; update(); });
        addButton("🏃 Run", () -> { action="Run"; update(); });
        addButton("🚶 Walk", () -> { action="Walk"; update(); });

        addButton("👤 एक पात्र", () -> { people=1; update(); });
        addButton("👥 दोन पात्रे", () -> { people=2; update(); });

        addButton("▶ Animation सुरू करा", () -> {
            preview.startAnimation();
            status.setText("▶ Animation चालू आहे!");
        });

        addButton("⏸ Animation थांबवा", () -> {
            preview.stopAnimation();
            status.setText("Animation थांबवले.");
        });

        addButton("⬅ Home", this::finish);
        update();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if(preview != null) preview.stopAnimation();
    }

    class StickmanPreview extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        boolean running = false;
        long start = 0;
        int count = 2;
        String selectedAction = "Dance";
        String selectedMode = "Comedy";

        StickmanPreview() {
            super(StickmanActivity.this);
        }

        void setMode(String m) {
            selectedMode=m;
            invalidate();
        }

        void setAction(String a) {
            selectedAction=a;
            invalidate();
        }

        void setPeople(int n) {
            count=n;
            invalidate();
        }

        void startAnimation() {
            running=true;
            start=System.currentTimeMillis();
            invalidate();
        }

        void stopAnimation() {
            running=false;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();

            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(225,240,255));
            c.drawRoundRect(new RectF(0,0,w,h),20,20,p);

            p.setColor(Color.rgb(90,170,90));
            c.drawRect(0,h-32,w,h,p);

            float t=running ? (System.currentTimeMillis()-start)/180f : 0;
            float bounce=0;

            if(running && selectedAction.equals("Jump"))
                bounce=Math.abs((float)Math.sin(t))*65;

            if(running && selectedAction.equals("Dance"))
                bounce=Math.abs((float)Math.sin(t*2))*20;

            float x1=w*0.34f;
            float x2=w*0.70f;

            drawStickman(c,x1,h-35-bounce,t,Color.BLUE);

            if(count==2) {
                float b2=selectedAction.equals("Jump") ?
                        Math.abs((float)Math.cos(t))*65 : bounce;
                drawStickman(c,x2,h-35-b2,t+1.5f,Color.RED);
            }

            p.setColor(Color.BLACK);
            p.setTextSize(17);
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText(running ? selectedMode+" - "+selectedAction :
                    "Press Animation Start",w/2,25,p);

            if(running) postInvalidateDelayed(40);
        }

        void drawStickman(Canvas c,float x,float floor,float t,int color) {
            float swing=running ? (float)Math.sin(t)*30 : 0;
            float arm=0;
            float leg=swing;

            if(running && selectedAction.equals("Dance"))
                arm=(float)Math.sin(t*2)*40;

            if(running && selectedAction.equals("Laugh"))
                arm=(float)Math.sin(t*4)*35;

            if(running && selectedAction.equals("Punch"))
                arm=(float)Math.sin(t*3)*55;

            if(running && selectedAction.equals("Kick"))
                leg=(float)Math.sin(t*3)*65;

            if(running && selectedAction.equals("Slip"))
                leg=(float)Math.cos(t*2)*55;

            if(running && selectedAction.equals("Run"))
                arm=(float)Math.sin(t*3)*35;

            if(running && selectedAction.equals("Walk"))
                arm=(float)Math.sin(t)*22;

            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(6);
            p.setStrokeCap(Paint.Cap.ROUND);

            c.drawCircle(x,floor-125,19,p);
            c.drawLine(x,floor-105,x,floor-55,p);

            if(running && selectedAction.equals("Punch")) {
                c.drawLine(x,floor-90,x+65+arm,floor-90,p);
                c.drawLine(x,floor-90,x-25,floor-65,p);
            } else {
                c.drawLine(x,floor-90,x-25-arm*.3f,floor-70,p);
                c.drawLine(x,floor-90,x+25+arm*.3f,floor-70,p);
            }

            c.drawLine(x,floor-55,x-20-leg*.4f,floor,p);
            c.drawLine(x,floor-55,x+20+leg*.4f,floor,p);

            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.WHITE);
            c.drawCircle(x-6,floor-130,3,p);
            c.drawCircle(x+6,floor-130,3,p);

            p.setColor(Color.BLACK);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2);
            c.drawArc(x-7,floor-120,x+7,floor-110,10,160,false,p);
            p.setStyle(Paint.Style.FILL);
        }
    }
}
