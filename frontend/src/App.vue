<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'

const legend = [
  { ch: '#', label: '墙' },
  { ch: ' ', label: '地面' },
  { ch: '.', label: '目标点' },
  { ch: '$', label: '箱子' },
  { ch: '*', label: '箱子在目标点' },
  { ch: '@', label: '人' },
  { ch: '+', label: '人在目标点' },
]

function cloneGrid(grid) {
  return grid.map((row) => row.slice())
}

function parseLevelGrid(lines) {
  const height = lines.length
  const width = Math.max(...lines.map((s) => s.length))
  const grid = lines.map((line) => line.padEnd(width, ' ').split(''))
  return { width, height, grid }
}

function findPlayer(grid) {
  for (let y = 0; y < grid.length; y++) {
    for (let x = 0; x < grid[0].length; x++) {
      const c = grid[y][x]
      if (c === '@' || c === '+') return { x, y }
    }
  }
  return null
}

function isWall(c) {
  return c === '#'
}
function isBox(c) {
  return c === '$' || c === '*'
}
function isTarget(c) {
  return c === '.' || c === '*' || c === '+'
}

function baseFloorChar(c) {
  return isTarget(c) ? '.' : ' '
}

function isWin(grid) {
  for (const row of grid) for (const c of row) if (c === '$') return false
  return true
}

function tryMove(state, dx, dy) {
  const { grid } = state
  const p = findPlayer(grid)
  if (!p) return { moved: false, pushed: false }

  const x1 = p.x + dx
  const y1 = p.y + dy
  const x2 = p.x + dx * 2
  const y2 = p.y + dy * 2

  const c0 = grid[p.y][p.x]
  const c1 = grid[y1]?.[x1]
  if (c1 == null || isWall(c1)) return { moved: false, pushed: false }

  let pushed = false
  if (isBox(c1)) {
    const c2 = grid[y2]?.[x2]
    if (c2 == null || isWall(c2) || isBox(c2)) return { moved: false, pushed: false }
    grid[y2][x2] = isTarget(c2) ? '*' : '$'
    grid[y1][x1] = isTarget(c1) ? '+' : '@'
    pushed = true
  } else {
    grid[y1][x1] = isTarget(c1) ? '+' : '@'
  }

  grid[p.y][p.x] = baseFloorChar(c0)
  return { moved: true, pushed }
}

const levels = ref([])
const selectedLevelId = ref('')
const loading = ref(false)
const apiError = ref('')
const playerName = ref('player')

const gridState = ref(null)
const history = ref([])
const boardRef = ref(null)
const leaderboard = ref([])
const leaderboardLoading = ref(false)

const stats = computed(() => {
  if (!gridState.value) return null
  const durationMs = (gridState.value.winAt ?? Date.now()) - gridState.value.startedAt
  return { moves: gridState.value.moves, pushes: gridState.value.pushes, durationMs }
})

const won = computed(() => (gridState.value ? isWin(gridState.value.grid) : false))

async function fetchLevels() {
  loading.value = true
  apiError.value = ''
  try {
    const res = await fetch('/api/levels')
    if (!res.ok) throw new Error(`HTTP ${res.status}`)
    const data = await res.json()
    levels.value = data
    if (!selectedLevelId.value && data.length) selectedLevelId.value = data[0].id
  } catch (e) {
    apiError.value = `后端不可用：${String(e?.message ?? e)}`
    levels.value = [
      {
        id: 'local-1',
        name: '本地关卡',
        grid: [
          '#########',
          '#   .   #',
          '#   $   #',
          '#   @   #',
          '#       #',
          '#       #',
          '#########',
        ],
      },
    ]
    selectedLevelId.value = 'local-1'
  } finally {
    loading.value = false
  }
}

