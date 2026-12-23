/**
 * WonderKids AI — Main Web App Controller (js/app.js)
 * Connects Home, Learning Worlds, 1,000-Level Selector, Gameplay Host,
 * Achievements, Parent-Gated Settings, and Offline PWA Service Worker.
 */

import { ACHIEVEMENTS, GAMES, WORLDS, gameById, gamesForWorld, worldById } from './catalog.js';
import { AGE_GROUPS, DIFFICULTY_STAGES, TOTAL_LEVELS, calculateStars, createLevelSpec, getStageForLevel } from './level-engine.js';
import { getCompletedCount, getGameProgress, getTotalStars, loadState, recordLevelCompletion, resetState, saveState } from './progress-manager.js';
import { mountGame } from './games/arcade-engines.js';
import { soundEngine } from './sound-engine.js';

const root = document.getElementById('app-root');
const bottomNav = document.getElementById('bottom-nav');
const modalOverlay = document.getElementById('modal-overlay');
const statusToast = document.getElementById('status-toast');

let state = loadState();
soundEngine.soundEnabled = Boolean(state.soundEnabled);
soundEngine.setMusicEnabled(Boolean(state.musicEnabled));

let view = {
  screen: 'home', // home | worlds | levels | play | awards | settings
  worldId: null,
  gameId: GAMES[0].id,
  levelNumber: 1,
  stageId: 'beginner',
  isDaily: false,
  parentUnlocked: false,
};
let activeGameCleanup = null;

function el(tag, attrs = {}, children = []) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs)) {
    if (k === 'class') node.className = v;
    else if (k === 'style') node.style.cssText = v;
    else if (k.startsWith('on') && typeof v === 'function') node.addEventListener(k.slice(2).toLowerCase(), v);
    else if (v !== false && v !== null && v !== undefined) node.setAttribute(k, v === true ? '' : String(v));
  }
  for (const ch of (Array.isArray(children) ? children : [children])) {
    if (ch === null || ch === undefined || ch === false) continue;
    node.append(typeof ch === 'string' || typeof ch === 'number' ? document.createTextNode(String(ch)) : ch);
  }
  return node;
}

function showToast(text, durationMs = 2600) {
  statusToast.textContent = text;
  statusToast.hidden = false;
  clearTimeout(showToast._t);
  showToast._t = setTimeout(() => { statusToast.hidden = true; }, durationMs);
}

function getDailyChallenge() {
  const today = new Date().toISOString().slice(0, 10);
  let hash = 0;
  for (let i = 0; i < today.length; i++) hash = ((hash << 5) - hash + today.charCodeAt(i)) | 0;
  hash = Math.abs(hash);
  const pool = GAMES.filter((g) => g.worldId !== 'creative');
  const game = pool[hash % pool.length];
  return { today, game, level: 1 + (hash % 250), done: state.dailyDate === today };
}

function clearActiveGame() {
  if (activeGameCleanup) { activeGameCleanup(); activeGameCleanup = null; }
}

function navigate(next) {
  soundEngine.playTap();
  clearActiveGame();
  modalOverlay.hidden = true;
  view = { ...view, ...next };
  renderApp();
  root.scrollTop = 0;
}

function updateBottomNav() {
  const show = ['home', 'worlds', 'awards', 'settings'].includes(view.screen);
  bottomNav.hidden = !show;
  bottomNav.querySelectorAll('.nav-btn').forEach((btn) => {
    btn.classList.toggle('active', btn.dataset.nav === view.screen);
  });
}

function offlineChipNode() {
  const online = navigator.onLine;
  return el('span', { class: `offline-chip ${online ? '' : 'is-offline'}` }, [
    el('span', { class: 'offline-dot' }),
    online ? 'Offline Ready' : 'Offline Mode',
  ]);
}

function renderApp() {
  updateBottomNav();
  root.innerHTML = '';
  const container = el('div', { class: 'stack' });
  switch (view.screen) {
    case 'home': renderHome(container); break;
    case 'worlds': renderWorlds(container); break;
    case 'levels': renderLevels(container); break;
    case 'play': renderPlay(container); break;
    case 'awards': renderAwards(container); break;
    case 'settings': renderSettings(container); break;
    default: renderHome(container); break;
  }
  root.append(container);
}

