package ir.hafeze.memory;
import android.content.*;import android.database.Cursor;import android.graphics.*;import android.graphics.pdf.PdfRenderer;import android.os.*;
import java.io.*;
class Scan{
 static volatile boolean busy;
 static int run(Context c){
  if(busy)return -1;busy=true;int[]n={0};com.googlecode.tesseract.android.TessBaseAPI t=null;
  try{
   if(new File(c.getFilesDir(),"tessdata/fas.traineddata").exists()){t=new com.googlecode.tesseract.android.TessBaseAPI();if(!t.init(c.getFilesDir().getPath(),"fas+eng"))t=null;}
   walk(Db.get(c),Environment.getExternalStorageDirectory(),t,n);
  }finally{if(t!=null)t.recycle();busy=false;}
  return n[0];
 }
 static void walk(Db db,File dir,com.googlecode.tesseract.android.TessBaseAPI t,int[]n){
  File[]l=dir.listFiles();if(l==null)return;
  for(File f:l){
   String name=f.getName();if(name.startsWith(".")||name.equals("Android"))continue;
   if(f.isDirectory()){walk(db,f,t,n);continue;}
   try(Cursor c=db.getReadableDatabase().rawQuery("SELECT 1 FROM f WHERE path=? AND mod=?",new String[]{f.getPath(),""+f.lastModified()})){if(c.moveToFirst())continue;}
   String s="";try{s=Db.norm(read(f,name.toLowerCase(),t)).replaceAll("([0-9۰-۹][ -]?){12,19}","[عدد حذف شد] ");}catch(Exception e){android.util.Log.e("hafeze","file",e);}
   ContentValues v=new ContentValues();v.put("path",f.getPath());v.put("name",Db.norm(name));v.put("txt",s.length()>80000?s.substring(0,80000):s);v.put("mod",f.lastModified());
   db.getWritableDatabase().insertWithOnConflict("f",null,v,5);n[0]++;
  }
 }
 static String read(File f,String name,com.googlecode.tesseract.android.TessBaseAPI t)throws Exception{
  if(name.matches(".*\\.(txt|md|csv|json)")){try(Reader r=new InputStreamReader(new FileInputStream(f),"UTF-8")){char[]b=new char[4000];int k=r.read(b);return k>0?new String(b,0,k):"";}}
  if(name.endsWith(".docx")){try(java.util.zip.ZipFile z=new java.util.zip.ZipFile(f);InputStream in=z.getInputStream(z.getEntry("word/document.xml"))){
    ByteArrayOutputStream o=new ByteArrayOutputStream();byte[]b=new byte[8192];for(int k;(k=in.read(b))>0&&o.size()<400000;)o.write(b,0,k);
    return o.toString("UTF-8").replaceAll("</w:p>","\\n").replaceAll("<[^>]+>","");}}
  if(name.endsWith(".pdf")&&t!=null){StringBuilder s=new StringBuilder();
   try(PdfRenderer p=new PdfRenderer(ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY))){
    for(int i=0;i<Math.min(40,p.getPageCount());i++)try(PdfRenderer.Page g=p.openPage(i)){
     Bitmap b=Bitmap.createBitmap(1240,1240*g.getHeight()/g.getWidth(),Bitmap.Config.ARGB_8888);b.eraseColor(-1);g.render(b,null,null,1);t.setImage(b);s.append(t.getUTF8Text().replace('§',' ')).append('§');}}
   return s.toString();}
  if(name.matches(".*\\.(jpg|jpeg|png|webp)")){
   BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeFile(f.getPath(),o);
   o.inSampleSize=Math.max(1,Math.max(o.outWidth,o.outHeight)/1200);o.inJustDecodeBounds=false;
   Bitmap b=BitmapFactory.decodeFile(f.getPath(),o);return b==null?"":see(b,t);}
  if(name.matches(".*\\.(mp4|mkv)")){android.media.MediaMetadataRetriever m=new android.media.MediaMetadataRetriever();
   try{m.setDataSource(f.getPath());StringBuilder s=new StringBuilder();long ms=Long.parseLong(m.extractMetadata(9));
    for(int i=1;i<=3;i++){Bitmap b=m.getFrameAtTime(ms*1000*i/4);if(b!=null)s.append(see(b,t)).append(' ');}return s.toString();}finally{m.release();}}
  return "";
 }
 static String see(Bitmap b,com.googlecode.tesseract.android.TessBaseAPI t)throws Exception{
  String map=" Car:ماشین Vehicle:خودرو Food:غذا Cat:گربه Dog:سگ Person:آدم Selfie:سلفی Smile:لبخند Flower:گل Sky:آسمان Sunset:غروب Beach:ساحل دریا Water:آب دریا Mountain:کوه Forest:جنگل Plant:گیاه Building:ساختمان Bird:پرنده Baby:بچه Paper:کاغذ برگه Poster:پوستر Snow:برف Room:اتاق Car:اتومبیل ";
  StringBuilder s=new StringBuilder();
  for(com.google.mlkit.vision.label.ImageLabel l:com.google.android.gms.tasks.Tasks.await(com.google.mlkit.vision.label.ImageLabeling.getClient(com.google.mlkit.vision.label.defaults.ImageLabelerOptions.DEFAULT_OPTIONS).process(com.google.mlkit.vision.common.InputImage.fromBitmap(b,0)))){
   if(l.getConfidence()<.6f)continue;s.append(l.getText()).append(' ');
   int i=map.indexOf(" "+l.getText()+":");if(i>=0){String rest=map.substring(i+l.getText().length()+2);int e=rest.indexOf(':');s.append(e<0?rest:rest.substring(0,rest.lastIndexOf(' ',e))).append(' ');}}
  if(t!=null){t.setImage(b.copy(Bitmap.Config.ARGB_8888,false));String x=t.getUTF8Text();if(t.meanConfidence()>=40)s.append(x);}
  return s.toString();
 }
}
