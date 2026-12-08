package com.magickids.aistudio;
import android.app.Activity;
import android.os.Bundle;
import android.os.Environment;
import android.content.ContentValues;
import android.graphics.*;
import android.net.Uri;
import android.provider.MediaStore;
import android.widget.*;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.transformer.*;
import java.io.*;
import java.util.*;
@UnstableApi
public class StickmanActivity extends Activity {
 LinearLayout root; TextView status,choice; String mode="Comedy"; int people=2; int blue=Color.rgb(37,99,235);
 void label(String s,int z){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(Color.DKGRAY);t.setPadding(8,12,8,12);root.addView(t);}
 void btn(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(-1);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue));root.addView(b);b.setOnClickListener(v->r.run());}
 void select(String s){mode=s;choice.setText("प्रकार: "+mode+" | पात्रे: "+people);}
 void stick(Canvas c,float x,float phase,int color,int kind){
  Paint p=new Paint(3);p.setColor(color);p.setStrokeWidth(8);p.setStrokeCap(Paint.Cap.ROUND);
  float y=215+(float)Math.sin(phase*6.28)*9;c.drawCircle(x,y-90,20,p);p.setStyle(Paint.Style.STROKE);
  c.drawLine(x,y-68,x,y-15,p);
  float a=(float)Math.sin(phase*6.28)*35;
  c.drawLine(x,y-55,x-35-a,y-20,p);c.drawLine(x,y-55,x+35+a,y-20,p);
  c.drawLine(x,y-15,x-25-a/2,y+35,p);c.drawLine(x,y-15,x+25+a/2,y+35,p);
 }
 File frame(File d,int i)throws Exception{
  Bitmap b=Bitmap.createBitmap(640,360,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.drawColor(Color.rgb(230,244,255));
  Paint p=new Paint(3);p.setColor(Color.rgb(185,220,180));c.drawRect(0,275,640,360,p);
  p.setColor(Color.DKGRAY);p.setTextSize(24);c.drawText("Magic Kids Stickman - "+mode,18,32,p);
  float q=i/36f;stick(c,people==1?320:220+(float)Math.sin(q*6.28)*30,q,Color.BLUE,0);
  if(people==2)stick(c,420-(float)Math.sin(q*6.28)*30,1-q,Color.RED,0);
  p.setTextSize(22);p.setColor(Color.BLACK);c.drawText(mode.equals("Comedy")?"Funny Friends!":mode.equals("Fighting")?"Action Time!":mode.equals("Parkour")?"Jump and Run!":"Adventure!",220,330,p);
  File f=new File(d,String.format(Locale.US,"f%03d.png",i));try(FileOutputStream o=new FileOutputStream(f)){b.compress(Bitmap.CompressFormat.PNG,100,o);}b.recycle();return f;
 }
 void export(){status.setText("फ्रेम तयार होत आहेत...");new Thread(()->{try{
  File d=new File(getCacheDir(),"stickframes");d.mkdirs();for(File f:d.listFiles())f.delete();
  ArrayList<EditedMediaItem> list=new ArrayList<>();for(int i=0;i<36;i++){MediaItem m=new MediaItem.Builder().setUri(Uri.fromFile(frame(d,i))).setImageDurationMs(100).build();list.add(new EditedMediaItem.Builder(m).setFrameRate(30).build());}
  runOnUiThread(()->status.setText("MP4 तयार होत आहे..."));
  Composition comp=new Composition.Builder(EditedMediaItemSequence.withVideoFrom(list)).build();
  File out=new File(getExternalFilesDir(Environment.DIRECTORY_MOVIES),"Stickman_"+System.currentTimeMillis()+".mp4");
  new Transformer.Builder(this).addListener(new Transformer.Listener(){
   public void onCompleted(Composition c,ExportResult r){try{
    ContentValues v=new ContentValues();v.put(MediaStore.Video.Media.DISPLAY_NAME,out.getName());v.put(MediaStore.Video.Media.MIME_TYPE,"video/mp4");v.put(MediaStore.Video.Media.RELATIVE_PATH,"Movies/Magic Kids AI Studio");
    Uri u=getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,v);if(u==null)throw new Exception("Gallery save failed");
    try(InputStream in=new FileInputStream(out);OutputStream os=getContentResolver().openOutputStream(u)){byte[] z=new byte[8192];int n;while((n=in.read(z))>0)os.write(z,0,n);}
    status.setText("✅ MP4 Gallery > Movies > Magic Kids AI Studio मध्ये सेव्ह झाला!");
   }catch(Exception e){status.setText("Save error: "+e.getMessage());}}
   public void onError(Composition c,ExportResult r,ExportException e){status.setText("Video error: "+e.getMessage());}
  }).build().start(comp,out.getAbsolutePath());
 }catch(Exception e){runOnUiThread(()->status.setText("Error: "+e.getMessage()));}}).start();}
 public void onCreate(Bundle b){super.onCreate(b);ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(20,20,20,20);root.setBackgroundColor(-1);sc.addView(root);setContentView(sc);
 label("🕺 STICKMAN ANIMATION STUDIO",24);label("व्हिडिओचा प्रकार निवडा",18);
 btn("😂 Comedy",()->select("Comedy"));btn("🥊 Fighting / Action",()->select("Fighting"));btn("🤸 Parkour",()->select("Parkour"));btn("🧭 Adventure",()->select("Adventure"));
 btn("👤 एक पात्र",()->{people=1;choice.setText("पात्रे: 1");});btn("👥 दोन पात्रे",()->{people=2;choice.setText("पात्रे: 2");});
 choice=new TextView(this);choice.setText("प्रकार: Comedy | पात्रे: 2");choice.setTextColor(Color.DKGRAY);root.addView(choice);
 label("पहिली आवृत्ती: 3.6 सेकंदांचे साधे animated stickman MP4.",14);btn("▶ Stickman MP4 तयार करा",this::export);
 status=new TextView(this);status.setTextColor(blue);root.addView(status);btn("⬅ Home",this::finish);
 }
}