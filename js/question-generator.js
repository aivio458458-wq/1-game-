/**
 * WonderKids AI — Procedural Question & Puzzle Generator (js/question-generator.js)
 * Generates validated deterministic challenges across all 8 worlds & 1,000 levels.
 */

import { createLevelSpec, createSeededRandom, hashSeed } from './level-engine.js';

const VOCAB_BANK = [
  { word: 'CAT', emoji: '🐱', clue: 'A purring furry pet', tier: 0 },
  { word: 'DOG', emoji: '🐶', clue: 'A barking loyal friend', tier: 0 },
  { word: 'SUN', emoji: '☀️', clue: 'Bright yellow star in our sky', tier: 0 },
  { word: 'STAR', emoji: '⭐', clue: 'Twinkles high at night', tier: 0 },
  { word: 'FISH', emoji: '🐟', clue: 'Swims in water with fins', tier: 0 },
  { word: 'FROG', emoji: '🐸', clue: 'Green jumper near ponds', tier: 0 },
  { word: 'MOON', emoji: '🌙', clue: 'Glows softly at night', tier: 0 },
  { word: 'BEAR', emoji: '🐻', clue: 'Fluffy animal who loves honey', tier: 0 },
  { word: 'DUCK', emoji: '🦆', clue: 'Says quack on the lake', tier: 0 },
  { word: 'BOAT', emoji: '⛵', clue: 'Sails across the water', tier: 0 },
  { word: 'APPLE', emoji: '🍎', clue: 'Crunchy red or green fruit', tier: 1 },
  { word: 'TRAIN', emoji: '🚂', clue: 'Rides fast on steel tracks', tier: 1 },
  { word: 'TIGER', emoji: '🐯', clue: 'Striped big cat from the jungle', tier: 1 },
  { word: 'ROBOT', emoji: '🤖', clue: 'Clever helper machine', tier: 1 },
  { word: 'CLOUD', emoji: '☁️', clue: 'Fluffy floating water drops', tier: 1 },
  { word: 'WHALE', emoji: '🐋', clue: 'Largest giant in the ocean', tier: 1 },
  { word: 'PIZZA', emoji: '🍕', clue: 'Cheesy round slice favorite', tier: 1 },
  { word: 'EARTH', emoji: '🌍', clue: 'The blue planet we live on', tier: 1 },
  { word: 'ROCKET', emoji: '🚀', clue: 'Blasts explorers to orbit', tier: 2 },
  { word: 'PLANET', emoji: '🪐', clue: 'Large world circling a star', tier: 2 },
  { word: 'FOREST', emoji: '🌲', clue: 'Wide land filled with trees', tier: 2 },
  { word: 'BRIDGE', emoji: '🌉', clue: 'Connects banks over water', tier: 2 },
  { word: 'DOLPHIN', emoji: '🐬', clue: 'Playful smart ocean mammal', tier: 2 },
  { word: 'COMPASS', emoji: '🧭', clue: 'Tool pointing toward north', tier: 2 },
  { word: 'GALAXY', emoji: '🌌', clue: 'Millions of stars bound by gravity', tier: 3 },
  { word: 'VOLCANO', emoji: '🌋', clue: 'Mountain that can erupt lava', tier: 3 },
  { word: 'ECLIPSE', emoji: '🌑', clue: 'When moon or Earth blocks sunlight', tier: 3 },
  { word: 'CRYSTAL', emoji: '💎', clue: 'Sparkling geometric mineral', tier: 3 },
  { word: 'HABITAT', emoji: '🏞️', clue: 'Natural home of living things', tier: 3 },
];

