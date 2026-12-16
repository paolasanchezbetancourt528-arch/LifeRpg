package com.e3.liferpg;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) {
    Reminders.notifyNow(c, i.getIntExtra("id", 1), i.getStringExtra("title"), i.getStringExtra("text"));
  }
}
