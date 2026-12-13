package ir.hafeze.memory;
import android.app.*;import android.content.*;import android.graphics.drawable.GradientDrawable;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;
public class Main extends Activity{
 private LinearLayout root;private TextView status,chat;private Orbit orbit;private Chart chart2;private org.vosk.android.SpeechService mic;
 protected void onCreate(Bundle s){
  super.onCreate(s);
  ScrollView sv=new ScrollView(this);sv.setFillViewport(true);sv.setFitsSystemWindows(true);
  sv.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xff064e3b,0xff020a07}));
  root=new LinearLayout(this);root.setOrientation(1);root.setPadding(48,64,48,48);root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);sv.addView(root);setContentView(sv);
  text("حافظه دوم",30);text("👁 من گوشی شما را نگاه می‌کنم و هرچه روی صفحه ببینم فقط داخل همین گوشی ذخیره می‌کنم.",15);
  status=text("",18);status.setGravity(17);
  orbit=new Orbit(this);root.addView(orbit,-1,600);
  text("فعالیت امروز به تفکیک ساعت",16);chart2=new Chart(this);root.addView(chart2,-1,260);
  btn("روشن کردن حافظه",()->new AlertDialog.Builder(this).setTitle("اجازه دسترسی").setMessage("برنامه متن صفحه و لمس‌ها را می‌خواند و ذخیره می‌کند. در صفحه بعد «حافظه دوم» را روشن کنید.").setPositiveButton("موافقم",(d,w)->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))).setNegativeButton("نه",null).show());
  btn("اگر روشن نشد: اجازه تنظیمات محدود",()->startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName()))));
  EditText m=input("چند دقیقه نبینم؟");m.setInputType(2);
  btn("توقف (خالی = تا اطلاع بعدی)",()->{String x=m.getText().toString();Watch.pause(this,x.isEmpty()?-1:Long.parseLong(x.substring(0,Math.min(6,x.length()))));refresh();});
  btn("ادامه",()->{Watch.pause(this,0);refresh();});
  EditText q=input("بپرس: امروز در یوتیوب چی دیدم؟");
  btn("🎙 شروع / پایان ضبط صدا",this::record);
  btn("تحلیل حرکت‌های من",()->chat.setText(Db.get(this).analyze()));
  btn("گزارش کامل امروز",()->chat.setText(Db.get(this).report()));
  btn("راهنمای فعال‌کردن مجوزها",()->new AlertDialog.Builder(this).setTitle("راهنما").setMessage("۱) «روشن کردن حافظه» ← «موافقم»\n۲) در دسترس‌پذیری، «برنامه‌های نصب‌شده» ← «حافظه دوم» ← روشن\n۳) اگر خاکستری بود: «اجازه تنظیمات محدود» ← ⋮ ← Allow restricted settings، سپس دوباره مرحله ۲\n۴) اعلان‌ها را اجازه دهید\n۵) تنظیمات ← برنامه‌ها ← حافظه دوم ← باتری ← بدون محدودیت").setPositiveButton("باشه",null).show());
  btn("بپرس",()->chat.setText(Db.get(this).ask(q.getText().toString())));
  chat=text("مثال: «دیروز چقدر»، «یادت باشه کلید در کشو است»",15);chat.setTextIsSelectable(true);
  btn("پاک کردن کل حافظه",()->new AlertDialog.Builder(this).setMessage("همه چیز پاک شود؟").setPositiveButton("بله",(d,w)->{Db.get(this).getWritableDatabase().delete("m",null,null);Db.get(this).getWritableDatabase().delete("a",null,null);refresh();}).setNegativeButton("نه",null).show());
  if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
 }
 public void onAttachedToWindow(){super.onAttachedToWindow();
  for(int i=0;i<root.getChildCount();i++){View v=root.getChildAt(i);v.setAlpha(0);v.setTranslationY(80);v.animate().alpha(1).translationY(0).setStartDelay(i*70).setDuration(500);}}
 private void stopMic(){if(mic!=null){mic.stop();mic.shutdown();mic=null;chat.setText("ضبط تمام شد.");}}
 protected void onStop(){stopMic();super.onStop();}
 private void record(){
  if(mic!=null){stopMic();return;}
  if(Watch.paused(this)){chat.setText("برنامه متوقف است.");return;}
  if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0){requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},2);return;}
  chat.setText("در حال آماده‌سازی…");
  new Thread(()->{try{
    java.io.File d=new java.io.File(getFilesDir(),"voice");if(!new java.io.File(d,"ok").exists()){copy("voice",d);new java.io.File(d,"ok").createNewFile();}
    org.vosk.Recognizer rec=new org.vosk.Recognizer(new org.vosk.Model(d.getPath()),16000f);
    runOnUiThread(()->{try{
      if(mic!=null||isFinishing()||!hasWindowFocus())return;
      mic=new org.vosk.android.SpeechService(rec,16000f);chat.setText("🔴 در حال ضبط…");
      mic.startListening(new org.vosk.android.RecognitionListener(){
       public void onPartialResult(String s){}
       public void onResult(String s){heard(s);}
       public void onFinalResult(String s){heard(s);}
       public void onError(Exception e){chat.setText("خطای ضبط");}
       public void onTimeout(){}
      });
    }catch(Exception e){chat.setText("خطا: "+e.getMessage());}});
  }catch(Exception e){runOnUiThread(()->chat.setText("خطا: "+e.getMessage()));}}).start();
 }
 private void heard(String json){try{String s=new org.json.JSONObject(json).optString("text");if(s.length()>1){Db.get(this).add("ضبط صدا","صدا",s);chat.setText("🔴 "+s);}}catch(org.json.JSONException e){}}
 private void copy(String from,java.io.File to)throws java.io.IOException{
  String[]l=getAssets().list(from);
  if(l.length>0){to.mkdirs();for(String n:l)copy(from+"/"+n,new java.io.File(to,n));return;}
  try(java.io.InputStream in=getAssets().open(from)){java.nio.file.Files.copy(in,to.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);}
 }
 protected void onResume(){super.onResume();refresh();}
 private void refresh(){
  String on=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
  String st=on==null||!on.contains(getPackageName()+"/")?"⚪ خاموش":Watch.paused(this)?"⏸ متوقف":"🔵 در حال نگاه کردن";
  orbit.on=st.startsWith("🔵");orbit.invalidate();chart2.set(Db.get(this).hours());
  status.setText(st+"\nحجم حافظه: "+getDatabasePath("mem.db").length()/1024+" KB");
 }
 private TextView text(String s,int z){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(0xffecfdf5);t.setPadding(0,16,0,16);root.addView(t);return t;}
 private EditText input(String h){EditText e=new EditText(this);e.setHint(h);e.setTextColor(-1);e.setHintTextColor(0xff86b8a5);root.addView(e);return e;}
 private void btn(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setTextColor(-1);GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xff059669,0xff34d399});g.setCornerRadius(60);b.setBackground(g);LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.topMargin=20;root.addView(b,l);b.setOnClickListener(v->{v.setScaleX(.92f);v.setScaleY(.92f);v.animate().scaleX(1).scaleY(1).setDuration(350).setInterpolator(new android.view.animation.OvershootInterpolator(3));r.run();});}
}