const ALPHABET_WORDS = [
  ['A', 'Apple', '🍎'], ['B', 'Balloon', '🎈'], ['C', 'Cat', '🐱'], ['D', 'Dolphin', '🐬'],
  ['E', 'Elephant', '🐘'], ['F', 'Frog', '🐸'], ['G', 'Giraffe', '🦒'], ['H', 'House', '🏠'],
  ['I', 'Ice Cream', '🍦'], ['J', 'Jellyfish', '🪼'], ['K', 'Kangaroo', '🦘'], ['L', 'Lion', '🦁'],
  ['M', 'Moon', '🌙'], ['N', 'Nest', '🪺'], ['O', 'Octopus', '🐙'], ['P', 'Penguin', '🐧'],
  ['Q', 'Queen', '👑'], ['R', 'Rainbow', '🌈'], ['S', 'Sun', '☀️'], ['T', 'Turtle', '🐢'],
  ['U', 'Umbrella', '☔'], ['V', 'Volcano', '🌋'], ['W', 'Whale', '🐋'], ['X', 'Xylophone', '🎶'],
  ['Y', 'Yo-Yo', '🪀'], ['Z', 'Zebra', '🦓'],
];

const TRIVIA_BANK = {
  animals: [
    { q: 'Which land animal is the tallest?', a: 'Giraffe', d: ['Elephant', 'Zebra', 'Lion'], e: '🦒', h: 'It reaches tall treetop leaves.', t: 0 },
    { q: 'Which bird swims wonderfully but cannot fly?', a: 'Penguin', d: ['Eagle', 'Parrot', 'Sparrow'], e: '🐧', h: 'Wears black-and-white feathers.', t: 0 },
    { q: 'How many legs does a spider have?', a: '8', d: ['6', '10', '4'], e: '🕷️', h: 'Two more than an insect.', t: 0 },
    { q: 'Which mammal is the largest ever known?', a: 'Blue Whale', d: ['Elephant', 'Giraffe', 'Shark'], e: '🐋', h: 'Swims in deep oceans.', t: 1 },
    { q: 'Which animal changes its skin color to hide?', a: 'Chameleon', d: ['Turtle', 'Snake', 'Gecko'], e: '🦎', h: 'Uses camouflage on leaves.', t: 1 },
    { q: 'Which mammal is capable of true flight?', a: 'Bat', d: ['Flying Squirrel', 'Ostrich', 'Otter'], e: '🦇', h: 'Uses echolocation at dusk.', t: 2 },
  ],
  human_body: [
    { q: 'Which organ pumps blood around your body?', a: 'Heart', d: ['Brain', 'Lung', 'Stomach'], e: '🫀', h: 'Feel it beat inside your chest!', t: 0 },
    { q: 'Which part helps you think and dream?', a: 'Brain', d: ['Elbow', 'Ear', 'Knee'], e: '🧠', h: 'Protected by your skull.', t: 0 },
    { q: 'Which organs fill with air when you breathe?', a: 'Lungs', d: ['Kidneys', 'Bones', 'Eyes'], e: '🫁', h: 'Protected by your ribcage.', t: 0 },
    { q: 'How many bones are in an adult human body?', a: '206', d: ['100', '350', '88'], e: '🦴', h: 'Just over two hundred.', t: 2 },
  ],
  space: [
    { q: 'Which planet is called the Red Planet?', a: 'Mars', d: ['Jupiter', 'Saturn', 'Earth'], e: '🔴', h: 'Iron dust gives it a rusty glow.', t: 0 },
    { q: 'Which planet has the brightest icy rings?', a: 'Saturn', d: ['Venus', 'Mars', 'Mercury'], e: '🪐', h: 'Looks like giant hula hoops.', t: 0 },
    { q: 'Which is the largest planet in our solar system?', a: 'Jupiter', d: ['Earth', 'Neptune', 'Venus'], e: '🌌', h: 'Has the Great Red Spot storm.', t: 1 },
    { q: 'What force keeps planets orbiting the Sun?', a: 'Gravity', d: ['Magnetism', 'Wind', 'Friction'], e: '🪐', h: 'Keeps your feet on Earth too.', t: 2 },
  ],
  plants: [
    { q: 'Which plant part absorbs water from soil?', a: 'Roots', d: ['Leaves', 'Petals', 'Seeds'], e: '🌱', h: 'Grows underground.', t: 0 },
    { q: 'What gas do green plants release for us?', a: 'Oxygen', d: ['Helium', 'Smoke', 'Neon'], e: '🌿', h: 'We breathe it every day.', t: 1 },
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
    { q: 'Which flag has 50 stars and red-white stripes?', a: 'United States', d: ['Canada', 'Chile', 'Greece'], e: '🇺🇸', h: 'One star per state!', t: 0 },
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
    { q: 'What is a synonym for HAPPY?', a: 'Joyful', d: ['Sleepy', 'Tiny', 'Angry'], e: '😊', h: 'Means almost the same thing.', t: 1 },
    { q: 'What is the plural of child?', a: 'Children', d: ['Childs', 'Childes', 'Childrens'], e: '👧', h: 'Irregular plural form.', t: 2 },
  ],
  general: [
    { q: 'How many days are in one week?', a: '7', d: ['5', '10', '12'], e: '📅', h: 'Sunday through Saturday.', t: 0 },
    { q: 'Blue mixed with yellow makes what color?', a: 'Green', d: ['Purple', 'Orange', 'Pink'], e: '🎨', h: 'Color of fresh grass.', t: 0 },
    { q: 'What has hands and a face yet never claps?', a: 'A clock', d: ['A glove', 'A mirror', 'A kite'], e: '⏰', h: 'Tick-tock!', t: 1 },
    { q: 'What has keys that open no locks?', a: 'A piano', d: ['A chest', 'A pocket', 'A door'], e: '🎹', h: 'Plays musical notes.', t: 2 },
  ],
};

