<template>
  <div class="fabric-audio-editor">
    <!-- Title Bar -->
    <div class="title-bar">
      <!-- Back Button -->
      <q-btn
        v-if="props.showClose"
        flat
        dense
        round
        icon="arrow_back"
        color="white"
        @click="handleClose"
      >
        <q-tooltip>Back</q-tooltip>
      </q-btn>

      <!-- Center Controls -->
      <div class="title-center-controls">
        <template v-if="isPreview">
          <!-- Audio Controls -->
          <q-btn
            flat
            dense
            round
            :icon="isPlaying ? 'pause' : 'play_arrow'"
            color="white"
            @click="togglePlayPause"
          >
            <q-tooltip>{{ isPlaying ? 'Pause' : 'Play' }}</q-tooltip>
          </q-btn>

          <span class="time-display">{{ formatTime(currentTime) }} / {{ audioDuration > 0 ? formatTime(audioDuration) : '--:--' }}</span>
        </template>

        <template v-else-if="isRecording">
          <!-- Recording Timer -->
          <div class="recording-indicator">
            <q-icon name="fiber_manual_record" color="red" class="recording-dot" />
            <span class="time-display">{{ formatTime(recordingDuration) }}</span>
          </div>
        </template>

        <template v-else-if="isPaused">
          <!-- Paused Timer -->
          <div class="paused-indicator">
            <q-icon name="pause" color="orange" />
            <span class="time-display">{{ formatTime(recordingDuration) }}</span>
          </div>
        </template>

        <template v-else>
          <span class="text-white">Ready to Record</span>
        </template>
      </div>

      <!-- Right Actions -->
      <div class="title-right-actions">
        <!-- Save Button (only for temp audio in preview mode) -->
        <q-btn
          v-if="isPreview && isTemporaryAudio"
          flat
          dense
          round
          icon="save"
          color="positive"
          @click="saveAudio"
          :loading="isSaving"
        >
          <q-tooltip>Save Audio</q-tooltip>
        </q-btn>
      </div>
    </div>

    <!-- Audio Container -->
    <div class="audio-container" ref="audioContainer">
      <!-- Initial State - Start Recording Button -->
      <template v-if="!isRecording && !isPaused && !isPreview">
        <div class="start-recording-view">
          <div class="audio-icon-wrapper">
            <q-icon name="mic" size="120px" color="white" />
          </div>
          <q-btn
            icon="fiber_manual_record"
            label="Start Recording"
            color="red"
            size="lg"
            rounded
            @click="startRecording"
            :loading="isInitializing"
            class="start-button"
          />
          <p class="text-caption text-white q-mt-md">Maximum duration: 5 minutes</p>
        </div>
      </template>

      <!-- Recording State - Waveform Visualization -->
      <template v-else-if="(isRecording || isPaused) && !isPreview">
        <div class="recording-view">
          <!-- Waveform Canvas -->
          <canvas
            ref="waveformCanvas"
            class="waveform-canvas"
          ></canvas>

          <!-- Recording Controls -->
          <div class="recording-controls">
            <q-btn
              v-if="isRecording"
              icon="pause"
              color="orange"
              size="lg"
              round
              @click="pauseRecording"
              class="control-button"
            >
              <q-tooltip>Pause</q-tooltip>
            </q-btn>

            <q-btn
              v-if="isPaused"
              icon="fiber_manual_record"
              color="red"
              size="lg"
              round
              @click="resumeRecording"
              class="control-button"
            >
              <q-tooltip>Resume</q-tooltip>
            </q-btn>

            <q-btn
              icon="stop"
              color="red"
              size="lg"
              round
              @click="stopRecording"
              class="control-button"
            >
              <q-tooltip>Stop</q-tooltip>
            </q-btn>

            <q-btn
              icon="note_add"
              color="primary"
              size="lg"
              round
              @click="showAddNoteDialog"
              class="control-button"
            >
              <q-tooltip>Add Note</q-tooltip>
            </q-btn>
          </div>
        </div>
      </template>

      <!-- Preview State - Audio Player -->
      <template v-else-if="isPreview">
        <div class="preview-view">
          <!-- Waveform Display -->
          <canvas
            ref="previewWaveformCanvas"
            class="preview-waveform-canvas"
          ></canvas>

          <!-- Audio Element (hidden) -->
          <audio
            ref="audioElement"
            :src="recordedAudioUrl"
            crossorigin="use-credentials"
            preload="metadata"
            @loadedmetadata="handleAudioLoaded"
            @loadeddata="handleAudioLoaded"
            @timeupdate="handleTimeUpdate"
            @durationchange="handleDurationChange"
            @play="handleAudioPlay"
            @pause="handleAudioPause"
            @ended="handleAudioEnded"
          ></audio>

          <!-- Timeline Scrubber -->
          <div class="audio-timeline" @click="seekToTime">
            <div class="timeline-progress" :style="{ width: playbackProgress + '%' }"></div>

            <!-- Note markers on timeline -->
            <div
              v-for="note in notes"
              :key="note.id"
              class="timeline-marker"
              :style="{ left: (note.timestamp / audioDuration * 100) + '%' }"
              @click.stop="seekToTimestamp(note.timestamp)"
            >
              <q-icon name="note" color="primary" size="12px" />
              <q-tooltip>{{ note.text }} at {{ formatTime(note.timestamp) }}</q-tooltip>
            </div>
          </div>

          <!-- Notes List -->
          <div class="notes-container">
            <div class="notes-header">
              <span class="notes-title">Notes ({{ notes.length }})</span>
              <q-btn
                flat
                dense
                round
                icon="add"
                color="primary"
                size="sm"
                @click="showAddNoteDialog"
              >
                <q-tooltip>Add Note</q-tooltip>
              </q-btn>
            </div>

            <div v-if="notes.length === 0" class="empty-notes">
              <q-icon name="speaker_notes_off" size="32px" color="grey-5" />
              <p class="text-caption text-grey-6">No notes added</p>
            </div>

            <q-list v-else bordered separator class="notes-list">
              <q-item
                v-for="(note, index) in sortedNotes"
                :key="note.id"
                clickable
                @click="seekToTimestamp(note.timestamp)"
              >
                <q-item-section avatar>
                  <q-avatar color="primary" text-color="white" size="32px">
                    <q-icon name="note" />
                  </q-avatar>
                </q-item-section>

                <q-item-section>
                  <q-item-label>{{ note.text }}</q-item-label>
                  <q-item-label caption>{{ formatTime(note.timestamp) }}</q-item-label>
                </q-item-section>

                <q-item-section side>
                  <div class="note-actions">
                    <q-btn
                      flat
                      dense
                      round
                      icon="edit"
                      size="sm"
                      @click.stop="editNote(note, index)"
                    >
                      <q-tooltip>Edit</q-tooltip>
                    </q-btn>
                    <q-btn
                      flat
                      dense
                      round
                      icon="delete"
                      color="negative"
                      size="sm"
                      @click.stop="deleteNote(index)"
                    >
                      <q-tooltip>Delete</q-tooltip>
                    </q-btn>
                  </div>
                </q-item-section>
              </q-item>
            </q-list>
          </div>
        </div>
      </template>
    </div>

    <!-- Add/Edit Note Dialog -->
    <q-dialog v-model="showNoteDialog" persistent>
      <q-card style="min-width: 350px">
        <q-card-section>
          <div class="text-h6">{{ editingNoteIndex !== null ? 'Edit Note' : 'Add Note' }}</div>
          <div class="text-caption text-grey-6">{{ formatTime(currentNoteTimestamp) }}</div>
        </q-card-section>

        <q-card-section class="q-pt-none">
          <q-input
            v-model="noteText"
            label="Note"
            type="textarea"
            rows="3"
            autofocus
            filled
            counter
            maxlength="200"
          />
        </q-card-section>

        <q-card-actions align="right">
          <q-btn flat label="Cancel" color="grey" v-close-popup />
          <q-btn
            flat
            :label="editingNoteIndex !== null ? 'Update' : 'Add'"
            color="primary"
            @click="saveNote"
            :disable="!noteText.trim()"
          />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Loading -->
    <q-inner-loading :showing="isInitializing">
      <q-spinner-audio size="50px" color="primary" />
    </q-inner-loading>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { useQuasar } from 'quasar'
