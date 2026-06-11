import { ref } from 'vue'

export function useIframeLoading(startPolling, reloadPractice) {
  const frameLoading = ref(true)

  const handleFrameLoad = () => {
    frameLoading.value = false
    startPolling()
  }

  const reloadFrame = () => {
    frameLoading.value = true
    reloadPractice()
  }

  return { frameLoading, handleFrameLoad, reloadFrame }
}
