package com.benchremote
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
class RemoteAccessibilityService: AccessibilityService(){
 override fun onAccessibilityEvent(e:AccessibilityEvent?){}
 override fun onInterrupt(){}
 fun tap(x:Float,y:Float){ val p=Path().apply{moveTo(x,y)}; dispatchGesture(GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p,0,80)).build(),null,null) }
 fun swipe(x1:Float,y1:Float,x2:Float,y2:Float,dur:Long=250){ val p=Path().apply{moveTo(x1,y1);lineTo(x2,y2)}; dispatchGesture(GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p,0,dur)).build(),null,null) }
 fun back(){ performGlobalAction(GLOBAL_ACTION_BACK) }
 fun home(){ performGlobalAction(GLOBAL_ACTION_HOME) }
 fun recents(){ performGlobalAction(GLOBAL_ACTION_RECENTS) }
 companion object{ @Volatile var instance:RemoteAccessibilityService?=null }
 override fun onServiceConnected(){ super.onServiceConnected(); instance=this }
 override fun onDestroy(){ if(instance==this) instance=null; super.onDestroy() }
}