/* ==================== HOME SCREEN ==================== */
function renderHome(c) {
  const totalStars = getTotalStars(state);
  const playerLevel = 1 + Math.floor(totalStars / 10);
  const progressPct = ((totalStars % 10) / 10) * 100;
  const daily = getDailyChallenge();

  c.append(el('div', { class: 'row-between' }, [
    el('div', {}, [
      el('h1', { class: 'brand-title' }, 'WonderKids AI'),
      el('div', { class: 'row', style: 'gap:6px;margin-top:2px;' }, [
        el('span', { class: 'subtitle' }, 'Learn • Play • Explore'),
        offlineChipNode(),
      ]),
    ]),
    el('div', { class: 'row', style: 'gap:6px;' }, [
      el('button', {
        type: 'button',
        class: 'icon-btn',
        'aria-label': state.soundEnabled ? 'Mute sound' : 'Enable sound',
        onClick: () => {
          state.soundEnabled = !state.soundEnabled;
          soundEngine.soundEnabled = state.soundEnabled;
          saveState(state);
          if (state.soundEnabled) soundEngine.playCorrect();
          renderApp();
        },
      }, state.soundEnabled ? '🔊' : '🔇'),
      el('button', {
        type: 'button',
        class: 'icon-btn',
        'aria-label': 'Settings',
        onClick: () => navigate({ screen: 'settings' }),
      }, '⚙️'),
    ]),
  ]));

  // Hero Mascot Banner
  c.append(el('div', { class: 'hero-banner' }, [
    el('img', { src: './assets/hero-mascot.jpg', alt: 'Sunny the WonderKids Explorer mascot' }),
    el('div', { class: 'hero-overlay' }, [
      el('h2', {}, `Hi, ${state.playerName}! 👋`),
      el('p', {}, '48 games • 1,000 open levels each!'),
    ]),
  ]));

  // Player Level & Age Picker Card
  const ageChips = el('div', { class: 'scroll-x', style: 'margin-top:10px;' }, [
    el('span', { class: 'subtitle', style: 'align-self:center;' }, 'Age:'),
    ...Object.values(AGE_GROUPS).map((age) => el('button', {
      type: 'button',
      class: `chip ${state.ageGroup === age.id ? 'active' : ''}`,
      onClick: () => {
        state.ageGroup = age.id;
        saveState(state);
        soundEngine.playTap();
        renderApp();
      },
    }, age.short)),
  ]);

  c.append(el('div', { class: 'card' }, [
    el('div', { class: 'row wrap', style: 'gap:7px;' }, [
      el('span', { class: 'stat-pill' }, `⭐ ${totalStars} Stars`),
      el('span', { class: 'stat-pill' }, `🏅 Lv. ${playerLevel}`),
      el('span', { class: 'stat-pill' }, `🔥 ${state.dailyStreak || 0} Streak`),
    ]),
    el('div', { class: 'row-between', style: 'margin:10px 0 5px;' }, [
      el('strong', { style: 'font-size:13px;' }, `Explorer Level ${playerLevel}`),
      el('span', { class: 'subtitle', style: 'color:#d97706;' }, `${10 - (totalStars % 10)} to Lv.${playerLevel + 1}`),
    ]),
    el('div', { class: 'progress-track' }, [el('div', { class: 'progress-fill', style: `width:${Math.max(8, progressPct)}%;` })]),
    ageChips,
  ]));

  // Primary CTA buttons
  c.append(el('div', { class: 'row' }, [
    el('button', { type: 'button', class: 'btn-3d btn-emerald', onClick: () => navigate({ screen: 'worlds', worldId: null }) }, '🚀 Play Games'),
    el('button', { type: 'button', class: 'btn-3d btn-gold', style: 'flex:0.75;', onClick: () => navigate({ screen: 'awards' }) }, '🏆 Awards'),
  ]));

  // Daily Challenge Banner
  c.append(el('div', {
    class: 'card card-click row',
    style: daily.done ? 'background:#dcfce7;border-color:#10b981;' : 'background:#fef3c7;border-color:#fbbf24;',
    onClick: () => navigate({ screen: 'play', gameId: daily.game.id, levelNumber: daily.level, isDaily: true }),
  }, [
    el('div', { class: 'world-emoji-box', style: 'flex-shrink:0;' }, daily.done ? '✅' : daily.game.emoji),
    el('div', { style: 'flex:1;min-width:0;' }, [
      el('strong', { style: 'display:block;font-size:15px;' }, daily.done ? 'Daily Complete! Replay?' : '✨ Daily Challenge'),
      el('span', { class: 'subtitle' }, `${daily.game.title} • Level ${daily.level}`),
    ]),
    el('span', { style: `padding:7px 12px;border-radius:12px;font-weight:800;font-size:13px;color:#fff;background:${daily.done ? '#10b981' : '#f97316'};` }, daily.done ? 'Play' : 'Go!'),
  ]));

  // Featured Games
  c.append(el('div', { class: 'row-between' }, [
    el('h2', { class: 'section-title' }, 'Featured Games'),
    el('button', { type: 'button', class: 'chip', style: 'border:none;color:#2563eb;background:transparent;', onClick: () => navigate({ screen: 'worlds', worldId: null }) }, 'See All'),
  ]));
  const featRow = el('div', { class: 'scroll-x' });
  GAMES.filter((g) => g.featured).forEach((g) => {
    const w = worldById(g.worldId);
    const gp = getGameProgress(state, g.id);
    featRow.append(el('div', {
      class: 'card card-click featured-card',
      onClick: () => navigate({ screen: 'levels', gameId: g.id, stageId: 'beginner' }),
    }, [
      el('div', { class: 'featured-art', style: `background:linear-gradient(135deg,${w.accent},${w.secondary});` }, g.emoji),
      el('strong', { style: 'display:block;font-size:14px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;' }, g.title),
      el('span', { class: 'subtitle', style: `color:${w.accent};` }, gp.count > 0 ? `${gp.count}/1000 done` : '1,000 open levels'),
    ]));
  });
  c.append(featRow);

  // Learning Worlds Grid
  c.append(el('h2', { class: 'section-title' }, 'Learning Worlds'));
  const wGrid = el('div', { class: 'grid-2' });
  WORLDS.forEach((w) => {
    const wGames = gamesForWorld(w.id);
    wGrid.append(el('button', {
      type: 'button',
      class: 'world-card',
      style: `background:linear-gradient(160deg,${w.secondary},${w.accent});text-align:left;`,
      onClick: () => navigate({ screen: 'worlds', worldId: w.id }),
    }, [
      el('div', { class: 'world-emoji-box' }, w.emoji),
      el('strong', { class: 'display-font', style: 'font-size:16px;' }, w.title),
      el('span', { style: 'font-size:11px;opacity:0.94;font-weight:700;' }, `${wGames.length} games • ${wGames.length * 1000} levels`),
    ]));
  });
  c.append(wGrid);
}