import { useGalleryStore } from 'stores/gallery'
import { showSuccess, showError } from 'src/utils/notification'
import { GALLERY_CATEGORIES } from 'src/utils/file'

// Props
const props = defineProps({
  galleryItem: {
    type: Object,
    default: null
  },
  showClose: {
    type: Boolean,
    default: true
  }
})

// Emits
const emit = defineEmits(['close', 'save'])

// Composables
const $q = useQuasar()
const galleryStore = useGalleryStore()

// Refs - Elements
const audioContainer = ref(null)
const waveformCanvas = ref(null)
const previewWaveformCanvas = ref(null)
const audioElement = ref(null)
const mediaElementSource = ref(null) // Track MediaElementSource

// State - Recording
const isInitializing = ref(false)
const isRecording = ref(false)
const isPaused = ref(false)
const isPreview = ref(false)
const isSaving = ref(false)
const mediaStream = ref(null)
const mediaRecorder = ref(null)
const recordedChunks = ref([])
const recordedAudioUrl = ref(null)
const recordingDuration = ref(0)
const recordingTimer = ref(null)
const audioContext = ref(null)
const analyser = ref(null)
const dataArray = ref(null)
const animationFrame = ref(null)

// State - Audio Playback
const audioDuration = ref(0)
const currentTime = ref(0)
const playbackProgress = ref(0)
const isPlaying = ref(false)

