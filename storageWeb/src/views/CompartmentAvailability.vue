<script setup lang="ts">
import { ref } from 'vue'
import {
  compartimentosDisponiveis,
  compartimentosDisponiveisParaVenda
} from '@/api/compartimentos'
import type { CompartimentoDisponivel } from '@/api/types'

const storageTipo = ref('SECOS')
const storageQuantidade = ref(0)
const storageResult = ref<CompartimentoDisponivel[]>([])
const storageLoading = ref(false)
const storageError = ref('')

const saleTipo = ref('SECOS')
const saleResult = ref<CompartimentoDisponivel[]>([])
const saleLoading = ref(false)
const saleError = ref('')

async function consultarStorage() {
  if (storageQuantidade.value <= 0) return
  storageLoading.value = true
  storageError.value = ''
  storageResult.value = []
  try {
    storageResult.value = await compartimentosDisponiveis(storageTipo.value, storageQuantidade.value)
  } catch (e: unknown) {
    storageError.value = e instanceof Error ? e.message : 'Erro desconhecido'
  } finally {
    storageLoading.value = false
  }
}

async function consultarVenda() {
  saleLoading.value = true
  saleError.value = ''
  saleResult.value = []
  try {
    saleResult.value = await compartimentosDisponiveisParaVenda(saleTipo.value)
  } catch (e: unknown) {
    saleError.value = e instanceof Error ? e.message : 'Erro desconhecido'
  } finally {
    saleLoading.value = false
  }
}
</script>

<template>
  <div class="view">
    <h2>Compartimentos Disponíveis</h2>

    <section class="section">
      <h3>Armazenar</h3>
      <form @submit.prevent="consultarStorage" class="form form-inline">
        <label>
          Tipo
          <select v-model="storageTipo">
            <option value="SECOS">SECOS</option>
            <option value="LIQUIDOS">LIQUIDOS</option>
            <option value="REFRIGERADOS">REFRIGERADOS</option>
          </select>
        </label>
        <label>
          Quantidade
          <input v-model.number="storageQuantidade" type="number" min="1" required />
        </label>
        <button type="submit" :disabled="storageLoading">Consultar</button>
      </form>
      <p v-if="storageLoading">Buscando...</p>
      <p v-else-if="storageError" class="error">{{ storageError }}</p>
      <p v-else-if="storageResult.length === 0">Nenhum compartimento disponível</p>
      <table v-else class="table">
        <thead>
          <tr><th>ID</th><th>Nome</th><th>Espaço Livre</th></tr>
        </thead>
        <tbody>
          <tr v-for="c in storageResult" :key="c.id">
            <td>{{ c.id }}</td>
            <td>{{ c.nome }}</td>
            <td>{{ c.espacoLivre }}</td>
          </tr>
        </tbody>
      </table>
    </section>

    <section class="section">
      <h3>Venda / Retirada</h3>
      <form @submit.prevent="consultarVenda" class="form form-inline">
        <label>
          Tipo
          <select v-model="saleTipo">
            <option value="SECOS">SECOS</option>
            <option value="LIQUIDOS">LIQUIDOS</option>
            <option value="REFRIGERADOS">REFRIGERADOS</option>
          </select>
        </label>
        <button type="submit" :disabled="saleLoading">Consultar</button>
      </form>
      <p v-if="saleLoading">Buscando...</p>
      <p v-else-if="saleError" class="error">{{ saleError }}</p>
      <p v-else-if="saleResult.length === 0">Nenhum compartimento disponível</p>
      <table v-else class="table">
        <thead>
          <tr><th>ID</th><th>Nome</th><th>Quantidade Atual</th><th>Espaço Livre</th></tr>
        </thead>
        <tbody>
          <tr v-for="c in saleResult" :key="c.id">
            <td>{{ c.id }}</td>
            <td>{{ c.nome }}</td>
            <td>{{ c.quantidadeAtual }}</td>
            <td>{{ c.espacoLivre }}</td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>