const STORIES = [
  { theme: 'animal_adventures', title: 'Pip the Brave Squirrel', emoji: '🐿️', p: ['High in the golden oak tree lived Pip, a tiny squirrel with the fluffiest tail.', 'She spotted a baby bird feather on the ground and carried it up to make the nest soft and cozy.'], q: 'Why did Pip carry the feather up the tree?', a: 'To make the nest cozy', d: ['To paint art', 'To build a boat', 'To trade for nuts'], moral: 'Small helpful actions make the world kinder!' },
  { theme: 'friendship_tales', title: 'The Shared Umbrella', emoji: '☔', p: ['Rain tapped the sidewalk as Maya and Leo walked home from art class.', 'Maya held up her big rainbow umbrella and waved Leo underneath so they laughed all the way home.'], q: 'What did Maya do when it started raining?', a: 'Shared her umbrella with Leo', d: ['Ran away alone', 'Hid her paintings', 'Waited indoors'], moral: 'Sharing turns a rainy day into a sunny memory!' },
  { theme: 'moral_stories', title: 'The Honest Fox Cub', emoji: '🦊', p: ['Rusty accidentally bumped the berry basket and spilled berries everywhere.', 'Instead of blaming the wind, he told the truth and helped clean up every single berry!'], q: 'What did Rusty do after spilling the berries?', a: 'Told the truth and helped clean', d: ['Blamed the wind', 'Hid behind a bush', 'Ate them all'], moral: 'Honesty builds trust and makes you proud inside.' },
  { theme: 'space_stories', title: "Nova's Moon Lantern", emoji: '🚀', p: ['Commander Nova piloted her cozy starship toward the silvery Moon with a glowing lantern.', 'She discovered glittering craters and left a friendly flag reading “Hello Universe!”'], q: 'What did Nova discover on the Moon?', a: 'Glittering craters', d: ['Palm trees', 'Busy trains', 'Orange waterfalls'], moral: 'Curiosity helps explorers discover new wonders!' },
];

