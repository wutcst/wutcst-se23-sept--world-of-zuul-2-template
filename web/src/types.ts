export type Locale = 'zh-CN' | 'en-US'
export type Overlay = 'inventory' | 'map' | 'clues' | 'status' | 'saves' | null

export interface MenuView {
  hasSave: boolean
  creatorUnlocked: boolean
}

export interface RoomView {
  id: string
  nameKey: string
  descriptionKey: string
  assetKey: string
  exits: string[]
}

export interface PlayerView {
  name: string
  health: number
  maxHealth: number
  statuses: string[]
}

export interface ItemView {
  id: string
  name: string
  nameKey: string
  assetKey: string
}

export interface MapNodeView {
  id: string
  nameKey: string
  current: boolean
  discovered: boolean
  exits: string[]
}

export interface PuzzleView {
  id: string
  promptKey: string
  options: string[]
}

export interface MiniGameView {
  id: string
  eventId: string
  difficulty: string
  phase: string
  actions: string[]
  state: Record<string, unknown>
  deadlineEpochMillis?: number | null
}

export interface MiniGameOutcomeView {
  id: string
  eventId: string
  difficulty: string
  resultType: string
  score: number
  resolutionText: string
  details: Record<string, unknown>
}

export interface BattleView {
  enemyName: string
  enemyHealth: number
  enemyMaxHealth: number
  turn: number
  rolledBonus: number
  defending: boolean
  traits: string[]
  lastAction?: string
}

export interface ChoiceView {
  number: number
  id: string
  labelKey: string
}

export interface EndingView {
  id: string
  titleKey: string
  descriptionKey: string
  assetKey: string
}

export interface GameSnapshot {
  phase: string
  locale: Locale
  menu: MenuView
  room: RoomView
  player: PlayerView
  inventory: ItemView[]
  map: MapNodeView[]
  logs: string[]
  availableActions: string[]
  puzzle: PuzzleView | null
  miniGame: MiniGameView | null
  miniGameOutcome: MiniGameOutcomeView | null
  battle: BattleView | null
  choices: ChoiceView[]
  ending: EndingView | null
  flags: Record<string, boolean>
  counters: Record<string, number>
}

export interface ApiErrorBody {
  error?: string
  code?: string
  messageKey?: string
}

export interface ActionRequest {
  type: string
  payload?: Record<string, unknown>
}

export type AssetManifest = Record<string, string>
