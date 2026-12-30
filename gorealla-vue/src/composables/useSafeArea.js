import { ref, onMounted } from 'vue'
import { Capacitor } from '@capacitor/core'
import { StatusBar } from '@capacitor/status-bar'

export function useSafeArea() {
  const safeAreaTop = ref(0)
  const safeAreaBottom = ref(0)
  const isNative = Capacitor.isNativePlatform()

  const getSafeAreaInsets = async () => {
    if (!isNative) {
      safeAreaTop.value = 0
      safeAreaBottom.value = 0
      return
    }

    try {
      // Get status bar info
      const info = await StatusBar.getInfo()

      // On Android, the status bar height is typically between 24-48px
      // We use the visible property to determine if we need padding
      if (info.visible) {
        // StatusBar height varies by device, typical values:
        // - Normal density: 24px
        // - High density: 25-27px
        // - Extra high density: 38-48px
        // We'll use a standard 40px which works for most devices
        safeAreaTop.value = 40
      } else {
        safeAreaTop.value = 0
      }

      // For bottom navigation bar (if needed)
      safeAreaBottom.value = 0

      console.log('Safe area insets calculated:', {
        top: safeAreaTop.value,
        bottom: safeAreaBottom.value,
        isVisible: info.visible
      })
    } catch (error) {
      console.error('Error getting safe area insets:', error)
      // Fallback to standard values
      safeAreaTop.value = isNative ? 40 : 0
      safeAreaBottom.value = 0
    }
  }

  onMounted(() => {
    getSafeAreaInsets()
  })

  return {
    safeAreaTop,
    safeAreaBottom,
    isNative
  }
}
