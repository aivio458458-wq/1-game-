/**
 * WonderKids AI — Procedural Question & Puzzle Generator (js/question-generator.js)
 * Generates validated, deterministic, age-adaptive challenges across all 8 game worlds
 * and all 1000 levels per game without external APIs or pre-loading.
 */

import { createLevelSpec, createSeededRandom, hashSeed } from './level-engine.js';

const VOCAB_BANK = [
  // Tier 0 (5-6 yrs)
  { word: 'CAT', emoji: '🐱', clue: 'A purring furry pet', tier: 0 },
  { word: 'DOG', emoji: '🐶', clue: 'A barking loyal friend', tier: 0 },
  { word: 'SUN', emoji: '☀️', clue: 'Bright yellow star in our sky', tier: 0 },
  { word: 'STAR', emoji: '⭐', clue: 'Twinkles high at night', tier: 0 },
  { word: 'FISH', emoji: '🐟', clue: 'Swims in water with fins', tier: 0 },
  { word: 'FROG', emoji: '🐸', clue: 'Green jumper near ponds', tier: 0 },
  { word: 'MOON', emoji: '🌙', clue: 'Glows softly at night', tier: 0 },
  { word: 'BEAR', emoji: '🐻', clue: 'Fluffy animal who loves honey', tier: 0 },
  // Tier 1 (7-8 yrs)
  { word: 'APPLE', emoji: '🍎', clue: 'Crunchy red or green fruit', tier: 1 },
  { word: 'TRAIN', emoji: '🚂', clue: 'Rides fast on steel tracks', tier: 1 },
  { word: 'TIGER', emoji: '🐯', clue: 'Striped big cat from the jungle', tier: 1 },
  { word: 'ROBOT', emoji: '🤖', clue: 'Clever helper machine', tier: 1 },
  { word: 'CLOUD', emoji: '☁️', clue: 'Fluffy floating water drops', tier: 1 },
  { word: 'WHALE', emoji: '🐋', clue: 'Largest giant in the ocean', tier: 1 },
  // Tier 2 (9-10 yrs)
  { word: 'ROCKET', emoji: '🚀', clue: 'Blasts explorers to orbit', tier: 2 },
  { word: 'PLANET', emoji: '🪐', clue: 'Large world circling a star', tier: 2 },
  { word: 'FOREST', emoji: '🌲', clue: 'Wide land filled with trees', tier: 2 },
  { word: 'BRIDGE', emoji: '🌉', clue: 'Connects banks over water', tier: 2 },
  { word: 'DOLPHIN', emoji: '🐬', clue: 'Playful smart ocean mammal', tier: 2 },
  { word: 'COMPASS', emoji: '🧭', clue: 'Tool pointing toward north', tier: 2 },
  // Tier 3 (11-12 yrs)
  { word: 'GALAXY', emoji: '🌌', clue: 'Millions of stars bound by gravity', tier: 3 },
  { word: 'VOLCANO', emoji: '🌋', clue: 'Mountain that can erupt lava', tier: 3 },
  { word: 'ECLIPSE', emoji: '🌑', clue: 'When moon or Earth blocks sunlight', tier: 3 },
  { word: 'CRYSTAL', emoji: '💎', clue: 'Sparkling geometric mineral', tier: 3 },
  { word: 'HABITAT', emoji: '🏞️', clue: 'Natural home of living things', tier: 3 },
];

