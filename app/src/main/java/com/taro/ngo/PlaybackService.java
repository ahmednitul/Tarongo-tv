package com.taro.ngo;
import android.app.*;
import android.content.Intent;
import android.os.IBinder;
public class PlaybackService extends Service {
  @Override public int onStartCommand(Intent i, int flags, int id) {
    getSystemService(NotificationManager.class).createNotificationChannel(
        new NotificationChannel("play", "Playback", NotificationManager.IMPORTANCE_LOW));
    PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
    startForeground(1, new Notification.Builder(this, "play").setSmallIcon(android.R.drawable.ic_media_play)
        .setContentTitle("তরঙ্গ টেলিভিশন").setContentIntent(open).build());
    return START_NOT_STICKY;
  }
  @Override public void onTaskRemoved(Intent i) { stopSelf(); }
  @Override public IBinder onBind(Intent i) { return null; }
}
