import { apiFetch, buildQuery } from './client'
import type { HistoricoMovimentacao } from './types'

export function listarHistorico(
  sortBy?: string,
  order?: 'asc' | 'desc'
): Promise<HistoricoMovimentacao[]> {
  const qs = buildQuery({ sortBy: sortBy || 'dataHora', order: order || 'desc' })
  return apiFetch<HistoricoMovimentacao[]>(`/historico${qs}`)
}
