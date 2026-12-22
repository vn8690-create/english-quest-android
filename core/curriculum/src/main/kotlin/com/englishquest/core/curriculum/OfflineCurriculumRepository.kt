package com.englishquest.core.curriculum

import com.englishquest.core.model.AgeStage
import com.englishquest.core.model.CefrBand
import com.englishquest.core.model.CurriculumUnit
import com.englishquest.core.model.GrammarPattern
import com.englishquest.core.model.ReadingStory
import com.englishquest.core.model.SpeakingScenario
import com.englishquest.core.model.VocabCard
import com.englishquest.core.model.WritingChallenge

/**
 * Curated 100% offline curriculum repository covering all 4 distinct age stages (ages 3–15).
 * Every unit includes phoneme focus tags, adventure hooks, reading stories, grammar builders,
 * speaking scenarios, and writing/presentation prompts where appropriate.
 */
class OfflineCurriculumRepository {

    fun allUnits(): List<CurriculumUnit> = units

    fun unitsForStage(stage: AgeStage): List<CurriculumUnit> =
        units.filter { it.targetStage == stage }

    fun findVocabById(id: String): VocabCard? =
        units.asSequence().flatMap { it.vocab.asSequence() }.firstOrNull { it.id == id }

    private val units: List<CurriculumUnit> = listOf(
        // ==================== AGES 3–5: VISUAL, LISTENING, SONGS & SIMPLE WORDS ====================
        CurriculumUnit(
            id = "unit_35_colors_song",
            targetStage = AgeStage.EARLY_3_5,
            minCefr = CefrBand.PRE_A1_STARTER,
            interestTag = "colors",
            titleEn = "Rainbow Song Garden",
            titleVi = "Khu Vườn Cầu Vồng",
            adventureHookVi = "Cùng Pet tìm lại 4 sắc màu lung linh cho cầu vồng nhé!",
            icon = "🌈",
            vocab = listOf(
                VocabCard("v35_red", "Red", "/red/", "Màu đỏ", "🍎", "/d/ ending", "Red apple!", "Táo đỏ!", "Red, red, red apple!"),
                VocabCard("v35_blue", "Blue", "/bluː/", "Màu xanh dương", "🐳", "/bl/ blend", "Blue whale!", "Cá voi xanh!", "Blue, blue, sky is blue!"),
                VocabCard("v35_yellow", "Yellow", "/ˈjel.əʊ/", "Màu vàng", "🌻", "/j/ initial", "Yellow sun!", "Mặt trời vàng!", "Yellow sun, shine so bright!"),
                VocabCard("v35_green", "Green", "/ɡriːn/", "Màu xanh lá", "🐸", "/ɡr/ blend", "Green frog!", "Chú ếch xanh!", "Green frog, hop, hop, hop!"),
            ),
            grammarPatterns = listOf(
                GrammarPattern(
                    id = "g35_it_is",
                    titleVi = "Chỉ màu: It is + màu",
                    ruleVi = "Nói 'It is red' để chỉ đồ vật màu đỏ.",
                    promptEn = "Say: It is red",
                    promptVi = "Ghép câu ngắn: Nó màu đỏ",
                    correctSentence = "It is red",
                    scrambledWords = listOf("red", "It", "is"),
                ),
            ),
            reading = ReadingStory(
                id = "r35_rainbow",
                titleEn = "Look at the Rainbow",
                titleVi = "Nhìn Cầu Vồng Kìa",
                paragraphsEn = listOf("The sky is blue. The sun is yellow. A green frog says hello!"),
                paragraphsVi = listOf("Bầu trời màu xanh. Mặt trời màu vàng. Chú ếch xanh nói xin chào!"),
                questionEn = "What color is the frog?",
                questionVi = "Chú ếch có màu gì?",
                options = listOf("Green", "Red"),
                correctIndex = 0,
            ),
            speakingScenario = SpeakingScenario(
                id = "s35_colors",
                titleVi = "Chơi tìm màu cùng Pet",
                petOpeningEn = "Hi! Look! Red apple! Can you say Red?",
                petOpeningVi = "Chào bé! Nhìn kìa! Táo đỏ! Bé nói 'Red' cùng tớ nhé!",
                targetPhrases = listOf("Red", "Blue", "Yellow"),
                adventureContextEn = "Spotting bright rainbow colors in a sunny garden",
            ),
        ),
        CurriculumUnit(
            id = "unit_35_animals",
            targetStage = AgeStage.EARLY_3_5,
            minCefr = CefrBand.PRE_A1_STARTER,
            interestTag = "animals",
            titleEn = "Happy Animal Friends",
            titleVi = "Bạn Thú Đáng Yêu",
            adventureHookVi = "Nghe tiếng kêu và gọi tên các bạn động vật dễ thương!",
            icon = "🐾",
            vocab = listOf(
                VocabCard("v35_cat", "Cat", "/kæt/", "Con mèo", "🐱", "/t/ ending", "Cute cat!", "Mèo xinh!", "Meow, meow, little cat!"),
                VocabCard("v35_dog", "Dog", "/dɒɡ/", "Con chó", "🐶", "/ɡ/ ending", "Happy dog!", "Chó vui vẻ!", "Woof, woof, happy dog!"),
                VocabCard("v35_duck", "Duck", "/dʌk/", "Con vịt", "🦆", "/k/ ending", "Yellow duck!", "Vịt vàng!", "Quack, quack, yellow duck!"),
                VocabCard("v35_rabbit", "Rabbit", "/ˈræb.ɪt/", "Con thỏ", "🐰", "/t/ ending", "Hop, rabbit!", "Thỏ nhảy!", "Hop, hop, white rabbit!"),
            ),
            grammarPatterns = listOf(
                GrammarPattern(
                    id = "g35_i_like",
                    titleVi = "Nói sở thích: I like...",
                    ruleVi = "Dùng 'I like + tên vật' để nói bé thích bạn thú nào.",
                    promptEn = "Build: I like cats",
                    promptVi = "Ghép câu: Bé thích mèo",
                    correctSentence = "I like cats",
                    scrambledWords = listOf("cats", "I", "like"),
                ),
            ),
            reading = ReadingStory(
                id = "r35_animals",
                titleEn = "Duck and Rabbit",
                titleVi = "Vịt Và Thỏ",
                paragraphsEn = listOf("A yellow duck swims. A white rabbit hops on the grass."),
                paragraphsVi = listOf("Chú vịt vàng bơi. Bạn thỏ trắng nhảy trên cỏ."),
                questionEn = "Which animal swims?",
                questionVi = "Bạn nào đang bơi?",
                options = listOf("Yellow duck", "White rabbit"),
                correctIndex = 0,
            ),
            speakingScenario = SpeakingScenario(
                id = "s35_animals",
                titleVi = "Gọi tên thú cưng",
                petOpeningEn = "Meow! Who is here? Say Cat or Dog!",
                petOpeningVi = "Meo meo! Ai đang tới kìa? Bé nói Cat hoặc Dog nhé!",
                targetPhrases = listOf("Cat", "Dog", "Duck"),
                adventureContextEn = "Playing peek-a-boo with friendly farm animals",
            ),
        ),

        // ==================== AGES 6–8: VOCABULARY, PHONICS, BASIC SENTENCES & SPEAKING ====================
        CurriculumUnit(
            id = "unit_68_bakery_phonics",
            targetStage = AgeStage.PRIMARY_6_8,
            minCefr = CefrBand.A1_MOVER,
            interestTag = "food",
            titleEn = "Magic Phonics Bakery",
            titleVi = "Tiệm Bánh Phonics Phép Thuật",
            adventureHookVi = "Đọc chuẩn âm Phonics để giúp Pet nướng bánh sao thơm lừng!",
            icon = "🧁",
            vocab = listOf(
                VocabCard("v68_cake", "Cake", "/keɪk/", "Bánh kem", "🎂", "/k/ ending", "This cake is sweet.", "Chiếc bánh này ngọt quá."),
                VocabCard("v68_milk", "Milk", "/mɪlk/", "Sữa tươi", "🥛", "/lk/ cluster", "I drink warm milk.", "Em uống sữa ấm."),
                VocabCard("v68_strawberry", "Strawberry", "/ˈstrɔː.bər.i/", "Quả dâu tây", "🍓", "/str/ blend", "May I have a strawberry?", "Cho em một quả dâu tây được không?"),
                VocabCard("v68_bread", "Bread", "/bred/", "Bánh mì", "🍞", "/br/ blend", "Fresh bread smells great!", "Bánh mì mới thơm tuyệt!"),
            ),
            grammarPatterns = listOf(
                GrammarPattern(
                    id = "g68_can_i_have",
                    titleVi = "Xin lịch sự: Can I have...?",
                    ruleVi = "Khi muốn gọi món hay xin đồ, dùng 'Can I have + món đồ, please?'.",
                    promptEn = "Order politely at the bakery",
                    promptVi = "Ghép câu gọi bánh lịch sự: Cho mình một chiếc bánh nhé!",
                    correctSentence = "Can I have a cake please",
                    scrambledWords = listOf("cake", "Can", "please", "a", "have", "I"),
                ),
            ),
            reading = ReadingStory(
                id = "r68_bakery",
                titleEn = "The Star Cookie Recipe",
                titleVi = "Công Thức Bánh Quy Sao",
                paragraphsEn = listOf(
                    "Today our pet opens a sunny bakery on Rainbow Street.",
                    "Customers smile and say, 'Can I have fresh bread and warm milk, please?'",
                ),
                paragraphsVi = listOf(
                    "Hôm nay thú cưng mở một tiệm bánh đầy nắng trên phố Cầu Vồng.",
                    "Khách hàng mỉm cười nói: 'Cho mình bánh mì mới và sữa ấm nhé!'",
                ),
                questionEn = "What do the customers ask for?",
                questionVi = "Khách hàng đã gọi những món gì?",
                options = listOf("Fresh bread and warm milk", "Cold soup", "Green apples"),
                correctIndex = 0,
            ),
            speakingScenario = SpeakingScenario(
                id = "s68_bakery",
                titleVi = "Đóng vai mua bánh ở tiệm",
                petOpeningEn = "Welcome to my bakery! What yummy treat would you like today?",
                petOpeningVi = "Chào mừng tới tiệm bánh của tớ! Hôm nay bạn muốn chọn món ngon nào?",
                targetPhrases = listOf("Can I have a cake, please?", "Thank you!"),
                adventureContextEn = "Ordering polite snacks at a cheerful pet bakery",
            ),
        ),
        CurriculumUnit(
            id = "unit_68_school_actions",
            targetStage = AgeStage.PRIMARY_6_8,
            minCefr = CefrBand.A1_MOVER,
            interestTag = "stories",
            titleEn = "Sunny School Day",
            titleVi = "Ngày Đến Trường Vui Vẻ",
            adventureHookVi = "Chuẩn bị ba lô và khám phá lớp học tiếng Anh cùng Pet!",
            icon = "🎒",
            vocab = listOf(
                VocabCard("v68_backpack", "Backpack", "/ˈbæk.pæk/", "Ba lô", "🎒", "/k/ ending", "My backpack is ready.", "Ba lô của em đã sẵn sàng."),
                VocabCard("v68_library", "Library", "/ˈlaɪ.brər.i/", "Thư viện", "📚", "/r/ vs /l/", "We read in the library.", "Chúng em đọc sách ở thư viện."),
                VocabCard("v68_pencil", "Pencil", "/ˈpen.səl/", "Bút chì", "✏️", "/l/ ending", "I draw with my pencil.", "Em vẽ bằng bút chì."),
                VocabCard("v68_teacher", "Teacher", "/ˈtiː.tʃər/", "Cô / Thầy giáo", "👩‍🏫", "/tʃ/ sound", "Our teacher is kind.", "Cô giáo của em rất tốt bụng."),
            ),
            grammarPatterns = listOf(
                GrammarPattern(
                    id = "g68_present_simple",
                    titleVi = "Thì Hiện Tại Đơn: I + V",
                    ruleVi = "Kể hoạt động mỗi ngày: I read / I draw / I go to school.",
                    promptEn = "Describe your library habit",
                    promptVi = "Ghép câu: Em đọc sách trong thư viện",
                    correctSentence = "I read books in the library",
                    scrambledWords = listOf("library", "I", "in", "books", "the", "read"),
                ),
            ),
            reading = ReadingStory(
                id = "r68_school",
                titleEn = "My Favorite Corner",
                titleVi = "Góc Yêu Thích Ở Trường",
                paragraphsEn = listOf(
                    "After math class, I walk to the quiet library with my notebook and pencil.",
                    "I love reading adventure books about friendly dragons!",
                ),
                paragraphsVi = listOf(
                    "Sau giờ toán, em đi tới thư viện yên tĩnh cùng quyển vở và bút chì.",
                    "Em rất thích đọc truyện phiêu lưu về những chú rồng thân thiện!",
                ),
                questionEn = "What books does the student love reading?",
                questionVi = "Bạn nhỏ thích đọc loại sách gì?",
                options = listOf("Adventure books about dragons", "Cooking magazines", "Weather reports"),
                correctIndex = 0,
            ),
            speakingScenario = SpeakingScenario(
                id = "s68_school",
                titleVi = "Kể về lớp học của em",
                petOpeningEn = "Tell me about your school! What do you like to do at break time?",
                petOpeningVi = "Kể tớ nghe về trường của bạn đi! Giờ ra chơi bạn thích làm gì?",
                targetPhrases = listOf("I read books", "I play with my friends"),
                adventureContextEn = "Sharing favorite school moments with your pet",
            ),
        ),

        // ==================== AGES 9–11: READING, GRAMMAR, SENTENCE CONSTRUCTION & CONVERSATION ====================
        CurriculumUnit(
            id = "unit_911_space_mission",
            targetStage = AgeStage.UPPER_9_11,
            minCefr = CefrBand.A2_FLYER,
            interestTag = "space",
            titleEn = "Starship Science Mission",
            titleVi = "Nhiệm Vụ Tàu Vũ Trụ",
            adventureHookVi = "Sửa động cơ tàu vũ trụ bằng cách ghép câu chuẩn ngữ pháp A2!",
            icon = "🚀",
            vocab = listOf(
                VocabCard("v911_astronaut", "Astronaut", "/ˈæs.trə.nɔːt/", "Phi hành gia", "🧑‍🚀", "/t/ ending", "The astronaut checked the solar panels.", "Phi hành gia đã kiểm tra pin mặt trời."),
                VocabCard("v911_telescope", "Telescope", "/ˈtel.ɪ.skəʊp/", "Kính thiên văn", "🔭", "/p/ ending", "We spotted Jupiter through the telescope.", "Chúng mình thấy Sao Mộc qua kính thiên văn."),
                VocabCard("v911_gravity", "Gravity", "/ˈɡræv.ə.ti/", "Trọng lực", "🪐", "/ɡr/ blend", "Moon gravity is weaker than Earth gravity.", "Trọng lực Mặt Trăng yếu hơn Trái Đất."),
                VocabCard("v911_discover", "Discover", "/dɪˈskʌv.ər/", "Khám phá ra", "🔍", "/v/ sound", "Scientists hope to discover water on Mars.", "Các nhà khoa học hy vọng khám phá nước trên sao Hỏa."),
            ),
            grammarPatterns = listOf(
                GrammarPattern(
                    id = "g911_because_clause",
                    titleVi = "Nối nguyên nhân với Because",
                    ruleVi = "Dùng 'because + Mệnh đề (S + V)' để giải thích lý do rõ ràng.",
                    promptEn = "Explain why you love space",
                    promptVi = "Ghép câu giải thích lý do yêu thích khoa học vũ trụ",
                    correctSentence = "I love space because stars are amazing",
                    scrambledWords = listOf("because", "space", "amazing", "I", "stars", "love", "are"),
                ),
                GrammarPattern(
                    id = "g911_past_simple",
                    titleVi = "Quá khứ đơn (Past Simple)",
                    ruleVi = "Kể sự việc đã xảy ra hôm qua dùng động từ cột 2 hoặc thêm -ed.",
                    promptEn = "Describe last night's discovery",
                    promptVi = "Ghép câu kể việc tối qua đã nhìn thấy một hành tinh sáng",
                    correctSentence = "Yesterday we saw a bright planet",
                    scrambledWords = listOf("planet", "saw", "Yesterday", "bright", "we", "a"),
                ),
            ),
            reading = ReadingStory(
                id = "r911_space",
                titleEn = "Signal from the Red Planet",
                titleVi = "Tín Hiệu Từ Hành Tinh Đỏ",
                paragraphsEn = listOf(
                    "Yesterday evening, our science team aimed the telescope at Mars and recorded a glowing dust storm.",
                    "Although Mars is much colder than Earth, astronauts study it because its ancient valleys once held rivers.",
                ),
                paragraphsVi = listOf(
                    "Tối qua, đội khoa học hướng kính thiên văn về phía Sao Hỏa và ghi nhận một cơn bão bụi phát sáng.",
                    "Mặc dù Sao Hỏa lạnh hơn Trái Đất nhiều, các phi hành gia nghiên cứu nó vì các thung lũng cổ xưa từng có sông.",
                ),
                questionEn = "Why do astronauts study Mars's ancient valleys?",
                questionVi = "Vì sao các phi hành gia nghiên cứu thung lũng cổ trên Sao Hỏa?",
                options = listOf(
                    "Because they once held rivers",
                    "Because Mars is warmer than Earth",
                    "Because trees grow there today",
                ),
                correctIndex = 0,
            ),
            speakingScenario = SpeakingScenario(
                id = "s911_space",
                titleVi = "Hội thoại phi hành gia lên Sao Hỏa",
                petOpeningEn = "Captain! Our starship is launching soon. What three things should we pack for Mars and why?",
                petOpeningVi = "Thuyền trưởng ơi! Tàu sắp phóng rồi. Chúng mình nên mang theo 3 món gì lên Sao Hỏa và vì sao?",
                targetPhrases = listOf("We should bring ... because ..."),
                adventureContextEn = "Co-piloting a science expedition to Mars",
            ),
            writingChallenge = WritingChallenge(
                id = "w911_mars",
                titleVi = "Nhật ký phi hành gia (4 câu)",
                promptEn = "Write 3–4 sentences describing what you discovered on a new planet.",
                scaffoldVi = "Dùng thì quá khứ đơn (landed, saw, discovered) và 1 câu có 'because'.",
                modelResponseEn = "Yesterday we landed on a blue planet. We saw glowing crystal trees because the sky was full of stars.",
            ),
        ),

        // ==================== AGES 12–15: CONVERSATION, WRITING, REASONING & PRESENTATIONS ====================
        CurriculumUnit(
            id = "unit_1215_ai_future",
            targetStage = AgeStage.TEEN_12_15,
            minCefr = CefrBand.B1_INTERMEDIATE,
            interestTag = "technology",
            titleEn = "Future Tech & Critical Thinking",
            titleVi = "Công Nghệ Tương Lai & Tư Duy Phản Biện",
            adventureHookVi = "Cùng Pet chuẩn bị bài thuyết trình & phản biện tiếng Anh cho CLB Sáng Tạo!",
            icon = "🤖",
            vocab = listOf(
                VocabCard("v1215_innovation", "Innovation", "/ˌɪn.əˈveɪ.ʃən/", "Sự đổi mới sáng tạo", "💡", "/ʃ/ sound", "Thoughtful innovation solves real community problems.", "Đổi mới sáng tạo đúng hướng giải quyết vấn đề thực tế của cộng đồng."),
                VocabCard("v1215_resilient", "Resilient", "/rɪˈzɪl.jənt/", "Kiên cường, bền bỉ", "🌱", "/z/ & /t/", "Resilient learners treat mistakes as useful feedback.", "Người học kiên cường xem lỗi sai là phản hồi hữu ích."),
                VocabCard("v1215_perspective", "Perspective", "/pəˈspek.tɪv/", "Góc nhìn, quan điểm", "🔭", "/sp/ & /v/", "Debating respectfully widens everyone’s perspective.", "Tranh luận tôn trọng giúp mở rộng góc nhìn của tất cả mọi người."),
                VocabCard("v1215_figure_out", "Figure out", "/ˈfɪɡ.ər aʊt/", "Tìm ra giải pháp", "🧩", "/ɡ/ & /t/", "Our team figured out how to optimize the prototype.", "Nhóm mình đã tìm ra cách tối ưu bản mẫu."),
            ),
            grammarPatterns = listOf(
                GrammarPattern(
                    id = "g1215_despite_although",
                    titleVi = "Cấu trúc tương phản: Although vs Despite",
                    ruleVi = "'Although' đi với mệnh đề (S + V); 'Despite' đi với danh từ hoặc V-ing.",
                    promptEn = "Construct a B1 contrast sentence",
                    promptVi = "Ghép câu: Mặc dù cảm thấy hồi hộp, bạn ấy vẫn thuyết trình rõ ràng",
                    correctSentence = "Despite feeling nervous she spoke clearly",
                    scrambledWords = listOf("clearly", "Despite", "she", "nervous", "feeling", "spoke"),
                ),
            ),
            reading = ReadingStory(
                id = "r1215_ai",
                titleEn = "Collaborating Wisely with AI",
                titleVi = "Cộng Tác Thông Minh Cùng AI",
                paragraphsEn = listOf(
                    "Modern language tools can adapt to your pace and give instant feedback, which makes daily practice far more efficient.",
                    "However, truly confident communicators use AI as a coach rather than a shortcut—they verify ideas, practice speaking aloud, and develop their own voice.",
                ),
                paragraphsVi = listOf(
                    "Các công cụ ngôn ngữ hiện đại có thể thích nghi theo tốc độ và phản hồi tức thì, giúp luyện tập mỗi ngày hiệu quả hơn nhiều.",
                    "Tuy nhiên, người giao tiếp tự tin thực sự dùng AI như huấn luyện viên chứ không phải đường tắt—họ kiểm chứng ý tưởng, luyện nói to và xây dựng tiếng nói riêng.",
                ),
                questionEn = "According to the passage, how should confident learners treat AI?",
                questionVi = "Theo đoạn đọc, người học tự tin nên xem AI như thế nào?",
                options = listOf(
                    "As a supportive coach while building their own voice",
                    "As a shortcut to skip speaking practice",
                    "As a replacement for critical thinking",
                ),
                correctIndex = 0,
            ),
            speakingScenario = SpeakingScenario(
                id = "s1215_debate",
                titleVi = "Thảo luận & Thuyết trình: AI trong trường học",
                petOpeningEn = "Let’s rehearse for your English club pitch! What is one major benefit and one risk of AI in schools?",
                petOpeningVi = "Cùng tập dượt cho buổi thuyết trình CLB Tiếng Anh nhé! Theo bạn, đâu là một lợi ích lớn và một rủi ro của AI trong trường học?",
                targetPhrases = listOf("On the one hand...", "However, we should also consider..."),
                adventureContextEn = "Rehearsing a structured B1 presentation and Q&A",
            ),
            writingChallenge = WritingChallenge(
                id = "w1215_essay",
                titleVi = "Lập luận B1 & Thuyết trình ngắn (60–90 từ)",
                promptEn = "Present your opinion: How can teenagers stay creative and resilient in an AI-powered world?",
                scaffoldVi = "Dùng cấu trúc: Quan điểm mở đầu (In my view...) → 2 luận điểm (Firstly / Furthermore) → Kết luận (In conclusion).",
                modelResponseEn = "In my view, teenagers can thrive alongside AI by staying curious and resilient. Firstly, using technology as a learning partner helps us figure out tough problems faster. Furthermore, collaborating with classmates builds empathy and original perspectives. In conclusion, human creativity matters more than ever.",
            ),
        ),
    )
}
