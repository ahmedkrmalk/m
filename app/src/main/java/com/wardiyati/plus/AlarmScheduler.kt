package com.wardiyati.plus
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
object AlarmScheduler{
  const val PREF="wardiyati_native"; const val KEY_EVENTS="events_json"
  fun saveEvents(ctx:Context,json:String){ ctx.getSharedPreferences(PREF,Context.MODE_PRIVATE).edit().putString(KEY_EVENTS,json).apply() }
  fun loadEvents(ctx:Context):List<AlertEvent>{ return parseEvents(ctx.getSharedPreferences(PREF,Context.MODE_PRIVATE).getString(KEY_EVENTS,"[]")?:"[]") }
  fun scheduleAll(ctx:Context){
    val am=ctx.getSystemService(AlarmManager::class.java)
    for(ev in loadEvents(ctx)){
      if(ev.at<=System.currentTimeMillis()) continue
      val pi=pending(ctx,ev)
      try{ if(Build.VERSION.SDK_INT>=31 && am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi) else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi) }catch(e:SecurityException){ am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi) }
    }
    try{ ctx.startForegroundService(Intent(ctx,AlertForegroundService::class.java)) }catch(_:Exception){}
  }
  fun scheduleOne(ctx:Context, ev:AlertEvent){
    val am=ctx.getSystemService(AlarmManager::class.java); val pi=pending(ctx,ev)
    try{ if(Build.VERSION.SDK_INT>=31 && am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi) else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi) }catch(e:SecurityException){ am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi) }
  }
  private fun pending(ctx:Context, ev:AlertEvent):PendingIntent{
    val intent=Intent(ctx,AlarmReceiver::class.java).apply{ action="com.wardiyati.plus.ALARM"; putExtra("id",ev.id); putExtra("title",ev.title); putExtra("kind",ev.kind); putExtra("repeatMs",ev.repeatMs); putExtra("mode",ev.mode); putExtra("windowIndex",ev.windowIndex); putExtra("windows",ev.windows?.toString()); putExtra("wall",ev.wall?.toString()) }
    return PendingIntent.getBroadcast(ctx, ev.id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  }
  fun nextSalawatAfter(ctx:Context, ev:AlertEvent, now:Long):AlertEvent?{
    val windows=ev.windows
    if(windows!=null && windows.length()>0){
      for(i in 0 until windows.length()){ val w=windows.getJSONObject(i); val s=w.optLong("start"); val e=w.optLong("end"); if(now<e){ val first=if(now<s) s else s + ((now-s)/ev.repeatMs+1)*ev.repeatMs; if(first<e) return ev.copy(at=first, windowIndex=i) } }
      return null
    }
    val cal=java.util.Calendar.getInstance(); cal.set(java.util.Calendar.HOUR_OF_DAY,0); cal.set(java.util.Calendar.MINUTE,0); cal.set(java.util.Calendar.SECOND,0); cal.set(java.util.Calendar.MILLISECOND,0)
    val anchor=cal.timeInMillis; return ev.copy(at=anchor + ((now-anchor)/ev.repeatMs+1)*ev.repeatMs)
  }
}