const SORTER_SETS = [
  { aName: 'Land', aEmoji: '🌳', a: [['Lion', '🦁'], ['Rabbit', '🐰'], ['Bear', '🐻'], ['Fox', '🦊']], bName: 'Ocean', bEmoji: '🌊', b: [['Whale', '🐋'], ['Dolphin', '🐬'], ['Octopus', '🐙'], ['Crab', '🦀']] },
  { aName: 'Fruit', aEmoji: '🍎', a: [['Apple', '🍎'], ['Banana', '🍌'], ['Mango', '🥭'], ['Berry', '🍓']], bName: 'Veggie', bEmoji: '🥕', b: [['Carrot', '🥕'], ['Broccoli', '🥦'], ['Corn', '🌽'], ['Peas', '🫛']] },
  { aName: 'Living', aEmoji: '🌱', a: [['Flower', '🌸'], ['Cat', '🐱'], ['Tree', '🌳'], ['Bee', '🐝']], bName: 'Non-Living', bEmoji: '🪨', b: [['Rock', '🪨'], ['Clock', '⏰'], ['Chair', '🪑'], ['Cup', '🥤']] },
];

function buildNumericOptions(rng, answer, minVal = 0) {
  const values = new Set([answer]);
  const spread = Math.max(4, Math.floor(Math.abs(answer) / 4) + 3);
  let tries = 0;
  while (values.size < 4 && tries < 40) {
    tries++;
    const candidate = Math.max(minVal, answer + rng.nextInt(1, spread) * (rng.nextInt(2) === 0 ? 1 : -1));
    if (candidate !== answer) values.add(candidate);
  }
  let f = minVal;
  while (values.size < 4) { if (f !== answer) values.add(f); f++; }
  return rng.shuffled([...values].map(String));
}

function makeMath(rng, spec, mode) {
  const { ageGroup, stage } = spec;
  const maxAdd = Math.min(500, ageGroup.maxAddNumber + stage.index * Math.floor(ageGroup.maxAddNumber / 2));
  const maxMul = Math.min(20, ageGroup.maxMulNumber + stage.index * 2);

  if (mode === 'addition') {
    const a = rng.nextInt(1, maxAdd), b = rng.nextInt(1, maxAdd), ans = a + b;
    return { prompt: `${a} + ${b} = ?`, emoji: '➕', options: buildNumericOptions(rng, ans, 1), answer: String(ans), hint: `Start at ${a} and count up ${b}.` };
  }
  if (mode === 'subtraction') {
    const a = rng.nextInt(3, Math.max(4, maxAdd)), b = rng.nextInt(1, a - 1), ans = a - b;
    return { prompt: `${a} − ${b} = ?`, emoji: '➖', options: buildNumericOptions(rng, ans, 0), answer: String(ans), hint: `Count back ${b} from ${a}.` };
  }
  if (mode === 'multiplication') {
    const a = rng.nextInt(2, maxMul), b = rng.nextInt(1, Math.min(12, maxMul)), ans = a * b;
    return { prompt: `${a} × ${b} = ?`, emoji: '✖️', options: buildNumericOptions(rng, ans, 1), answer: String(ans), hint: `Think of ${a} equal groups of ${b}.` };
  }
  if (mode === 'division') {
    const div = rng.nextInt(2, Math.max(3, Math.min(15, maxMul))), q = rng.nextInt(1, Math.max(4, Math.min(15, maxMul)));
    return { prompt: `${div * q} ÷ ${div} = ?`, emoji: '➗', options: buildNumericOptions(rng, q, 1), answer: String(q), hint: `What times ${div} equals ${div * q}?` };
  }
  if (mode === 'sequence') {
    const step = rng.nextInt(2, 4 + stage.index * 2 + ageGroup.vocabTier);
    const start = rng.nextInt(1, 15 + stage.index * 6);
    const terms = Array.from({ length: 5 }, (_, i) => start + i * step);
    const missing = rng.nextInt(2, 4);
    const seq = terms.map((n, i) => (i === missing ? '❓' : n)).join('  •  ');
    return { prompt: `Find the missing number:\n${seq}`, emoji: '📈', options: buildNumericOptions(rng, terms[missing], 0), answer: String(terms[missing]), hint: `Each jump adds +${step}.` };
  }
  const maxItems = Math.min(20, 6 + ageGroup.vocabTier * 3 + stage.index * 2);
  const count = rng.nextInt(2, maxItems);
  const emoji = rng.pick(['🍎', '⭐', '🎈', '🍓', '🦋', '🐟', '🌼', '🍪']);
  return { prompt: 'How many items can you count?', emoji, countTotal: count, options: buildNumericOptions(rng, count, 1), answer: String(count), hint: 'Count row by row!' };
}

