package com.example.arrow

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

private fun vibrator(ctx: Context): Vibrator? =
    if (Build.VERSION.SDK_INT >= 31) ctx.getSystemService(VibratorManager::class.java)?.defaultVibrator
    else @Suppress("DEPRECATION") (ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)

/** Light tick for a correct arrow. */
fun vibrateRight(ctx: Context) = play(ctx, longArrayOf(0, 45), intArrayOf(0, 110))

/** Strong double buzz for a blocked arrow. */
fun vibrateWrong(ctx: Context) = play(ctx, longArrayOf(0, 120, 60, 180), intArrayOf(0, 255, 0, 255))

fun vibrateWin(ctx: Context) = play(ctx, longArrayOf(0, 40, 60, 40, 60, 160), intArrayOf(0, 160, 0, 160, 0, 220))

/** timings = off,on,off,on... in ms; strength 0..255 per step (ignored by phones without amplitude control) */
private fun play(ctx: Context, timings: LongArray, strength: IntArray) {
    val v = vibrator(ctx) ?: return
    if (!v.hasVibrator()) return
    if (Build.VERSION.SDK_INT >= 26) {
        val effect = VibrationEffect.createWaveform(timings, strength, -1)
        // "media" usage still works when the phone has touch-tap vibration switched off
        if (Build.VERSION.SDK_INT >= 33)
            v.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_MEDIA))
        else v.vibrate(effect)
    } else @Suppress("DEPRECATION") v.vibrate(timings, -1)
}
