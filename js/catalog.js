/**
 * WonderKids AI — Worlds, Games & Achievements Catalog (js/catalog.js)
 */

export const WORLDS = [
  { id: 'abc', title: 'ABC Kingdom', subtitle: 'Letters, phonics & spelling', emoji: '🔤', accent: '#FF5C7C', secondary: '#FFA3B5', banner: './assets/world-learning.jpg' },
  { id: 'math', title: 'Math Magic', subtitle: 'Numbers, sums & speed races', emoji: '🔢', accent: '#2563EB', secondary: '#60A5FA', banner: './assets/world-learning.jpg' },
  { id: 'science', title: 'Science Lab', subtitle: 'Space, animals & nature', emoji: '🔬', accent: '#10B981', secondary: '#34D399', banner: './assets/world-explorer.jpg' },
  { id: 'world', title: 'World Explorer', subtitle: 'Flags, oceans & landmarks', emoji: '🌍', accent: '#06B6D4', secondary: '#67E8F9', banner: './assets/world-explorer.jpg' },
  { id: 'zone', title: 'Game Zone', subtitle: 'Memory, mazes & sorting', emoji: '🎮', accent: '#8B5CF6', secondary: '#C084FC', banner: './assets/world-creative.jpg' },
  { id: 'story', title: 'Story World', subtitle: 'Tales & reading quests', emoji: '📚', accent: '#F59E0B', secondary: '#FDE047', banner: './assets/world-creative.jpg' },
  { id: 'creative', title: 'Creative Studio', subtitle: 'Draw, color & design art', emoji: '🎨', accent: '#EC4899', secondary: '#F472B6', banner: './assets/world-creative.jpg' },
  { id: 'quiz', title: 'Quiz Arena', subtitle: 'Fast trivia across topics', emoji: '🏆', accent: '#F97316', secondary: '#FDBA74', banner: './assets/world-learning.jpg' },
];

