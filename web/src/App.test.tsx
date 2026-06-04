import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { App } from './App'
import * as api from './api'
import type { GameSnapshot } from './types'

vi.mock('./api', () => ({
  loadAssets: vi.fn(),
  loadState: vi.fn(),
  startGame: vi.fn(),
  continueGame: vi.fn(),
  performAction: vi.fn(),
  saveGame: vi.fn(),
  listSaves: vi.fn(),
  loadSave: vi.fn(),
  deleteSave: vi.fn(),
}))

const mockedApi = vi.mocked(api)

function snapshot(overrides: Partial<GameSnapshot> = {}): GameSnapshot {
  return {
    phase: 'EXPLORE',
    locale: 'zh-CN',
    menu: { hasSave: true, creatorUnlocked: false },
    room: {
      id: 'fate_hall',
      nameKey: 'room.fate_hall.name',
      descriptionKey: 'room.fate_hall.description',
      assetKey: 'scene.fate_hall',
      exits: ['north', 'east', 'south', 'west'],
    },
    player: { name: 'Adventurer', health: 24, maxHealth: 24, statuses: [] },
    inventory: [{ id: 'blank_dice', name: 'Blank Dice', nameKey: 'item.blank_dice', assetKey: 'item.blank_dice' }],
    map: [
      { id: 'fate_hall', nameKey: 'room.fate_hall.name', current: true, discovered: true, exits: ['north'] },
      { id: 'memory_library', nameKey: 'room.memory_library.name', current: false, discovered: false, exits: ['south'] },
    ],
    logs: ['You entered Fate Hall.'],
    availableActions: ['MOVE', 'LOOK', 'INSPECT', 'INVENTORY', 'MAP', 'SAVE'],
    puzzle: null,
    miniGame: null,
    miniGameOutcome: null,
    battle: null,
    choices: [],
    ending: null,
    flags: {},
    counters: {},
    ...overrides,
  }
}

beforeEach(() => {
  localStorage.clear()
  vi.clearAllMocks()
  mockedApi.loadAssets.mockResolvedValue({
    fallback: '/assets/scenes/scene-fallback.png',
    'cover.main': '/assets/cover/cover-key-visual.png',
    'scene.fate_hall': '/assets/scenes/scene-fallback.png',
    'minigame.dice.bg': '/assets/minigame/dice/minigame_dice_bg.png',
    'minigame.point.bg': '/assets/minigame/point/minigame_point_bg.png',
    'minigame.point.card': '/assets/minigame/point/minigame_point_card.png',
    'minigame.linkmatch.bg': '/assets/minigame/linkmatch/minigame_linkmatch_bg.png',
    'minigame.linkmatch.tile.a': '/assets/minigame/linkmatch/minigame_link_tile_a.png',
  })
  mockedApi.loadState.mockResolvedValue(snapshot({ phase: 'MAIN_MENU' }))
  mockedApi.startGame.mockResolvedValue(snapshot())
  mockedApi.continueGame.mockResolvedValue(snapshot())
  mockedApi.performAction.mockResolvedValue(snapshot())
  mockedApi.saveGame.mockResolvedValue(snapshot())
  mockedApi.listSaves.mockResolvedValue(['autosave'])
  mockedApi.loadSave.mockResolvedValue(snapshot())
  mockedApi.deleteSave.mockResolvedValue(snapshot())
})

