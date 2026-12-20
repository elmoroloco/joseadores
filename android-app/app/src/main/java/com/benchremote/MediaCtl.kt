package com.benchremote
import android.content.Context
import android.media.AudioManager
object MediaCtl{
 fun cmd(ctx:Context,c:String){
  val am=ctx.getSystemService(AudioManager::class.java)
  when(c){
   "play_pause"->am.dispatchMediaKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)).also{am.dispatchMediaKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP,android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))}
   "next"->am.dispatchMediaKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,android.view.KeyEvent.KEYCODE_MEDIA_NEXT))
   "prev"->am.dispatchMediaKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS))
   "vol_up"->am.adjustVolume(AudioManager.ADJUST_RAISE,AudioManager.FLAG_SHOW_UI)
   "vol_down"->am.adjustVolume(AudioManager.ADJUST_LOWER,AudioManager.FLAG_SHOW_UI)
   "mute"->am.adjustVolume(AudioManager.ADJUST_MUTE,AudioManager.FLAG_SHOW_UI)
  }
 }
}