const TRIVIA_BANK = {
  animals: [
    { q: 'Which land animal is the tallest?', a: 'Giraffe', d: ['Elephant', 'Zebra', 'Lion'], e: '🦒', h: 'It reaches tall treetop leaves.', t: 0 },
    { q: 'Which bird swims wonderfully but cannot fly?', a: 'Penguin', d: ['Eagle', 'Parrot', 'Sparrow'], e: '🐧', h: 'Wears black-and-white feathers.', t: 0 },
    { q: 'How many legs does a spider have?', a: '8', d: ['6', '10', '4'], e: '🕷️', h: 'Two more than an insect.', t: 0 },
    { q: 'Which mammal is the largest ever known?', a: 'Blue Whale', d: ['Elephant', 'Giraffe', 'Shark'], e: '🐋', h: 'It swims in deep oceans.', t: 1 },
    { q: 'Which mammal is capable of true flight?', a: 'Bat', d: ['Flying Squirrel', 'Ostrich', 'Otter'], e: '🦇', h: 'Uses echolocation at dusk.', t: 2 },
  ],
  human_body: [
    { q: 'Which organ pumps blood around your body?', a: 'Heart', d: ['Brain', 'Lung', 'Stomach'], e: '🫀', h: 'Feel it beat inside your chest!', t: 0 },
    { q: 'Which organs fill with air when you breathe?', a: 'Lungs', d: ['Kidneys', 'Bones', 'Eyes'], e: '🫁', h: 'Protected by your ribcage.', t: 0 },
    { q: 'How many bones are in an adult human body?', a: '206', d: ['100', '350', '88'], e: '🦴', h: 'Just over two hundred.', t: 2 },
  ],
  space: [
    { q: 'Which planet is called the Red Planet?', a: 'Mars', d: ['Jupiter', 'Saturn', 'Earth'], e: '🔴', h: 'Iron dust makes it look rusty.', t: 0 },
    { q: 'Which planet has the brightest icy rings?', a: 'Saturn', d: ['Venus', 'Mars', 'Mercury'], e: '🪐', h: 'Looks like giant hula hoops.', t: 0 },
    { q: 'What force keeps planets orbiting the Sun?', a: 'Gravity', d: ['Magnetism', 'Wind', 'Friction'], e: '🪐', h: 'Keeps your feet on Earth too.', t: 2 },
  ],
  plants: [
    { q: 'Which plant part absorbs water from soil?', a: 'Roots', d: ['Leaves', 'Petals', 'Seeds'], e: '🌱', h: 'Grows underground.', t: 0 },
    { q: 'What gas do green plants release?', a: 'Oxygen', d: ['Helium', 'Smoke', 'Neon'], e: '🌿', h: 'We breathe it every day.', t: 1 },
    { q: 'How do leaves make food from sunlight?', a: 'Photosynthesis', d: ['Freezing', 'Melting', 'Orbiting'], e: '🍃', h: 'Photo means light!', t: 2 },
  ],
  weather: [
    { q: 'What appears when rain meets bright sunlight?', a: 'Rainbow', d: ['Blizzard', 'Fog', 'Tornado'], e: '🌈', h: 'Seven colorful arcs.', t: 0 },
    { q: 'Which tool measures temperature?', a: 'Thermometer', d: ['Compass', 'Ruler', 'Telescope'], e: '🌡️', h: 'Used for weather and fevers.', t: 1 },
  ],
  flags: [
    { q: 'Which country has a red maple leaf flag?', a: 'Canada', d: ['Japan', 'Brazil', 'Italy'], e: '🇨🇦', h: 'North of the United States.', t: 0 },
    { q: 'Which flag has a red circle on white?', a: 'Japan', d: ['France', 'India', 'Spain'], e: '🇯🇵', h: 'Land of the Rising Sun.', t: 0 },
    { q: 'Which flag shows green, yellow & a blue globe?', a: 'Brazil', d: ['Norway', 'Kenya', 'Greece'], e: '🇧🇷', h: 'Home to the Amazon Rainforest.', t: 1 },
  ],
  countries: [
    { q: 'What is the capital of France?', a: 'Paris', d: ['London', 'Rome', 'Berlin'], e: '🇫🇷', h: 'Home to the Eiffel Tower.', t: 1 },
    { q: 'What is the capital of Japan?', a: 'Tokyo', d: ['Seoul', 'Osaka', 'Beijing'], e: '🇯🇵', h: 'Famous for bullet trains.', t: 1 },
    { q: 'Which country is famous for kangaroos?', a: 'Australia', d: ['Egypt', 'Canada', 'Peru'], e: '🇦🇺', h: 'A sunny island continent.', t: 0 },
  ],
  oceans: [
    { q: 'Which is the largest ocean on Earth?', a: 'Pacific Ocean', d: ['Arctic Ocean', 'Indian Ocean', 'Atlantic Ocean'], e: '🌊', h: 'Covers a third of Earth.', t: 1 },
    { q: 'How many major oceans cover Earth?', a: '5', d: ['2', '9', '12'], e: '🌍', h: 'Pacific, Atlantic, Indian, Southern, Arctic.', t: 1 },
  ],
  continents: [
    { q: 'How many continents exist on Earth?', a: '7', d: ['4', '5', '10'], e: '🌍', h: 'Count Asia through Antarctica.', t: 0 },
    { q: 'Which icy continent has emperor penguins?', a: 'Antarctica', d: ['Africa', 'Europe', 'Asia'], e: '🐧', h: 'At the bottom of the globe.', t: 0 },
  ],
  landmarks: [
    { q: 'Where is the Eiffel Tower located?', a: 'Paris', d: ['London', 'Tokyo', 'New York'], e: '🗼', h: 'Capital city of France.', t: 0 },
    { q: 'Where stands the Statue of Liberty?', a: 'New York', d: ['Miami', 'Seattle', 'Boston'], e: '🗽', h: 'Holds a torch in the harbor.', t: 0 },
  ],
  english: [
    { q: 'Which word rhymes with CAT?', a: 'HAT', d: ['DOG', 'SUN', 'CAR'], e: '🎵', h: 'Same -AT ending sound.', t: 0 },
    { q: 'What is the opposite of HOT?', a: 'COLD', d: ['WARM', 'FAST', 'LOUD'], e: '❄️', h: 'Think of ice cream!', t: 0 },
    { q: 'What is the plural of child?', a: 'Children', d: ['Childs', 'Childes', 'Childrens'], e: '👧', h: 'Irregular plural form.', t: 2 },
  ],
  general: [
    { q: 'How many days are in one week?', a: '7', d: ['5', '10', '12'], e: '📅', h: 'Sunday through Saturday.', t: 0 },
    { q: 'Blue mixed with yellow makes what color?', a: 'Green', d: ['Purple', 'Orange', 'Pink'], e: '🎨', h: 'Color of fresh grass.', t: 0 },
    { q: 'What has keys that open no locks?', a: 'A piano', d: ['A chest', 'A pocket', 'A door'], e: '🎹', h: 'Plays musical notes.', t: 2 },
  ],
};