/* ==================== WORLDS SCREEN ==================== */
function renderWorlds(c) {
  const active = view.worldId ? worldById(view.worldId) : null;
  const list = gamesForWorld(view.worldId);

  c.append(el('div', { class: 'row' }, [
    el('button', { type: 'button', class: 'icon-btn', 'aria-label': 'Back', onClick: () => navigate({ screen: 'home' }) }, '←'),
    el('div', {}, [
      el('h1', { class: 'section-title' }, active ? active.title : 'All 8 Game Worlds'),
      el('span', { class: 'subtitle' }, active ? active.subtitle : '48 games • 1,000 open levels each'),
    ]),
  ]));

  c.append(el('div', { class: 'world-banner' }, [
    el('img', { src: active ? active.banner : './assets/world-learning.jpg', alt: 'Learning world illustration' }),
    el('div', { class: 'world-banner-overlay', style: `background:linear-gradient(90deg,${active ? active.accent : '#2563eb'}dd,transparent);` }, [
      el('div', { style: 'font-size:28px;' }, active ? active.emoji : '🌈'),
      el('strong', { class: 'display-font', style: 'font-size:18px;' }, `${list.length} Playable Games`),
      el('span', { style: 'font-size:12px;font-weight:700;' }, 'All levels 1–1000 unlocked!'),
    ]),
  ]));

  const pills = el('div', { class: 'scroll-x' }, [
    el('button', { type: 'button', class: `chip ${!active ? 'active' : ''}`, onClick: () => navigate({ worldId: null }) }, '✨ All'),
    ...WORLDS.map((w) => el('button', {
      type: 'button',
      class: `chip ${view.worldId === w.id ? 'active' : ''}`,
      style: view.worldId === w.id ? `background:${w.accent};border-color:${w.accent};` : '',
      onClick: () => navigate({ worldId: w.id }),
    }, `${w.emoji} ${w.title.split(' ')[0]}`)),
  ]);
  c.append(pills);

  list.forEach((g) => {
    const w = worldById(g.worldId);
    const gp = getGameProgress(state, g.id);
    const saved = state.bookmarks.includes(g.id);
    c.append(el('div', { class: 'card card-click row', onClick: () => navigate({ screen: 'levels', gameId: g.id, stageId: 'beginner' }) }, [
      el('div', { style: `width:52px;height:52px;flex-shrink:0;border-radius:16px;display:grid;place-items:center;font-size:26px;background:linear-gradient(135deg,${w.accent},${w.secondary});` }, g.emoji),
      el('div', { style: 'flex:1;min-width:0;' }, [
        el('strong', { style: 'display:block;font-size:15px;' }, g.title),
        el('span', { class: 'subtitle', style: 'display:block;' }, g.desc),
        el('span', { style: `font-size:11px;font-weight:800;color:${w.accent};` }, `⭐ ${gp.stars} • ${gp.count}/1000 levels`),
      ]),
      el('button', {
        type: 'button',
        class: 'icon-btn',
        'aria-label': 'Bookmark game',
        style: 'width:44px;height:44px;min-width:44px;font-size:17px;',
        onClick: (e) => {
          e.stopPropagation();
          if (saved) state.bookmarks = state.bookmarks.filter((id) => id !== g.id);
          else state.bookmarks.push(g.id);
          saveState(state);
          soundEngine.playTap();
          renderApp();
        },
      }, saved ? '🔖' : '🏷️'),
    ]));
  });
}

