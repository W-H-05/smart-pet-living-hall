<template>
  <span>{{ displayValue }}</span>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'

const props = defineProps<{ endVal: number; duration?: number }>()
const displayValue = ref(0)

function animate() {
  const target = props.endVal || 0
  const dur = (props.duration || 1.5) * 1000
  const steps = 40
  const step = target / steps
  const interval = dur / steps
  let i = 0
  const timer = setInterval(() => {
    i++
    displayValue.value = Math.round(step * i)
    if (i >= steps) {
      displayValue.value = target
      clearInterval(timer)
    }
  }, interval)
}

onMounted(animate)
watch(() => props.endVal, animate)
</script>