// State - Notes
const notes = ref([])
const showNoteDialog = ref(false)
const noteText = ref('')
const currentNoteTimestamp = ref(0)
const editingNoteIndex = ref(null)

// Constants
const MAX_RECORDING_DURATION = 300 // 5 minutes in seconds
// eslint-disable-next-line no-unused-vars
const WAVEFORM_BAR_COUNT = 60
const WAVEFORM_BAR_WIDTH = 4
const WAVEFORM_BAR_GAP = 2

// Computed
const isTemporaryAudio = computed(() => {
  return props.galleryItem?.isTemporary === true
})

const sortedNotes = computed(() => {
  return [...notes.value].sort((a, b) => a.timestamp - b.timestamp)
})

// Watch for recording duration limit
watch(recordingDuration, (duration) => {
  if (duration >= MAX_RECORDING_DURATION && isRecording.value) {
    stopRecording()
    showError('Maximum recording duration of 5 minutes reached')
  }
})

// Watch for audio playback to control waveform animation
watch(isPlaying, (playing) => {
  if (playing && isPreview.value && previewWaveformCanvas.value) {
    // Resume audio context if suspended
    if (audioContext.value && audioContext.value.state === 'suspended') {
      audioContext.value.resume()
    }
  }
})

// Lifecycle
onMounted(() => {
  // If gallery item exists and has URL, go directly to preview
  if (props.galleryItem?.fileUrl) {
    recordedAudioUrl.value = props.galleryItem.fileUrl
    isPreview.value = true

    // Use stored duration from metadata if available
    if (props.galleryItem?.metadata?.audioDuration) {
      audioDuration.value = props.galleryItem.metadata.audioDuration
      console.log('Using stored duration from metadata:', audioDuration.value)
    }

    nextTick(() => {
      if (audioElement.value) {
        audioElement.value.load()
      }
    })
  }
})

onUnmounted(() => {
  cleanup()
})