function loadSelectedLevel() {
  const lv = levels.value.find((l) => l.id === selectedLevelId.value)
  if (!lv) return
  const parsed = parseLevelGrid(lv.grid)
  gridState.value = {
    levelId: lv.id,
    name: lv.name,
    width: parsed.width,
    height: parsed.height,
    grid: parsed.grid,
    moves: 0,
    pushes: 0,
    startedAt: Date.now(),
    winAt: null,
  }
  history.value = []
  
  setTimeout(() => {
    if (boardRef.value) {
      boardRef.value.focus()
    }
  }, 0)
}

function resetLevel() {
  loadSelectedLevel()
}

function undo() {
  const prev = history.value.pop()
  if (!prev || !gridState.value) return
  gridState.value.grid = cloneGrid(prev.grid)
  gridState.value.moves = prev.moves
  gridState.value.pushes = prev.pushes
  gridState.value.winAt = null
}

async function fetchLeaderboard() {
  leaderboardLoading.value = true
  try {
    const res = await fetch('/api/scores?limit=20')
    if (!res.ok) throw new Error(`HTTP ${res.status}`)
    const data = await res.json()
    leaderboard.value = data
  } catch {
    leaderboard.value = []
  } finally {
    leaderboardLoading.value = false
  }
}

async function submitScoreIfPossible() {
  if (!gridState.value || !won.value) return
  const durationMs = (gridState.value.winAt ?? Date.now()) - gridState.value.startedAt
  try {
    await fetch('/api/scores', {
      method: 'POST',
      headers: { 'content-type': 'application/json' },
      body: JSON.stringify({
        player: playerName.value || 'player',
        levelId: gridState.value.levelId,
        moves: gridState.value.moves,
        pushes: gridState.value.pushes,
        durationMs,
      }),
    })
    await fetchLeaderboard()
  } catch {
    // ignore
  }
}

function handleKey(e) {
  if (!gridState.value) return
  
  const target = e.target
  if (target.tagName === 'INPUT' || target.tagName === 'SELECT' || target.tagName === 'TEXTAREA') {
    return
  }

  if (e.code === 'KeyR' || e.key === 'r' || e.key === 'R') {
    e.preventDefault()
    resetLevel()
    return
  }
  if ((e.ctrlKey || e.metaKey) && (e.code === 'KeyZ' || e.key === 'z' || e.key === 'Z')) {
    e.preventDefault()
    undo()
    return
  }

  const arrowMap = {
    ArrowUp: [0, -1],
    ArrowDown: [0, 1],
    ArrowLeft: [-1, 0],
    ArrowRight: [1, 0],
  }
  
  const wasdCodeMap = {
    KeyW: [0, -1],
    KeyS: [0, 1],
    KeyA: [-1, 0],
    KeyD: [1, 0],
  }
  
  const wasdKeyMap = {
    w: [0, -1],
    s: [0, 1],
    a: [-1, 0],
    d: [1, 0],
    W: [0, -1],
    S: [0, 1],
    A: [-1, 0],
    D: [1, 0],
  }
  
  const dir = arrowMap[e.key] || wasdCodeMap[e.code] || wasdKeyMap[e.key]
  if (!dir) return
  e.preventDefault()

  history.value.push({
    grid: cloneGrid(gridState.value.grid),
    moves: gridState.value.moves,
    pushes: gridState.value.pushes,
  })

  const r = tryMove(gridState.value, dir[0], dir[1])
  if (!r.moved) {
    history.value.pop()
    return
  }
  gridState.value.moves += 1
  if (r.pushed) gridState.value.pushes += 1

  if (isWin(gridState.value.grid) && !gridState.value.winAt) {
    gridState.value.winAt = Date.now()
    submitScoreIfPossible()
  }
}

onMounted(async () => {
  await fetchLevels()
  loadSelectedLevel()
  await fetchLeaderboard()
  window.addEventListener('keydown', handleKey, { passive: false })
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKey)
})
</script>

