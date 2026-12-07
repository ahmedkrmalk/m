package com.wardiyati.plus
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
class AlarmReceiver: BroadcastReceiver(){
  override fun onReceive(ctx:Context, intent:Intent?){
    val kind=intent?.getStringExtra("kind")?:"normal"
    val title=intent?.getStringExtra("title")?:""
    val id=intent?.getStringExtra("id")?:""
    val repeatMs=intent?.getLongExtra("repeatMs",0)?:0
    val mode=intent?.getStringExtra("mode")?:"both"
    if(kind=="salawat"){
      // SOUND ONLY: no notification, no banner, no vibration.
      val svc=Intent(ctx,AlertForegroundService::class.java).apply{ action=AlertForegroundService.ACTION_PLAY_SALAWAT }
      try{ ctx.startForegroundService(svc) }catch(_:Exception){ ctx.startService(svc) }
    } else {
      val a=Intent(ctx,AlarmActivity::class.java).apply{ addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP); putExtra("title",title); putExtra("kind",kind); putExtra("mode",mode) }
      try{ ctx.startActivity(a) }catch(_:Exception){}
      Notifier.post(ctx, id, title, kind, mode)
    }
    if(kind=="salawat" && repeatMs>0){
      val stored=AlarmScheduler.loadEvents(ctx).firstOrNull{ it.id==id }
      if(stored!=null){ val next=AlarmScheduler.nextSalawatAfter(ctx, stored, System.currentTimeMillis()); if(next!=null) AlarmScheduler.scheduleOne(ctx,next) }
    }
  }
}