function buildNumericOptions(rng, answer, minVal = 0) {
  const values = new Set([answer]);
  const spread = Math.max(4, Math.floor(Math.abs(answer) / 4) + 3);
  let tries = 0;
  while (values.size < 4 && tries < 40) {
    tries++;
    const delta = rng.nextInt(1, spread) * (rng.nextInt(2) === 0 ? 1 : -1);
    const candidate = Math.max(minVal, answer + delta);
    if (candidate !== answer) values.add(candidate);
  }
  let filler = minVal;
  while (values.size < 4) {
    if (filler !== answer) values.add(filler);
    filler++;
  }
  return rng.shuffled([...values].map(String));
}

function validateQuestion(q) {
  const uniqueOpts = new Set(q.options);
  return (
    typeof q.prompt === 'string' &&
    q.prompt.length > 0 &&
    uniqueOpts.size === 4 &&
    uniqueOpts.has(q.correctAnswer)
  );
}

function makeMathQuestion(rng, spec, mode) {
  const { ageGroup, stage } = spec;
  const maxAdd = Math.min(500, ageGroup.maxAddNumber + stage.index * Math.floor(ageGroup.maxAddNumber / 2));
  const maxMul = Math.min(20, ageGroup.maxMulNumber + stage.index * 2);

  if (mode === 'addition') {
    const a = rng.nextInt(1, maxAdd);
    const b = rng.nextInt(1, maxAdd);
    const ans = a + b;
    return { prompt: `${a} + ${b} = ?`, visualEmoji: '➕', options: buildNumericOptions(rng, ans, 1), correctAnswer: String(ans), hint: `Start at ${a} and count up ${b}.` };
  }
  if (mode === 'subtraction') {
    const a = rng.nextInt(3, Math.max(4, maxAdd));
    const b = rng.nextInt(1, a - 1);
    const ans = a - b;
    return { prompt: `${a} − ${b} = ?`, visualEmoji: '➖', options: buildNumericOptions(rng, ans, 0), correctAnswer: String(ans), hint: `Count back ${b} from ${a}.` };
  }
  if (mode === 'multiplication') {
    const a = rng.nextInt(2, maxMul);
    const b = rng.nextInt(1, Math.min(12, maxMul));
    const ans = a * b;
    return { prompt: `${a} × ${b} = ?`, visualEmoji: '✖️', options: buildNumericOptions(rng, ans, 1), correctAnswer: String(ans), hint: `${a} equal groups of ${b}.` };
  }
  if (mode === 'division') {
    const div = rng.nextInt(2, Math.max(3, Math.min(15, maxMul)));
    const q = rng.nextInt(1, Math.max(4, Math.min(15, maxMul)));
    const dividend = div * q;
    return { prompt: `${dividend} ÷ ${div} = ?`, visualEmoji: '➗', options: buildNumericOptions(rng, q, 1), correctAnswer: String(q), hint: `What times ${div} equals ${dividend}?` };
  }
  if (mode === 'sequence') {
    const step = rng.nextInt(2, 4 + stage.index * 2 + ageGroup.vocabTier);
    const start = rng.nextInt(1, 15 + stage.index * 6);
    const terms = Array.from({ length: 5 }, (_, i) => start + i * step);
    const missing = rng.nextInt(2, 4);
    const ans = terms[missing];
    const display = terms.map((n, i) => (i === missing ? '❓' : n)).join('  •  ');
    return { prompt: `Find the missing number:\n${display}`, visualEmoji: '📈', options: buildNumericOptions(rng, ans, 0), correctAnswer: String(ans), hint: `Each jump adds +${step}.` };
  }
  // Counting default
  const maxItems = Math.min(24, 6 + ageGroup.vocabTier * 3 + stage.index * 2);
  const count = rng.nextInt(2, maxItems);
  const emoji = rng.pick(['🍎', '⭐', '🎈', '🍓', '🦋', '🐟', '🌼', '🍪']);
  return { prompt: 'How many items can you count?', visualEmoji: emoji, countTotal: count, options: buildNumericOptions(rng, count, 1), correctAnswer: String(count), hint: 'Count row by row!' };
}