<template>
  <div class="app">
    <header class="top">
      <div class="title">
        <div class="h1">推箱子</div>
        <div class="sub">方向键 / WASD 移动，Ctrl+Z 撤销，R 重开</div>
      </div>

      <div class="controls">
        <label class="field">
          <span>玩家</span>
          <input v-model.trim="playerName" placeholder="player" />
        </label>

        <label class="field">
          <span>关卡</span>
          <select v-model="selectedLevelId" @change="loadSelectedLevel" :disabled="loading">
            <option v-for="l in levels" :key="l.id" :value="l.id">{{ l.name }} ({{ l.id }})</option>
          </select>
        </label>

        <button class="btn" @click="resetLevel" :disabled="!gridState">重开 (R)</button>
        <button class="btn" @click="undo" :disabled="history.length === 0">撤销 (Ctrl+Z)</button>
      </div>
    </header>

    <main class="main">
      <div class="panel">
        <div class="panelTitle">状态</div>
        <div class="stats" v-if="stats">
          <div><span class="k">步数</span><span class="v">{{ stats.moves }}</span></div>
          <div><span class="k">推动</span><span class="v">{{ stats.pushes }}</span></div>
          <div><span class="k">用时</span><span class="v">{{ Math.round(stats.durationMs / 1000) }}s</span></div>
          <div v-if="won" class="win">通关！已尝试提交成绩到后端排行榜。</div>
        </div>

        <div class="panelTitle" style="margin-top: 14px">图例</div>
        <div class="legend">
          <div v-for="it in legend" :key="it.ch" class="legendItem">
            <span class="chip" :data-ch="it.ch">{{ it.ch === ' ' ? '·' : it.ch }}</span>
            <span>{{ it.label }}</span>
          </div>
        </div>

        <div class="panelTitle" style="margin-top: 14px">排行榜</div>
        <div class="leaderboard">
          <div v-if="leaderboardLoading" class="leaderboardEmpty">加载中...</div>
          <div v-else-if="leaderboard.length === 0" class="leaderboardEmpty">暂无记录，快来通关吧！</div>
          <div v-else>
            <div class="leaderboardHeader">
              <div></div>
              <div>玩家</div>
              <div class="leaderboardHeaderMoves">步数</div>
              <div class="leaderboardHeaderTime">用时</div>
              <div class="leaderboardHeaderLevel">关卡</div>
            </div>
            <div class="leaderboardList">
              <div
                v-for="(score, index) in leaderboard"
                :key="`${score.at}-${index}`"
                class="leaderboardItem"
              >
                <span
                  class="leaderboardRank"
                  :class="{ rank1: index === 0, rank2: index === 1, rank3: index === 2 }"
                >
                  {{ index + 1 }}
                </span>
                <span class="leaderboardPlayer" :title="score.player">{{ score.player }}</span>
                <span class="leaderboardMoves">{{ score.moves }}</span>
                <span class="leaderboardTime">{{ Math.round(score.durationMs / 1000) }}s</span>
                <span class="leaderboardLevel">{{ score.levelId }}</span>
              </div>
            </div>
          </div>
        </div>

        <div v-if="apiError" class="hint">提示：{{ apiError }}</div>
      </div>

      <div class="boardWrap" v-if="gridState">
        <div ref="boardRef" class="board" :style="{ gridTemplateColumns: `repeat(${gridState.width}, 32px)` }" role="application" tabindex="0">
          <template v-for="(row, y) in gridState.grid" :key="y">
            <div
              v-for="(c, x) in row"
              :key="`${y}-${x}`"
              class="cell"
              :class="{
                wall: c === '#',
                floor: c === ' ',
                target: c === '.',
                box: c === '$',
                boxOnTarget: c === '*',
                player: c === '@',
                playerOnTarget: c === '+',
              }"
              :title="`(${x},${y}) ${c === ' ' ? 'floor' : c}`"
            />
          </template>
        </div>
      </div>
    </main>
  </div>
</template>
