package ir.hafeze.memory;
import android.app.*;import android.content.*;import android.graphics.*;import android.graphics.drawable.GradientDrawable;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;
import java.util.*;
public class Main extends Activity{
 private LinearLayout page,inputRow,nav;private ScrollView sv;private int tab;private org.vosk.android.SpeechService mic;
 private final List<String[]>msgs=new ArrayList<>();
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 protected void onCreate(Bundle s){
  super.onCreate(s);
  getWindow().setStatusBarColor(0xff06251c);getWindow().setNavigationBarColor(0xff030b09);
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setLayoutDirection(1);
  root.setBackground(new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{grad(0xff06251c,0xff030b09),glow(0x6610b981,.9f,.1f),glow(0x4406b6d4,0f,.75f)}));
  sv=new ScrollView(this);page=col();page.setPadding(dp(20),dp(24),dp(20),dp(12));sv.addView(page);root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
  inputRow=new LinearLayout(this);inputRow.setPadding(dp(16),0,dp(16),0);
  EditText q=new EditText(this);q.setHint("از حافظه‌ات بپرس…");q.setTextColor(-1);q.setHintTextColor(0xff7fa596);q.setBackground(glass(28));q.setPadding(dp(18),dp(12),dp(18),dp(12));
  inputRow.addView(q,new LinearLayout.LayoutParams(0,-2,1));
  inputRow.addView(pill("🎙",this::record),dp(52),dp(52));
  inputRow.addView(pill("➤",()->{String t=q.getText().toString().trim();if(t.isEmpty())return;q.setText("");msgs.add(new String[]{"me",t});say(Db.get(this).ask(t));}),dp(52),dp(52));
  root.addView(inputRow);
  nav=new LinearLayout(this);nav.setBackground(glass(32));nav.setPadding(dp(6),dp(6),dp(6),dp(6));
  LinearLayout.LayoutParams n=new LinearLayout.LayoutParams(-1,-2);n.setMargins(dp(16),dp(10),dp(16),dp(14));root.addView(nav,n);
  setContentView(root);show(0);shared();
  if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
 }
 private GradientDrawable grad(int a,int b){return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{a,b});}
 private GradientDrawable glow(int c,float x,float y){GradientDrawable g=new GradientDrawable();g.setGradientType(1);g.setGradientCenter(x,y);g.setGradientRadius(dp(260));g.setColors(new int[]{c,0});return g;}
 private GradientDrawable glass(int r){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0x4dffffff,0x14ffffff,0x0affffff,0x26a7f3d0});g.setCornerRadius(dp(r));g.setStroke(dp(1),0x66ffffff);return g;}
 private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 private TextView label(String s,int z,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(color);t.setLineSpacing(0,1.2f);return t;}
 private TextView title(String s){TextView t=label(s,28,-1);t.setTypeface(Typeface.DEFAULT_BOLD);t.setPadding(0,0,0,dp(16));page.addView(t);return t;}
 private LinearLayout card(){LinearLayout c=col();c.setBackground(glass(26));c.setPadding(dp(18),dp(16),dp(18),dp(16));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);page.addView(c,p);return c;}
 private TextView pill(String s,Runnable r){TextView b=label(s,16,-1);b.setGravity(17);b.setBackground(glass(30));b.setPadding(dp(8),dp(12),dp(8),dp(12));
  b.setOnClickListener(v->{v.setScaleX(.9f);v.setScaleY(.9f);v.animate().scaleX(1).scaleY(1).setDuration(250);r.run();});return b;}
 private void row(String s,Runnable r){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);page.addView(pill(s,r),p);}
 private void say(String s){msgs.add(new String[]{"ai",s});show(1);}
 private void show(int i){
  tab=i;page.removeAllViews();inputRow.setVisibility(i==1?0:8);nav.removeAllViews();
  String[]tabs={"خانه","گفتگو","گزارش","تنظیمات"};
  for(int k=0;k<4;k++){final int x=k;TextView t=pill(tabs[k],()->show(x));t.setTextSize(13);if(k==i){GradientDrawable g=grad(0xff34d399,0xff059669);g.setCornerRadius(dp(26));t.setBackground(g);}else t.setBackground(null);nav.addView(t,new LinearLayout.LayoutParams(0,-2,1));}
  if(i==0)home();else if(i==1)chat();else if(i==2)reports();else settings();
  page.setAlpha(0);page.animate().alpha(1).setDuration(250);
 }
 private boolean enabled(){String on=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);return on!=null&&on.contains(getPackageName()+"/");}
 private void home(){
  title("حافظه دوم");boolean on=enabled(),p=Watch.paused(this);
  LinearLayout c=card();Orbit o=new Orbit(this);o.on=on&&!p;c.addView(o,-1,dp(220));
  TextView st=label(!on?"خاموش":p?"متوقف":"در حال به‌خاطرسپردن",18,-1);st.setGravity(17);c.addView(st);
  if(!on)row("روشن کردن",this::enable);
  else if(p)row("ادامه بده",()->{Watch.pause(this,0);show(0);});
  else{LinearLayout r=new LinearLayout(this);int[]m={15,60,-1};String[]n={"۱۵ دقیقه","۱ ساعت","توقف"};
   for(int k=0;k<3;k++){final int v=m[k];LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),0,dp(3),0);r.addView(pill(n[k],()->{Watch.pause(this,v);show(0);}),lp);}page.addView(r);}
 }
 private void chat(){
  if(msgs.isEmpty()){title("چه چیزی یادت رفته؟");
   for(String e:new String[]{"دیروز در تلگرام چی دیدم؟","امروز بیشتر کجا بودم؟","کی بردم؟"})row(e,()->{msgs.add(new String[]{"me",e});say(Db.get(this).ask(e));});}
  for(String[]m:msgs){boolean me=m[0].equals("me");TextView t=label(m[1],15,-1);t.setTextIsSelectable(true);t.setPadding(dp(16),dp(12),dp(16),dp(12));
   GradientDrawable g=me?grad(0xff10b981,0xff047857):glass(22);g.setCornerRadius(dp(22));t.setBackground(g);
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.gravity=me?Gravity.START:Gravity.END;p.bottomMargin=dp(10);if(me)p.setMarginEnd(dp(50));else p.setMarginStart(dp(30));page.addView(t,p);
   for(String line:m[1].split("\n")){
    if(line.startsWith("📁 "))row("📂 باز کردن فایل",()->android.media.MediaScannerConnection.scanFile(this,new String[]{line.substring(3).trim()},null,(path,u)->runOnUiThread(()->open(u))));
    if(line.startsWith("🔗 "))row("▶ باز کردن لینک",()->open(Uri.parse(line.substring(3).trim())));}}
  sv.post(()->sv.fullScroll(130));
 }
 private void open(Uri u){
  try{Intent i=new Intent(Intent.ACTION_VIEW);if("content".equals(u.getScheme()))i.setDataAndType(u,getContentResolver().getType(u));else i.setData(u);
   startActivity(i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));}catch(Exception e){Toast.makeText(this,"برنامه‌ای برای باز کردنش پیدا نشد",1).show();}
 }
 private void shared(){
  String s=getIntent().getStringExtra(Intent.EXTRA_TEXT);if(s==null)return;getIntent().removeExtra(Intent.EXTRA_TEXT);
  int i=s.indexOf("http");Db.get(this).add("اشتراک‌گذاری","لینک",i<0?s:s.substring(i)+" | "+s.substring(0,i));
  Toast.makeText(this,"در حافظه ذخیره شد",0).show();
 }
 private void reports(){
  title("امروز");Chart h=new Chart(this);card().addView(h,-1,dp(110));h.set(Db.get(this).hours());
  List<String[]>l=Db.get(this).summary();int max=1;for(String[]a:l)max=Math.max(max,Integer.parseInt(a[1]));
  for(String[]a:l){LinearLayout c=card();c.addView(label(a[0],17,-1));c.addView(label(a[1]+" دقیقه · "+a[2]+" لمس · "+a[3]+" اسکرول",13,0xff9cc5b4));
   ProgressBar b=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);b.setMax(max);b.setProgress(Integer.parseInt(a[1]));b.setProgressTintList(android.content.res.ColorStateList.valueOf(0xff34d399));c.addView(b,-1,-2);}
  if(l.isEmpty())card().addView(label("هنوز چیزی ثبت نشده.",15,-1));
 }
 private void settings(){
  title("تنظیمات");
  row("روشن کردن دسترسی",this::enable);
  row("رفع قفل Restricted Setting",()->new AlertDialog.Builder(this).setMessage("اول یک بار گزینه‌ی خاکستری را بزن. بعد در صفحه‌ی بعدی: ⋮ ← Allow restricted settings").setPositiveButton("برو",(a,b)->startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())))).show());
  row("دسترسی به فایل‌ها",this::filesAccess);
  row("اسکن فایل‌ها",this::scan);
  row("پاک کردن حافظه",()->new AlertDialog.Builder(this).setMessage("همه‌چیز پاک شود؟").setPositiveButton("پاک کن",(a,b)->{SQLiteDelete();msgs.clear();show(0);}).setNegativeButton("نه",null).show());
  card().addView(label("حجم حافظه: "+getDatabasePath("mem.db").length()/1024+" KB",14,0xff9cc5b4));
 }
 private void SQLiteDelete(){Db.get(this).getWritableDatabase().delete("m",null,null);Db.get(this).getWritableDatabase().delete("a",null,null);Db.get(this).getWritableDatabase().delete("f",null,null);}
 private boolean canFiles(){return Build.VERSION.SDK_INT>=30?Environment.isExternalStorageManager():checkSelfPermission("android.permission.READ_EXTERNAL_STORAGE")==0;}
 private void filesAccess(){
  if(Build.VERSION.SDK_INT>=30)startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,Uri.parse("package:"+getPackageName())));
  else requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE"},3);
 }
 private void scan(){
  if(!canFiles()){filesAccess();return;}
  say("در حال اسکن فایل‌ها… برنامه را باز نگه دار.");
  new Thread(()->{try{copy("tessdata",new java.io.File(getFilesDir(),"tessdata"));int n=Scan.run(this);
    runOnUiThread(()->say(n<0?"اسکن در حال انجام است.":"✅ "+n+" فایل تازه ثبت شد. بپرس: «جزوه ریاضی کجاست؟»"));
   }catch(Exception e){runOnUiThread(()->say("خطا در اسکن: "+e.getMessage()));}}).start();
 }
 private void enable(){new AlertDialog.Builder(this).setMessage("برنامه متن و تصویر صفحه را می‌خواند و فقط در همین گوشی ذخیره می‌کند.").setPositiveButton("موافقم",(a,b)->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))).setNegativeButton("نه",null).show();}
 private void stopMic(){if(mic!=null){mic.stop();mic.shutdown();mic=null;say("ضبط تمام شد.");}}
 protected void onStop(){stopMic();super.onStop();}
 private void record(){
  if(mic!=null){stopMic();return;}
  if(Watch.paused(this)){say("برنامه متوقف است.");return;}
  if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0){requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},2);return;}
  say("در حال آماده‌سازی…");
  new Thread(()->{try{
    java.io.File d=new java.io.File(getFilesDir(),"voice");if(!new java.io.File(d,"ok").exists()){copy("voice",d);new java.io.File(d,"ok").createNewFile();}
    org.vosk.Recognizer rec=new org.vosk.Recognizer(new org.vosk.Model(d.getPath()),16000f);
    runOnUiThread(()->{try{
      if(mic!=null||isFinishing()||!hasWindowFocus())return;
      mic=new org.vosk.android.SpeechService(rec,16000f);say("🔴 در حال ضبط…");
      mic.startListening(new org.vosk.android.RecognitionListener(){
       public void onPartialResult(String s){}
       public void onResult(String s){heard(s);}
       public void onFinalResult(String s){heard(s);}
       public void onError(Exception e){say("خطای ضبط");}
       public void onTimeout(){}
      });
    }catch(Exception e){say("خطا: "+e.getMessage());}});
  }catch(Exception e){runOnUiThread(()->say("خطا: "+e.getMessage()));}}).start();
 }
 private void heard(String json){try{String s=new org.json.JSONObject(json).optString("text");if(s.length()>1){Db.get(this).add("ضبط صدا","صدا",s);say("🔴 "+s);}}catch(org.json.JSONException e){}}
 private void copy(String from,java.io.File to)throws java.io.IOException{
  String[]l=getAssets().list(from);
  if(l.length>0){to.mkdirs();for(String n:l)copy(from+"/"+n,new java.io.File(to,n));return;}
  try(java.io.InputStream in=getAssets().open(from)){java.nio.file.Files.copy(in,to.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);}
 }
 protected void onResume(){super.onResume();show(tab);}
}