function makeTriviaQuestion(rng, spec, topic) {
  const poolRaw = TRIVIA_BANK[topic] || Object.values(TRIVIA_BANK).flat();
  const matched = poolRaw.filter((item) => item.t <= spec.ageGroup.vocabTier + 1);
  const pool = matched.length > 0 ? matched : poolRaw;
  const item = pool[(spec.levelNumber + rng.nextInt(pool.length)) % pool.length];
  return {
    prompt: item.q,
    visualEmoji: item.e,
    options: rng.shuffled([...item.d.slice(0, 3), item.a]),
    correctAnswer: item.a,
    hint: item.h,
  };
}

/**
 * Generates validated questions for a given gameId, levelNumber (1..1000), and ageId.
 */
export function generateLevelQuestions(gameId, levelNumber, ageId = '7-8') {
  const spec = createLevelSpec(gameId, levelNumber, ageId);
  const questions = [];

  for (let i = 0; i < spec.questionCount; i++) {
    const qRng = createSeededRandom(hashSeed(spec.seed, 'q', i));
    let question;

    switch (gameId) {
      case 'addition_adventure': question = makeMathQuestion(qRng, spec, 'addition'); break;
      case 'subtraction_quest': question = makeMathQuestion(qRng, spec, 'subtraction'); break;
      case 'multiplication_master': question = makeMathQuestion(qRng, spec, 'multiplication'); break;
      case 'division_challenge': question = makeMathQuestion(qRng, spec, 'division'); break;
      case 'number_sequence': question = makeMathQuestion(qRng, spec, 'sequence'); break;
      case 'number_counting': question = makeMathQuestion(qRng, spec, 'counting'); break;
      case 'math_race':
      case 'quiz_math': {
        const modes = ['addition', 'subtraction', spec.ageGroup.vocabTier === 0 ? 'counting' : 'multiplication', 'division'];
        question = makeMathQuestion(qRng, spec, modes[i % modes.length]);
        break;
      }
      case 'picture_vocabulary': {
        const pool = VOCAB_BANK.filter((v) => v.tier <= spec.ageGroup.vocabTier + 1);
        const target = qRng.pick(pool);
        const distractors = qRng.shuffled(pool.filter((v) => v.word !== target.word)).slice(0, 3).map((v) => v.word);
        question = { prompt: 'What is this picture?', visualEmoji: target.emoji, options: qRng.shuffled([...distractors, target.word]), correctAnswer: target.word, hint: target.clue };
        break;
      }
      case 'animal_explorer':
      case 'quiz_animals': question = makeTriviaQuestion(qRng, spec, 'animals'); break;
      case 'human_body': question = makeTriviaQuestion(qRng, spec, 'human_body'); break;
      case 'space_explorer':
      case 'quiz_space': question = makeTriviaQuestion(qRng, spec, 'space'); break;
      case 'plant_world': question = makeTriviaQuestion(qRng, spec, 'plants'); break;
      case 'weather_wonders': question = makeTriviaQuestion(qRng, spec, 'weather'); break;
      case 'flag_finder': question = makeTriviaQuestion(qRng, spec, 'flags'); break;
      case 'country_quest': question = makeTriviaQuestion(qRng, spec, 'countries'); break;
      case 'ocean_adventure': question = makeTriviaQuestion(qRng, spec, 'oceans'); break;
      case 'continent_challenge': question = makeTriviaQuestion(qRng, spec, 'continents'); break;
      case 'landmark_explorer': question = makeTriviaQuestion(qRng, spec, 'landmarks'); break;
      case 'quiz_english': question = makeTriviaQuestion(qRng, spec, 'english'); break;
      case 'quiz_science': question = makeTriviaQuestion(qRng, spec, ['animals', 'human_body', 'space', 'plants', 'weather'][qRng.nextInt(5)]); break;
      case 'quiz_geography': question = makeTriviaQuestion(qRng, spec, ['flags', 'countries', 'oceans', 'continents', 'landmarks'][qRng.nextInt(5)]); break;
      default: question = makeTriviaQuestion(qRng, spec, 'general'); break;
    }

    if (validateQuestion(question)) {
      questions.push(question);
    } else {
      questions.push(makeMathQuestion(qRng, spec, 'addition'));
    }
  }

  return { spec, questions };
}