/* ==================== LEVEL SELECT (1,000 OPEN LEVELS) ==================== */
function renderLevels(c) {
  const game = gameById(view.gameId);
  const w = worldById(game.worldId);
  const stage = DIFFICULTY_STAGES.find((s) => s.id === view.stageId) || DIFFICULTY_STAGES[0];
  const gp = getGameProgress(state, game.id);

  let nextOpen = 1;
  for (let i = 1; i <= TOTAL_LEVELS; i++) {
    if (!state.progress[`${game.id}:${i}`]) { nextOpen = i; break; }
  }

  c.append(el('div', { class: 'row' }, [
    el('button', { type: 'button', class: 'icon-btn', 'aria-label': 'Back', onClick: () => navigate({ screen: 'worlds', worldId: game.worldId }) }, '←'),
    el('div', { style: 'flex:1;' }, [
      el('h1', { class: 'section-title' }, game.title),
      el('span', { class: 'subtitle', style: `color:${w.accent};` }, `${w.title} • Age ${AGE_GROUPS[state.ageGroup].short}`),
    ]),
  ]));

  c.append(el('div', { class: 'card row', style: `background:linear-gradient(135deg,${w.accent},${w.secondary});color:#fff;border-color:#fff;` }, [
    el('div', { class: 'world-emoji-box', style: 'width:56px;height:56px;font-size:30px;flex-shrink:0;' }, game.emoji),
    el('div', {}, [
      el('p', { style: 'margin:0;font-size:13px;font-weight:700;' }, game.how),
      el('span', { style: 'font-size:12px;font-weight:800;opacity:0.95;' }, `⭐ ${gp.stars} earned • All 1,000 levels open!`),
    ]),
  ]));

  const jumpInput = el('input', { class: 'text-input', type: 'number', min: 1, max: 1000, placeholder: '1–1000', style: 'width:94px;flex:none;', 'aria-label': 'Jump to level number' });
  c.append(el('div', { class: 'row' }, [
    el('button', { type: 'button', class: 'btn-3d btn-emerald', onClick: () => navigate({ screen: 'play', gameId: game.id, levelNumber: nextOpen, isDaily: false }) }, `▶️ Play Lv. ${nextOpen}`),
    jumpInput,
    el('button', {
      type: 'button',
      class: 'btn-3d',
      style: 'flex:none;padding:0 14px;',
      onClick: () => {
        const n = Math.min(1000, Math.max(1, parseInt(jumpInput.value, 10) || 1));
        navigate({ screen: 'play', gameId: game.id, levelNumber: n, stageId: getStageForLevel(n).id, isDaily: false });
      },
    }, 'Go'),
  ]));

  const tabs = el('div', { class: 'scroll-x' }, DIFFICULTY_STAGES.map((s) => el('button', {
    type: 'button',
    class: `stage-tab ${s.id === stage.id ? 'active' : ''}`,
    style: s.id === stage.id ? `background:${s.color};` : '',
    onClick: () => navigate({ stageId: s.id }),
  }, [el('strong', {}, `${s.badge} ${s.label}`), el('span', {}, `${s.minLevel}–${s.maxLevel}`)])));
  c.append(tabs);

  const grid = el('div', { class: 'level-grid' });
  for (let lv = stage.minLevel; lv <= stage.maxLevel; lv++) {
    const rec = state.progress[`${game.id}:${lv}`];
    grid.append(el('button', {
      type: 'button',
      class: `level-tile ${rec ? 'done' : ''}`,
      onClick: () => navigate({ screen: 'play', gameId: game.id, levelNumber: lv, isDaily: false }),
    }, [
      el('span', {}, lv),
      el('span', { class: 'level-stars' }, rec ? '⭐'.repeat(rec.stars) : 'Open'),
    ]));
  }
  c.append(grid);
}

