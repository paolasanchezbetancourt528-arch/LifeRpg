package com.e3.liferpg;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class Reminders {
  static final String CH = "rpg_rem";

  static PendingIntent pi(Context c, JSONObject o) throws JSONException {
    Intent i = new Intent(c, AlarmReceiver.class);
    i.putExtra("id", o.getInt("id"));
    i.putExtra("title", o.getString("title"));
    i.putExtra("text", o.getString("text"));
    return PendingIntent.getBroadcast(c, o.getInt("id"), i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
  }

  static void set(Context c, String json) {
    try {
      SharedPreferences sp = c.getSharedPreferences("rem", 0);
      AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
      JSONArray old = new JSONArray(sp.getString("list", "[]"));
      for (int i = 0; i < old.length(); i++) am.cancel(pi(c, old.getJSONObject(i)));
      JSONArray arr = new JSONArray(json);
      long now = System.currentTimeMillis();
      for (int i = 0; i < arr.length(); i++) {
        JSONObject o = arr.getJSONObject(i);
        if (o.getLong("t") > now) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, o.getLong("t"), pi(c, o));
      }
      sp.edit().putString("list", json).apply();
    } catch (Exception e) { }
  }

  static void notifyNow(Context c, int id, String title, String text) {
    NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
    if (Build.VERSION.SDK_INT >= 26)
      nm.createNotificationChannel(new NotificationChannel(CH, "Recordatorios de hábitos", NotificationManager.IMPORTANCE_HIGH));
    Intent open = new Intent(c, MainActivity.class);
    open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    PendingIntent pi = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CH) : new Notification.Builder(c);
    b.setSmallIcon(R.drawable.ic_bell).setContentTitle(title).setContentText(text).setContentIntent(pi).setAutoCancel(true);
    nm.notify(id, b.build());
  }
}