/**
 * Generates deterministic scrambled-word and missing-letter puzzles.
 */
export function generateWordPuzzles(gameId, levelNumber, ageId = '7-8') {
  const spec = createLevelSpec(gameId, levelNumber, ageId);
  const pool = VOCAB_BANK.filter((v) => v.tier <= spec.ageGroup.vocabTier + 1);
  const alphabet = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');
  const puzzles = [];

  for (let i = 0; i < Math.min(5, spec.questionCount); i++) {
    const rng = createSeededRandom(hashSeed(spec.seed, 'word', i));
    const item = pool[(spec.levelNumber * 3 + i + rng.nextInt(pool.length)) % pool.length];
    const missingIndex = rng.nextInt(item.word.length);
    const missingChar = item.word[missingIndex];
    const missingChoices = rng.shuffled([...rng.shuffled(alphabet.filter((c) => c !== missingChar)).slice(0, 3), missingChar]);
    let scrambled = rng.shuffled(item.word.split(''));
    if (scrambled.join('') === item.word && scrambled.length > 1) scrambled = scrambled.reverse();
    puzzles.push({ targetWord: item.word, clue: item.clue, emoji: item.emoji, missingIndex, scrambledLetters: scrambled, missingChoices });
  }
  return { spec, puzzles };
}

export default {
  generateLevelQuestions,
  generateWordPuzzles,
};