/* ==================== GAMEPLAY SCREEN ==================== */
function renderPlay(c) {
  const game = gameById(view.gameId);
  const w = worldById(game.worldId);
  const spec = createLevelSpec(game.id, view.levelNumber, state.ageGroup);
  let hintFn = () => {};
  let hintsUsed = 0;

  const scoreLabel = el('span', { class: 'subtitle', style: `color:${spec.stage.color};` }, `${spec.stage.badge} Lv.${spec.levelNumber} • ${spec.stage.label} • ⭐ 0`);
  const barFill = el('div', { class: 'progress-fill', style: `width:0%;background:${w.accent};` });

  c.append(el('div', { class: 'row', style: 'gap:6px;' }, [
    el('button', { type: 'button', class: 'icon-btn', 'aria-label': 'Back to levels', onClick: () => navigate({ screen: 'levels', gameId: game.id, stageId: spec.stage.id }) }, '←'),
    el('div', { style: 'flex:1;min-width:0;' }, [
      el('strong', { style: 'display:block;font-size:15px;' }, game.title),
      scoreLabel,
    ]),
    ['quiz', 'math_race', 'word_builder', 'missing_letter'].includes(game.engine)
      ? el('button', {
        type: 'button',
        class: 'icon-btn',
        'aria-label': 'Show hint',
        style: 'width:44px;height:44px;min-width:44px;',
        onClick: () => {
          if (hintsUsed < spec.maxHints) { hintsUsed++; soundEngine.playTap(); hintFn(); }
          else showToast('All hints used for this level!');
        },
      }, '💡')
      : null,
    el('button', {
      type: 'button',
      class: 'icon-btn',
      'aria-label': 'Restart level',
      style: 'width:44px;height:44px;min-width:44px;',
      onClick: () => navigate({ screen: 'play', gameId: game.id, levelNumber: spec.levelNumber, isDaily: view.isDaily }),
    }, '↻'),
  ]));

  const barTrack = el('div', { class: 'progress-track' }, [barFill]);
  const gameMount = el('div', { class: 'stack' });

  // Intro overlay card
  const intro = el('div', { class: 'card', style: `text-align:center;border-color:${w.accent};` }, [
    el('div', { class: 'visual-badge', style: `width:90px;height:90px;font-size:50px;background:${w.accent}22;` }, game.emoji),
    el('h1', { style: `font-size:32px;color:${w.accent};` }, `Level ${spec.levelNumber}`),
    el('p', { class: 'subtitle', style: 'margin:4px 0 10px;' }, `${spec.stage.badge} ${spec.stage.label} Stage • Age ${spec.ageGroup.short}`),
    el('p', { style: 'margin:0 0 16px;font-size:15px;' }, game.how),
    el('button', {
      type: 'button',
      class: 'btn-3d btn-emerald',
      style: 'width:100%;',
      onClick: () => {
        soundEngine.playTap();
        intro.remove();
        c.append(barTrack, gameMount);
        activeGameCleanup = mountGame(gameMount, game, spec, {
          onHintRegister: (fn) => { hintFn = fn; },
          onProgress: (done, total, sc) => {
            barFill.style.width = `${Math.min(100, (done / Math.max(1, total)) * 100)}%`;
            scoreLabel.textContent = `${spec.stage.badge} Lv.${spec.levelNumber} • ${spec.stage.label} • ⭐ ${sc}`;
          },
          onFinish: (correct, total, mistakes, sc) => {
            clearActiveGame();
            const stars = calculateStars(correct, total, mistakes);
            const badges = recordLevelCompletion(state, game.id, spec.levelNumber, stars, sc, game.worldId, view.isDaily);
            soundEngine.playVictory();
            showVictory(c, game, spec, stars, sc, badges);
          },
        });
      },
    }, '🚀 Start Level!'),
  ]);

  c.append(intro);
}

