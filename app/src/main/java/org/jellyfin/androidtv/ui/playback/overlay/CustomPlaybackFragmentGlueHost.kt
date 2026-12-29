package org.jellyfin.androidtv.ui.playback.overlay

import androidx.leanback.app.PlaybackSupportFragment
import androidx.leanback.app.PlaybackSupportFragmentGlueHost
import androidx.leanback.widget.Action
import androidx.leanback.widget.OnActionClickedListener
import androidx.leanback.widget.PlaybackSeekDataProvider
import androidx.leanback.widget.PlaybackSeekUi
import org.jellyfin.androidtv.ui.playback.PlaybackControllerContainer
import org.jellyfin.androidtv.ui.playback.overlay.action.CustomAction
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class CustomPlaybackFragmentGlueHost(
	private val fragment: PlaybackSupportFragment,
) : PlaybackSupportFragmentGlueHost(fragment), KoinComponent {
	private val playbackControllerContainer by inject<PlaybackControllerContainer>()

	override fun setPlaybackSeekUiClient(client: PlaybackSeekUi.Client?) {
		super.setPlaybackSeekUiClient(client?.let(::LivePreviewClient))
	}

	// Shows the video frame of the selected position while scrubbing the seek bar
	private inner class LivePreviewClient(private val client: PlaybackSeekUi.Client) : PlaybackSeekUi.Client() {
		private var active = false
		private var wasPlaying = false
		private var startPosition = 0L
		private var targetPosition = 0L
		private val controller get() = playbackControllerContainer.playbackController
		private val preview = Runnable { controller?.previewSeek(targetPosition) }

		override fun isSeekEnabled(): Boolean = client.isSeekEnabled

		override fun getPlaybackSeekDataProvider(): PlaybackSeekDataProvider? = client.playbackSeekDataProvider

		override fun onSeekStarted() {
			client.onSeekStarted()

			val controller = controller ?: return
			active = controller.canPreviewSeek()
			if (!active) return

			wasPlaying = controller.isPlaying
			startPosition = controller.currentPosition
			targetPosition = startPosition
			if (wasPlaying) controller.pause()
		}

		override fun onSeekPositionChanged(pos: Long) {
			client.onSeekPositionChanged(pos)
			if (!active) return

			targetPosition = pos
			// Wait briefly so holding a button does not queue a seek for every step
			fragment.view?.removeCallbacks(preview)
			fragment.view?.postDelayed(preview, 200)
		}

		override fun onSeekFinished(cancelled: Boolean) {
			if (!active) return client.onSeekFinished(cancelled)
			active = false

			fragment.view?.removeCallbacks(preview)
			controller?.previewSeek(if (cancelled) startPosition else targetPosition)
			// "true" stops the default handler from seeking again, which would also start playback
			client.onSeekFinished(true)
			if (wasPlaying) controller?.playPause()
		}
	}

	override fun setOnActionClickedListener(listener: OnActionClickedListener?) {
		if (listener == null) {
			fragment.setOnPlaybackItemViewClickedListener(null)
			return
		}

		fragment.setOnPlaybackItemViewClickedListener { itemViewHolder, item, _, _ ->
			// Call our custom function and pass the view instance
			if (item is CustomAction) item.onCustomActionClicked(itemViewHolder.view)
			if (item is Action) listener.onActionClicked(item)
		}
	}
}
