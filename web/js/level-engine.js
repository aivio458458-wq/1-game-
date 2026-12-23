/**
 * WonderKids AI — Procedural Level Engine (js/level-engine.js)
 * Stateless deterministic 1000-level engine across 5 difficulty stages
 * and 4 age groups. Never loads all 1000 levels into memory at once.
 */

export const TOTAL_LEVELS = 1000;

export const DIFFICULTY_STAGES = Object.freeze([
  { id: 'beginner', label: 'Beginner', minLevel: 1, maxLevel: 200, index: 0, badge: '🌱', color: '#10B981' },
  { id: 'explorer', label: 'Explorer', minLevel: 201, maxLevel: 400, index: 1, badge: '🧭', color: '#06B6D4' },
  { id: 'challenger', label: 'Challenger', minLevel: 401, maxLevel: 600, index: 2, badge: '⚡', color: '#F59E0B' },
  { id: 'expert', label: 'Expert', minLevel: 601, maxLevel: 800, index: 3, badge: '🔥', color: '#F97316' },
  { id: 'master', label: 'Master', minLevel: 801, maxLevel: 1000, index: 4, badge: '👑', color: '#8B5CF6' },
]);

export const AGE_GROUPS = Object.freeze({
  '5-6': {
    id: '5-6',
    label: '5–6 years',
    vocabTier: 0,
    maxAddNumber: 12,
    maxMulNumber: 5,
    hintCount: 4,
    questionsPerLevel: 4,
    instructionStyle: 'short',
  },
  '7-8': {
    id: '7-8',
    label: '7–8 years',
    vocabTier: 1,
    maxAddNumber: 35,
    maxMulNumber: 9,
    hintCount: 3,
    questionsPerLevel: 5,
    instructionStyle: 'standard',
  },
  '9-10': {
    id: '9-10',
    label: '9–10 years',
    vocabTier: 2,
    maxAddNumber: 90,
    maxMulNumber: 12,
    hintCount: 2,
    questionsPerLevel: 5,
    instructionStyle: 'detailed',
  },
  '11-12': {
    id: '11-12',
    label: '11–12 years',
    vocabTier: 3,
    maxAddNumber: 200,
    maxMulNumber: 15,
    hintCount: 2,
    questionsPerLevel: 6,
    instructionStyle: 'challenge',
  },
});

/**
 * FNV-1a style deterministic 32-bit seed hash.
 */
export function hashSeed(...parts) {
  let h = 2166136261 >>> 0;
  for (const part of parts) {
    const str = String(part);
    for (let i = 0; i < str.length; i++) {
      h ^= str.charCodeAt(i);
      h = Math.imul(h, 16777619) >>> 0;
    }
    h ^= 0x9e3779b9;
  }
  return h >>> 0;
}

/**
 * Mulberry32 deterministic PRNG so every (gameId, level, ageGroup) yields
 * the exact same playable challenge offline and across reloads.
 */
export function createSeededRandom(seed) {
  let state = (seed >>> 0) || 0x6d2b79f5;
  return {
    next() {
      state = (state + 0x6d2b79f5) >>> 0;
      let t = state;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    },
    nextInt(minInclusive, maxInclusive) {
      if (maxInclusive === undefined) {
        const bound = Math.max(1, minInclusive);
        return Math.floor(this.next() * bound);
      }
      if (maxInclusive <= minInclusive) return minInclusive;
      return minInclusive + Math.floor(this.next() * (maxInclusive - minInclusive + 1));
    },
    pick(list) {
      return list[this.nextInt(list.length)];
    },
    shuffled(list) {
      const copy = [...list];
      for (let i = copy.length - 1; i > 0; i--) {
        const j = this.nextInt(i + 1);
        [copy[i], copy[j]] = [copy[j], copy[i]];
      }
      return copy;
    },
  };
}

export function getStageForLevel(rawLevel) {
  const level = Math.min(TOTAL_LEVELS, Math.max(1, Number(rawLevel) || 1));
  return DIFFICULTY_STAGES.find((s) => level >= s.minLevel && level <= s.maxLevel) || DIFFICULTY_STAGES[0];
}

export function getAgeProfile(ageId) {
  return AGE_GROUPS[ageId] || AGE_GROUPS['7-8'];
}

/**
 * Computes a complete on-demand LevelSpec for any gameId and level 1..1000.
 * All 1000 levels are always unlocked and selectable.
 */
export function createLevelSpec(gameId, rawLevel, ageId = '7-8') {
  const levelNumber = Math.min(TOTAL_LEVELS, Math.max(1, Math.floor(Number(rawLevel) || 1)));
  const stage = getStageForLevel(levelNumber);
  const ageProfile = getAgeProfile(ageId);
  const seed = hashSeed(gameId, levelNumber, ageProfile.id, 'wk_v1');

  const normalizedLevel = (levelNumber - 1) / (TOTAL_LEVELS - 1);
  const stageProgress = (levelNumber - stage.minLevel) / (stage.maxLevel - stage.minLevel);
  const ageOffset = ageProfile.vocabTier * 0.14;
  const complexityFactor = Math.min(1, Math.max(0.05, normalizedLevel * 0.72 + ageOffset));

  const stageQuestionBonus = stage.index >= 4 ? 2 : stage.index >= 2 ? 1 : 0;
  const questionCount = Math.min(8, Math.max(3, ageProfile.questionsPerLevel + stageQuestionBonus));
  const targetScorePerItem = 100 + stage.index * 25;
  const speedBonusSeconds = Math.max(22, 60 - stage.index * 7 + (3 - ageProfile.vocabTier) * 8);

  return {
    gameId,
    levelNumber,
    stage,
    stageProgress,
    ageGroup: ageProfile,
    seed,
    unlocked: true,
    questionCount,
    maxHints: ageProfile.hintCount,
    complexityFactor,
    speedBonusSeconds,
    targetScorePerItem,
    variationIndex: (levelNumber - 1) % 6,
  };
}

/**
 * Returns level numbers belonging to a stage for virtualized rendering.
 */
export function getStageRange(stageId, page = 0, pageSize = 50) {
  const stage = DIFFICULTY_STAGES.find((s) => s.id === stageId) || DIFFICULTY_STAGES[0];
  const start = stage.minLevel + page * pageSize;
  const end = Math.min(stage.maxLevel, start + pageSize - 1);
  const levels = [];
  for (let n = start; n <= end; n++) levels.push(n);
  return { stage, levels, hasMore: end < stage.maxLevel, totalInStage: stage.maxLevel - stage.minLevel + 1 };
}

export function calculateStars(correctCount, totalCount, mistakes = 0) {
  if (!totalCount || totalCount <= 0) return 3;
  const ratio = correctCount / totalCount;
  if (ratio >= 0.99 && mistakes <= 1) return 3;
  if (ratio >= 0.75 || mistakes <= 3) return 2;
  return 1;
}

export default {
  TOTAL_LEVELS,
  DIFFICULTY_STAGES,
  AGE_GROUPS,
  hashSeed,
  createSeededRandom,
  getStageForLevel,
  getAgeProfile,
  createLevelSpec,
  getStageRange,
  calculateStars,
};
