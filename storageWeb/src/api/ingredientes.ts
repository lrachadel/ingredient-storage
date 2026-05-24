import { apiFetch, buildQuery } from './client'
import type { Ingrediente, IngredienteRequest, RetiradaRequest, VolumeResponse } from './types'

export function listarIngredientes(): Promise<Ingrediente[]> {
  return apiFetch<Ingrediente[]>('/ingredientes')
}

export function obterIngrediente(id: number): Promise<Ingrediente> {
  return apiFetch<Ingrediente>(`/ingredientes/${id}`)
}

export function cadastrarIngrediente(data: IngredienteRequest): Promise<Ingrediente> {
  return apiFetch<Ingrediente>('/ingredientes', {
    method: 'POST',
    body: JSON.stringify(data)
  })
}

export function retirarIngrediente(id: number, data: RetiradaRequest): Promise<Ingrediente> {
  return apiFetch<Ingrediente>(`/ingredientes/${id}/retirada`, {
    method: 'POST',
    body: JSON.stringify(data)
  })
}

export function obterVolumePorTipo(): Promise<VolumeResponse[]> {
  return apiFetch<VolumeResponse[]>('/ingredientes/volume')
}
