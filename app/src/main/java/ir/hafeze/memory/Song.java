package ir.hafeze.memory;
import android.app.Notification;import android.service.notification.*;
public class Song extends NotificationListenerService{
 public void onNotificationPosted(StatusBarNotification s){
  android.os.Bundle e=s.getNotification().extras;
  if(!e.containsKey(Notification.EXTRA_MEDIA_SESSION)||Watch.paused(this))return;
  CharSequence t=e.getCharSequence(Notification.EXTRA_TITLE),a=e.getCharSequence(Notification.EXTRA_TEXT);
  if(t!=null)Db.get(this).add(s.getPackageName(),"آهنگ",t+(a==null?"":" — "+a));
 }
}
