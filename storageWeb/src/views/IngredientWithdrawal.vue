<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { retirarIngrediente, listarIngredientes } from '@/api/ingredientes'
import type { Ingrediente } from '@/api/types'

const ingredientes = ref<Ingrediente[]>([])
const selectedId = ref<number | null>(null)
const filterText = ref('')
const quantidade = ref(0)
const responsavel = ref('')
const success = ref('')
const error = ref('')
const submitting = ref(false)

const filteredIngredientes = computed(() => {
  if (!filterText.value) return ingredientes.value
  const term = filterText.value.toLowerCase()
  return ingredientes.value.filter(i => i.nome.toLowerCase().includes(term))
})

onMounted(async () => {
  try {
    ingredientes.value = await listarIngredientes()
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : 'Erro ao carregar ingredientes'
  }
})

async function submit() {
  if (!selectedId.value || !responsavel.value || quantidade.value <= 0) {
    error.value = 'Preencha todos os campos obrigatórios.'
    return
  }
  submitting.value = true
  error.value = ''
  success.value = ''
  try {
    const result = await retirarIngrediente(selectedId.value, {
      quantidade: quantidade.value,
      responsavel: responsavel.value
    })
    success.value = `Retirada realizada! Novo saldo: ${result.quantidade}`
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : 'Erro desconhecido'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="view">
    <h2>Retirar Ingrediente</h2>
    <form @submit.prevent="submit" class="form">
      <label>
        Filtrar
        <input v-model="filterText" placeholder="Digite para filtrar..." />
      </label>
      <label>
        Ingrediente *
        <select v-model="selectedId" required>
          <option disabled value="">Selecione um ingrediente</option>
          <option v-for="ing in filteredIngredientes" :key="ing.id" :value="ing.id">
            {{ ing.nome }} ({{ ing.tipo }} — {{ ing.quantidade }} disp.)
          </option>
        </select>
      </label>
      <label>
        Quantidade *
        <input v-model.number="quantidade" type="number" min="1" required />
      </label>
      <label>
        Responsável *
        <input v-model="responsavel" required />
      </label>
      <button type="submit" :disabled="submitting">
        {{ submitting ? 'Processando...' : 'Retirar' }}
      </button>
    </form>
    <p v-if="success" class="success">{{ success }}</p>
    <p v-if="error" class="error">{{ error }}</p>
  </div>
</template>
