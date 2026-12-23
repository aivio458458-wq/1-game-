package com.example.engine

data class VocabItem(val word: String, val emoji: String, val clue: String, val tier: Int)

data class TriviaItem(
    val topic: String,
    val prompt: String,
    val answer: String,
    val distractors: List<String>,
    val emoji: String,
    val hint: String,
    val minTier: Int = 0,
)

data class StoryItem(
    val theme: String,
    val title: String,
    val emoji: String,
    val paragraphs: List<String>,
    val question: String,
    val answer: String,
    val distractors: List<String>,
    val moralOrFact: String,
)

data class SorterCategory(val name: String, val emoji: String, val items: List<Pair<String, String>>)

object KnowledgeBank {

    val vocabItems: List<VocabItem> = listOf(
        // Tier 0 (5-6 years)
        VocabItem("CAT", "🐱", "A purring furry pet", 0),
        VocabItem("DOG", "🐶", "A barking loyal friend", 0),
        VocabItem("SUN", "☀️", "Bright yellow star in our sky", 0),
        VocabItem("STAR", "⭐", "Twinkles high at night", 0),
        VocabItem("FISH", "🐟", "Swims in water with fins", 0),
        VocabItem("BIRD", "🐦", "Has feathers and can fly", 0),
        VocabItem("FROG", "🐸", "Green jumper near ponds", 0),
        VocabItem("CAKE", "🎂", "Sweet birthday treat", 0),
        VocabItem("TREE", "🌳", "Tall plant with green leaves", 0),
        VocabItem("MOON", "🌙", "Glows softly at night", 0),
        VocabItem("BEAR", "🐻", "Big fluffy animal who loves honey", 0),
        VocabItem("DUCK", "🦆", "Says quack on the lake", 0),
        VocabItem("BOOK", "📘", "Full of stories to read", 0),
        VocabItem("BOAT", "⛵", "Floats and sails on water", 0),
        // Tier 1 (7-8 years)
        VocabItem("APPLE", "🍎", "Crunchy red or green fruit", 1),
        VocabItem("TRAIN", "🚂", "Long vehicle that rides on tracks", 1),
        VocabItem("TIGER", "🐯", "Striped big cat from the jungle", 1),
        VocabItem("ROBOT", "🤖", "Clever machine that follows code", 1),
        VocabItem("CLOUD", "☁️", "Fluffy white floating water drops", 1),
        VocabItem("HOUSE", "🏠", "Warm home where families live", 1),
        VocabItem("WHALE", "🐋", "Largest giant swimming in the sea", 1),
        VocabItem("PIZZA", "🍕", "Cheesy round slice favorite", 1),
        VocabItem("SMILE", "😊", "Happy curve on your face", 1),
        VocabItem("MUSIC", "🎵", "Melodies and rhythms we hear", 1),
        VocabItem("EARTH", "🌍", "The blue planet we live on", 1),
        VocabItem("OCEAN", "🌊", "Huge body of salty blue water", 1),
        // Tier 2 (9-10 years)
        VocabItem("ROCKET", "🚀", "Spacecraft that blasts to orbit", 2),
        VocabItem("PLANET", "🪐", "Large world orbiting a star", 2),
        VocabItem("FOREST", "🌲", "Wide land packed with tall trees", 2),
        VocabItem("BRIDGE", "🌉", "Connects two sides over water", 2),
        VocabItem("PUZZLE", "🧩", "Challenge made of fitting pieces", 2),
        VocabItem("GARDEN", "🌻", "Place where flowers & veggies grow", 2),
        VocabItem("DOLPHIN", "🐬", "Smart playful ocean mammal", 2),
        VocabItem("RAINBOW", "🌈", "Colorful arc after rain & sun", 2),
        VocabItem("COMPASS", "🧭", "Tool that points toward north", 2),
        VocabItem("PYRAMID", "🔺", "Ancient stone wonder in Egypt", 2),
        // Tier 3 (11-12 years)
        VocabItem("GALAXY", "🌌", "Millions of stars bound by gravity", 3),
        VocabItem("VOLCANO", "🌋", "Mountain that can erupt lava", 3),
        VocabItem("SCIENCE", "🔬", "Study of how the universe works", 3),
        VocabItem("HISTORY", "🏛️", "Stories of past civilizations", 3),
        VocabItem("ECLIPSE", "🌑", "When moon or Earth blocks sunlight", 3),
        VocabItem("CRYSTAL", "💎", "Natural sparkling geometric mineral", 3),
        VocabItem("LIBRARY", "📚", "Treasure house of knowledge & books", 3),
        VocabItem("ORBITAL", "🛰️", "Path circling around a planet", 3),
        VocabItem("HABITAT", "🏞️", "Natural home of an animal or plant", 3),
    )

