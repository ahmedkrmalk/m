package com.wardiyati.plus
import android.app.Notification
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
class AlertForegroundService: Service(){
  companion object{ const val ACTION_PLAY_SALAWAT="play_salawat" }
  private var player:MediaPlayer?=null; private var wl:PowerManager.WakeLock?=null
  override fun onBind(i:Intent?):IBinder?=null
  override fun onCreate(){ super.onCreate(); val n:Notification=NotificationCompat.Builder(this,"wardiyati_foreground").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("الورديات بلس").setContentText("التنبيهات شغالة في الخلفية").setOngoing(true).build(); startForeground(1,n) }
  override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{ if(intent?.action==ACTION_PLAY_SALAWAT) playSalawat(); return START_STICKY }
  private fun playSalawat(){
    try{
      val pm=getSystemService(PowerManager::class.java)
      wl?.let{ if(it.isHeld) it.release() }
      wl=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"Wardiyati:Salawat"); wl?.acquire(15000)
      player?.release()
      player=MediaPlayer.create(this,R.raw.salawat)
      player?.setOnCompletionListener{ wl?.let{ if(it.isHeld) it.release() }; it.release(); player=null }
      player?.start()
    }catch(_:Exception){}
  }
  override fun onDestroy(){ player?.release(); wl?.let{ if(it.isHeld) it.release() }; super.onDestroy() }
}
