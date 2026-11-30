package com.nedal.vrcinema

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import android.view.Surface

class VRPlayerController(context: Context, private val onPosition: (Long) -> Unit, private val onPlaying: (Boolean) -> Unit) {
    val player: ExoPlayer = ExoPlayer.Builder(context).build()
    private var subtitleCues = emptyList<SubtitleCue>(); private var offset=0L
    init { player.addListener(object: Player.Listener { override fun onIsPlayingChanged(isPlaying: Boolean) { onPlaying(isPlaying) } override fun onEvents(player: Player, events: Player.Events) { onPosition(player.currentPosition) } }) }
    fun setVideo(uri: Uri) { player.setMediaItem(MediaItem.fromUri(uri)); player.prepare(); player.playWhenReady=true }
    fun setSurface(surface: Surface?) { player.setVideoSurface(surface) }
    fun toggle() { if (player.isPlaying) player.pause() else player.play() }
    fun seek(delta: Long) { player.seekTo((player.currentPosition+delta).coerceAtLeast(0L)) }
    fun setSubtitles(cues: List<SubtitleCue>, offsetMs: Long) { subtitleCues=cues; offset=offsetMs }
    fun currentSubtitle(): String = subtitleCues.firstOrNull { player.currentPosition+offset in it.startMs..it.endMs }?.text ?: ""
    fun release() { player.release() }
}
