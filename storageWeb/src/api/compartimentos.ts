import { apiFetch, buildQuery } from './client'
import type { CompartimentoDisponivel } from './types'

export function compartimentosDisponiveis(
  tipo: string,
  quantidade: number
): Promise<CompartimentoDisponivel[]> {
  const qs = buildQuery({ tipo, quantidade })
  return apiFetch<CompartimentoDisponivel[]>(`/compartimentos/disponiveis${qs}`)
}

export function compartimentosDisponiveisParaVenda(
  tipo: string
): Promise<CompartimentoDisponivel[]> {
  const qs = buildQuery({ tipo })
  return apiFetch<CompartimentoDisponivel[]>(`/compartimentos/disponiveis-para-venda${qs}`)
}