// Methods - Recording
const startRecording = async () => {
  try {
    isInitializing.value = true

    // Request microphone access
    mediaStream.value = await navigator.mediaDevices.getUserMedia({
      audio: {
        echoCancellation: true,
        noiseSuppression: true,
        sampleRate: 44100
      }
    })

    // Setup MediaRecorder
    const mimeType = MediaRecorder.isTypeSupported('audio/mp4')
      ? 'audio/mp4'
      : MediaRecorder.isTypeSupported('audio/mpeg')
      ? 'audio/mpeg'
      : 'audio/webm'

    const options = { mimeType }
    console.log('Recording with mimeType:', mimeType)

    mediaRecorder.value = new MediaRecorder(mediaStream.value, options)
    recordedChunks.value = []

    mediaRecorder.value.ondataavailable = (event) => {
      if (event.data.size > 0) {
        recordedChunks.value.push(event.data)
      }
    }

    mediaRecorder.value.onstop = () => {
      const blobType = recordedChunks.value[0]?.type || mimeType
      const blob = new Blob(recordedChunks.value, { type: blobType })
      recordedAudioUrl.value = URL.createObjectURL(blob)
      console.log('Recording stopped, blob type:', blobType, 'size:', blob.size)
      isPreview.value = true
    }

    // Setup Web Audio API for waveform visualization
    audioContext.value = new (window.AudioContext || window.webkitAudioContext)()
    analyser.value = audioContext.value.createAnalyser()
    const source = audioContext.value.createMediaStreamSource(mediaStream.value)
    source.connect(analyser.value)
    analyser.value.fftSize = 128
    const bufferLength = analyser.value.frequencyBinCount
    dataArray.value = new Uint8Array(bufferLength)

    // Start recording
    mediaRecorder.value.start()
    isRecording.value = true
    recordingDuration.value = 0

    // Start timer
    recordingTimer.value = setInterval(() => {
      recordingDuration.value++
    }, 1000)

    // Start waveform animation
    await nextTick()
    drawWaveform()

    showSuccess('Recording started')
  } catch (error) {
    console.error('Error starting recording:', error)
    showError('Failed to start recording: ' + (error.message || 'Microphone access denied'))
  } finally {
    isInitializing.value = false
  }
}

const pauseRecording = () => {
  if (mediaRecorder.value && isRecording.value) {
    mediaRecorder.value.pause()
    isRecording.value = false
    isPaused.value = true
    clearInterval(recordingTimer.value)
    cancelAnimationFrame(animationFrame.value)
    showSuccess('Recording paused')
  }
}

const resumeRecording = () => {
  if (mediaRecorder.value && isPaused.value) {
    mediaRecorder.value.resume()
    isPaused.value = false
    isRecording.value = true

    // Resume timer
    recordingTimer.value = setInterval(() => {
      recordingDuration.value++
    }, 1000)

    // Resume waveform animation
    drawWaveform()
    showSuccess('Recording resumed')
  }
}

const stopRecording = () => {
  if (mediaRecorder.value) {
    mediaRecorder.value.stop()
    isRecording.value = false
    isPaused.value = false
    clearInterval(recordingTimer.value)
    cancelAnimationFrame(animationFrame.value)

    // Stop all tracks
    if (mediaStream.value) {
      mediaStream.value.getTracks().forEach(track => track.stop())
    }

    // Set initial duration estimate from recording duration
    audioDuration.value = recordingDuration.value

    showSuccess('Recording stopped')
  }
}

// Methods - Waveform Visualization
const drawWaveform = () => {
  if (!waveformCanvas.value || !analyser.value || !isRecording.value) return

  const canvas = waveformCanvas.value
  const ctx = canvas.getContext('2d')

  // Set canvas size
  canvas.width = canvas.offsetWidth
  canvas.height = canvas.offsetHeight

  const width = canvas.width
  const height = canvas.height
  const barWidth = WAVEFORM_BAR_WIDTH
  const barGap = WAVEFORM_BAR_GAP
  const totalBarWidth = barWidth + barGap
  const barCount = Math.floor(width / totalBarWidth)

  const draw = () => {
    if (!isRecording.value) return

    animationFrame.value = requestAnimationFrame(draw)

    analyser.value.getByteFrequencyData(dataArray.value)

    // Clear canvas
    ctx.fillStyle = 'rgba(0, 0, 0, 0.8)'
    ctx.fillRect(0, 0, width, height)

    // Draw bars
    for (let i = 0; i < barCount; i++) {
      const dataIndex = Math.floor(i * dataArray.value.length / barCount)
      const value = dataArray.value[dataIndex]
      const barHeight = (value / 255) * height * 0.8
      const x = i * totalBarWidth
      const y = (height - barHeight) / 2

      // Create gradient
      const gradient = ctx.createLinearGradient(0, y, 0, y + barHeight)
      gradient.addColorStop(0, '#10b981') // Green
      gradient.addColorStop(0.5, '#3b82f6') // Blue
      gradient.addColorStop(1, '#8b5cf6') // Purple

      ctx.fillStyle = gradient
      ctx.fillRect(x, y, barWidth, barHeight)
    }
  }

  draw()
}