function makeTrivia(rng, spec, topic) {
  const poolRaw = TRIVIA_BANK[topic] || Object.values(TRIVIA_BANK).flat();
  const matched = poolRaw.filter((i) => i.t <= spec.ageGroup.vocabTier + 1);
  const pool = matched.length ? matched : poolRaw;
  const item = pool[(spec.levelNumber + rng.nextInt(pool.length)) % pool.length];
  return { prompt: item.q, emoji: item.e, options: rng.shuffled([...item.d.slice(0, 3), item.a]), answer: item.a, hint: item.h };
}

export function generateQuiz(spec) {
  const questions = [];
  for (let i = 0; i < spec.questionCount; i++) {
    const rng = createSeededRandom(hashSeed(spec.seed, 'q', i));
    switch (spec.gameId) {
      case 'alphabet_adventure': {
        const [ch, word, emoji] = rng.pick(ALPHABET_WORDS);
        const others = rng.shuffled(ALPHABET_WORDS.filter((x) => x[0] !== ch)).slice(0, 3).map((x) => x[0]);
        questions.push({ prompt: `Which letter starts "${word}"?`, emoji, options: rng.shuffled([...others, ch]), answer: ch, hint: `Say "${word}" out loud!` });
        break;
      }
      case 'spelling_stars': {
        const pool = VOCAB_BANK.filter((v) => v.tier <= spec.ageGroup.vocabTier + 1);
        const item = rng.pick(pool);
        const wrongs = new Set();
        let k = 0;
        while (wrongs.size < 3 && k < 25) {
          k++;
          const chars = item.word.split('');
          const p = rng.nextInt(chars.length);
          chars[p] = rng.pick(['A', 'E', 'I', 'O', 'U']);
          const s = chars.join('');
          if (s !== item.word) wrongs.add(s);
        }
        while (wrongs.size < 3) wrongs.add(item.word.split('').reverse().join('') + wrongs.size);
        questions.push({ prompt: `Pick the true spelling:\n${item.clue}`, emoji: item.emoji, options: rng.shuffled([...wrongs, item.word]), answer: item.word, hint: `Starts with '${item.word[0]}'.` });
        break;
      }
      case 'picture_vocabulary': {
        const pool = VOCAB_BANK.filter((v) => v.tier <= spec.ageGroup.vocabTier + 1);
        const item = rng.pick(pool);
        const ds = rng.shuffled(pool.filter((v) => v.word !== item.word)).slice(0, 3).map((v) => v.word);
        questions.push({ prompt: 'What is this picture?', emoji: item.emoji, options: rng.shuffled([...ds, item.word]), answer: item.word, hint: item.clue });
        break;
      }
      case 'number_counting': questions.push(makeMath(rng, spec, 'counting')); break;
      case 'addition_adventure': questions.push(makeMath(rng, spec, 'addition')); break;
      case 'subtraction_quest': questions.push(makeMath(rng, spec, 'subtraction')); break;
      case 'multiplication_master': questions.push(makeMath(rng, spec, 'multiplication')); break;
      case 'division_challenge': questions.push(makeMath(rng, spec, 'division')); break;
      case 'number_sequence': questions.push(makeMath(rng, spec, 'sequence')); break;
      case 'math_race':
      case 'quiz_math': {
        const modes = ['addition', 'subtraction', spec.ageGroup.vocabTier === 0 ? 'counting' : 'multiplication', 'division'];
        questions.push(makeMath(rng, spec, modes[i % modes.length]));
        break;
      }
      case 'brain_battle':
        questions.push(i % 2 === 0 ? makeMath(rng, spec, 'addition') : makeTrivia(rng, spec, 'general'));
        break;
      case 'animal_explorer': case 'quiz_animals': questions.push(makeTrivia(rng, spec, 'animals')); break;
      case 'human_body': questions.push(makeTrivia(rng, spec, 'human_body')); break;
      case 'space_explorer': case 'quiz_space': questions.push(makeTrivia(rng, spec, 'space')); break;
      case 'plant_world': questions.push(makeTrivia(rng, spec, 'plants')); break;
      case 'weather_wonders': questions.push(makeTrivia(rng, spec, 'weather')); break;
      case 'flag_finder': questions.push(makeTrivia(rng, spec, 'flags')); break;
      case 'country_quest': questions.push(makeTrivia(rng, spec, 'countries')); break;
      case 'ocean_adventure': questions.push(makeTrivia(rng, spec, 'oceans')); break;
      case 'continent_challenge': questions.push(makeTrivia(rng, spec, 'continents')); break;
      case 'landmark_explorer': questions.push(makeTrivia(rng, spec, 'landmarks')); break;
      case 'quiz_english': questions.push(makeTrivia(rng, spec, 'english')); break;
      case 'quiz_science': questions.push(makeTrivia(rng, spec, rng.pick(['animals', 'human_body', 'space', 'plants', 'weather']))); break;
      case 'quiz_geography': questions.push(makeTrivia(rng, spec, rng.pick(['flags', 'countries', 'oceans', 'continents', 'landmarks']))); break;
      default: questions.push(makeTrivia(rng, spec, 'general')); break;
    }
  }
  return questions;
}

