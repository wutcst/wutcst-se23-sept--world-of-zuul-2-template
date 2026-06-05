import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Archive,
  Backpack,
  BookOpen,
  ChevronRight,
  CircleHelp,
  Compass,
  Dices,
  Eye,
  Flag,
  Footprints,
  Gem,
  Heart,
  Languages,
  LockKeyhole,
  Map,
  Menu,
  Save,
  Search,
  Settings,
  Shield,
  Sparkles,
  Swords,
  Volume2,
  X,
} from 'lucide-react'
import * as api from './api'
import { translate } from './i18n'
import type { ActionRequest, AssetManifest, GameSnapshot, ItemView, Locale, Overlay } from './types'

const DEFAULT_ASSETS: AssetManifest = {
  fallback: '/assets/scenes/scene-fallback.png',
  'cover.main': '/assets/cover/cover-key-visual.png',
}

const OVERLAY_TABS: Exclude<Overlay, null>[] = ['inventory', 'map', 'clues', 'status', 'saves']
const DIRECTIONS = ['north', 'west', 'east', 'south'] as const

function rememberedLocale(): Locale {
  return localStorage.getItem('zuul.locale') === 'en-US' ? 'en-US' : 'zh-CN'
}

export function App() {
  const [locale, setLocale] = useState<Locale>(rememberedLocale)
  const [snapshot, setSnapshot] = useState<GameSnapshot | null>(null)
  const [assets, setAssets] = useState<AssetManifest>(DEFAULT_ASSETS)
  const [overlay, setOverlay] = useState<Overlay>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const t = useCallback((key: string) => translate(locale, key), [locale])

  useEffect(() => {
    localStorage.setItem('zuul.locale', locale)
    let active = true
    setLoading(true)
    Promise.all([api.loadAssets(), api.loadState(locale)])
      .then(([manifest, state]) => {
        if (!active) return
        setAssets({ ...DEFAULT_ASSETS, ...manifest })
        setSnapshot(state)
        setError('')
      })
      .catch((reason: Error) => {
        if (active) setError(reason.message)
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [locale])

  const update = useCallback(async (task: Promise<GameSnapshot>) => {
    setLoading(true)
    try {
      const state = await task
      setSnapshot(state)
      setError('')
      return state
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : String(reason))
      return null
    } finally {
      setLoading(false)
    }
  }, [])

  const act = useCallback((action: ActionRequest) => update(api.performAction(locale, action)), [locale, update])
  const toggleLocale = useCallback(() => setLocale((current) => (current === 'zh-CN' ? 'en-US' : 'zh-CN')), [])

  if (!snapshot) {
    return <LoadingScreen error={error} retry={() => setLocale((current) => current)} />
  }

  if (snapshot.phase === 'MAIN_MENU') {
    return (
      <MainMenu
        assets={assets}
        snapshot={snapshot}
        t={t}
        locale={locale}
        loading={loading}
        error={error}
        toggleLocale={toggleLocale}
        onNew={() => update(api.startGame(locale))}
        onContinue={() => update(api.continueGame(locale))}
      />
    )
  }

  return (
    <GameScreen
      assets={assets}
      snapshot={snapshot}
      locale={locale}
      t={t}
      overlay={overlay}
      loading={loading}
      error={error}
      toggleLocale={toggleLocale}
      setOverlay={setOverlay}
      act={act}
      save={() => update(api.saveGame(locale))}
    />
  )
}

function LoadingScreen({ error, retry }: { error: string; retry: () => void }) {
  return (
    <main className="loading-screen">
      <div className="loading-mark"><Dices size={32} /></div>
      <h1>WORLD OF ZUUL</h1>
      <p>{error || 'Loading uncertain fate...'}</p>
      {error ? <button className="text-command" onClick={retry}>Retry</button> : null}
    </main>
  )
}

interface MainMenuProps {
  assets: AssetManifest
  snapshot: GameSnapshot
  locale: Locale
  t: (key: string) => string
  loading: boolean
  error: string
  toggleLocale: () => void
  onNew: () => void
  onContinue: () => void
}

function MainMenu({ assets, snapshot, locale, t, loading, error, toggleLocale, onNew, onContinue }: MainMenuProps) {
  return (
    <main className="menu-screen" style={{ backgroundImage: `url("${assets['cover.main']}")` }}>
      <div className="menu-vignette" />
      <section className="menu-content">
        <header className="brand brand-menu">
          <h1>WORLD <small>OF</small> ZUUL</h1>
          <p>{t('brand.subtitle')}</p>
        </header>
        <nav className="menu-actions" aria-label="Main menu">
          <MenuButton icon={<Sparkles />} label={t('menu.new')} onClick={onNew} disabled={loading} primary />
          <MenuButton
            icon={<Compass />}
            label={t('menu.continue')}
            detail={snapshot.menu.hasSave ? t('menu.autosave') : undefined}
            onClick={onContinue}
            disabled={!snapshot.menu.hasSave || loading}
          />
          <MenuButton icon={<BookOpen />} label={t('menu.chapters')} disabled={!snapshot.menu.creatorUnlocked} />
          <MenuButton icon={<Archive />} label={t('menu.archive')} />
          <MenuButton icon={<Settings />} label={t('menu.settings')} />
          <MenuButton icon={<Flag />} label={t('menu.quit')} />
        </nav>
        <footer className="menu-footer">
          <span>v1.0.0</span>
          <button onClick={toggleLocale}><Languages size={16} /> {locale === 'zh-CN' ? '中文 | EN' : 'ZH | English'}</button>
        </footer>
        {error ? <p className="error-banner">{error}</p> : null}
      </section>
    </main>
  )
}

function MenuButton({ icon, label, detail, onClick, disabled, primary }: {
  icon: React.ReactNode
  label: string
  detail?: string
  onClick?: () => void
  disabled?: boolean
  primary?: boolean
}) {
  return (
    <button className={`menu-button ${primary ? 'is-primary' : ''}`} onClick={onClick} disabled={disabled}>
      {icon}
      <span>
        <strong>{label}</strong>
        {detail ? <small>{detail}</small> : null}
      </span>
      {disabled ? <LockKeyhole className="button-tail" size={18} /> : <ChevronRight className="button-tail" size={18} />}
    </button>
  )
}

interface GameScreenProps {
  assets: AssetManifest
  snapshot: GameSnapshot
  locale: Locale
  t: (key: string) => string
  overlay: Overlay
  loading: boolean
  error: string
  toggleLocale: () => void
  setOverlay: (overlay: Overlay) => void
  act: (action: ActionRequest) => Promise<GameSnapshot | null>
  save: () => Promise<GameSnapshot | null>
}

function GameScreen(props: GameScreenProps) {
  const { assets, snapshot, locale, t, overlay, loading, error, toggleLocale, setOverlay, act, save } = props
  const scene = assets[snapshot.room.assetKey] ?? assets.fallback
  const roomName = t(snapshot.room.nameKey)
  const healthRatio = Math.max(0, Math.min(1, snapshot.player.health / snapshot.player.maxHealth))
  const move = (direction: string) => act({ type: 'MOVE', payload: { direction } })

  return (
    <main className={`game-shell ${loading ? 'is-loading' : ''}`}>
      <div className="scene-art" style={{ backgroundImage: `url("${scene}")` }} />
      <div className="scene-shade" />
      <TopHud snapshot={snapshot} roomName={roomName} healthRatio={healthRatio} />
      <UtilityRail
        locale={locale}
        t={t}
        toggleLocale={toggleLocale}
        onOverlay={setOverlay}
        onMenu={() => act({ type: 'BACK_TO_MENU' })}
      />

      {snapshot.ending ? <EndingPanel assets={assets} ending={snapshot.ending} t={t} onMenu={() => act({ type: 'BACK_TO_MENU' })} /> : null}
      {snapshot.battle ? <BattlePanel assets={assets} snapshot={snapshot} t={t} act={act} /> : null}
      {snapshot.choices.length ? <FinalChoicePanel snapshot={snapshot} t={t} act={act} /> : null}
      {overlay ? <OverlayPanel assets={assets} locale={locale} overlay={overlay} snapshot={snapshot} t={t} setOverlay={setOverlay} save={save} act={act} /> : null}
      {snapshot.puzzle && !snapshot.miniGame ? <PuzzlePanel snapshot={snapshot} t={t} act={act} /> : null}
      {snapshot.miniGame ? <MiniGamePanel assets={assets} snapshot={snapshot} t={t} act={act} /> : null}
      {snapshot.miniGameOutcome ? <MiniGameOutcomePanel assets={assets} snapshot={snapshot} t={t} act={act} /> : null}

      <section className="bottom-deck">
        <article className="narrative-panel">
          <h2>{roomName}</h2>
          <p>{t(snapshot.room.descriptionKey)}</p>
          <ActionBar t={t} setOverlay={setOverlay} act={act} save={save} />
        </article>
        <DirectionPad exits={snapshot.room.exits} move={move} />
        <EventLog logs={snapshot.logs} t={t} />
      </section>
      {error ? <p className="error-banner game-error">{error}</p> : null}
    </main>
  )
}

function TopHud({ snapshot, roomName, healthRatio }: { snapshot: GameSnapshot; roomName: string; healthRatio: number }) {
  return (
    <header className="top-hud">
      <div className="brand brand-compact"><strong>WORLD <small>OF</small> ZUUL</strong><span>UNCERTAIN FATE</span></div>
      <div className="health-box"><Heart size={16} fill="currentColor" /><span>HP {snapshot.player.health} / {snapshot.player.maxHealth}</span><i><b style={{ width: `${healthRatio * 100}%` }} /></i></div>
      <div className="room-label"><Sparkles size={16} /> {roomName} <Sparkles size={16} /></div>
      <div className="key-slots">
        {snapshot.inventory.slice(0, 3).map((item) => <span key={item.id} title={item.name}><Gem size={16} /> 1</span>)}
      </div>
    </header>
  )
}

function UtilityRail({ locale, t, toggleLocale, onOverlay, onMenu }: {
  locale: Locale
  t: (key: string) => string
  toggleLocale: () => void
  onOverlay: (overlay: Overlay) => void
  onMenu: () => void
}) {
  return (
    <aside className="utility-rail">
      <RailButton icon={<Settings />} label={t('menu.settings')} />
      <RailButton icon={<Volume2 />} label="SOUND" />
      <RailButton icon={<Archive />} label={t('menu.archive')} />
      <RailButton icon={<Backpack />} label={t('action.inventory')} onClick={() => onOverlay('inventory')} />
      <RailButton icon={<Languages />} label={locale === 'zh-CN' ? 'EN' : '中文'} onClick={toggleLocale} />
      <RailButton icon={<Menu />} label="MENU" onClick={onMenu} />
    </aside>
  )
}

function RailButton({ icon, label, onClick }: { icon: React.ReactNode; label: string; onClick?: () => void }) {
  return <button className="rail-button" onClick={onClick}>{icon}<span>{label}</span></button>
}

function ActionBar({ t, setOverlay, act, save }: {
  t: (key: string) => string
  setOverlay: (overlay: Overlay) => void
  act: (action: ActionRequest) => Promise<GameSnapshot | null>
  save: () => Promise<GameSnapshot | null>
}) {
  return (
    <nav className="action-bar" aria-label="Actions">
      <ActionButton icon={<Eye />} label={t('action.look')} onClick={() => act({ type: 'LOOK' })} />
      <ActionButton icon={<Search />} label={t('action.inspect')} onClick={() => act({ type: 'INSPECT' })} />
      <ActionButton icon={<Backpack />} label={t('action.inventory')} onClick={() => setOverlay('inventory')} />
      <ActionButton icon={<Map />} label={t('action.map')} onClick={() => setOverlay('map')} />
      <ActionButton icon={<BookOpen />} label={t('action.clues')} onClick={() => setOverlay('clues')} />
      <ActionButton icon={<Save />} label={t('action.save')} onClick={save} />
    </nav>
  )
}

function ActionButton({ icon, label, onClick }: { icon: React.ReactNode; label: string; onClick: () => void }) {
  return <button className="action-button" onClick={onClick}>{icon}<span>{label}</span></button>
}

function DirectionPad({ exits, move }: { exits: string[]; move: (direction: string) => void }) {
  return (
    <nav className="direction-pad" aria-label="Directions">
      {DIRECTIONS.map((direction) => (
        <button
          key={direction}
          className={`direction direction-${direction}`}
          disabled={!exits.includes(direction)}
          onClick={() => move(direction)}
          title={direction}
        >
          {direction[0].toUpperCase()}
        </button>
      ))}
      <Compass className="direction-center" size={18} />
    </nav>
  )
}

function EventLog({ logs, t }: { logs: string[]; t: (key: string) => string }) {
  return (
    <aside className="event-log">
      <h3>{t('label.eventLog')}</h3>
      <ul>
        {logs.slice(-4).map((line, index) => <li key={`${index}-${line}`}>{line}</li>)}
      </ul>
    </aside>
  )
}

function OverlayPanel({ assets, locale, overlay, snapshot, t, setOverlay, save, act }: {
  assets: AssetManifest
  locale: Locale
  overlay: Exclude<Overlay, null>
  snapshot: GameSnapshot
  t: (key: string) => string
  setOverlay: (overlay: Overlay) => void
  save: () => Promise<GameSnapshot | null>
  act: (action: ActionRequest) => Promise<GameSnapshot | null>
}) {
  return (
    <section className="overlay-panel">
      <header>
        <nav>
          {OVERLAY_TABS.map((tab) => <button key={tab} className={tab === overlay ? 'selected' : ''} onClick={() => setOverlay(tab)}>{t(`overlay.${tab}`)}</button>)}
        </nav>
        <button className="icon-button" onClick={() => setOverlay(null)} title={t('action.close')}><X /></button>
      </header>
      {overlay === 'inventory' ? <InventoryPanel assets={assets} inventory={snapshot.inventory} t={t} act={act} /> : null}
      {overlay === 'map' ? <MapPanel assets={assets} nodes={snapshot.map} t={t} /> : null}
      {overlay === 'clues' ? <TextList title={t('action.clues')} values={snapshot.logs} empty={t('label.noClues')} /> : null}
      {overlay === 'status' ? <StatusPanel snapshot={snapshot} /> : null}
      {overlay === 'saves' ? <SavePanel locale={locale} t={t} save={save} /> : null}
    </section>
  )
}

function InventoryPanel({ assets, inventory, t, act }: {
  assets: AssetManifest
  inventory: ItemView[]
  t: (key: string) => string
  act: (action: ActionRequest) => Promise<GameSnapshot | null>
}) {
  const [selected, setSelected] = useState<ItemView | null>(inventory[0] ?? null)
  const slots = useMemo(() => Array.from({ length: 16 }, (_, index) => inventory[index] ?? null), [inventory])
  return (
    <div className="inventory-layout">
      <div>
        <h2>{t('overlay.inventory')}</h2>
        <div className="inventory-grid">
          {slots.map((item, index) => (
            <button key={item?.id ?? index} className={selected?.id === item?.id ? 'selected' : ''} disabled={!item} onClick={() => setSelected(item)}>
              {item ? <><img src={assets[item.assetKey] ?? assets.fallback} alt="" /><span>{t(item.nameKey)}</span></> : <i />}
            </button>
          ))}
        </div>
      </div>
      <article className="item-detail">
        {selected ? <><img src={assets[selected.assetKey] ?? assets.fallback} alt="" /><h2>{t(selected.nameKey)}</h2><p>{selected.id.replaceAll('_', ' ')}</p><small>{t('label.keyItems')}</small><button className="primary-command" onClick={() => act({ type: 'USE_ITEM', payload: { itemId: selected.id } })}>{t('action.use')}</button></> : <p>{t('label.noItems')}</p>}
      </article>
    </div>
  )
}

function MapPanel({ assets, nodes, t }: { assets: AssetManifest; nodes: GameSnapshot['map']; t: (key: string) => string }) {
  return (
    <div className="map-layout">
      <h2>{t('label.worldMap')}</h2>
      <div className="node-map" style={{ backgroundImage: `url("${assets['map.world'] ?? assets.fallback}")` }}>
        {nodes.map((node) => <div key={node.id} className={`map-node ${node.current ? 'current' : ''} ${node.discovered ? 'discovered' : 'locked'}`}><Compass /><span>{t(node.nameKey)}</span></div>)}
      </div>
    </div>
  )
}

function TextList({ title, values, empty }: { title: string; values: string[]; empty: string }) {
  return <div className="text-list"><h2>{title}</h2>{values.length ? <ul>{values.map((value, index) => <li key={`${index}-${value}`}>{value}</li>)}</ul> : <p>{empty}</p>}</div>
}

function StatusPanel({ snapshot }: { snapshot: GameSnapshot }) {
  return <div className="status-panel"><h2>{snapshot.player.name}</h2><p>HP {snapshot.player.health} / {snapshot.player.maxHealth}</p><p>{snapshot.player.statuses.join(', ') || 'none'}</p></div>
}

function SavePanel({ locale, t, save }: { locale: Locale; t: (key: string) => string; save: () => Promise<GameSnapshot | null> }) {
  const [saves, setSaves] = useState<string[]>([])
  const [busy, setBusy] = useState(false)
  const refresh = useCallback(() => api.listSaves().then(setSaves), [])
  useEffect(() => {
    refresh().catch(() => setSaves([]))
  }, [refresh])
  const run = async (task: Promise<GameSnapshot | null>) => {
    setBusy(true)
    try {
      await task
      await refresh()
    } finally {
      setBusy(false)
    }
  }
  return (
    <div className="save-panel">
      <Save size={38} />
      <h2>{t('overlay.saves')}</h2>
      <button className="primary-command" disabled={busy} onClick={() => run(save())}>{t('action.save')} · {t('label.saveSlot')}</button>
      <div className="save-list">
        {saves.length ? saves.map((id) => (
          <article key={id}>
            <span>{id}</span>
            <button onClick={() => run(api.loadSave(locale, id))}>{t('action.load')}</button>
            <button onClick={() => run(api.deleteSave(locale, id))}>{t('action.delete')}</button>
          </article>
        )) : <p>{t('label.noSaves')}</p>}
      </div>
    </div>
  )
}

function PuzzlePanel({ snapshot, t, act }: { snapshot: GameSnapshot; t: (key: string) => string; act: (action: ActionRequest) => Promise<GameSnapshot | null> }) {
  const puzzle = snapshot.puzzle!
  return (
    <section className="modal-panel">
      <CircleHelp size={38} />
      <h2>{t(puzzle.promptKey)}</h2>
      <div className="option-grid">
        {puzzle.options.map((option) => <button key={option} onClick={() => act({ type: puzzle.id === 'soul_bell_formula' ? 'CRAFT' : 'ANSWER', payload: puzzle.id === 'soul_bell_formula' ? { itemId: option } : { answer: option } })}>{option.replaceAll('_', ' ')}</button>)}
      </div>
    </section>
  )
}

function MiniGamePanel({ assets, snapshot, t, act }: { assets: AssetManifest; snapshot: GameSnapshot; t: (key: string) => string; act: (action: ActionRequest) => Promise<GameSnapshot | null> }) {
  const minigame = snapshot.miniGame!
  if (minigame.id === 'dice_check') {
    return <DiceMiniGamePanel assets={assets} snapshot={snapshot} t={t} act={act} />
  }
  if (minigame.id === 'point_game') {
    return <PointMiniGamePanel assets={assets} snapshot={snapshot} t={t} act={act} />
  }
  if (minigame.id === 'link_match') {
    return <LinkMatchMiniGamePanel assets={assets} snapshot={snapshot} t={t} act={act} />
  }
  return (
    <section className="modal-panel">
      <Dices size={38} />
      <h2>{t(`minigame.${minigame.id}`)}</h2>
      <div className="option-grid">
        {minigame.actions.map((option) => <button key={option} onClick={() => act({ type: 'MINI_GAME_INPUT', payload: { input: option } })}>{option}</button>)}
      </div>
    </section>
  )
}

function DiceMiniGamePanel({ assets, snapshot, t, act }: { assets: AssetManifest; snapshot: GameSnapshot; t: (key: string) => string; act: (action: ActionRequest) => Promise<GameSnapshot | null> }) {
  const minigame = snapshot.miniGame!
  const state = minigame.state ?? {}
  const dice = asNumberArray(state.dice, [0, 0])
  const total = asNumber(state.total, dice[0] + dice[1])
  return (
    <section className="minigame-panel dice-minigame" style={{ backgroundImage: `url("${assets['minigame.dice.bg'] ?? assets.fallback}")` }}>
      <header><Dices /><h2>{t('minigame.dice_check')}</h2><span>{minigame.difficulty}</span></header>
      <div className="dice-stage">
        {dice.map((value, index) => <div className={`die-face value-${value}`} key={index}>{value || '?'}</div>)}
      </div>
      <p className="minigame-readout">2D6 · {total || '--'}</p>
      <div className="minigame-actions">
        <button className="primary-command" onClick={() => act({ type: 'MINI_GAME_INPUT', payload: { input: 'roll' } })}>{t('action.roll')}</button>
        <button className="text-command" onClick={() => act({ type: 'MINI_GAME_INPUT', payload: { input: 'cancel' } })}>{t('action.back')}</button>
      </div>
    </section>
  )
}

function PointMiniGamePanel({ assets, snapshot, t, act }: { assets: AssetManifest; snapshot: GameSnapshot; t: (key: string) => string; act: (action: ActionRequest) => Promise<GameSnapshot | null> }) {
  const minigame = snapshot.miniGame!
  const state = minigame.state ?? {}
  const playerDice = asNumberArray(state.playerDice, [1, 1, 1])
  const mirrorDice = asNumberArray(state.mirrorDice, [1, 1, 1])
  const locked = asBooleanArray(state.locked, [false, false, false])
  const rerollsRemaining = asNumber(state.rerollsRemaining, 0)
  const playerTotal = asNumber(state.playerTotal, playerDice.reduce((sum, value) => sum + value, 0))
  const mirrorTotal = asNumber(state.mirrorTotal, mirrorDice.reduce((sum, value) => sum + value, 0))
  const toggleLock = (index: number) => act({ type: 'MINI_GAME_INPUT', payload: { input: 'toggleLock', index } })
  return (
    <section className="minigame-panel point-minigame" style={{ backgroundImage: `url("${assets['minigame.point.bg'] ?? assets.fallback}")` }}>
      <header><Sparkles /><h2>{t('minigame.point_game')}</h2><span>{minigame.difficulty}</span></header>
      <div className="point-board">
        <DiceRow title="YOU" dice={playerDice} locked={locked} onDie={toggleLock} card={assets['minigame.point.card'] ?? assets.fallback} />
        <div className="score-column"><strong>{playerTotal}</strong><span>VS</span><strong>{mirrorTotal}</strong><small>{rerollsRemaining} rerolls</small></div>
        <DiceRow title="MIRROR" dice={mirrorDice} locked={[true, true, true]} card={assets['minigame.point.card'] ?? assets.fallback} />
      </div>
      <div className="minigame-actions">
        <button className="primary-command" disabled={rerollsRemaining <= 0} onClick={() => act({ type: 'MINI_GAME_INPUT', payload: { input: 'reroll' } })}>Reroll</button>
        <button className="primary-command" onClick={() => act({ type: 'MINI_GAME_INPUT', payload: { input: 'stand' } })}>Stand</button>
        <button className="text-command" onClick={() => act({ type: 'MINI_GAME_INPUT', payload: { input: 'cancel' } })}>{t('action.back')}</button>
      </div>
    </section>
  )
}

function DiceRow({ title, dice, locked, card, onDie }: { title: string; dice: number[]; locked: boolean[]; card: string; onDie?: (index: number) => void }) {
  return (
    <div className="dice-row">
      <h3>{title}</h3>
      <div>
        {dice.map((value, index) => (
          <button key={index} className={`point-card ${locked[index] ? 'locked' : ''}`} style={{ backgroundImage: `url("${card}")` }} onClick={() => onDie?.(index)} disabled={!onDie}>
            <span>{value}</span>
            <small>{locked[index] ? 'LOCK' : 'OPEN'}</small>
          </button>
        ))}
      </div>
    </div>
  )
}

function LinkMatchMiniGamePanel({ assets, snapshot, t, act }: { assets: AssetManifest; snapshot: GameSnapshot; t: (key: string) => string; act: (action: ActionRequest) => Promise<GameSnapshot | null> }) {
  const minigame = snapshot.miniGame!
  const state = minigame.state ?? {}
  const board = asBoard(state.board)
  const [selected, setSelected] = useState<LinkTile[]>([])
  const [, forceTick] = useState(0)
  useEffect(() => {
    const id = window.setInterval(() => forceTick((value) => value + 1), 1000)
    return () => window.clearInterval(id)
  }, [])
  useEffect(() => setSelected([]), [state])
  const remainingSeconds = Math.max(0, Math.ceil(((minigame.deadlineEpochMillis ?? Date.now()) - Date.now()) / 1000))
  const choose = (tile: LinkTile) => {
    if (tile.empty) return
    const next = selected.some((item) => item.row === tile.row && item.col === tile.col) ? [] : [...selected, tile].slice(-2)
    setSelected(next)
    if (next.length === 2) {
      act({ type: 'MINI_GAME_INPUT', payload: { input: 'match', rowA: next[0].row, colA: next[0].col, rowB: next[1].row, colB: next[1].col } })
    }
  }
  return (
    <section className="minigame-panel linkmatch-minigame" style={{ backgroundImage: `url("${assets['minigame.linkmatch.bg'] ?? assets.fallback}")` }}>
      <header><Gem /><h2>{t('minigame.link_match')}</h2><span>{remainingSeconds}s</span></header>
      <div className="link-grid" style={{ gridTemplateColumns: `repeat(${board.length || 6}, 1fr)` }}>
        {board.flat().map((tile) => {
          const active = selected.some((item) => item.row === tile.row && item.col === tile.col)
          const image = assets[`minigame.linkmatch.tile.${tile.symbol}`] ?? assets['minigame.linkmatch.tile.a'] ?? assets.fallback
          return (
            <button key={`${tile.row}-${tile.col}`} className={`link-tile ${tile.empty ? 'empty' : ''} ${active ? 'selected' : ''}`} onClick={() => choose(tile)} disabled={tile.empty}>
              {!tile.empty ? <img src={image} alt="" /> : null}
            </button>
          )
        })}
      </div>
      <div className="minigame-actions">
        <button className="text-command" onClick={() => act({ type: 'MINI_GAME_INPUT', payload: { input: 'cancel' } })}>{t('action.back')}</button>
      </div>
    </section>
  )
}

function MiniGameOutcomePanel({ assets, snapshot, t, act }: { assets: AssetManifest; snapshot: GameSnapshot; t: (key: string) => string; act: (action: ActionRequest) => Promise<GameSnapshot | null> }) {
  const outcome = snapshot.miniGameOutcome!
  const assetKey = outcomeAssetKey(outcome.id, outcome.resultType)
  return (
    <section className="minigame-outcome">
      <img src={assets[assetKey] ?? assets['minigame.dice.result.success'] ?? assets.fallback} alt="" />
      <article>
        <Sparkles />
        <h2>{outcome.resultType.replaceAll('_', ' ')}</h2>
        <p>{outcome.resolutionText}</p>
        <small>Score {outcome.score}</small>
        <button className="primary-command" onClick={() => act({ type: 'ACK_MINI_GAME_RESULT' })}>{t('action.confirm')}</button>
      </article>
    </section>
  )
}

interface LinkTile {
  row: number
  col: number
  id?: string
  symbol?: string
  empty: boolean
}

function asNumber(value: unknown, fallback: number) {
  return typeof value === 'number' ? value : fallback
}

function asNumberArray(value: unknown, fallback: number[]) {
  return Array.isArray(value) ? value.map((item) => asNumber(item, 0)) : fallback
}

function asBooleanArray(value: unknown, fallback: boolean[]) {
  return Array.isArray(value) ? value.map(Boolean) : fallback
}

function asBoard(value: unknown): LinkTile[][] {
  if (!Array.isArray(value)) return []
  return value.map((row) => Array.isArray(row)
    ? row.map((tile) => {
      const record = tile && typeof tile === 'object' ? tile as Record<string, unknown> : {}
      return {
        row: asNumber(record.row, 0),
        col: asNumber(record.col, 0),
        id: typeof record.id === 'string' ? record.id : undefined,
        symbol: typeof record.symbol === 'string' ? record.symbol : 'a',
        empty: Boolean(record.empty),
      }
    })
    : [])
}

function outcomeAssetKey(id: string, resultType: string) {
  const suffix = resultType.toLowerCase()
  if (id === 'dice_check') return `minigame.dice.result.${suffix}`
  if (id === 'point_game') return 'minigame.point.card'
  if (id === 'link_match') return 'minigame.linkmatch.bg'
  return 'fallback'
}

function BattlePanel({ assets, snapshot, t, act }: { assets: AssetManifest; snapshot: GameSnapshot; t: (key: string) => string; act: (action: ActionRequest) => Promise<GameSnapshot | null> }) {
  const battle = snapshot.battle!
  const ratio = Math.max(0, Math.min(1, battle.enemyHealth / battle.enemyMaxHealth))
  const battleAction = (action: string) => act({ type: 'BATTLE_ACTION', payload: { action } })
  const [effect, setEffect] = useState('')

  useEffect(() => {
    const action = battle.lastAction ?? ''
    if (!action) return
    const nextEffect = action.startsWith('use:') ? 'item' : action
    setEffect(nextEffect)
    const timer = window.setTimeout(() => setEffect(''), 520)
    return () => window.clearTimeout(timer)
  }, [battle.defending, battle.enemyHealth, battle.lastAction, battle.rolledBonus, battle.turn])

  return (
    <section className={`battle-panel ${effect ? `effect-${effect}` : ''}`}>
      <img className="boss-art" src={assets['character.zuul_overlord'] ?? assets.fallback} alt={`${battle.enemyName} portrait`} />
      <header><h2>{battle.enemyName}</h2><span>{t('label.phase')} {battle.turn}</span></header>
      <div className="boss-health"><b style={{ width: `${ratio * 100}%` }} /></div>
      <p className="battle-meta">
        HP {battle.enemyHealth} / {battle.enemyMaxHealth}
        {battle.traits.length ? ` · ${battle.traits.join(', ')}` : ''}
      </p>
      <nav>
        <ActionButton icon={<Swords />} label={t('action.attack')} onClick={() => battleAction('attack')} />
        <ActionButton icon={<Shield />} label={t('action.defend')} onClick={() => battleAction('defend')} />
        <ActionButton icon={<Dices />} label={t('action.roll')} onClick={() => battleAction('roll')} />
        <ActionButton icon={<Footprints />} label={t('action.flee')} onClick={() => battleAction('flee')} />
      </nav>
    </section>
  )
}

function EndingPanel({ assets, ending, t, onMenu }: {
  assets: AssetManifest
  ending: NonNullable<GameSnapshot['ending']>
  t: (key: string) => string
  onMenu: () => void
}) {
  return (
    <section className="ending-panel">
      <img src={assets[ending.assetKey] ?? assets.fallback} alt="" />
      <article>
        <Sparkles />
        <h1>{t(ending.titleKey)}</h1>
        <p>{t(ending.descriptionKey)}</p>
        <button className="primary-command" onClick={onMenu}>{t('action.backToMenu')}</button>
      </article>
    </section>
  )
}

function FinalChoicePanel({ snapshot, t, act }: { snapshot: GameSnapshot; t: (key: string) => string; act: (action: ActionRequest) => Promise<GameSnapshot | null> }) {
  const [selected, setSelected] = useState(snapshot.choices.at(-1)?.id ?? '')
  return (
    <section className="choice-panel">
      <Sparkles size={34} />
      <h2>{t('label.available')}</h2>
      <div className="choice-list">
        {snapshot.choices.map((choice) => <button key={choice.id} className={selected === choice.id ? 'selected' : ''} onClick={() => setSelected(choice.id)}>{choice.number}. {t(choice.labelKey)}</button>)}
      </div>
      <button className="primary-command" onClick={() => act({ type: 'CHOOSE_ENDING', payload: { choiceId: selected } })}>{t('action.confirm')}</button>
    </section>
  )
}
