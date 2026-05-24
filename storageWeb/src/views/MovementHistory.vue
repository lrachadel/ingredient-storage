<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { listarHistorico } from '@/api/historico'
import type { HistoricoMovimentacao } from '@/api/types'

const historico = ref<HistoricoMovimentacao[]>([])
const loading = ref(true)
const error = ref('')
const order = ref<'asc' | 'desc'>('desc')

async function fetch(sortBy?: string, ord?: 'asc' | 'desc') {
  loading.value = true
  error.value = ''
  try {
    historico.value = await listarHistorico(sortBy, ord)
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : 'Erro desconhecido'
  } finally {
    loading.value = false
  }
}

function toggleOrder() {
  order.value = order.value === 'desc' ? 'asc' : 'desc'
  fetch('dataHora', order.value)
}

onMounted(() => fetch())
</script>

<template>
  <div class="view">
    <h2>Histórico de Movimentações</h2>
    <button class="btn" @click="toggleOrder">
      Ordenar: {{ order === 'desc' ? 'Mais recentes primeiro' : 'Mais antigas primeiro' }}
    </button>

    <p v-if="loading">Carregando...</p>
    <p v-else-if="error" class="error">{{ error }}</p>
    <p v-else-if="historico.length === 0">Nenhum movimento registrado</p>
    <table v-else class="table">
      <thead>
        <tr>
          <th>Data/Hora</th>
          <th>Ingrediente</th>
          <th>Operação</th>
          <th>Quantidade</th>
          <th>Responsável</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="m in historico" :key="m.id">
          <td>{{ new Date(m.dataHora).toLocaleString('pt-BR') }}</td>
          <td>{{ m.ingredienteNome }}</td>
          <td>
            <span :class="m.tipoOperacao === 'ENTRADA' ? 'tag-entrada' : 'tag-saida'">
              {{ m.tipoOperacao === 'ENTRADA' ? 'Entrada' : 'Saída' }}
            </span>
          </td>
          <td>{{ m.quantidade }}</td>
          <td>{{ m.responsavel }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
