import type { ApiError } from './types'

export class ApiRequestError extends Error {
  status: number
  constructor(status: number, message: string) {
    super(message)
    this.status = status
    this.name = 'ApiRequestError'
  }
}

const BASE = '/api'

export async function apiFetch<T>(
  path: string,
  options?: RequestInit
): Promise<T> {
  const url = `${BASE}${path}`
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json', ...options?.headers },
    ...options
  })

  if (!res.ok) {
    let message = `Erro ${res.status}`
    try {
      const errorBody: ApiError = await res.json()
      message = errorBody.message
    } catch {}
    throw new ApiRequestError(res.status, message)
  }

  if (res.status === 204) return undefined as T
  return res.json()
}

export function buildQuery(params: Record<string, string | number>): string {
  const qs = new URLSearchParams()
  for (const [key, val] of Object.entries(params)) {
    if (val !== undefined && val !== null && val !== '') {
      qs.set(key, String(val))
    }
  }
  const str = qs.toString()
  return str ? `?${str}` : ''
}
