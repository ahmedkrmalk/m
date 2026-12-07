package com.wardiyati.plus
import android.media.MediaPlayer; import android.os.Bundle; import android.widget.Button; import android.widget.LinearLayout; import android.widget.TextView; import androidx.appcompat.app.AppCompatActivity
class AlarmActivity: AppCompatActivity(){
  private var player:MediaPlayer?=null
  override fun onCreate(b:Bundle?){ super.onCreate(b); setShowWhenLocked(true); setTurnScreenOn(true)
    val title=intent.getStringExtra("title")?:""; val kind=intent.getStringExtra("kind")?:""
    val layout=LinearLayout(this).apply{ orientation=LinearLayout.VERTICAL; setPadding(48,96,48,48) }
    layout.addView(TextView(this).apply{ text=title; textSize=24f })
    layout.addView(Button(this).apply{ text="إيقاف"; setOnClickListener{ stop(); finish() } })
    setContentView(layout)
    if(kind=="adhan"){ try{ player=MediaPlayer.create(this,R.raw.adhan); player?.start() }catch(_:Exception){} }
  }
  private fun stop(){ try{ player?.stop(); player?.release() }catch(_:Exception){} }
  override fun onDestroy(){ stop(); super.onDestroy() }
}
