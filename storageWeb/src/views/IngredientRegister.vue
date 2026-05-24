<script setup lang="ts">
import { ref } from 'vue'
import { cadastrarIngrediente } from '@/api/ingredientes'

const nome = ref('')
const tipo = ref('SECOS')
const quantidade = ref(0)
const compartimentoId = ref(1)
const responsavel = ref('')
const success = ref('')
const error = ref('')
const submitting = ref(false)

async function submit() {
  if (!nome.value || !responsavel.value || quantidade.value <= 0) {
    error.value = 'Preencha todos os campos obrigatórios.'
    return
  }
  submitting.value = true
  error.value = ''
  success.value = ''
  try {
    await cadastrarIngrediente({
      nome: nome.value,
      tipo: tipo.value,
      quantidade: quantidade.value,
      compartimentoId: compartimentoId.value,
      responsavel: responsavel.value
    })
    success.value = `Ingrediente "${nome.value}" cadastrado com sucesso!`
    nome.value = ''
    tipo.value = 'SECOS'
    quantidade.value = 0
    compartimentoId.value = 1
    responsavel.value = ''
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : 'Erro desconhecido'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="view">
    <h2>Cadastrar Ingrediente</h2>
    <form @submit.prevent="submit" class="form">
      <label>
        Nome *
        <input v-model="nome" required />
      </label>
      <label>
        Tipo
        <select v-model="tipo">
          <option value="SECOS">SECOS</option>
          <option value="LIQUIDOS">LIQUIDOS</option>
          <option value="REFRIGERADOS">REFRIGERADOS</option>
        </select>
      </label>
      <label>
        Quantidade *
        <input v-model.number="quantidade" type="number" min="1" required />
      </label>
      <label>
        Compartimento ID
        <input v-model.number="compartimentoId" type="number" min="1" />
      </label>
      <label>
        Responsável *
        <input v-model="responsavel" required />
      </label>
      <button type="submit" :disabled="submitting">
        {{ submitting ? 'Salvando...' : 'Cadastrar' }}
      </button>
    </form>
    <p v-if="success" class="success">{{ success }}</p>
    <p v-if="error" class="error">{{ error }}</p>
  </div>
</template>
