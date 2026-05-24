<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { obterVolumePorTipo } from '@/api/ingredientes'
import type { VolumeResponse } from '@/api/types'

const volumes = ref<VolumeResponse[]>([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    volumes.value = await obterVolumePorTipo()
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : 'Erro desconhecido'
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="view">
    <h2>Volume por Tipo de Ingrediente</h2>
    <p v-if="loading">Carregando...</p>
    <p v-else-if="error" class="error">{{ error }}</p>
    <div v-else class="card-grid">
      <div v-for="v in volumes" :key="v.tipo" class="card">
        <strong>{{ v.tipo }}</strong>
        <span class="card-value">{{ v.total }}</span>
      </div>
    </div>
  </div>
</template>
