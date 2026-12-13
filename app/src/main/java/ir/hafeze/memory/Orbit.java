package ir.hafeze.memory;
import android.content.Context;import android.graphics.*;import android.view.View;
public class Orbit extends View{
 private final Paint p=new Paint(1);boolean on;
 Orbit(Context c){super(c);}
 protected void onDraw(Canvas c){
  float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)*.9f;
  double t=on?System.currentTimeMillis()/4000.0:0;int col=on?0xff34d399:0xff64748b;
  float px=x,py=y;
  for(int i=1;i<=70;i++){double a=i*2.39996+t*(1+i%3*.3);float d=(float)(r*Math.sqrt(i/70.0));
   float nx=x+(float)Math.cos(a)*d,ny=y+(float)Math.sin(a)*d;
   p.setColor(col);p.setAlpha(50);p.setStrokeWidth(2);if(i%2==0)c.drawLine(px,py,nx,ny,p);
   p.setAlpha(230);c.drawCircle(nx,ny,4+i%4*2,p);px=nx;py=ny;}
  p.setColor(col);p.setAlpha(60);c.drawCircle(x,y,r*(.22f+.05f*(float)Math.sin(t*9)),p);p.setAlpha(255);c.drawCircle(x,y,r*.14f,p);
  if(on)postInvalidateDelayed(40);
 }
}