export const GAMES = [
  // A. ABC KINGDOM (6)
  { id: 'alphabet_adventure', worldId: 'abc', title: 'Alphabet Adventure', desc: 'Explore A–Z sounds & letter buddies', how: 'Spot the matching starting letter for each picture clue!', emoji: '🅰️', engine: 'quiz', featured: true },
  { id: 'letter_match', worldId: 'abc', title: 'Letter Match', desc: 'Pair uppercase & lowercase tiles', how: 'Flip two cards to match uppercase and lowercase pairs.', emoji: '🔤', engine: 'memory' },
  { id: 'missing_letters', worldId: 'abc', title: 'Missing Letters', desc: 'Complete the mystery word gap', how: 'Tap the missing letter to complete each word.', emoji: '🧩', engine: 'missing_letter' },
  { id: 'word_builder_abc', worldId: 'abc', title: 'Word Builder', desc: 'Build words from scrambled tiles', how: 'Tap shuffled letter blocks in order to spell the word.', emoji: '🧱', engine: 'word_builder', featured: true },
  { id: 'spelling_stars', worldId: 'abc', title: 'Spelling Stars', desc: 'Spot the true spelling for 3 stars', how: 'Choose the correctly spelled word from four options.', emoji: '⭐', engine: 'quiz' },
  { id: 'picture_vocabulary', worldId: 'abc', title: 'Picture Vocabulary', desc: 'Match cute icons to their names', how: 'Look at the picture clue and pick the matching word.', emoji: '🖼️', engine: 'quiz' },

  // B. MATH MAGIC (7)
  { id: 'number_counting', worldId: 'math', title: 'Number Counting', desc: 'Count friendly objects & treasures', how: 'Count every item on screen and tap the right number.', emoji: '🔢', engine: 'quiz', featured: true },
  { id: 'addition_adventure', worldId: 'math', title: 'Addition Adventure', desc: 'Add bright numbers & climb stages', how: 'Solve each addition sum to win stars.', emoji: '➕', engine: 'quiz' },
  { id: 'subtraction_quest', worldId: 'math', title: 'Subtraction Quest', desc: 'Take away puzzles with crisp hints', how: 'Find the difference and tap the winning button.', emoji: '➖', engine: 'quiz' },
  { id: 'multiplication_master', worldId: 'math', title: 'Multiplication Master', desc: 'Power up your times-table skills', how: 'Multiply both numbers carefully. Use Hint anytime!', emoji: '✖️', engine: 'quiz' },
  { id: 'division_challenge', worldId: 'math', title: 'Division Challenge', desc: 'Share treasures into equal groups', how: 'Divide evenly to find how many go in each group.', emoji: '➗', engine: 'quiz' },
  { id: 'number_sequence', worldId: 'math', title: 'Number Sequence', desc: 'Crack the missing pattern number', how: 'Spot the rule and fill in the missing number.', emoji: '📈', engine: 'quiz' },
  { id: 'math_race', worldId: 'math', title: 'Math Race', desc: 'Speedy sums with your rocket meter', how: 'Solve quick math problems before the bonus timer ends!', emoji: '🚀', engine: 'math_race', featured: true },

  // C. SCIENCE LAB (6)
  { id: 'animal_explorer', worldId: 'science', title: 'Animal Explorer', desc: 'Discover habitats, diets & wonders', how: 'Answer curious questions about amazing animals.', emoji: '🦁', engine: 'quiz' },
  { id: 'human_body', worldId: 'science', title: 'Human Body Explorer', desc: 'Learn how hearts, bones & brains work', how: 'Pick the right body part or fact for each clue.', emoji: '🫀', engine: 'quiz' },
  { id: 'space_explorer', worldId: 'science', title: 'Space Explorer', desc: 'Planets, moons, rockets & stars', how: 'Explore our solar system by solving cosmic questions.', emoji: '🪐', engine: 'quiz', featured: true },
  { id: 'plant_world', worldId: 'science', title: 'Plant World', desc: 'Seeds, leaves, roots & sunshine', how: 'Discover how plants grow and help our planet.', emoji: '🌿', engine: 'quiz' },
  { id: 'weather_wonders', worldId: 'science', title: 'Weather Wonders', desc: 'Clouds, rainbows, wind & seasons', how: 'Read each sky clue and choose the right answer.', emoji: '🌈', engine: 'quiz' },
  { id: 'nature_detective', worldId: 'science', title: 'Nature Detective', desc: 'Sort living, sky, sea & forest clues', how: 'Tap the correct basket to sort each nature item!', emoji: '🔍', engine: 'sorter' },

  // D. WORLD EXPLORER (5)
  { id: 'flag_finder', worldId: 'world', title: 'Flag Finder', desc: 'Identify colorful world flags', how: 'Look at the flag emblem and choose the country.', emoji: '🚩', engine: 'quiz' },
  { id: 'country_quest', worldId: 'world', title: 'Country Quest', desc: 'Capitals, cultures & fun facts', how: 'Travel the globe and pick the correct country or capital.', emoji: '🗺️', engine: 'quiz' },
  { id: 'ocean_adventure', worldId: 'world', title: 'Ocean Adventure', desc: 'Deep seas, reefs & ocean giants', how: 'Answer splashy questions about Earth’s five oceans.', emoji: '🐋', engine: 'quiz' },
  { id: 'continent_challenge', worldId: 'world', title: 'Continent Challenge', desc: 'Match places to all 7 continents', how: 'Find which continent matches each clue.', emoji: '🌍', engine: 'quiz' },
  { id: 'landmark_explorer', worldId: 'world', title: 'Landmark Explorer', desc: 'Famous towers, wonders & pyramids', how: 'Spot where each world wonder is located.', emoji: '🗼', engine: 'quiz' },

  // E. GAME ZONE (8)
  { id: 'memory_master', worldId: 'zone', title: 'Memory Master', desc: 'Match hidden cartoon pairs fast', how: 'Flip two tiles and remember where each pair hides!', emoji: '🧠', engine: 'memory', featured: true },
  { id: 'picture_match', worldId: 'zone', title: 'Picture Match', desc: 'Speedy icon matching challenge', how: 'Pair matching animals, food, and space icons.', emoji: '🎯', engine: 'memory' },
  { id: 'brain_word_builder', worldId: 'zone', title: 'Word Scramble', desc: 'Unscramble tricky brain words', how: 'Arrange jumbled letters to reveal the secret word.', emoji: '🔤', engine: 'word_builder' },
  { id: 'puzzle_planet', worldId: 'zone', title: 'Puzzle Planet', desc: 'Solve clever logic & riddles', how: 'Think carefully about the clue and pick the answer.', emoji: '🪐', engine: 'quiz' },
  { id: 'brain_battle', worldId: 'zone', title: 'Brain Battle', desc: 'Mix of math, memory & trivia speed', how: 'Beat the bonus clock across mixed challenges!', emoji: '⚡', engine: 'math_race' },
  { id: 'maze_adventure', worldId: 'zone', title: 'Maze Adventure', desc: 'Guide Sunny to the golden star', how: 'Use arrow keys, swipe, or the D-pad to reach the star!', emoji: '🌀', engine: 'maze', featured: true },
  { id: 'smart_sorter', worldId: 'zone', title: 'Smart Sorter', desc: 'Sort items into the right baskets', how: 'Look at the item and tap its matching group basket.', emoji: '🧺', engine: 'sorter' },
  { id: 'spot_difference', worldId: 'zone', title: 'Spot the Odd One', desc: 'Find the sneaky different tile', how: 'Scan the grid and tap the one tile that differs!', emoji: '👀', engine: 'spot' },

  // F. STORY WORLD (4)
  { id: 'animal_adventures', worldId: 'story', title: 'Animal Adventures', desc: 'Read short forest & jungle tales', how: 'Read the story, then answer the friendly quiz.', emoji: '🦊', engine: 'story' },
  { id: 'friendship_tales', worldId: 'story', title: 'Friendship Tales', desc: 'Kindness, teamwork & sharing', how: 'Read closely and earn stars for your answer.', emoji: '🤝', engine: 'story' },
  { id: 'moral_stories', worldId: 'story', title: 'Moral Stories', desc: 'Wisdom fables with bright lessons', how: 'Choose the best lesson from the fable.', emoji: '🦉', engine: 'story' },
  { id: 'space_stories', worldId: 'story', title: 'Space Stories', desc: 'Starship tales & moon discoveries', how: 'Blast off with short tales and answer the quiz!', emoji: '🌠', engine: 'story', featured: true },

  // G. CREATIVE STUDIO (5)
  { id: 'magic_drawing', worldId: 'creative', title: 'Magic Drawing', desc: 'Paint freely with rainbow brushes', how: 'Pick colors and brush size to draw your art!', emoji: '🖌️', engine: 'drawing', featured: true },
  { id: 'coloring_world', worldId: 'creative', title: 'Coloring World', desc: 'Tap shapes to color bright art', how: 'Choose a color and tap each section to paint it.', emoji: '🖍️', engine: 'coloring' },
  { id: 'shape_designer', worldId: 'creative', title: 'Shape Designer', desc: 'Build robots, rockets & castles', how: 'Tap colorful shapes onto your 4×4 canvas grid.', emoji: '🔺', engine: 'shape' },
  { id: 'pattern_maker', worldId: 'creative', title: 'Pattern Maker', desc: 'Complete colorful repeating art', how: 'Spot the pattern and tap the next matching tile!', emoji: '💠', engine: 'pattern' },
  { id: 'emoji_art', worldId: 'creative', title: 'Emoji Art', desc: 'Stamp stickers on a pixel grid', how: 'Pick an emoji stamp and tap squares to design art.', emoji: '✨', engine: 'emoji_art' },

  // H. QUIZ ARENA (7)
  { id: 'quiz_general', worldId: 'quiz', title: 'General Knowledge', desc: 'Fun facts from everywhere', how: 'Pick the right answer to keep your streak glowing!', emoji: '💡', engine: 'quiz' },
  { id: 'quiz_english', worldId: 'quiz', title: 'English Quiz', desc: 'Synonyms, grammar & rhymes', how: 'Test your English skills across 1,000 levels.', emoji: '📖', engine: 'quiz' },
  { id: 'quiz_math', worldId: 'quiz', title: 'Mathematics Quiz', desc: 'Mixed mental-math arena', how: 'Tackle addition, subtraction, multiplication & division!', emoji: '🧮', engine: 'quiz' },
  { id: 'quiz_science', worldId: 'quiz', title: 'Science Quiz', desc: 'Experiments, forces & nature', how: 'Show what you know about our amazing universe.', emoji: '⚗️', engine: 'quiz' },
  { id: 'quiz_animals', worldId: 'quiz', title: 'Animals Quiz', desc: 'Wild facts from land & sea', how: 'Choose the right fact about awesome creatures.', emoji: '🐼', engine: 'quiz' },
  { id: 'quiz_space', worldId: 'quiz', title: 'Space Quiz', desc: 'Become a junior astronaut', how: 'Blast through astronomy trivia for 3 stars.', emoji: '🧑‍🚀', engine: 'quiz' },
  { id: 'quiz_geography', worldId: 'quiz', title: 'Geography Quiz', desc: 'Flags, rivers & world capitals', how: 'Zoom across continents and nail every question!', emoji: '🧭', engine: 'quiz' },
];