    val triviaBank: List<TriviaItem> = listOf(
        // ANIMALS
        TriviaItem("animals", "Which animal is known as the tallest on land?", "Giraffe", listOf("Elephant", "Zebra", "Lion"), "🦒", "It eats leaves from tall treetops!", 0),
        TriviaItem("animals", "Which bird cannot fly but swims wonderfully?", "Penguin", listOf("Eagle", "Parrot", "Sparrow"), "🐧", "It wears a black-and-white tuxedo look.", 0),
        TriviaItem("animals", "What do giant pandas eat most of the day?", "Bamboo", listOf("Fish", "Apples", "Insects"), "🐼", "It is a tall green woody grass.", 0),
        TriviaItem("animals", "Which sea creature has eight flexible arms?", "Octopus", listOf("Shark", "Seal", "Whale"), "🐙", "It can also squirt ink to hide!", 0),
        TriviaItem("animals", "What is a baby kangaroo called?", "Joey", listOf("Cub", "Kitten", "Calf"), "🦘", "It rides snug inside mom's pouch.", 1),
        TriviaItem("animals", "Which mammal is the largest animal to ever live?", "Blue Whale", listOf("Elephant", "Great White Shark", "Giraffe"), "🐋", "It lives deep in the salty oceans.", 1),
        TriviaItem("animals", "Which animal is famous for changing its skin color?", "Chameleon", listOf("Gecko", "Turtle", "Snake"), "🦎", "It uses camouflage among leaves.", 1),
        TriviaItem("animals", "How many legs does a spider always have?", "8", listOf("6", "10", "4"), "🕷️", "Two more than an insect!", 0),
        TriviaItem("animals", "Which mammal is capable of true powered flight?", "Bat", listOf("Flying Squirrel", "Ostrich", "Otter"), "🦇", "It comes out at dusk and uses echolocation.", 2),
        TriviaItem("animals", "Which fast big cat can sprint up to 70 mph?", "Cheetah", listOf("Jaguar", "Tiger", "Lynx"), "🐆", "It has tear-track markings under its eyes.", 2),
        TriviaItem("animals", "Which organ helps a fish breathe underwater?", "Gills", listOf("Lungs", "Fins", "Scales"), "🐟", "They sit on both sides of its head.", 1),

        // HUMAN BODY
        TriviaItem("human_body", "Which organ pumps blood around your whole body?", "Heart", listOf("Brain", "Stomach", "Lung"), "🫀", "Put your hand on the left of your chest!", 0),
        TriviaItem("human_body", "Which part of your body helps you think and dream?", "Brain", listOf("Elbow", "Lung", "Ear"), "🧠", "Your skull protects it like a helmet.", 0),
        TriviaItem("human_body", "Which organs fill up with air when you breathe in?", "Lungs", listOf("Kidneys", "Bones", "Eyes"), "🫁", "You have two of them inside your ribs.", 0),
        TriviaItem("human_body", "What protects your body on the very outside?", "Skin", listOf("Hair", "Muscle", "Nerve"), "🖐️", "It is the body's largest organ.", 1),
        TriviaItem("human_body", "Which mineral makes your bones and teeth strong?", "Calcium", listOf("Iron", "Copper", "Gold"), "🦷", "Milk, yogurt, and leafy greens have lots of it.", 2),
        TriviaItem("human_body", "How many bones are in a typical adult human skeleton?", "206", listOf("100", "350", "88"), "🦴", "Just a little over two hundred!", 2),
        TriviaItem("human_body", "Which cells help fight germs inside your body?", "White blood cells", listOf("Red blood cells", "Taste buds", "Hair cells"), "🛡️", "They act like tiny body defenders.", 3),

        // SPACE
        TriviaItem("space", "Which star keeps Earth warm and bright?", "The Sun", listOf("Polaris", "Mars", "Venus"), "☀️", "It rises every morning in the east.", 0),
        TriviaItem("space", "Which planet is called the Red Planet?", "Mars", listOf("Jupiter", "Earth", "Saturn"), "🔴", "Dusty iron soil gives it a rusty glow.", 0),
        TriviaItem("space", "Which planet is famous for its bright icy rings?", "Saturn", listOf("Mercury", "Earth", "Mars"), "🪐", "Its rings look like giant hula hoops.", 0),
        TriviaItem("space", "Which is the largest planet in our solar system?", "Jupiter", listOf("Earth", "Neptune", "Venus"), "🌌", "It has a swirling Great Red Spot storm.", 1),
        TriviaItem("space", "Which planet is closest to the Sun?", "Mercury", listOf("Venus", "Mars", "Uranus"), "☄️", "It zooms around the Sun faster than any other.", 1),
        TriviaItem("space", "What is the name of the galaxy Earth lives in?", "Milky Way", listOf("Andromeda", "Star Ring", "Cloud Spiral"), "🌠", "It sounds like a creamy drink!", 1),
        TriviaItem("space", "What force keeps planets orbiting the Sun?", "Gravity", listOf("Magnetism", "Friction", "Wind"), "🪐", "The same force keeps your feet on the ground.", 2),
        TriviaItem("space", "How long does Earth take to orbit the Sun once?", "365 days", listOf("24 hours", "30 days", "100 days"), "🌍", "That equals one full year!", 1),
        TriviaItem("space", "Which planet spins almost completely on its side?", "Uranus", listOf("Mercury", "Mars", "Jupiter"), "🔵", "It is an icy blue-green giant.", 3),

        // PLANTS
        TriviaItem("plants", "Which part of a plant drinks water from the soil?", "Roots", listOf("Flowers", "Leaves", "Seeds"), "🌱", "They grow hidden underground.", 0),
        TriviaItem("plants", "What do plants need from the sky to make food?", "Sunlight", listOf("Snow", "Smoke", "Rocks"), "☀️", "Green leaves soak up bright rays.", 0),
        TriviaItem("plants", "What gas do green plants release for us to breathe?", "Oxygen", listOf("Helium", "Smoke", "Nitrogen"), "🌿", "Trees help freshen our air every day.", 1),
        TriviaItem("plants", "What process lets plants turn sunlight into food?", "Photosynthesis", listOf("Evaporation", "Hibernation", "Melting"), "🍃", "Photo means light!", 2),
        TriviaItem("plants", "What is the sweet liquid flowers make for bees?", "Nectar", listOf("Dew", "Sap", "Mist"), "🐝", "Bees turn it into golden honey.", 1),
        TriviaItem("plants", "Which pigment gives most leaves their green color?", "Chlorophyll", listOf("Calcium", "Iron", "Quartz"), "🍀", "It absorbs blue and red sunlight.", 3),

        // WEATHER
        TriviaItem("weather", "What colorful arc appears with rain and sunshine?", "Rainbow", listOf("Tornado", "Blizzard", "Fog"), "🌈", "It has red, orange, yellow, green, blue, indigo, violet!", 0),
        TriviaItem("weather", "What are clouds made of?", "Tiny water drops", listOf("White cotton", "Soft snowballs", "Smoke rings"), "☁️", "Millions of light droplets float together.", 0),
        TriviaItem("weather", "What tool measures how hot or cold the air is?", "Thermometer", listOf("Compass", "Ruler", "Telescope"), "🌡️", "Doctors also use one for fevers.", 1),
        TriviaItem("weather", "What do we call water turning from liquid into vapor?", "Evaporation", listOf("Freezing", "Melting", "Condensing"), "💧", "Sunlit puddles vanish this way.", 2),
        TriviaItem("weather", "Which swirling storm has a calm center called the eye?", "Hurricane", listOf("Breeze", "Rainbow", "Drizzle"), "🌀", "They form over warm ocean waters.", 2),

        // WORLD EXPLORER: FLAGS
        TriviaItem("flags", "Which country has a red maple leaf on its flag?", "Canada", listOf("Japan", "Brazil", "Italy"), "🇨🇦", "It sits north of the United States.", 0),
        TriviaItem("flags", "Which flag is white with a bright red circle?", "Japan", listOf("France", "India", "Australia"), "🇯🇵", "Known as the Land of the Rising Sun.", 0),
        TriviaItem("flags", "Which country's flag shows green, yellow, and a blue globe?", "Brazil", listOf("Spain", "Kenya", "Norway"), "🇧🇷", "Home to the giant Amazon rainforest.", 1),
        TriviaItem("flags", "Which country has blue, white, and red vertical stripes?", "France", listOf("Germany", "Egypt", "Japan"), "🇫🇷", "Home to the famous Eiffel Tower.", 1),
        TriviaItem("flags", "Which flag features 50 white stars and red-white stripes?", "United States", listOf("Canada", "Greece", "Chile"), "🇺🇸", "One star for each state!", 0),
        TriviaItem("flags", "Which country has green, white, and orange stripes?", "India", listOf("China", "Mexico", "Sweden"), "🇮🇳", "There is a blue spinning wheel in the middle.", 1),
        TriviaItem("flags", "Which country has a white cross on a red square flag?", "Switzerland", listOf("Denmark", "Poland", "Spain"), "🇨🇭", "Famous for snowy Alps and watches.", 2),
        TriviaItem("flags", "Which country has a yellow, red, and black horizontal flag?", "Germany", listOf("Italy", "Greece", "Thailand"), "🇩🇪", "Located in central Europe.", 2),

        // WORLD EXPLORER: COUNTRIES & CAPITALS
        TriviaItem("countries", "What is the capital city of France?", "Paris", listOf("London", "Rome", "Berlin"), "🇫🇷", "Famous for art museums and the Eiffel Tower.", 1),
        TriviaItem("countries", "What is the capital city of Japan?", "Tokyo", listOf("Osaka", "Seoul", "Beijing"), "🇯🇵", "A bright busy city with bullet trains.", 1),
        TriviaItem("countries", "What is the capital city of the United Kingdom?", "London", listOf("Dublin", "Madrid", "Paris"), "🇬🇧", "Home to Big Ben and red double-decker buses.", 1),
        TriviaItem("countries", "Which country is famous for kangaroos and koalas?", "Australia", listOf("Egypt", "Iceland", "Peru"), "🇦🇺", "A huge sunny island continent.", 0),
        TriviaItem("countries", "Which country is known for ancient pyramids & the Nile?", "Egypt", listOf("Norway", "Canada", "Vietnam"), "🇪🇬", "Located in northeastern Africa.", 1),
        TriviaItem("countries", "What is the capital city of Italy?", "Rome", listOf("Venice", "Athens", "Lisbon"), "🇮🇹", "Home to the ancient Colosseum.", 2),
        TriviaItem("countries", "Which country invented pizza and gelato?", "Italy", listOf("France", "Sweden", "Brazil"), "🍕", "Its map looks like a tall boot!", 0),

        // WORLD EXPLORER: OCEANS
        TriviaItem("oceans", "Which is the largest ocean on Earth?", "Pacific Ocean", listOf("Arctic Ocean", "Indian Ocean", "Atlantic Ocean"), "🌊", "It covers about a third of our planet!", 1),
        TriviaItem("oceans", "Which ocean is the coldest and near the North Pole?", "Arctic Ocean", listOf("Indian Ocean", "Pacific Ocean", "Atlantic Ocean"), "🧊", "Polar bears roam along its icy edges.", 1),
        TriviaItem("oceans", "Which ocean separates North America from Europe?", "Atlantic Ocean", listOf("Indian Ocean", "Arctic Ocean", "Southern Ocean"), "🚢", "Many ships and planes cross it daily.", 1),
        TriviaItem("oceans", "What is the world's largest coral reef system?", "Great Barrier Reef", listOf("Blue Trench", "Coral Bay", "Pearl Sea"), "🐠", "It sparkles near Australia's coast.", 2),
        TriviaItem("oceans", "How many major oceans cover Earth?", "5", listOf("2", "9", "12"), "🌍", "Pacific, Atlantic, Indian, Southern, Arctic.", 1),

        // WORLD EXPLORER: CONTINENTS
        TriviaItem("continents", "How many continents are there on Earth?", "7", listOf("4", "5", "10"), "🌍", "Count Asia, Africa, Europe, Antarctica, Australia, North & South America.", 0),
        TriviaItem("continents", "Which continent is the largest by land and people?", "Asia", listOf("Europe", "Australia", "Antarctica"), "🗺️", "Home to Mount Everest and giant pandas.", 1),
        TriviaItem("continents", "Which icy continent is home to emperor penguins?", "Antarctica", listOf("Africa", "South America", "Europe"), "🐧", "It sits at the very bottom of the globe.", 0),
        TriviaItem("continents", "On which continent is the Sahara Desert?", "Africa", listOf("Europe", "Asia", "North America"), "🐪", "Lions and giraffes also live on this continent.", 1),
        TriviaItem("continents", "Which continent contains the Amazon Rainforest?", "South America", listOf("Australia", "Europe", "Africa"), "🦜", "Brazil and Peru are located here.", 2),

        // WORLD EXPLORER: LANDMARKS
        TriviaItem("landmarks", "In which city stands the Eiffel Tower?", "Paris", listOf("London", "Tokyo", "New York"), "🗼", "It lights up sparkling every evening in France.", 0),
        TriviaItem("landmarks", "Where is the Statue of Liberty located?", "New York", listOf("Chicago", "Miami", "Seattle"), "🗽", "She holds a glowing torch in the harbor.", 0),
        TriviaItem("landmarks", "Which giant wall stretches across northern China?", "Great Wall", listOf("Stone Ring", "Cloud Bridge", "Red Gate"), "🧱", "Built long ago to protect the empire.", 0),
        TriviaItem("landmarks", "Where stands the ancient marble Taj Mahal?", "India", listOf("Egypt", "Mexico", "Spain"), "🕌", "It is in the city of Agra.", 2),
        TriviaItem("landmarks", "Which mountain is the tallest above sea level?", "Mount Everest", listOf("Mount Fuji", "Mont Blanc", "Kilimanjaro"), "⛰️", "Part of the snowy Himalayas.", 1),

        // ENGLISH / GRAMMAR / RHYMES
        TriviaItem("english", "Which word rhymes with CAT?", "HAT", listOf("DOG", "SUN", "CAR"), "🎵", "Listen to the ending -AT sound!", 0),
        TriviaItem("english", "What is the opposite (antonym) of HOT?", "COLD", listOf("WARM", "FAST", "BRIGHT"), "❄️", "Think of ice cream!", 0),
        TriviaItem("english", "What is a synonym for HAPPY?", "Joyful", listOf("Sleepy", "Tiny", "Angry"), "😊", "A word that means almost the same thing.", 1),
        TriviaItem("english", "Which word is a NOUN (person, place, or thing)?", "Bicycle", listOf("Run", "Quickly", "Blue"), "🚲", "You can ride and touch this!", 1),
        TriviaItem("english", "Which word is an ACTION verb?", "Jump", listOf("Table", "Purple", "Pillow"), "🦘", "It tells what someone does.", 1),
        TriviaItem("english", "What is the plural of 'child'?", "Children", listOf("Childs", "Childes", "Childrens"), "👧", "It is a special irregular plural.", 2),
        TriviaItem("english", "Which word rhymes with LIGHT?", "BRIGHT", listOf("DARK", "LAKE", "LOOK"), "💡", "Same -IGHT sound!", 1),
        TriviaItem("english", "What describes a noun, like 'shiny' or 'tall'?", "Adjective", listOf("Verb", "Pronoun", "Comma"), "✨", "It adds colorful detail!", 2),

        // GENERAL KNOWLEDGE & RIDDLES
        TriviaItem("general", "How many days are in one week?", "7", listOf("5", "10", "12"), "📅", "Sunday through Saturday!", 0),
        TriviaItem("general", "Which color do you get mixing blue and yellow?", "Green", listOf("Purple", "Orange", "Pink"), "🎨", "The color of fresh grass!", 0),
        TriviaItem("general", "What has hands and a face, yet never claps?", "A clock", listOf("A glove", "A mirror", "A kite"), "⏰", "Tick-tock! It tells the time.", 1),
        TriviaItem("general", "Which season comes right after winter?", "Spring", listOf("Autumn", "Summer", "Frost"), "🌸", "Flowers bloom and baby birds chirp!", 0),
        TriviaItem("general", "How many minutes are in one full hour?", "60", listOf("30", "100", "24"), "⏱️", "Half an hour is 30.", 1),
        TriviaItem("general", "What has keys that open no locks?", "A piano", listOf("A mailbox", "A chest", "A pocket"), "🎹", "You press its black and white keys to play songs!", 2),
        TriviaItem("general", "The more you take away from me, the bigger I get. What am I?", "A hole", listOf("A cake", "A mountain", "A cloud"), "🕳️", "Imagine digging in the sand.", 2),
    )