const drawPreviewWaveform = () => {
  console.log('drawPreviewWaveform called', {
    hasCanvas: !!previewWaveformCanvas.value,
    hasAudio: !!audioElement.value,
    hasContext: !!audioContext.value,
    hasAnalyser: !!analyser.value,
    hasSource: !!mediaElementSource.value
  })

  if (!previewWaveformCanvas.value || !audioElement.value) return

  const canvas = previewWaveformCanvas.value
  const ctx = canvas.getContext('2d')

  canvas.width = canvas.offsetWidth
  canvas.height = canvas.offsetHeight

  const width = canvas.width
  const height = canvas.height

  try {
    // Create audio context only once
    if (!audioContext.value || audioContext.value.state === 'closed') {
      console.log('Creating new AudioContext')
      audioContext.value = new (window.AudioContext || window.webkitAudioContext)()
    }

    // Create analyser and source only once
    if (!analyser.value || !mediaElementSource.value) {
      console.log('Creating analyser and source')
      analyser.value = audioContext.value.createAnalyser()
      analyser.value.fftSize = 128

      // Create MediaElementSource only if not already created
      if (!mediaElementSource.value) {
        console.log('Creating MediaElementSource')
        mediaElementSource.value = audioContext.value.createMediaElementSource(audioElement.value)
      }

      mediaElementSource.value.connect(analyser.value)
      analyser.value.connect(audioContext.value.destination)

      const bufferLength = analyser.value.frequencyBinCount
      dataArray.value = new Uint8Array(bufferLength)
      console.log('Audio nodes connected, bufferLength:', bufferLength)
    }

    // Resume context if suspended
    if (audioContext.value.state === 'suspended') {
      console.log('Resuming suspended AudioContext')
      audioContext.value.resume()
    }
  } catch (error) {
    console.error('Error setting up audio analyser:', error)
    return
  }

  const barWidth = WAVEFORM_BAR_WIDTH
  const barGap = WAVEFORM_BAR_GAP
  const totalBarWidth = barWidth + barGap
  const barCount = Math.floor(width / totalBarWidth)

  console.log('Starting waveform animation, barCount:', barCount)

  const draw = () => {
    if (!previewWaveformCanvas.value || !analyser.value) return

    animationFrame.value = requestAnimationFrame(draw)

    analyser.value.getByteFrequencyData(dataArray.value)

    // Clear canvas
    ctx.fillStyle = 'rgba(0, 0, 0, 0.8)'
    ctx.fillRect(0, 0, width, height)

    // Draw bars
    for (let i = 0; i < barCount; i++) {
      const dataIndex = Math.floor(i * dataArray.value.length / barCount)
      const value = dataArray.value[dataIndex]
      const barHeight = Math.max((value / 255) * height * 0.8, 2) // Minimum height of 2px
      const x = i * totalBarWidth
      const y = (height - barHeight) / 2

      // Create gradient
      const gradient = ctx.createLinearGradient(0, y, 0, y + barHeight)
      gradient.addColorStop(0, '#10b981') // Green
      gradient.addColorStop(0.5, '#3b82f6') // Blue
      gradient.addColorStop(1, '#8b5cf6') // Purple

      ctx.fillStyle = gradient
      ctx.fillRect(x, y, barWidth, barHeight)
    }
  }

  draw()
}

// Methods - Audio Playback
const togglePlayPause = () => {
  if (!audioElement.value) return

  if (isPlaying.value) {
    audioElement.value.pause()
  } else {
    audioElement.value.play()
  }
}

const handleAudioLoaded = () => {
  if (audioElement.value) {
    const duration = audioElement.value.duration
    console.log('handleAudioLoaded - duration:', duration)

    // Check for valid duration (not Infinity, not NaN, greater than 0)
    if (duration && isFinite(duration) && duration > 0) {
      audioDuration.value = duration
      console.log('Valid duration set:', audioDuration.value)
    } else {
      console.log('Invalid duration, waiting...')
    }

    // Draw waveform
    nextTick(() => {
      drawPreviewWaveform()
    })
  }
}