export const ACHIEVEMENTS = [
  { id: 'first_win', title: 'First Spark', desc: 'Complete your very first level', emoji: '🌟' },
  { id: 'five_levels', title: 'Rising Star', desc: 'Clear 5 levels in any world', emoji: '🚀' },
  { id: 'fifteen_levels', title: 'Super Learner', desc: 'Clear 15 levels across games', emoji: '🎓' },
  { id: 'fifty_stars', title: 'Star Collector', desc: 'Earn 50 golden stars total', emoji: '✨' },
  { id: 'three_star_ace', title: 'Perfectionist', desc: 'Earn 3 stars on 3 different levels', emoji: '👑' },
  { id: 'abc_hero', title: 'ABC Champion', desc: 'Complete a level in ABC Kingdom', emoji: '🔤' },
  { id: 'math_whiz', title: 'Math Wizard', desc: 'Complete a level in Math Magic', emoji: '🔢' },
  { id: 'science_star', title: 'Lab Explorer', desc: 'Complete a level in Science Lab', emoji: '🔬' },
  { id: 'globe_trotter', title: 'Globe Trotter', desc: 'Complete a level in World Explorer', emoji: '🌍' },
  { id: 'creative_soul', title: 'Young Artist', desc: 'Create art in Creative Studio', emoji: '🎨' },
  { id: 'bookworm', title: 'Story Keeper', desc: 'Finish a tale in Story World', emoji: '📚' },
  { id: 'master_tier', title: 'Master Brave', desc: 'Beat any Level 801–1000!', emoji: '🔥' },
];

export function worldById(id) {
  return WORLDS.find((w) => w.id === id) || WORLDS[0];
}

export function gameById(id) {
  return GAMES.find((g) => g.id === id) || GAMES[0];
}

export function gamesForWorld(worldId) {
  return worldId ? GAMES.filter((g) => g.worldId === worldId) : GAMES;
}
