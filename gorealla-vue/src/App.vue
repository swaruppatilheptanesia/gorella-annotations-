<template>
  <div :style="rootStyle">
    <router-view />
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { Capacitor } from '@capacitor/core'
import { StatusBar, Style } from '@capacitor/status-bar'
import { useSafeArea } from './composables/useSafeArea'

const { safeAreaTop, safeAreaBottom } = useSafeArea()

// Apply safe area as CSS variables to the root element
const rootStyle = computed(() => ({
  '--safe-area-top': `${safeAreaTop.value}px`,
  '--safe-area-bottom': `${safeAreaBottom.value}px`
}))

onMounted(async () => {
  // Configure StatusBar for mobile devices
  if (Capacitor.isNativePlatform()) {
    try {
      // Set status bar style to dark (white text)
      await StatusBar.setStyle({ style: Style.Dark })

      // Set background color to match your header color (#1A2B05 - green-10)
      await StatusBar.setBackgroundColor({ color: '#1A2B05' })

      // Disable overlay mode to prevent content from going behind status bar
      await StatusBar.setOverlaysWebView({ overlay: true })

      console.log('StatusBar configured successfully')
    } catch (error) {
      console.error('StatusBar configuration error:', error)
    }
  }
})
</script>

<style>
/* Import safe area CSS */
@import './css/safe-area.css';
</style>