export function generateWordPuzzles(spec) {
  const pool = VOCAB_BANK.filter((v) => v.tier <= spec.ageGroup.vocabTier + 1);
  const alpha = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');
  return Array.from({ length: Math.min(5, spec.questionCount) }, (_, idx) => {
    const rng = createSeededRandom(hashSeed(spec.seed, 'word', idx));
    const item = pool[(spec.levelNumber * 3 + idx + rng.nextInt(pool.length)) % pool.length];
    const missingIndex = rng.nextInt(item.word.length);
    const missingChar = item.word[missingIndex];
    const missingChoices = rng.shuffled([...rng.shuffled(alpha.filter((c) => c !== missingChar)).slice(0, 3), missingChar]);
    let scrambled = rng.shuffled(item.word.split(''));
    if (scrambled.join('') === item.word && scrambled.length > 1) scrambled.reverse();
    return { word: item.word, clue: item.clue, emoji: item.emoji, missingIndex, missingChar, missingChoices, scrambled };
  });
}

export function generateStory(spec) {
  const pool = STORIES.filter((s) => s.theme === spec.gameId);
  const list = pool.length ? pool : STORIES;
  const rng = createSeededRandom(spec.seed);
  const story = list[(spec.levelNumber + rng.nextInt(list.length)) % list.length];
  return { ...story, options: rng.shuffled([...story.d, story.a]) };
}

export function generateSortRound(spec) {
  const rng = createSeededRandom(spec.seed);
  const set = rng.pick(SORTER_SETS);
  const items = rng.shuffled([
    ...set.a.map(([label, emoji]) => ({ label, emoji, first: true })),
    ...set.b.map(([label, emoji]) => ({ label, emoji, first: false })),
  ]).slice(0, Math.min(8, Math.max(5, spec.questionCount)));
  return { firstLabel: set.aName, firstEmoji: set.aEmoji, secondLabel: set.bName, secondEmoji: set.bEmoji, items };
}