function showVictory(c, game, spec, stars, score, badges) {
  c.innerHTML = '';
  const confetti = el('div', { class: 'confetti-layer' }, Array.from({ length: 24 }, (_, i) => el('span', {
    class: 'confetti-dot',
    style: `left:${(i * 4.3) % 100}%;background:${['#fbbf24', '#ff5c7c', '#10b981', '#38bdf8', '#8b5cf6'][i % 5]};animation-delay:${(i % 7) * 0.18}s;`,
  })));
  c.append(confetti);

  const badgeNodes = badges.length
    ? el('div', { class: 'hint-box' }, `🏅 New Badge: ${badges.map((id) => ACHIEVEMENTS.find((a) => a.id === id)?.title || id).join(', ')}`)
    : null;

  c.append(el('div', { class: 'card', style: 'position:relative;z-index:25;text-align:center;border-color:#fbbf24;padding:24px 16px;' }, [
    el('div', { style: 'font-size:52px;' }, '🎉'),
    el('h1', { style: 'font-size:26px;margin:4px 0;' }, `Level ${spec.levelNumber} Complete!`),
    el('div', { style: 'font-size:36px;margin:8px 0;' }, '⭐'.repeat(stars) + '☆'.repeat(3 - stars)),
    el('strong', { style: 'font-size:18px;color:#2563eb;display:block;margin-bottom:10px;' }, `Score: ${score} pts`),
    badgeNodes,
    el('div', { class: 'stack', style: 'margin-top:16px;' }, [
      spec.levelNumber < TOTAL_LEVELS
        ? el('button', { type: 'button', class: 'btn-3d btn-emerald', onClick: () => navigate({ screen: 'play', gameId: game.id, levelNumber: spec.levelNumber + 1, isDaily: false }) }, `➡️ Next Level (${spec.levelNumber + 1})`)
        : null,
      el('div', { class: 'row' }, [
        el('button', { type: 'button', class: 'btn-3d btn-gold', onClick: () => navigate({ screen: 'play', gameId: game.id, levelNumber: spec.levelNumber, isDaily: false }) }, 'Replay'),
        el('button', { type: 'button', class: 'btn-3d', onClick: () => navigate({ screen: 'home' }) }, 'Home'),
      ]),
    ]),
  ]));
}

