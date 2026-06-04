import { afterEach, describe, expect, it, vi } from 'vitest'
import { continueGame, deleteSave, listSaves, loadAssets, loadSave, loadState, performAction, saveGame, startGame } from './api'

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('api', () => {
  it('calls state and asset endpoints', async () => {
    const fetchMock = vi.fn().mockResolvedValue({ ok: true, json: () => Promise.resolve({ ok: true }) })
    vi.stubGlobal('fetch', fetchMock)

    await loadState('zh-CN')
    await loadAssets()
    await startGame('en-US')
    await continueGame('zh-CN')
    await performAction('zh-CN', { type: 'LOOK' })
    await saveGame('en-US')
    await listSaves()
    await loadSave('zh-CN', 'slot one')
    await deleteSave('en-US', 'slot one')

    expect(fetchMock).toHaveBeenCalledWith('/api/game/state?locale=zh-CN', undefined)
    expect(fetchMock).toHaveBeenCalledWith('/assets/asset-manifest.json', undefined)
    expect(fetchMock).toHaveBeenCalledWith('/api/game/new?locale=en-US', { method: 'POST' })
    expect(fetchMock).toHaveBeenCalledWith('/api/game/continue?locale=zh-CN', { method: 'POST' })
    expect(fetchMock).toHaveBeenCalledWith('/api/game/saves', undefined)
    expect(fetchMock).toHaveBeenCalledWith('/api/game/saves/slot%20one/load?locale=zh-CN', { method: 'POST' })
    expect(fetchMock).toHaveBeenCalledWith('/api/game/saves/slot%20one?locale=en-US', { method: 'DELETE' })
    expect(fetchMock).toHaveBeenCalledTimes(9)
  })

  it('throws api errors', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false, statusText: 'Bad Request', json: () => Promise.resolve({ error: 'broken' }) }))
    await expect(loadState('zh-CN')).rejects.toThrow('broken')
  })

  it('prefers structured error keys', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false, statusText: 'Conflict', json: () => Promise.resolve({ code: 'ACTION_NOT_ALLOWED', messageKey: 'error.action.notAllowed' }) }))
    await expect(loadState('zh-CN')).rejects.toThrow('error.action.notAllowed')
  })
})