const handleDurationChange = () => {
  if (audioElement.value) {
    const duration = audioElement.value.duration
    console.log('durationchange event - duration:', duration)

    if (duration && isFinite(duration) && duration > 0) {
      audioDuration.value = duration
      console.log('Duration updated to:', audioDuration.value)
    }
  }
}

const handleTimeUpdate = () => {
  if (audioElement.value) {
    currentTime.value = audioElement.value.currentTime
    if (audioDuration.value && !isNaN(audioDuration.value) && audioDuration.value > 0) {
      playbackProgress.value = (currentTime.value / audioDuration.value) * 100
    }
  }
}

const handleAudioPlay = () => {
  isPlaying.value = true
}

const handleAudioPause = () => {
  isPlaying.value = false
  if (animationFrame.value) {
    cancelAnimationFrame(animationFrame.value)
  }
}

const handleAudioEnded = () => {
  isPlaying.value = false
  currentTime.value = 0
  playbackProgress.value = 0
  if (animationFrame.value) {
    cancelAnimationFrame(animationFrame.value)
  }
}

const seekToTime = (event) => {
  console.log('seekToTime clicked', {
    hasAudio: !!audioElement.value,
    audioDuration: audioDuration.value,
    recordingDuration: recordingDuration.value,
    readyState: audioElement.value?.readyState,
    paused: audioElement.value?.paused,
    currentTime: audioElement.value?.currentTime,
    seekable: audioElement.value?.seekable?.length > 0 ?
      `${audioElement.value.seekable.start(0)} - ${audioElement.value.seekable.end(0)}` : 'none'
  })

  if (!audioElement.value) return

  // Check if audio has seekable ranges
  if (!audioElement.value.seekable || audioElement.value.seekable.length === 0) {
    console.log('Audio not seekable yet, attempting to load')
    audioElement.value.load()
    // Wait a bit and try again
    setTimeout(() => {
      if (audioElement.value.seekable && audioElement.value.seekable.length > 0) {
        seekToTime(event)
      }
    }, 100)
    return
  }

  // Use recordingDuration as fallback if audioDuration not available
  const duration = audioDuration.value || recordingDuration.value
  if (!duration || duration <= 0) {
    console.log('No valid duration available')
    return
  }

  const rect = event.currentTarget.getBoundingClientRect()
  const x = event.clientX - rect.left
  const percentage = Math.max(0, Math.min(1, x / rect.width)) // Clamp between 0 and 1
  const time = percentage * duration

  // Ensure time is within seekable range
  const seekableEnd = audioElement.value.seekable.end(0)
  const clampedTime = Math.min(time, seekableEnd)

  console.log('Seeking to:', clampedTime, 'seconds (', percentage * 100, '%), duration:', duration, ', seekableEnd:', seekableEnd)

  try {
    audioElement.value.currentTime = clampedTime

    // Force a small delay to check if seek was successful
    setTimeout(() => {
      console.log('After seek - currentTime:', audioElement.value.currentTime)

      // If paused, start playing
      if (audioElement.value.paused) {
        audioElement.value.play().then(() => {
          console.log('Auto-playing after seek')
        }).catch(err => {
          console.error('Failed to auto-play:', err)
        })
      }
    }, 10)
  } catch (error) {
    console.error('Error seeking:', error)
  }
}

const seekToTimestamp = (timestamp) => {
  if (!audioElement.value || isNaN(timestamp)) return
  audioElement.value.currentTime = timestamp
  if (!isPlaying.value) {
    audioElement.value.play()
  }
}

// Methods - Notes
const showAddNoteDialog = () => {
  currentNoteTimestamp.value = isPreview.value ? currentTime.value : recordingDuration.value
  noteText.value = ''
  editingNoteIndex.value = null
  showNoteDialog.value = true
}

const editNote = (note, index) => {
  currentNoteTimestamp.value = note.timestamp
  noteText.value = note.text
  editingNoteIndex.value = index
  showNoteDialog.value = true
}

const saveNote = () => {
  if (!noteText.value.trim()) return

  if (editingNoteIndex.value !== null) {
    // Update existing note
    notes.value[editingNoteIndex.value].text = noteText.value.trim()
    showSuccess('Note updated')
  } else {
    // Add new note
    notes.value.push({
      id: Date.now(),
      timestamp: currentNoteTimestamp.value,
      text: noteText.value.trim()
    })
    showSuccess('Note added')
  }

  showNoteDialog.value = false
  noteText.value = ''
  editingNoteIndex.value = null
}

