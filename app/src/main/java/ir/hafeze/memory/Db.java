package ir.hafeze.memory;
import android.content.*;import android.database.Cursor;import android.database.sqlite.*;
import java.text.SimpleDateFormat;import java.util.*;
class Db extends SQLiteOpenHelper{
 private static Db i;static synchronized Db get(Context c){if(i==null)i=new Db(c.getApplicationContext());return i;}
 private Db(Context c){super(c,"mem.db",null,5);pm=c.getPackageManager();}
 private final android.content.pm.PackageManager pm;
 String app(String p){if(p==null||p.contains(" ")||!p.contains("."))return p;try{return pm.getApplicationLabel(pm.getApplicationInfo(p,0)).toString();}catch(Exception e){return p.substring(p.lastIndexOf('.')+1);}}
 static String snip(String t,List<String>keys){
  StringBuilder r=new StringBuilder();int n=0;
  for(String part:t.split(" · |\n")){
   boolean hit=keys.isEmpty();for(String k:keys)if(part.toLowerCase().contains(k.replace("%","")))hit=true;
   if(!hit||part.trim().length()<3)continue;
   r.append(n>0?"، ":"").append(part.trim());if(++n==2)break;}
  String s=r.length()>0?r.toString():t;return s.length()>90?s.substring(0,90)+"…":s;
 }
 static String when(long t){
  String d=day(t),h=new SimpleDateFormat("HH:mm",Locale.US).format(new Date(t));
  if(d.equals(day(System.currentTimeMillis())))return "امروز "+h;
  if(d.equals(day(System.currentTimeMillis()-86400000L)))return "دیروز "+h;
  return new android.icu.text.SimpleDateFormat("d MMMM yyyy، HH:mm",new android.icu.util.ULocale("fa_IR@calendar=persian")).format(new Date(t));
 }
 List<String[]> summary(){
  List<String[]>l=new ArrayList<>();String from=""+range("امروز",1)[0]/60000;
  try(Cursor c=getReadableDatabase().rawQuery("SELECT app,COUNT(*),SUM(tap),SUM(sc) FROM a WHERE min>=? GROUP BY app ORDER BY 2 DESC LIMIT 8",new String[]{from})){
   while(c.moveToNext())l.add(new String[]{app(c.getString(0)),c.getString(1),c.getString(2),c.getString(3)});}
  return l;
 }
 public void onCreate(SQLiteDatabase d){moves(d);d.execSQL("CREATE TABLE m(day TEXT,t INTEGER,app TEXT,kind TEXT,txt TEXT,n INTEGER DEFAULT 1,UNIQUE(day,app,kind,txt))");d.execSQL("CREATE INDEX mt ON m(t)");}
 public void onUpgrade(SQLiteDatabase d,int a,int b){d.execSQL("DROP TABLE IF EXISTS f");moves(d);}
 private void moves(SQLiteDatabase d){d.execSQL("CREATE TABLE IF NOT EXISTS f(path TEXT PRIMARY KEY,name TEXT,txt TEXT,mod INTEGER)");d.execSQL("CREATE TABLE IF NOT EXISTS a(min INTEGER,app TEXT,tap INTEGER DEFAULT 0,sc INTEGER DEFAULT 0,PRIMARY KEY(min,app))");}
 void move(String app,int tap,int sc){
  long m=System.currentTimeMillis()/60000;SQLiteDatabase d=getWritableDatabase();
  d.execSQL("INSERT OR IGNORE INTO a(min,app) VALUES(?,?)",new Object[]{m,app});
  d.execSQL("UPDATE a SET tap=tap+?,sc=sc+? WHERE min=? AND app=?",new Object[]{tap,sc,m,app});
 }
 int[] hours(){
  int[]h=new int[24];java.util.Calendar k=java.util.Calendar.getInstance();long today=range("امروز",1)[0];
  try(Cursor c=getReadableDatabase().rawQuery("SELECT min FROM a WHERE min>=? GROUP BY min",new String[]{""+today/60000})){
   while(c.moveToNext()){k.setTimeInMillis(c.getLong(0)*60000);h[k.get(11)]++;}}
  return h;
 }
 String analyze(){
  StringBuilder r=new StringBuilder("تحلیل حرکت‌های امروز\n\n");int[]h=hours();int best=0;for(int i=1;i<24;i++)if(h[i]>h[best])best=i;
  if(h[best]>0)r.append("پرکارترین ساعت: ").append(best).append(" تا ").append(best+1).append("\n\n");
  try(Cursor c=getReadableDatabase().rawQuery("SELECT app,COUNT(*),SUM(tap),SUM(sc) FROM a WHERE min>=? GROUP BY app ORDER BY 2 DESC",new String[]{""+range("امروز",1)[0]/60000})){
   while(c.moveToNext())r.append("▪ ").append(c.getString(0)).append("\nحدود ").append(c.getInt(1)).append(" دقیقه | لمس ").append(c.getInt(2)).append(" | اسکرول ").append(c.getInt(3)).append("\n\n");}
  return r.toString();
 }
 static String norm(String s){return s.replace('ي','ی').replace('ك','ک').replace('\u200c',' ').trim();}
 static String day(long t){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date(t));}
 void add(String app,String kind,String s){
  s=norm(s).replaceAll("([0-9۰-۹][ -]?){12,19}","[عدد حذف شد] ");if(s.length()<2)return;if(s.length()>2000)s=s.substring(0,2000);
  long t=System.currentTimeMillis();SQLiteDatabase d=getWritableDatabase();
  ContentValues v=new ContentValues();v.put("day",day(t));v.put("t",t);v.put("app",app);v.put("kind",kind);v.put("txt",s);
  if(d.insertWithOnConflict("m",null,v,SQLiteDatabase.CONFLICT_IGNORE)<0)
   d.execSQL("UPDATE m SET t=?,n=n+1 WHERE day=? AND app=? AND kind=? AND txt=?",new Object[]{t,day(t),app,kind,s});
 }
 String report(){
  StringBuilder r=new StringBuilder("گزارش امروز\n\n");String[]a={day(System.currentTimeMillis())};
  java.text.SimpleDateFormat f=new SimpleDateFormat("HH:mm",Locale.US);
  try(Cursor c=getReadableDatabase().rawQuery("SELECT app,COUNT(*),SUM(kind='لمس'),MIN(t),MAX(t) FROM m WHERE day=? GROUP BY app ORDER BY 2 DESC",a)){
   while(c.moveToNext()){
    r.append("▪ ").append(c.getString(0)).append("\nمورد: ").append(c.getInt(1)).append(" | لمس: ").append(c.getInt(2)).append("\nاز ").append(f.format(new Date(c.getLong(3)))).append(" تا ").append(f.format(new Date(c.getLong(4)))).append("\n");
    try(Cursor d=getReadableDatabase().rawQuery("SELECT txt,t FROM m WHERE day=? AND app=? ORDER BY t DESC LIMIT 5",new String[]{a[0],c.getString(0)})){
     while(d.moveToNext()){String s=d.getString(0);r.append("  ").append(f.format(new Date(d.getLong(1)))).append(" — ").append(s.length()>160?s.substring(0,160)+"…":s).append("\n");}}
    r.append("\n");}}
  return r.toString();
 }
 static String date(long t){return new android.icu.text.SimpleDateFormat("EEEE d MMMM yyyy، HH:mm",new android.icu.util.ULocale("fa_IR@calendar=persian")).format(new Date(t));}
 static long[] range(String q,int wide){
  long D=86400000L,now=System.currentTimeMillis();
  java.util.Calendar c=java.util.Calendar.getInstance();c.set(11,0);c.set(12,0);c.set(13,0);long today=c.getTimeInMillis();
  if(q.contains("امروز"))return new long[]{today,now};
  if(q.contains("دیروز"))return new long[]{today-D*wide,today+(wide-1)*D};
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?:(\\d{1,3}|یک|دو|سه)\\s*(?:یا|ای|تا)?\\s*)?(\\d{1,3}|یک|دو|سه)?\\s*(روز|هفته|ماه|سال)\\s*(?:پیش|قبل)").matcher(q);
  if(!m.find())return null;
  int a=num(m.group(1)),b=num(m.group(2));if(a==0)a=b;if(b==0)b=a;if(a==0)a=b=1;
  String u=m.group(3);long unit=u.equals("روز")?D:u.equals("هفته")?7*D:u.equals("ماه")?30*D:365*D;
  long margin=(u.equals("روز")?D:u.equals("هفته")?4*D:u.equals("ماه")?15*D:45*D)*wide;
  return new long[]{now-Math.max(a,b)*unit-margin,now-Math.min(a,b)*unit+margin};
 }
 static int num(String s){return s==null?0:s.equals("یک")?1:s.equals("دو")?2:s.equals("سه")?3:Integer.parseInt(s);}
 private String around(long t,String self){
  StringBuilder r=new StringBuilder();
  try(Cursor c=getReadableDatabase().rawQuery("SELECT txt FROM m WHERE t BETWEEN ? AND ? AND txt<>? ORDER BY t LIMIT 3",new String[]{""+(t-120000),""+(t+120000),self})){
   while(c.moveToNext()){String s=c.getString(0);r.append("  ↳ ").append(s.length()>80?s.substring(0,80)+"…":s).append("\n");}}
  return r.length()==0?"":"همان حوالی دیده بودی:\n"+r+"\n";
 }
 private String rows(String sql,String...a){
  StringBuilder r=new StringBuilder();
  try(Cursor c=getReadableDatabase().rawQuery(sql,a)){while(c.moveToNext()){r.append("• ");for(int i=0;i<c.getColumnCount();i++){String s=String.valueOf(c.getString(i));r.append(s.length()>70?app(s.substring(0,70))+"…":app(s)).append("  ");}r.append("\n");}}
  return r.toString();
 }
 private String key(String q){
  String stop=" قبل بعد از اینکه آن این را رو که معمولا معمولاً چه چی ساعتی کی ساعت می کنم خوانم خونم دیدم ببینم کردم ";
  String best="";for(String k:q.split("\\s+"))if(!stop.contains(" "+k+" ")&&k.length()>best.length())best=k;
  return best;
 }
 private String reason(String q){
  long now=System.currentTimeMillis()/60000,week=7*1440;
  if(q.contains("هفته")&&(q.contains("بیشتر از")||q.contains("مقایسه"))){
   String r=rows("SELECT app,'این هفته:',SUM(min>="+(now-week)+"),'دقیقه، هفته قبل:',SUM(min<"+(now-week)+") FROM a WHERE min>="+(now-2*week)+" GROUP BY app ORDER BY 3 DESC LIMIT 8");
   return r.isEmpty()?"هنوز داده‌ای برای مقایسه ندارم.":r;}
  String k=key(q);if(k.isEmpty())return null;
  if(q.contains("معمولا")){
   String r=rows("SELECT 'ساعت',strftime('%H',t/1000,'unixepoch','localtime') h,'—',COUNT(*),'مورد' FROM m WHERE txt LIKE ? OR app LIKE ? GROUP BY h ORDER BY 4 DESC LIMIT 3","%"+k+"%","%"+k+"%");
   return r.isEmpty()?null:"بیشترین ساعت‌ها برای «"+k+"»:\n"+r;}
  boolean before=q.contains("قبل از"),after=q.contains("بعد از");
  if(before||after){
   try(Cursor c=getReadableDatabase().rawQuery("SELECT t FROM m WHERE txt LIKE ? ORDER BY t DESC LIMIT 1",new String[]{"%"+k+"%"})){
    if(!c.moveToFirst())return null;long t=c.getLong(0);
    return (before?"قبل":"بعد")+" از «"+k+"» در "+date(t)+":\n"+rows("SELECT app,txt FROM m WHERE t>? AND t<? ORDER BY t "+(before?"DESC":"ASC")+" LIMIT 8",""+(before?t-600000:t),""+(before?t:t+600000));}}
  return null;
 }
 String text(long id){try(Cursor c=getReadableDatabase().rawQuery("SELECT txt FROM m WHERE rowid="+id,null)){return c.moveToFirst()?c.getString(0).replace(" · ","\n"):"";}}
 String songs(String q){
  if(!q.matches(".*(آهنگ|اهنگ|موزیک|ترانه).*"))return null;
  long[]t=range(q,1);
  String cond="(kind='آهنگ' OR txt LIKE '%original audio%' OR txt LIKE '%♫%' OR txt LIKE '%🎵%')"+(t==null?"":" AND t BETWEEN "+t[0]+" AND "+t[1]);
  StringBuilder r=new StringBuilder();
  try(Cursor c=getReadableDatabase().rawQuery("SELECT app,txt,t FROM m WHERE "+cond+" ORDER BY kind='آهنگ' DESC,t DESC LIMIT 4",null)){
   while(c.moveToNext()){String x=snip(c.getString(1),Arrays.asList());
    r.append(when(c.getLong(2))).append(" در ").append(app(c.getString(0))).append(":\n🎵 ").append(x).append("\n🔗 https://www.youtube.com/results?search_query=").append(android.net.Uri.encode(x.replaceAll("[^\\p{L}\\p{N} ]"," ").trim())).append("\n\n");}}
  return r.length()==0?"اسم آهنگی ثبت نکرده‌ام. دسترسی «نام آهنگ‌ها» را در تنظیمات روشن کن.":r.toString().trim();
 }
 String links(String q){
  if(!q.matches(".*(لینک|url|سایت|یوتیوب|ویدیو|ویدئو).*"))return null;
  String stop=" لینک لینکش url سایت یوتیوب ویدیو ویدیویی ویدئو که رو را بده آدرس آدرسش دیدم بود اون این درباره مورد من توی در از امروز دیروز پیش روز هفته ماه ";
  List<String>a=new ArrayList<>(),like=new ArrayList<>();
  for(String k:q.split("\\s+"))if(k.length()>1&&!stop.contains(" "+k+" ")&&!k.matches("\\d+")){like.add("txt LIKE ?");a.add("%"+k+"%");}
  long[]t=range(q,1);
  String cond=q.contains("یوتیوب")?"app LIKE '%youtube%' OR (kind='لینک' AND txt LIKE '%youtu%')":"app LIKE '%youtube%' OR kind='لینک'";
  cond="("+cond+")"+(like.isEmpty()?"":" AND ("+String.join(" OR ",like)+")")+(t==null?"":" AND t BETWEEN "+t[0]+" AND "+t[1]);
  StringBuilder r=new StringBuilder();
  try(Cursor c=getReadableDatabase().rawQuery("SELECT app,kind,txt,t FROM m WHERE "+cond+" ORDER BY kind='لینک' DESC,t DESC LIMIT 4",a.toArray(new String[0]))){
   while(c.moveToNext()){
    String x=c.getString(2),title=snip(x,a);
    boolean link=c.getString(1).equals("لینک")||x.startsWith("http");
    r.append("📍 ").append(app(c.getString(0))).append("  ·  ").append(when(c.getLong(3))).append("\n");
    if(link){String[]p=x.split(" \\| ",2);r.append(p.length>1?snip(p[1],new ArrayList<String>())+"\n":"").append("🔗 ").append(p[0].split("\\s")[0]);}
    else r.append("«").append(title).append("»\nلینکش جستجوی همین عنوان است.\n🔗 https://www.youtube.com/results?search_query=").append(android.net.Uri.encode(title.split("،")[0].replaceAll("[^\\p{L}\\p{N} ]"," ").replaceAll(" +"," ").trim()));
    r.append("\n\n");}}
  return r.length()==0?null:r.toString().trim();
 }
 String files(String q){
  if(!q.matches(".*(فایل|سند|جزوه|pdf|پی دی اف|مدرک|عکس|تصویر|فیلم|ویدیو|ویدئو).*"))return null;
  String type=q.matches(".*(عکس|تصویر).*")?"(name LIKE '%.jpg' OR name LIKE '%.jpeg' OR name LIKE '%.png' OR name LIKE '%.webp')":q.matches(".*(فیلم|ویدیو|ویدئو).*")?"(name LIKE '%.mp4' OR name LIKE '%.mkv')":"1";
  String stop=" عکس عکسی تصویر تصویری فیلم فیلمی ویدیو ویدیویی ویدئو که توش داخلش بود آخرین پیدا کن فایل فایلی سند مدرک جزوه pdf پی دی اف کجاست کجا آدرس محتوا محتوای محتواش متن متنش رو را من اون این کو بده بگو نشون نشان بدون هست کدوم درباره مربوط به از در که و ";
  String[][]syn={{"رزومه","resume","cv"},{"ریاضی","math"},{"فیزیک","physics"},{"قرارداد","contract"},{"شیمی","chemistry"},{"زبان","english"}};
  StringBuilder score=new StringBuilder("0");List<String>a=new ArrayList<>();
  for(String k:q.split("\\s+")){if(k.length()<2||stop.contains(" "+k+" "))continue;
   List<String>ws=new ArrayList<>();ws.add(k);for(String[]g:syn)if(g[0].equals(k))ws.addAll(Arrays.asList(g));
   for(String w:ws){score.append("+3*(name LIKE ?)+(txt LIKE ?)");a.add("%"+w+"%");a.add("%"+w+"%");}}
  boolean full=q.contains("محتوا")||q.contains("متن");
  StringBuilder r=new StringBuilder();
  try(Cursor c=getReadableDatabase().rawQuery("SELECT path,name,txt,mod,("+score+") s FROM f WHERE "+type+(a.isEmpty()?"":" AND s>0")+" ORDER BY s DESC,mod DESC LIMIT "+(full?1:3),a.toArray(new String[0]))){
   while(c.moveToNext()){String t=c.getString(2);
    r.append("📄 ").append(c.getString(1)).append("\n").append(when(c.getLong(3))).append("\n📁 ").append(c.getString(0)).append("\n");
    if(t.length()>0){
     int at=-1;for(int i=0;i<a.size();i+=2){String k=a.get(i).replace("%","");at=t.toLowerCase().indexOf(k);if(at>=0)break;}
     if(at>=0&&c.getString(1).toLowerCase().endsWith(".pdf")){int page=1;for(int i=0;i<at;i++)if(t.charAt(i)=='§')page++;r.append("📑 ").append(page).append("|").append(c.getString(0)).append("\n");}
     int from=full?Math.max(0,at-200):Math.max(0,at-40),to=Math.min(t.length(),from+(full?1500:140));r.append(t.substring(from,to).replace('§',' ').replace('\n',' ')).append("…\n");}r.append("\n");}}
  return r.length()==0?null:r.toString().trim();
 }
 String ask(String q){
  q=norm(q).replace("؟","").toLowerCase();
  for(int i=0;i<10;i++)q=q.replace((char)('۰'+i),(char)('0'+i));
  if(q.startsWith("یادت باشه")){add("خودم","یادداشت",q.substring(10));return "به خاطر سپردم ✅";}
  String sr=songs(q);if(sr!=null)return sr;
  String lr=links(q);if(lr!=null)return lr;
  String fr=files(q);if(fr!=null)return fr;
  String rr=reason(q);if(rr!=null)return rr;
  StringBuilder w=new StringBuilder("1");List<String>a=new ArrayList<>();
  String[][]apps={{"یوتیوب","youtube"},{"اینستا","instagram"},{"تلگرام","telegram"},{"واتساپ","whatsapp"},{"آپارات","aparat"},{"کروم","chrome"}};
  for(String[]p:apps)if(q.contains(p[0])){w.append(" AND app LIKE ?");a.add("%"+p[1]+"%");}
  String stop=" من تو را رو که و از در به با چی چه کی کجا بود دیدم کردم امروز دیروز روز هفته ماه سال پیش قبل یا ای تا یک دو سه این اون آن وقت موقع توی کلمه جا بازی بردم برد یوتیوب اینستا اینستاگرام تلگرام واتساپ آپارات کروم درباره مورد بگو کدوم برنامه ";
  List<String>like=new ArrayList<>();
  if(q.contains("برد"))for(String k:new String[]{"برنده","بردی","پیروز","victory","win","winner"}){like.add("txt LIKE ?");a.add("%"+k+"%");}
  else for(String k:q.split("\\s+"))if(k.length()>1&&!k.matches("\\d+")&&!stop.contains(" "+k+" ")){like.add("txt LIKE ?");a.add("%"+k+"%");}
  if(!like.isEmpty())w.append(" AND (").append(String.join(" OR ",like)).append(")");
  boolean most=q.contains("بیشتر")||q.contains("چقدر");
  for(int wide=1;wide<=4;wide+=3){
   long[]t=range(q,wide);String cond=w+(t==null?"":" AND t BETWEEN "+t[0]+" AND "+t[1]);
   String score="1";if(!like.isEmpty()){score="("+String.join(")+(",like)+")";}
   List<String>args=new ArrayList<>(a);if(!like.isEmpty())args.addAll(a.subList(a.size()-like.size(),a.size()));
   if(wide==1&&!most&&like.size()>1&&!q.contains("برد")){cond+=" AND "+score+">="+((like.size()+1)/2);args.addAll(a.size(),a.subList(a.size()-like.size(),a.size()));}
   String sql=most?"SELECT app,SUM(n) FROM m WHERE "+cond+" GROUP BY app ORDER BY 2 DESC LIMIT 8":"SELECT app,txt,t,rowid FROM m WHERE "+cond+" ORDER BY "+(like.isEmpty()?"t DESC":score+" DESC,n DESC,t DESC")+" LIMIT 4";
   StringBuilder r=new StringBuilder();
   try(Cursor c=getReadableDatabase().rawQuery(sql,(most?a:args).toArray(new String[0]))){
    List<String>keys=like.isEmpty()?new ArrayList<String>():a.subList(a.size()-like.size(),a.size());
    while(c.moveToNext()){
     if(most)r.append("▪ ").append(app(c.getString(0))).append(" — ").append(c.getInt(1)).append(" بار\n");
     else r.append(when(c.getLong(2))).append(" در ").append(app(c.getString(0))).append(" دیدی:\n«").append(snip(c.getString(1),keys)).append("»\n🧾 ").append(c.getLong(3)).append("\n📱 ").append(c.getString(0)).append("\n\n");
    }}
   if(r.length()>0)return (wide>1?"در بازه‌ی بزرگ‌تر پیدا شد:\n\n":"")+r;
   if(t==null)break;
  }
  return "چیزی پیدا نکردم. یک کلمه‌ی دیگر را امتحان کن.";
 }
}
