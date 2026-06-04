import type { ActionRequest, ApiErrorBody, AssetManifest, GameSnapshot, Locale } from './types'

const jsonHeaders = { 'Content-Type': 'application/json' }

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(path, init)
  if (!response.ok) {
    const body = await response.json().catch(() => ({ error: response.statusText })) as ApiErrorBody
    throw new Error(body.messageKey ?? body.error ?? response.statusText)
  }
  return response.json() as Promise<T>
}

export function loadState(locale: Locale): Promise<GameSnapshot> {
  return request(`/api/game/state?locale=${locale}`)
}

export function startGame(locale: Locale): Promise<GameSnapshot> {
  return request(`/api/game/new?locale=${locale}`, { method: 'POST' })
}

export function continueGame(locale: Locale): Promise<GameSnapshot> {
  return request(`/api/game/continue?locale=${locale}`, { method: 'POST' })
}

export function performAction(locale: Locale, action: ActionRequest): Promise<GameSnapshot> {
  return request(`/api/game/actions?locale=${locale}`, {
    method: 'POST',
    headers: jsonHeaders,
    body: JSON.stringify(action),
  })
}

export function saveGame(locale: Locale, id = 'autosave'): Promise<GameSnapshot> {
  return request(`/api/game/saves?locale=${locale}`, {
    method: 'POST',
    headers: jsonHeaders,
    body: JSON.stringify({ id }),
  })
}

export function listSaves(): Promise<string[]> {
  return request('/api/game/saves')
}

export function loadSave(locale: Locale, id: string): Promise<GameSnapshot> {
  return request(`/api/game/saves/${encodeURIComponent(id)}/load?locale=${locale}`, { method: 'POST' })
}

export function deleteSave(locale: Locale, id: string): Promise<GameSnapshot> {
  return request(`/api/game/saves/${encodeURIComponent(id)}?locale=${locale}`, { method: 'DELETE' })
}

export function loadAssets(): Promise<AssetManifest> {
  return request('/assets/asset-manifest.json')
}