const deleteNote = (index) => {
  $q.dialog({
    title: 'Delete Note',
    message: 'Are you sure you want to delete this note?',
    cancel: true,
    persistent: true
  }).onOk(() => {
    notes.value.splice(index, 1)
    showSuccess('Note deleted')
  })
}

// Methods - Save Audio
const saveAudio = async () => {
  if (!recordedAudioUrl.value) return

  isSaving.value = true
  try {
    // Convert blob to file
    const response = await fetch(recordedAudioUrl.value)
    const blob = await response.blob()

    // Determine file extension based on blob type
    const blobType = blob.type
    let extension = 'webm'
    if (blobType.includes('mp4') || blobType.includes('m4a')) {
      extension = 'm4a'
    } else if (blobType.includes('mpeg') || blobType.includes('mp3')) {
      extension = 'mp3'
    }

    let mimeType = blob.type
    if (mimeType.includes(';')) {
      mimeType = mimeType.split(';')[0].trim()
    }
    const fileName = `audio_${new Date().toISOString().replace(/[:.]/g, '-')}.${extension}`
    const file = new File([blob], fileName, { type: mimeType })

    console.log('File created:', { name: fileName, type: mimeType, size: blob.size })

    // Prepare upload data
    const uploadData = {
      nodeId: props.galleryItem.nodeId,
      mediaCategory: GALLERY_CATEGORIES.PROGRESS,
      caption: notes.value.length > 0 ? `Audio recording with ${notes.value.length} note(s)` : 'Audio recording',
      isPublic: true,
      sortOrder: 0,
      metadata: {
        captureSource: 'microphone',
        recordingDuration: recordingDuration.value,
        audioDuration: audioDuration.value,
        noteCount: notes.value.length,
        notes: notes.value
      }
    }

    console.log('Uploading audio...', uploadData)

    // Upload audio
    const uploadResult = await galleryStore.uploadSingleFile(file, uploadData)
    console.log('Upload result:', uploadResult)

    // Check for errors
    if (uploadResult?.errors && uploadResult.errors.length > 0) {
      const error = uploadResult.errors[0]
      console.error('Upload error:', error)
      throw new Error(error.error?.message || error.error || 'Upload failed')
    }

    // uploadSingleFile returns { results, errors }
    let audioRecCode
    if (uploadResult?.results && uploadResult.results.length > 0) {
      audioRecCode = uploadResult.results[0].recCode
    } else {
      console.error('Unexpected upload result structure:', uploadResult)
      throw new Error('Unable to get recCode from upload result')
    }

    console.log('Audio uploaded successfully:', audioRecCode)

    showSuccess(`Audio saved with ${notes.value.length} note(s)`)

    // Emit save event
    emit('save', {
      audioRecCode,
      notes: notes.value.length
    })

    // Clean up
    cleanup()
  } catch (error) {
    console.error('Error saving audio:', error)
    showError('Failed to save audio: ' + (error.message || 'Unknown error'))
  } finally {
    isSaving.value = false
  }
}

// Methods - Utility
const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const handleClose = () => {
  if (isRecording.value || isPaused.value) {
    $q.dialog({
      title: 'Stop Recording',
      message: 'Are you sure you want to stop and discard this recording?',
      cancel: true,
      persistent: true
    }).onOk(() => {
      cleanup()
      emit('close')
    })
  } else {
    cleanup()
    emit('close')
  }
}

