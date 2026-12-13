package ir.hafeze.memory;
import android.content.Context;import android.graphics.*;import android.view.View;
public class Chart extends View{
 private final Paint p=new Paint(1);private int[]h=new int[24];private long start;
 Chart(Context c){super(c);}
 void set(int[]v){h=v;start=System.currentTimeMillis();invalidate();}
 protected void onDraw(Canvas c){
  float k=Math.min(1,(System.currentTimeMillis()-start)/900f);k=1-(1-k)*(1-k);
  int max=1;for(int v:h)max=Math.max(max,v);float w=getWidth()/24f,b=getHeight()-36;
  for(int i=0;i<24;i++){float top=b-8-(b-16)*h[i]/max*k;p.setColor(h[i]>0?0xff34d399:0xff14532d);c.drawRoundRect(i*w+4,top,(i+1)*w-4,b,12,12,p);}
  p.setColor(0xff86b8a5);p.setTextSize(28);for(int i=0;i<24;i+=6)c.drawText(""+i,i*w,getHeight()-4,p);
  if(k<1)postInvalidateOnAnimation();
 }
}
