package ir.hafeze.memory;
import android.accessibilityservice.AccessibilityService;import android.app.*;import android.content.*;
import android.graphics.*;import android.os.*;import android.view.*;import android.view.accessibility.*;import android.widget.*;
public class Watch extends AccessibilityService{
 private final java.util.concurrent.ExecutorService ex=java.util.concurrent.Executors.newSingleThreadExecutor();
 private com.googlecode.tesseract.android.TessBaseAPI tess;private volatile boolean busy;private String pkg="",seen="";
 private boolean skip(String p){return p.isEmpty()||p.equals(getPackageName())||p.equals("com.android.systemui")||p.toLowerCase().matches(".*(bank|wallet|pay|password|authenticator|keyboard|inputmethod).*");}
 private final Runnable shot=new Runnable(){public void run(){h.postDelayed(this,6000);capture();}};
 private void capture(){
  if(Build.VERSION.SDK_INT<30||busy||paused(this)||!getSystemService(PowerManager.class).isInteractive()||getSystemService(KeyguardManager.class).isKeyguardLocked())return;
  AccessibilityNodeInfo r=getRootInActiveWindow();
  final String p=r!=null?String.valueOf(r.getPackageName()):pkg;
  if(skip(p)||(r!=null&&!walk(r,new StringBuilder(),new int[]{0})))return;
  Db.get(this).move(p,0,0);busy=true;
  takeScreenshot(Display.DEFAULT_DISPLAY,ex,new TakeScreenshotCallback(){
   public void onSuccess(ScreenshotResult res){try{
     Bitmap hw=Bitmap.wrapHardwareBuffer(res.getHardwareBuffer(),res.getColorSpace());
     Bitmap full=hw.copy(Bitmap.Config.ARGB_8888,false);res.getHardwareBuffer().close();
     Bitmap small=Bitmap.createScaledBitmap(full,24,48,true);int[]px=new int[24*48];small.getPixels(px,0,24,0,0,24,48);
     String sig=p+java.util.Arrays.hashCode(px);if(sig.equals(seen))return;seen=sig;
     see(p,full);
     if(tess==null)tess=load();
     tess.setImage(clean(full,px));
     String s=tess.getUTF8Text();if(s!=null&&tess.meanConfidence()>=40&&!paused(Watch.this))Db.get(Watch.this).add(p,"تصویر",s);
    }catch(Exception e){android.util.Log.e("hafeze","ocr",e);}finally{busy=false;}}
   public void onFailure(int c){busy=false;}
  });
 }
 private void see(String p,Bitmap b){try{
  StringBuilder s=new StringBuilder();
  String[][]fa={{"Car","ماشین"},{"Food","غذا"},{"Cat","گربه"},{"Dog","سگ"},{"Person","آدم"},{"Flower","گل"},{"Sky","آسمان"},{"Building","ساختمان"},{"Plant","گیاه"},{"Vehicle","وسیله نقلیه"},{"Mountain","کوه"},{"Beach","ساحل"},{"Bird","پرنده"},{"Baby","نوزاد"},{"Smile","لبخند"}};
  for(com.google.mlkit.vision.label.ImageLabel l:com.google.android.gms.tasks.Tasks.await(com.google.mlkit.vision.label.ImageLabeling.getClient(com.google.mlkit.vision.label.defaults.ImageLabelerOptions.DEFAULT_OPTIONS).process(com.google.mlkit.vision.common.InputImage.fromBitmap(b,0)))){
   if(l.getConfidence()<.7f)continue;s.append(l.getText()).append(' ');for(String[]f:fa)if(f[0].equals(l.getText()))s.append(f[1]).append(' ');}
  if(s.length()>0)Db.get(this).add(p,"شیء","در تصویر: "+s);
 }catch(Exception e){android.util.Log.e("hafeze","label",e);}}
 private Bitmap clean(Bitmap f,int[]px){
  long sum=0;for(int c:px)sum+=(Color.red(c)+Color.green(c)+Color.blue(c))/3;
  int wd=Math.min(f.getWidth(),1440);Bitmap src=Bitmap.createScaledBitmap(f,wd,wd*f.getHeight()/f.getWidth(),true);
  Bitmap out=Bitmap.createBitmap(src.getWidth(),src.getHeight(),Bitmap.Config.ARGB_8888);
  ColorMatrix m=new ColorMatrix();m.setSaturation(0);
  if(sum/px.length<110)m.postConcat(new ColorMatrix(new float[]{-1,0,0,0,255, 0,-1,0,0,255, 0,0,-1,0,255, 0,0,0,1,0}));
  Paint p=new Paint(2);p.setColorFilter(new ColorMatrixColorFilter(m));new Canvas(out).drawBitmap(src,0,0,p);return out;
 }
 private com.googlecode.tesseract.android.TessBaseAPI load()throws Exception{
  java.io.File d=new java.io.File(getFilesDir(),"tessdata");d.mkdirs();
  for(String n:new String[]{"fas.traineddata","eng.traineddata"})
   try(java.io.InputStream in=getAssets().open("tessdata/"+n)){java.nio.file.Files.copy(in,new java.io.File(d,n).toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);}
  com.googlecode.tesseract.android.TessBaseAPI t=new com.googlecode.tesseract.android.TessBaseAPI();
  if(!t.init(getFilesDir().getPath(),"fas+eng"))throw new Exception("tess init");
  t.setPageSegMode(com.googlecode.tesseract.android.TessBaseAPI.PageSegMode.PSM_AUTO);
  return t;
 }
 private long last;private LinearLayout box,menu;private Button b;private final Handler h=new Handler(Looper.getMainLooper());
 static long until(Context c){return c.getSharedPreferences("p",0).getLong("u",0);}
 static void pause(Context c,long min){long u=min<0?Long.MAX_VALUE:min==0?0:System.currentTimeMillis()+min*60000;c.getSharedPreferences("p",0).edit().putLong("u",u).apply();}
 static boolean paused(Context c){return System.currentTimeMillis()<until(c);}
 private final Runnable tick=new Runnable(){public void run(){boolean p=paused(Watch.this);b.setText(p?"⏸":"👁");((android.graphics.drawable.GradientDrawable)b.getBackground()).setColor(p?0xaa475569:0xbb10b981);h.postDelayed(this,1000);}};
 protected void onServiceConnected(){
  if(box!=null)return;
  self=this;box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
  b=new Button(this);android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setShape(1);g.setStroke(3,0x88ffffff);b.setBackground(g);b.setTextColor(-1);
  menu=new LinearLayout(this);menu.setOrientation(LinearLayout.VERTICAL);menu.setVisibility(View.GONE);
  item("۱۵ دقیقه نبین",15);item("۱ ساعت نبین",60);item("تا خودم بگم",-1);item("ادامه بده",0);
  int z=(int)(34*getResources().getDisplayMetrics().density);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);b.setPadding(0,0,0,0);b.setTextSize(12);box.addView(b,z,z);box.addView(menu);
  b.setOnClickListener(v->menu.setVisibility(menu.getVisibility()==View.GONE?View.VISIBLE:View.GONE));
  WindowManager.LayoutParams l=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
  l.gravity=Gravity.TOP|Gravity.LEFT;
  final SharedPreferences sp=getSharedPreferences("p",0);l.x=sp.getInt("x",0);l.y=sp.getInt("y",getResources().getDisplayMetrics().heightPixels/3);
  final WindowManager wm=(WindowManager)getSystemService(WINDOW_SERVICE);wm.addView(box,l);
  final int slop=android.view.ViewConfiguration.get(this).getScaledTouchSlop();
  b.setOnTouchListener(new View.OnTouchListener(){float dx,dy;int sx,sy;boolean moved;
   public boolean onTouch(View v,MotionEvent e){
    if(e.getAction()==MotionEvent.ACTION_DOWN){dx=e.getRawX();dy=e.getRawY();sx=l.x;sy=l.y;moved=false;}
    else if(e.getAction()==MotionEvent.ACTION_MOVE){float mx=e.getRawX()-dx,my=e.getRawY()-dy;
     if(moved||Math.hypot(mx,my)>slop){moved=true;l.x=sx+(int)mx;l.y=sy+(int)my;wm.updateViewLayout(box,l);}}
    else if(e.getAction()==MotionEvent.ACTION_UP){if(moved)sp.edit().putInt("x",l.x).putInt("y",l.y).apply();else v.performClick();}
    return true;}});
  h.post(tick);h.post(shot);
  android.animation.ObjectAnimator an=android.animation.ObjectAnimator.ofFloat(b,"alpha",1f,.55f);an.setDuration(1400);an.setRepeatCount(-1);an.setRepeatMode(2);an.start();
  NotificationManager n=getSystemService(NotificationManager.class);n.createNotificationChannel(new NotificationChannel("w","حافظه",NotificationManager.IMPORTANCE_LOW));
  n.notify(1,new Notification.Builder(this,"w").setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("حافظه دوم گوشی شما را نگاه می‌کند").setContentText("برای توقف، دکمه شناور را بزنید").setOngoing(true).setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE)).build());
 }
 private void item(String s,long m){Button x=new Button(this);x.setText(s);x.setAllCaps(false);x.setTextColor(-1);android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setColor(0xee0f2a22);g.setCornerRadius(50);g.setStroke(2,0x55ffffff);x.setBackground(g);x.setOnClickListener(v->{pause(this,m);menu.setVisibility(View.GONE);});menu.addView(x);}
 public void onAccessibilityEvent(AccessibilityEvent e){
  if(paused(this)||e.getPackageName()==null||e.isPassword())return;
  String p=e.getPackageName().toString();if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED&&!p.equals(pkg)){pkg=p;if(!skip(p))Db.get(this).move(p,0,0);}
  if(skip(p))return;
  if(e.getEventType()==AccessibilityEvent.TYPE_VIEW_CLICKED)Db.get(this).move(p,1,0);
  if(e.getEventType()==AccessibilityEvent.TYPE_VIEW_SCROLLED)Db.get(this).move(p,0,1);
  if(e.getEventType()==AccessibilityEvent.TYPE_VIEW_CLICKED){
   AccessibilityNodeInfo s=e.getSource();
   if(s!=null&&!s.isEditable()&&!e.getText().isEmpty())Db.get(this).add(p,"لمس",String.join(" ",e.getText()));return;}
  long now=SystemClock.uptimeMillis();if(now-last<1500)return;last=now;
  AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null||!p.contentEquals(String.valueOf(root.getPackageName())))return;
  StringBuilder s=new StringBuilder();if(walk(root,s,new int[]{0})){Db.get(this).add(p,"صفحه",s.toString());
   for(String id:new String[]{"com.android.chrome:id/url_bar","com.sec.android.app.sbrowser:id/location_bar_edit_text","org.mozilla.firefox:id/mozac_browser_toolbar_url_view"})
    for(AccessibilityNodeInfo u:root.findAccessibilityNodeInfosByViewId(id)){String url=String.valueOf(u.getText());
     if(!u.isFocused()&&url.contains(".")&&!url.contains(" ")&&!url.toLowerCase().matches(".*(bank|pay|shaparak|token|password).*"))
      Db.get(this).add(p,"لینک",(url.startsWith("http")?url:"https://"+url)+" | "+(s.length()>150?s.substring(0,150):s));}}
 }
 private boolean walk(AccessibilityNodeInfo n,StringBuilder s,int[]c){
  if(n==null||++c[0]>1200)return true;
  if(n.isPassword())return false;
  if(n.isVisibleToUser()&&!n.isEditable()){CharSequence t=n.getText()!=null?n.getText():n.getContentDescription();if(t!=null&&t.length()>1&&s.length()<2000)s.append(t).append(" · ");}
  for(int i=0;i<n.getChildCount();i++)if(!walk(n.getChild(i),s,c))return false;
  return true;
 }
 static Watch self;
 private String goal,target;private int tries;private boolean searching,typed;
 void go(String app,String key){h.removeCallbacks(step);target=app;goal=key;tries=0;searching=typed=false;h.postDelayed(step,1500);}
 private final Runnable step=new Runnable(){public void run(){
  if(++tries>10){say("خودکار پیدا نشد. در برنامه جستجو کن: "+goal);return;}
  AccessibilityNodeInfo r=getRootInActiveWindow();
  if(r!=null&&target.contentEquals(String.valueOf(r.getPackageName()))){
   for(AccessibilityNodeInfo n:r.findAccessibilityNodeInfosByText(goal))
    if(!n.isEditable()&&n.isVisibleToUser()&&click(n)){say("🎯 رسیدیم");return;}
   if(!typed){
    AccessibilityNodeInfo box=searching?edit(r):null;
    if(box!=null){Bundle a=new Bundle();a.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,goal);typed=box.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,a);}
    else if(!searching)for(String k:new String[]{"Search","جستجو"}){
     for(AccessibilityNodeInfo n:r.findAccessibilityNodeInfosByText(k))if(!n.isEditable()&&click(n)){searching=true;break;}
     if(searching)break;}
   }
  }
  h.postDelayed(this,1200);
 }};
 private boolean click(AccessibilityNodeInfo n){
  for(int i=0;n!=null&&i<5;i++,n=n.getParent())if(n.isClickable())return n.performAction(AccessibilityNodeInfo.ACTION_CLICK);
  return false;
 }
 private AccessibilityNodeInfo edit(AccessibilityNodeInfo n){
  if(n==null||n.isEditable())return n;
  for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo e=edit(n.getChild(i));if(e!=null)return e;}
  return null;
 }
 private void say(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 public void onInterrupt(){}
 public void onDestroy(){self=null;h.removeCallbacks(tick);h.removeCallbacks(shot);ex.shutdown();if(box!=null)((WindowManager)getSystemService(WINDOW_SERVICE)).removeView(box);getSystemService(NotificationManager.class).cancel(1);super.onDestroy();}
}
