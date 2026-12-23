/**
 * WonderKids AI — Local Progress Manager (js/progress-manager.js)
 * 100% localStorage persistence — zero login, zero backend, zero personal data collection.
 */

const STORAGE_KEY = 'wonderkids_ai_state_v1';

const DEFAULT_STATE = {
  playerName: 'Explorer',
  ageGroup: '7-8',
  soundEnabled: false, // Strictly muted until explicitly enabled by user
  musicEnabled: false,
  dailyDate: '',
  dailyStreak: 0,
  screenTimeMinutes: 30,
  progress: {}, // { "gameId:level": { stars, score } }
  achievements: [],
  bookmarks: [],
};

export function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return structuredClone(DEFAULT_STATE);
    const parsed = JSON.parse(raw);
    return {
      ...DEFAULT_STATE,
      ...parsed,
      progress: parsed.progress && typeof parsed.progress === 'object' ? parsed.progress : {},
      achievements: Array.isArray(parsed.achievements) ? parsed.achievements : [],
      bookmarks: Array.isArray(parsed.bookmarks) ? parsed.bookmarks : [],
    };
  } catch (_err) {
    return structuredClone(DEFAULT_STATE);
  }
}

export function saveState(state) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch (_err) {
    // Gracefully ignore storage quota errors
  }
}

export function resetState() {
  const fresh = structuredClone(DEFAULT_STATE);
  saveState(fresh);
  return fresh;
}

export function getTotalStars(state) {
  return Object.values(state.progress).reduce((sum, rec) => sum + (Number(rec.stars) || 0), 0);
}

export function getCompletedCount(state) {
  return Object.keys(state.progress).length;
}

export function getGameProgress(state, gameId) {
  const prefix = `${gameId}:`;
  let count = 0;
  let stars = 0;
  for (const [k, v] of Object.entries(state.progress)) {
    if (k.startsWith(prefix)) {
      count++;
      stars += Number(v.stars) || 0;
    }
  }
  return { count, stars };
}

export function recordLevelCompletion(state, gameId, levelNumber, stars, score, worldId, isDaily = false) {
  const key = `${gameId}:${levelNumber}`;
  const prev = state.progress[key] || { stars: 0, score: 0 };
  state.progress[key] = {
    stars: Math.max(prev.stars, Math.min(3, Math.max(1, stars))),
    score: Math.max(prev.score, Math.max(0, score)),
  };

  if (isDaily) {
    const today = new Date().toISOString().slice(0, 10);
    if (state.dailyDate !== today) {
      state.dailyDate = today;
      state.dailyStreak = (state.dailyStreak || 0) + 1;
    }
  }

  const newlyUnlocked = [];
  const grant = (id) => {
    if (!state.achievements.includes(id)) {
      state.achievements.push(id);
      newlyUnlocked.push(id);
    }
  };

  const count = getCompletedCount(state);
  const totalStars = getTotalStars(state);
  const threeStarCount = Object.values(state.progress).filter((r) => r.stars === 3).length;

  grant('first_win');
  if (count >= 5) grant('five_levels');
  if (count >= 15) grant('fifteen_levels');
  if (totalStars >= 50) grant('fifty_stars');
  if (threeStarCount >= 3) grant('three_star_ace');
  if (worldId === 'abc') grant('abc_hero');
  if (worldId === 'math') grant('math_whiz');
  if (worldId === 'science') grant('science_star');
  if (worldId === 'world') grant('globe_trotter');
  if (worldId === 'creative') grant('creative_soul');
  if (worldId === 'story') grant('bookworm');
  if (levelNumber >= 801) grant('master_tier');

  saveState(state);
  return newlyUnlocked;
}
