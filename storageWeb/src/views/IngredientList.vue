<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { listarIngredientes } from '@/api/ingredientes'
import type { Ingrediente } from '@/api/types'

const ingredientes = ref<Ingrediente[]>([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    ingredientes.value = await listarIngredientes()
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : 'Erro desconhecido'
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="view">
    <h2>Ingredientes Cadastrados</h2>
    <p v-if="loading">Carregando...</p>
    <p v-else-if="error" class="error">{{ error }}</p>
    <p v-else-if="ingredientes.length === 0">Nenhum ingrediente cadastrado</p>
    <table v-else class="table">
      <thead>
        <tr>
          <th>ID</th>
          <th>Nome</th>
          <th>Tipo</th>
          <th>Quantidade</th>
          <th>Compartimento</th>
          <th>Responsável</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="ing in ingredientes" :key="ing.id">
          <td>{{ ing.id }}</td>
          <td>{{ ing.nome }}</td>
          <td>{{ ing.tipo }}</td>
          <td>{{ ing.quantidade }}</td>
          <td>{{ ing.compartimentoId }}</td>
          <td>{{ ing.responsavel }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
