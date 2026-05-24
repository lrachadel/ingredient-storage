export interface Ingrediente {
  id: number
  nome: string
  tipo: 'SECOS' | 'LIQUIDOS' | 'REFRIGERADOS'
  quantidade: number
  compartimentoId: number
  responsavel: string
  dataCriacao?: string
}

export interface IngredienteRequest {
  nome: string
  tipo: string
  quantidade: number
  compartimentoId: number
  responsavel: string
}

export interface RetiradaRequest {
  quantidade: number
  responsavel: string
}

export interface CompartimentoDisponivel {
  id: number
  nome: string
  tipoAtual: string | null
  quantidadeAtual: number
  espacoLivre: number
}

export interface VolumeResponse {
  tipo: string
  total: number
}

export interface HistoricoMovimentacao {
  id: number
  ingredienteId: number
  ingredienteNome: string
  tipoOperacao: 'ENTRADA' | 'SAIDA'
  quantidade: number
  responsavel: string
  dataHora: string
}

export interface ApiError {
  status: number
  message: string
  timestamp: string
}