    val stories: List<StoryItem> = listOf(
        StoryItem(
            theme = "animal_adventures",
            title = "Pip the Brave Squirrel",
            emoji = "🐿️",
            paragraphs = listOf(
                "High in the golden oak tree lived Pip, a tiny squirrel with the fluffiest tail in the park.",
                "One breezy morning, Pip saw a baby bird's feather stuck below a mossy log. She climbed down carefully and carried it back up to make the bird's nest soft and cozy.",
            ),
            question = "Why did Pip carry the feather up the oak tree?",
            answer = "To make the baby bird's nest cozy",
            distractors = listOf("To paint a picture", "To build a boat", "To trade for nuts"),
            moralOrFact = "Small helpful actions make the forest a kinder home!",
        ),
        StoryItem(
            theme = "animal_adventures",
            title = "Bobo's Blue Lagoon",
            emoji = "🐢",
            paragraphs = listOf(
                "Bobo the sea turtle loved gliding through shimmering coral gardens every morning.",
                "When a lost starfish couldn't find her favorite sunny rock, Bobo swam slowly beside her and guided her safely past the tall swaying kelp.",
            ),
            question = "Where did Bobo help the lost starfish go?",
            answer = "Back to her sunny rock",
            distractors = listOf("Up a mountain", "Inside a desert", "Across the clouds"),
            moralOrFact = "Patience and teamwork turn hard journeys into adventures.",
        ),
        StoryItem(
            theme = "friendship_tales",
            title = "The Shared Umbrella",
            emoji = "☔",
            paragraphs = listOf(
                "Rain began tapping the playground right as Maya and Leo walked home from art class.",
                "Maya had a bright rainbow umbrella big enough for two. She waved Leo underneath, and they hopped over puddles laughing all the way down the lane.",
            ),
            question = "What did Maya do when it started to rain?",
            answer = "Shared her rainbow umbrella with Leo",
            distractors = listOf("Ran away alone", "Hid her paintings", "Slept on the swing"),
            moralOrFact = "Sharing turns a rainy day into a sunny memory.",
        ),
        StoryItem(
            theme = "friendship_tales",
            title = "The Bridge of Blocks",
            emoji = "🧱",
            paragraphs = listOf(
                "Sam wanted to build a tall tower while Nia wanted a race ramp. Neither had enough blocks alone.",
                "So they teamed up! Sam stacked the arches and Nia built the speedy track right across, making the coolest toy city ever.",
            ),
            question = "How did Sam and Nia finish their build?",
            answer = "By teaming up with their blocks",
            distractors = listOf("By knocking it down", "By leaving the room", "By playing separately"),
            moralOrFact = "When friends combine ideas, everyone wins!",
        ),
        StoryItem(
            theme = "moral_stories",
            title = "The Little Seed's Patience",
            emoji = "🌻",
            paragraphs = listOf(
                "A tiny sunflower seed wished to touch the sky on its very first day. The garden robin smiled and whispered, 'Strong roots grow first.'",
                "Each day the seed drank water and waited patiently. Weeks later, it bloomed into the tallest golden flower in the whole yard.",
            ),
            question = "What helped the sunflower grow tall and strong?",
            answer = "Growing strong roots and being patient",
            distractors = listOf("Skipping sunlight", "Giving up early", "Hiding under rocks"),
            moralOrFact = "Great things take steady practice and patience.",
        ),
        StoryItem(
            theme = "moral_stories",
            title = "The Honest Fox Cub",
            emoji = "🦊",
            paragraphs = listOf(
                "While chasing a butterfly, Rusty accidentally bumped over the berry basket. Nobody had seen him do it.",
                "Instead of blaming the wind, Rusty told the truth and helped gather every berry back. Everyone thanked him for his honesty!",
            ),
            question = "What did Rusty choose to do after spilling the berries?",
            answer = "Told the truth and helped clean up",
            distractors = listOf("Blamed the wind", "Hid behind a bush", "Ate all the berries"),
            moralOrFact = "Honesty builds trust and makes you proud inside.",
        ),
        StoryItem(
            theme = "space_stories",
            title = "Nova's Moon Lantern",
            emoji = "🚀",
            paragraphs = listOf(
                "Commander Nova piloted her cozy starship toward the silvery Moon with her glowing lantern box.",
                "She discovered shiny craters twinkling like glitter and planted a tiny friendly flag reading 'Hello Universe!' before zooming back home for dinner.",
            ),
            question = "What did Nova see glittering on the Moon?",
            answer = "Shiny moon craters",
            distractors = listOf("Palm trees", "Busy trains", "Orange waterfalls"),
            moralOrFact = "Curiosity keeps explorers discovering new wonders!",
        ),
        StoryItem(
            theme = "space_stories",
            title = "The Shy Little Comet",
            emoji = "☄️",
            paragraphs = listOf(
                "Kip was a tiny comet worried his tail wasn't bright enough compared to the huge glowing stars.",
                "As he zoomed near the Sun, his icy dust sparkled into a dazzling rainbow ribbon across the night sky, making kids below clap with awe!",
            ),
            question = "When did Kip's tail sparkle brightly?",
            answer = "When he zoomed near the Sun",
            distractors = listOf("When he stayed asleep", "Under the ocean", "Inside a cave"),
            moralOrFact = "Sometimes your brightest shine appears when you try!",
        ),
    )