/* ==================== ACHIEVEMENTS SCREEN ==================== */
function renderAwards(c) {
  const totalStars = getTotalStars(state);
  const completed = getCompletedCount(state);
  const playerLevel = 1 + Math.floor(totalStars / 10);

  c.append(el('div', { class: 'row' }, [
    el('button', { type: 'button', class: 'icon-btn', 'aria-label': 'Back', onClick: () => navigate({ screen: 'home' }) }, '←'),
    el('div', {}, [
      el('h1', { class: 'section-title' }, 'My Achievements'),
      el('span', { class: 'subtitle' }, `${state.achievements.length} of ${ACHIEVEMENTS.length} trophies unlocked`),
    ]),
  ]));

  c.append(el('div', { class: 'card', style: 'background:#fef3c7;border-color:#fbbf24;' }, [
    el('div', { class: 'row-between' }, [
      el('div', {}, [
        el('h2', { style: 'font-size:22px;' }, `🏆 ${totalStars} Stars Earned`),
        el('span', { class: 'subtitle' }, `${completed} levels completed • Lv. ${playerLevel}`),
      ]),
      el('span', { style: 'font-size:40px;' }, '👑'),
    ]),
  ]));

  const grid = el('div', { class: 'grid-2' });
  ACHIEVEMENTS.forEach((b) => {
    const unlocked = state.achievements.includes(b.id);
    grid.append(el('div', { class: 'card', style: `text-align:center;opacity:${unlocked ? 1 : 0.6};border-color:${unlocked ? '#fbbf24' : '#cbd5e1'};` }, [
      el('div', { style: `width:50px;height:50px;margin:0 auto 6px;border-radius:50%;display:grid;place-items:center;font-size:24px;background:${unlocked ? '#fef3c7' : '#e2e8f0'};` }, unlocked ? b.emoji : '🔒'),
      el('strong', { style: 'display:block;font-size:13px;' }, b.title),
      el('span', { class: 'subtitle', style: 'display:block;font-size:11px;' }, b.desc),
    ]));
  });
  c.append(grid);
}

/* ==================== SETTINGS & PARENT GATE ==================== */
function renderSettings(c) {
  c.append(el('div', { class: 'row' }, [
    el('button', { type: 'button', class: 'icon-btn', 'aria-label': 'Back', onClick: () => navigate({ screen: 'home' }) }, '←'),
    el('div', {}, [el('h1', { class: 'section-title' }, 'Settings & Safety'), offlineChipNode()]),
  ]));

  const nameInput = el('input', { class: 'text-input', value: state.playerName, maxLength: 18, 'aria-label': 'Explorer nickname' });
  c.append(el('div', { class: 'card stack' }, [
    el('strong', {}, 'Explorer Nickname (Local Only)'),
    el('div', { class: 'row' }, [
      nameInput,
      el('button', { type: 'button', class: 'btn-3d', style: 'flex:none;', onClick: () => { state.playerName = nameInput.value.trim() || 'Explorer'; saveState(state); showToast('Nickname saved!'); renderApp(); } }, 'Save'),
    ]),
  ]));

  c.append(el('div', { class: 'card stack' }, [
    el('strong', {}, 'Age Group Difficulty'),
    ...Object.values(AGE_GROUPS).map((age) => el('button', {
      type: 'button',
      class: 'row-between',
      style: `width:100%;padding:12px;border-radius:16px;cursor:pointer;text-align:left;border:2px solid ${state.ageGroup === age.id ? '#2563eb' : '#e2e8f0'};background:${state.ageGroup === age.id ? '#dbeafe' : '#f8fafc'};`,
      onClick: () => { state.ageGroup = age.id; saveState(state); soundEngine.playTap(); renderApp(); },
    }, [
      el('div', {}, [el('strong', { style: 'display:block;font-size:14px;' }, age.label), el('span', { class: 'subtitle' }, age.desc)]),
      el('span', { style: 'font-size:18px;' }, state.ageGroup === age.id ? '✅' : '⚪'),
    ])),
  ]));

  c.append(el('div', { class: 'card stack' }, [
    el('strong', {}, 'Sound & Music (Off by default)'),
    el('div', { class: 'row-between' }, [
      el('span', { style: 'font-weight:700;' }, 'Sound Effects'),
      el('button', {
        type: 'button',
        class: `switch-btn ${state.soundEnabled ? 'on' : ''}`,
        onClick: () => {
          state.soundEnabled = !state.soundEnabled;
          soundEngine.soundEnabled = state.soundEnabled;
          saveState(state);
          if (state.soundEnabled) soundEngine.playTap();
          renderApp();
        },
      }, state.soundEnabled ? 'ON' : 'OFF'),
    ]),
    el('div', { class: 'row-between' }, [
      el('span', { style: 'font-weight:700;' }, 'Background Melody'),
      el('button', {
        type: 'button',
        class: `switch-btn ${state.musicEnabled ? 'on' : ''}`,
        onClick: () => {
          state.musicEnabled = !state.musicEnabled;
          soundEngine.setMusicEnabled(state.musicEnabled);
          saveState(state);
          renderApp();
        },
      }, state.musicEnabled ? 'ON' : 'OFF'),
    ]),
  ]));

  // Parent Gate
  const parentCard = el('div', { class: 'card stack', style: 'background:#fffbeb;border-color:#fbbf24;' }, [
    el('strong', {}, '🔐 Parent Settings'),
  ]);
  if (!view.parentUnlocked) {
    parentCard.append(
      el('p', { class: 'subtitle', style: 'margin:0;' }, 'Solve a grown-up check to manage progress reset and child safety notes.'),
      el('button', { type: 'button', class: 'btn-3d btn-gold', onClick: openParentGate }, 'Unlock Parent Area')
    );
  } else {
    parentCard.append(
      el('p', { style: 'margin:0;font-size:13px;font-weight:700;color:#065f46;' }, 'Child Safety Promise: Zero ads, zero chat, zero tracking, zero purchases, zero external browsing links, and zero AI/network calls.'),
      el('button', {
        type: 'button',
        class: 'btn-3d btn-coral',
        onClick: () => {
          if (window.confirm('Reset all saved stars, levels, badges, and settings?')) {
            state = resetState();
            soundEngine.soundEnabled = false;
            soundEngine.setMusicEnabled(false);
            showToast('Progress cleared.');
            renderApp();
          }
        },
      }, '🗑️ Reset All Local Progress')
    );
  }
  c.append(parentCard);
}

