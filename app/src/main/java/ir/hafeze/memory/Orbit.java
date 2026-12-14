package ir.hafeze.memory;
import android.content.Context;import android.graphics.*;import android.view.View;
public class Orbit extends View{
 private final Paint p=new Paint(1);boolean on;
 Orbit(Context c){super(c);}
 protected void onDraw(Canvas c){
  float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y);
  double t=on?System.currentTimeMillis()/1000.0:0;int col=on?0xff34d399:0xff64748b;
  for(int i=0;i<14;i++){double a=i*Math.PI*2/14+Math.sin(t*.4+i)*.12;float d=r*(i%2==0?.9f:.62f);
   float nx=x+(float)Math.cos(a)*d*1.25f,ny=y+(float)Math.sin(a)*d;
   p.setColor(col);p.setStrokeWidth(2);p.setAlpha(60);c.drawLine(x,y,nx,ny,p);
   p.setAlpha(45);c.drawRoundRect(nx-18,ny-22,nx+18,ny+22,8,8,p);
   p.setAlpha(200);for(int j=-1;j<2;j++)c.drawLine(nx-10,ny+j*10,nx+10,ny+j*10,p);
   if(on){float k=(float)((t*.45+i*.37)%1);p.setAlpha(255);c.drawCircle(nx+(x-nx)*k,ny+(y-ny)*k,7,p);}}
  p.setColor(col);p.setAlpha(50);c.drawCircle(x,y,r*(.28f+.04f*(float)Math.sin(t*3)),p);p.setAlpha(255);c.drawCircle(x,y,r*.17f,p);
  if(on)postInvalidateDelayed(32);
 }
}