export function generateMemoryDeck(spec) {
  const rng = createSeededRandom(spec.seed);
  const pairs = spec.ageGroup.vocabTier === 0 && spec.stage.index <= 1 ? 4 : spec.stage.index >= 2 ? 8 : 6;
  const deck = [];
  if (spec.gameId === 'letter_match') {
    const letters = rng.shuffled('ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('')).slice(0, pairs);
    letters.forEach((u, i) => {
      deck.push({ id: i * 2, key: u, display: u, flipped: false, matched: false });
      deck.push({ id: i * 2 + 1, key: u, display: u.toLowerCase(), flipped: false, matched: false });
    });
  } else {
    const icons = rng.shuffled(['🦁', '🐼', '🚀', '🌈', '🦄', '🐬', '🍕', '⭐', '🎸', '🦋', '🍓', '🐢', '🪐', '🎨', '🦉', '🎈']).slice(0, pairs);
    icons.forEach((e, i) => {
      deck.push({ id: i * 2, key: e, display: e, flipped: false, matched: false });
      deck.push({ id: i * 2 + 1, key: e, display: e, flipped: false, matched: false });
    });
  }
  return rng.shuffled(deck);
}

export function generateMaze(spec) {
  const rng = createSeededRandom(spec.seed);
  const size = Math.min(8, 5 + Math.floor(spec.stage.index / 2) + (spec.ageGroup.vocabTier >= 2 ? 1 : 0));
  const walls = Array.from({ length: size }, () => Array(size).fill(15)); // 1=N,2=E,4=S,8=W
  const visited = Array.from({ length: size }, () => Array(size).fill(false));
  const stack = [[0, 0]];
  visited[0][0] = true;
  const dirs = [[-1, 0, 1, 4], [0, 1, 2, 8], [1, 0, 4, 1], [0, -1, 8, 2]];

  while (stack.length > 0) {
    const [r, c] = stack[stack.length - 1];
    const nexts = dirs
      .map(([dr, dc, bitA, bitB]) => [r + dr, c + dc, bitA, bitB])
      .filter(([nr, nc]) => nr >= 0 && nr < size && nc >= 0 && nc < size && !visited[nr][nc]);
    if (nexts.length === 0) {
      stack.pop();
    } else {
      const [nr, nc, bitA, bitB] = rng.pick(nexts);
      walls[r][c] &= ~bitA;
      walls[nr][nc] &= ~bitB;
      visited[nr][nc] = true;
      stack.push([nr, nc]);
    }
  }
  return { rows: size, cols: size, walls, goalRow: size - 1, goalCol: size - 1 };
}

export function generateSpotRounds(spec) {
  const pairs = [['🍎', '🍅'], ['😀', '😃'], ['🔵', '🟣'], ['⭐', '🌟'], ['🐶', '🐺'], ['🌺', '🌸'], ['🚗', '🚙'], ['⚽', '🏀']];
  return Array.from({ length: spec.questionCount }, (_, i) => {
    const rng = createSeededRandom(hashSeed(spec.seed, 'spot', i));
    const [a, b] = rng.pick(pairs);
    const cols = 4, rows = Math.min(4, 3 + Math.floor(spec.stage.index / 3));
    return { cols, rows, main: a, odd: b, oddIndex: rng.nextInt(cols * rows) };
  });
}

export function generatePatterns(spec) {
  const syms = ['🔴', '🔵', '🟡', '🟢', '⭐', '💎', '🔺', '💜'];
  return Array.from({ length: spec.questionCount }, (_, i) => {
    const rng = createSeededRandom(hashSeed(spec.seed, 'pat', i));
    const unitLen = spec.ageGroup.vocabTier === 0 ? 2 : spec.stage.index >= 2 ? 3 : 2;
    const unit = rng.shuffled(syms).slice(0, unitLen);
    const shownLen = unitLen * 2 + rng.nextInt(unitLen);
    const seq = Array.from({ length: shownLen }, (_, k) => unit[k % unitLen]);
    const expected = unit[shownLen % unitLen];
    const choices = rng.shuffled([...rng.shuffled(syms.filter((s) => s !== expected)).slice(0, 3), expected]);
    return { seq, expected, choices };
  });
}

export { createLevelSpec };