function openParentGate() {
  const a = 11 + Math.floor(Math.random() * 8);
  const b = 3 + Math.floor(Math.random() * 6);
  const input = el('input', { class: 'text-input', type: 'number', placeholder: 'Answer', style: 'margin:10px 0;' });
  const err = el('div', { style: 'color:#d63256;font-size:12px;font-weight:800;min-height:16px;' });
  modalOverlay.innerHTML = '';
  modalOverlay.append(el('div', { class: 'modal-card' }, [
    el('h2', {}, 'Grown-Up Check'),
    el('p', { class: 'subtitle', style: 'margin:6px 0 4px;' }, 'Please solve to unlock Parent Settings:'),
    el('div', { style: 'font-size:26px;font-weight:800;color:#2563eb;' }, `${a} × ${b} = ?`),
    input,
    err,
    el('div', { class: 'row', style: 'margin-top:8px;' }, [
      el('button', { type: 'button', class: 'btn-3d', onClick: () => { modalOverlay.hidden = true; } }, 'Cancel'),
      el('button', {
        type: 'button',
        class: 'btn-3d btn-emerald',
        onClick: () => {
          if (parseInt(input.value, 10) === a * b) {
            modalOverlay.hidden = true;
            view.parentUnlocked = true;
            renderApp();
          } else {
            err.textContent = 'Incorrect — please try again.';
          }
        },
      }, 'Unlock'),
    ]),
  ]));
  modalOverlay.hidden = false;
}

// Wire Bottom Navigation
bottomNav.querySelectorAll('.nav-btn').forEach((btn) => {
  btn.addEventListener('click', () => {
    const dest = btn.dataset.nav;
    navigate({ screen: dest, worldId: dest === 'worlds' ? null : view.worldId });
  });
});

// Online / Offline listeners
window.addEventListener('online', () => { showToast('Back online!'); if (['home', 'settings'].includes(view.screen)) renderApp(); });
window.addEventListener('offline', () => { showToast('Offline mode active — keep playing!'); if (['home', 'settings'].includes(view.screen)) renderApp(); });

// Register Service Worker with relative path safe for GitHub Pages subpaths
if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('./service-worker.js', { scope: './' }).catch((err) => {
      console.warn('Service worker registration skipped:', err);
    });
  });
}

renderApp();