const cleanup = () => {
  // Stop recording
  if (mediaRecorder.value && (isRecording.value || isPaused.value)) {
    mediaRecorder.value.stop()
  }

  // Stop all tracks
  if (mediaStream.value) {
    mediaStream.value.getTracks().forEach(track => track.stop())
  }

  // Clear timers and animations
  if (recordingTimer.value) {
    clearInterval(recordingTimer.value)
  }
  if (animationFrame.value) {
    cancelAnimationFrame(animationFrame.value)
  }

  // Disconnect and clean up audio nodes
  if (analyser.value) {
    try {
      analyser.value.disconnect()
      // eslint-disable-next-line no-unused-vars
    } catch (e) {
      // Ignore disconnect errors
    }
    analyser.value = null
  }

  if (mediaElementSource.value) {
    try {
      mediaElementSource.value.disconnect()
      // eslint-disable-next-line no-unused-vars
    } catch (e) {
      // Ignore disconnect errors
    }
    mediaElementSource.value = null
  }

  // Close audio context
  if (audioContext.value) {
    audioContext.value.close()
    audioContext.value = null
  }

  // Revoke blob URL
  if (recordedAudioUrl.value) {
    URL.revokeObjectURL(recordedAudioUrl.value)
  }

  // Reset state
  isRecording.value = false
  isPaused.value = false
  isPreview.value = false
  mediaStream.value = null
  mediaRecorder.value = null
  recordedChunks.value = []
  recordedAudioUrl.value = null
  recordingDuration.value = 0
  notes.value = []
}
</script>

<style lang="scss" scoped>
.fabric-audio-editor {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  color: white;
}

.title-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  min-height: 56px;
  z-index: 100;
}

.title-center-controls {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.title-right-actions {
  display: flex;
  gap: 4px;
}

.time-display {
  color: white;
  font-size: 16px;
  font-weight: 500;
  font-variant-numeric: tabular-nums;
  min-width: 80px;
  text-align: center;
}

.recording-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
}

.recording-dot {
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

.paused-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
}

.audio-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

// Start Recording View
.start-recording-view {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 32px;
  padding: 40px;
}

.audio-icon-wrapper {
  opacity: 0.6;
}

.start-button {
  font-size: 16px;
  padding: 12px 32px;
}

// Recording View
.recording-view {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  gap: 40px;
}

.waveform-canvas {
  width: 100%;
  max-width: 800px;
  height: 200px;
  border-radius: 12px;
  background: rgba(0, 0, 0, 0.3);
}

.recording-controls {
  display: flex;
  gap: 20px;
  align-items: center;
}

.control-button {
  width: 64px;
  height: 64px;
}

// Preview View
.preview-view {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 20px;
  gap: 20px;
  overflow-y: auto;
}

.preview-waveform-canvas {
  width: 100%;
  height: 120px;
  border-radius: 12px;
  background: rgba(0, 0, 0, 0.3);
}

.audio-timeline {
  position: relative;
  width: 100%;
  height: 6px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
  cursor: pointer;
  margin: 10px 0;
}

.timeline-progress {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: var(--q-primary);
  border-radius: 3px;
  transition: width 0.1s linear;
}

.timeline-marker {
  position: absolute;
  top: 50%;
  transform: translate(-50%, -50%);
  cursor: pointer;
  z-index: 10;
  background: white;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;

  &:hover {
    transform: translate(-50%, -50%) scale(1.2);
  }
}

.notes-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 16px;
  min-height: 200px;
}

.notes-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.notes-title {
  font-size: 16px;
  font-weight: 600;
  color: white;
}

.empty-notes {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  opacity: 0.5;
}

.notes-list {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  overflow: hidden;

  :deep(.q-item) {
    color: white;

    &:hover {
      background: rgba(255, 255, 255, 0.05);
    }
  }
}

.note-actions {
  display: flex;
  gap: 4px;
}

// Dark mode adjustments
body.body--dark {
  .fabric-audio-editor {
    background: linear-gradient(135deg, #0a0a0f 0%, #0d1117 100%);
  }
}

// Responsive
@media (max-width: 599px) {
  .title-bar {
    padding: 8px;
  }

  .time-display {
    font-size: 14px;
    min-width: 70px;
  }

  .start-recording-view {
    padding: 20px;
    gap: 24px;
  }

  .audio-icon-wrapper {
    :deep(.q-icon) {
      font-size: 80px;
    }
  }

  .recording-view {
    padding: 16px;
    gap: 24px;
  }

  .waveform-canvas {
    height: 150px;
  }

  .control-button {
    width: 56px;
    height: 56px;
  }

  .preview-view {
    padding: 16px;
  }

  .preview-waveform-canvas {
    height: 100px;
  }

  .notes-container {
    padding: 12px;
  }
}
</style>