    val sorterSets: List<Pair<SorterCategory, SorterCategory>> = listOf(
        SorterCategory("Land", "🌳", listOf("Lion" to "🦁", "Rabbit" to "🐰", "Elephant" to "🐘", "Bear" to "🐻", "Fox" to "🦊")) to
            SorterCategory("Ocean", "🌊", listOf("Whale" to "🐋", "Dolphin" to "🐬", "Octopus" to "🐙", "Shark" to "🦈", "Crab" to "🦀")),
        SorterCategory("Fruit", "🍎", listOf("Apple" to "🍎", "Banana" to "🍌", "Mango" to "🥭", "Berry" to "🍓", "Grape" to "🍇")) to
            SorterCategory("Veggie", "🥕", listOf("Carrot" to "🥕", "Broccoli" to "🥦", "Corn" to "🌽", "Pepper" to "🫑", "Peas" to "🫛")),
        SorterCategory("Sky", "☁️", listOf("Rocket" to "🚀", "Eagle" to "🦅", "Cloud" to "☁️", "Airplane" to "✈️", "Star" to "⭐")) to
            SorterCategory("Sea", "🐟", listOf("Turtle" to "🐢", "Submarine" to "🚤", "Jellyfish" to "🪼", "Starfish" to "⭐", "Fish" to "🐟")),
        SorterCategory("Living", "🌱", listOf("Flower" to "🌸", "Cat" to "🐱", "Tree" to "🌳", "Bee" to "🐝", "Puppy" to "🐶")) to
            SorterCategory("Non-Living", "🪨", listOf("Rock" to "🪨", "Cup" to "🥤", "Clock" to "⏰", "Chair" to "🪑", "Car" to "🚗")),
    )