describe('App', () => {
  it('opens the menu, toggles language, and starts a game', async () => {
    render(<App />)
    expect(await screen.findByText('开始新游戏')).toBeInTheDocument()

    fireEvent.click(screen.getByText('中文 | EN'))
    expect(await screen.findByText('NEW GAME')).toBeInTheDocument()

    fireEvent.click(screen.getByText('NEW GAME'))
    expect((await screen.findAllByText('Fate Hall')).length).toBeGreaterThan(1)
    expect(mockedApi.startGame).toHaveBeenCalledWith('en-US')
  })

  it('uses exploration actions, movement, overlays, and save', async () => {
    mockedApi.loadState.mockResolvedValue(snapshot())
    render(<App />)
    expect((await screen.findAllByText('命运大厅')).length).toBeGreaterThan(1)
    expect(document.querySelector('.boss-health')).not.toBeInTheDocument()

    fireEvent.click(screen.getByTitle('north'))
    await waitFor(() => expect(mockedApi.performAction).toHaveBeenCalledWith('zh-CN', { type: 'MOVE', payload: { direction: 'north' } }))

    fireEvent.click(screen.getAllByText('背包')[0])
    expect(screen.getAllByText('背包').length).toBeGreaterThan(1)
    fireEvent.click(screen.getByTitle('关闭'))

    fireEvent.click(screen.getByText('地图'))
    expect(screen.getByText('世界地图')).toBeInTheDocument()
    fireEvent.click(screen.getAllByText('存档').find((element) => element.tagName === 'BUTTON')!)
    fireEvent.click(screen.getByText(/存档 · 自动存档/))
    await waitFor(() => expect(mockedApi.saveGame).toHaveBeenCalled())
  })

  it('submits puzzle and minigame choices', async () => {
    mockedApi.loadState.mockResolvedValue(snapshot({
      puzzle: { id: 'mirror_number_door', promptKey: 'puzzle.mirror.prompt', options: ['18', '21'] },
    }))
    const { unmount } = render(<App />)
    expect(await screen.findByText('镜面要求你给出恰好的数字。')).toBeInTheDocument()
    fireEvent.click(screen.getByText('21'))
    await waitFor(() => expect(mockedApi.performAction).toHaveBeenCalledWith('zh-CN', { type: 'ANSWER', payload: { answer: '21' } }))
    unmount()

    mockedApi.loadState.mockResolvedValue(snapshot({
      miniGame: {
        id: 'dice_check',
        eventId: 'altar_dice_event',
        difficulty: 'normal',
        phase: 'ready',
        actions: ['roll', 'cancel'],
        state: { dice: [0, 0], total: 0 },
        deadlineEpochMillis: null,
      },
    }))
    render(<App />)
    expect(await screen.findByText('双骰判定')).toBeInTheDocument()
    fireEvent.click(screen.getByText('掷骰'))
    await waitFor(() => expect(mockedApi.performAction).toHaveBeenCalledWith('zh-CN', { type: 'MINI_GAME_INPUT', payload: { input: 'roll' } }))
  })

  it('renders point, link-match, and minigame outcome panels', async () => {
    mockedApi.loadState.mockResolvedValue(snapshot({
      miniGame: {
        id: 'point_game',
        eventId: 'mirror_room_event',
        difficulty: 'normal',
        phase: 'rolling',
        actions: ['lock', 'reroll', 'stand', 'cancel'],
        state: { playerDice: [2, 3, 4], mirrorDice: [1, 2, 3], locked: [false, false, false], playerTotal: 9, mirrorTotal: 6, rerollsRemaining: 2 },
        deadlineEpochMillis: null,
      },
    }))
    const { unmount } = render(<App />)
    expect(await screen.findByText('镜面拼点')).toBeInTheDocument()
    fireEvent.click(screen.getByText('Reroll'))
    await waitFor(() => expect(mockedApi.performAction).toHaveBeenCalledWith('zh-CN', { type: 'MINI_GAME_INPUT', payload: { input: 'reroll' } }))
    unmount()

    mockedApi.loadState.mockResolvedValue(snapshot({
      miniGame: {
        id: 'link_match',
        eventId: 'garden_link_event',
        difficulty: 'normal',
        phase: 'playing',
        actions: ['match', 'cancel'],
        state: { board: [[{ row: 0, col: 0, id: 'a1', symbol: 'a', empty: false }, { row: 0, col: 1, id: 'a2', symbol: 'a', empty: false }]] },
        deadlineEpochMillis: Date.now() + 90000,
      },
    }))
    render(<App />)
    expect(await screen.findByText('符文连线')).toBeInTheDocument()
    const tiles = screen.getAllByRole('button').filter((button) => button.className.includes('link-tile'))
    fireEvent.click(tiles[0])
    fireEvent.click(tiles[1])
    await waitFor(() => expect(mockedApi.performAction).toHaveBeenCalledWith('zh-CN', { type: 'MINI_GAME_INPUT', payload: { input: 'match', rowA: 0, colA: 0, rowB: 0, colB: 1 } }))
    unmount()

    mockedApi.loadState.mockResolvedValue(snapshot({
      miniGameOutcome: {
        id: 'dice_check',
        eventId: 'altar_dice_event',
        difficulty: 'normal',
        resultType: 'SUCCESS',
        score: 10,
        resolutionText: 'The altar is purified.',
        details: { total: 10 },
      },
    }))
    render(<App />)
    expect(await screen.findByText('SUCCESS')).toBeInTheDocument()
    fireEvent.click(screen.getByText('确认选择'))
    await waitFor(() => expect(mockedApi.performAction).toHaveBeenCalledWith('zh-CN', { type: 'ACK_MINI_GAME_RESULT' }))
  })

  it('renders battle actions and final choices', async () => {
    mockedApi.loadState.mockResolvedValue(snapshot({
      battle: { enemyName: 'Mirror King', enemyHealth: 12, enemyMaxHealth: 20, turn: 2, rolledBonus: 0, defending: false, traits: ['reflective'], lastAction: 'attack' },
    }))
    const { unmount } = render(<App />)
    expect(await screen.findByText('Mirror King')).toBeInTheDocument()
    expect(screen.getByAltText('Mirror King portrait')).toBeInTheDocument()
    expect(screen.getByText(/HP 12 \/ 20/)).toBeInTheDocument()
    await waitFor(() => expect(document.querySelector('.battle-panel.effect-attack')).toBeInTheDocument())
    fireEvent.click(screen.getByText('攻击'))
    await waitFor(() => expect(mockedApi.performAction).toHaveBeenCalledWith('zh-CN', { type: 'BATTLE_ACTION', payload: { action: 'attack' } }))
    unmount()

    mockedApi.loadState.mockResolvedValue(snapshot({
      phase: 'FINAL_CHOICE',
      choices: [
        { number: 1, id: 'sit_on_throne', labelKey: 'choice.sit_on_throne' },
        { number: 2, id: 'write_own_chapter', labelKey: 'choice.write_own_chapter' },
      ],
    }))
    render(<App />)
    expect(await screen.findByText('2. 书写自己的篇章')).toBeInTheDocument()
    fireEvent.click(screen.getByText('确认选择'))
    await waitFor(() => expect(mockedApi.performAction).toHaveBeenCalledWith('zh-CN', { type: 'CHOOSE_ENDING', payload: { choiceId: 'write_own_chapter' } }))
  })

  it('renders the ending cg and returns to the menu', async () => {
    mockedApi.loadState.mockResolvedValue(snapshot({
      ending: {
        id: 'write_own_chapter',
        titleKey: 'ending.write_own_chapter.title',
        descriptionKey: 'ending.write_own_chapter.description',
        assetKey: 'ending.write_own_chapter',
      },
    }))
    render(<App />)
    expect(await screen.findByText('书写自己的篇章')).toBeInTheDocument()
    fireEvent.click(screen.getByText('返回主菜单'))
    await waitFor(() => expect(mockedApi.performAction).toHaveBeenCalledWith('zh-CN', { type: 'BACK_TO_MENU' }))
  })
})
