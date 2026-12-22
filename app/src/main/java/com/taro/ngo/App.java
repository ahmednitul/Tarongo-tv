package com.taro.ngo;
import android.app.Application;
import com.onesignal.Continue;
import com.onesignal.OneSignal;
public class App extends Application {
  @Override public void onCreate() {
    super.onCreate();
    OneSignal.initWithContext(this, "eaa63514-1aab-4b63-b1dc-e47887f317d5");
    OneSignal.getNotifications().requestPermission(false, Continue.none());
  }
}