    val memoryIconPool: List<String> = listOf(
        "🦁", "🐼", "🚀", "🌈", "🦄", "🐬", "🍕", "⭐", "🎸", "🦋", "🍓", "🐢", "🪐", "🎨", "🦉", "🦖", "🌻", "🎈",
    )

    val letterPairs: List<Pair<String, String>> = ('A'..'Z').map { it.toString() to it.lowercase() }

    val oddOnePairs: List<Pair<String, String>> = listOf(
        "🍎" to "🍅", "😀" to "😃", "🔵" to "🟣", "🐶" to "🐺",
        "⭐" to "🌟", "🐱" to "🐯", "🌺" to "🌸", "🚗" to "🚙",
        "⚽" to "🏀", "🦊" to "🦁", "🌙" to "🌛", "🍀" to "🌿",
        "🦋" to "🐝", "🍇" to "🫐", "🐢" to "🐸",
    )

    val alphabetWords: Map<Char, Pair<String, String>> = mapOf(
        'A' to ("Apple" to "🍎"), 'B' to ("Balloon" to "🎈"), 'C' to ("Cat" to "🐱"),
        'D' to ("Dolphin" to "🐬"), 'E' to ("Elephant" to "🐘"), 'F' to ("Frog" to "🐸"),
        'G' to ("Giraffe" to "🦒"), 'H' to ("House" to "🏠"), 'I' to ("Ice Cream" to "🍦"),
        'J' to ("Jellyfish" to "🪼"), 'K' to ("Kangaroo" to "🦘"), 'L' to ("Lion" to "🦁"),
        'M' to ("Moon" to "🌙"), 'N' to ("Nest" to "🪺"), 'O' to ("Octopus" to "🐙"),
        'P' to ("Penguin" to "🐧"), 'Q' to ("Queen" to "👑"), 'R' to ("Rainbow" to "🌈"),
        'S' to ("Sun" to "☀️"), 'T' to ("Turtle" to "🐢"), 'U' to ("Umbrella" to "☔"),
        'V' to ("Volcano" to "🌋"), 'W' to ("Whale" to "🐋"), 'X' to ("Xylophone" to "🎶"),
        'Y' to ("Yo-Yo" to "🪀"), 'Z' to ("Zebra" to "🦓"),
    )

    val emojiArtPalette: List<String> = listOf(
        "🟥", "🟧", "🟨", "🟩", "🟦", "🟪", "⬜", "⭐", "❤️", "🌸", "☁️", "🌳",
    )
}
