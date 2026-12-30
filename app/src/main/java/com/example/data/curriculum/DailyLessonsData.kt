package com.example.data.curriculum

import com.example.data.model.DayCurriculum
import com.example.data.model.LessonDetail
import com.example.data.model.SubjectType
import com.example.data.model.UserSettings
import com.example.data.model.VocabItem

object DailyLessonsData {

    fun getDayCurriculum(day: Int, settings: UserSettings): DayCurriculum {
        val safeDay = day.coerceIn(1, 365)
        val monthLoc = PersianUtils.getDayMonthInfo(safeDay)
        val roadmap = RoadmapData.ROADMAP_MONTHS[monthLoc.monthIndex]
        val isReviewDay = safeDay % 7 == 0

        val exact = EXACT_FIRST_14_DAYS[safeDay]
        if (exact != null) {
            return exact.copy(
                mathLesson = exact.mathLesson.copy(durationMin = settings.mathDurationMin),
                pythonLesson = exact.pythonLesson.copy(durationMin = settings.pythonDurationMin),
                englishLesson = exact.englishLesson.copy(durationMin = settings.englishDurationMin)
            )
        }

        return generateDayCurriculum(safeDay, monthLoc, roadmap.title, isReviewDay, settings)
    }

    private fun generateDayCurriculum(
        day: Int,
        monthLoc: DayMonthLocation,
        monthTitle: String,
        isReviewDay: Boolean,
        settings: UserSettings
    ): DayCurriculum {
        val roadmap = RoadmapData.ROADMAP_MONTHS[monthLoc.monthIndex]
        val weekIdx = ((monthLoc.dayOfMonth - 1) / 5).coerceIn(0, roadmap.mathTopics.lastIndex)
        val mathTopic = roadmap.mathTopics[weekIdx]
        val pyTopic = roadmap.pythonTopics[weekIdx.coerceIn(0, roadmap.pythonTopics.lastIndex)]
        val enTopic = roadmap.englishTopics[weekIdx.coerceIn(0, roadmap.englishTopics.lastIndex)]

        val mathLesson = if (isReviewDay) {
            LessonDetail(
                subject = SubjectType.MATH,
                day = day,
                title = "مرور طلایی هفته: $mathTopic",
                durationMin = settings.mathDurationMin,
                objective = "جمع‌بندی مباحث این هفته و تثبیت کامل مهارت محاسباتی.",
                explanation = "امروز روز مرور هفتگی است! نیازی به یادگیری مطلب جدید نیست. کافی است ۳ مثال از مبحث «$mathTopic» را بدون نگاه کردن به جزوه روی کاغذ حل کنی تا مطمئن شوی همه قدم‌ها را روان بلدی.",
                exercises = listOf(
                    "یک مثال ساده از «$mathTopic» بنویس و مرحله‌به‌مرحله حل کن.",
                    "اشتباهی را که این هفته داشتی پیدا کن و اصلاحش را بنویس.",
                    "یک مسئله کوتاه روزمره (مثل خرید یا امتیاز بازی) با همین موضوع بساز."
                ),
                challenge = "این مبحث را طوری در ۳ خط توضیح بده که یک دانش‌آموز کلاس چهارم کاملاً بفهمد.",
                masteryCheck = "اگر بدون مکث دو تمرین را درست حل کردی، تیک امروز را بزن!"
            )
        } else {
            LessonDetail(
                subject = SubjectType.MATH,
                day = day,
                title = "$mathTopic (گام ${PersianUtils.toFa((day % 5) + 1)})",
                durationMin = settings.mathDurationMin,
                objective = "تسلط قدم‌به‌قدم بر «$mathTopic» در ماه ${PersianUtils.toFa(monthLoc.monthIndex + 1)} ($monthTitle).",
                explanation = "در سطح «${roadmap.level}»، مبحث «$mathTopic» یکی از پایه‌های اصلی تفکر منطقی و هوش مصنوعی است. ابتدا تعریف ساده را مرور کن، سپس مثال عددی کوچک بساز و با کاغذ و مداد پیش برو تا ذهن‌ات سرعت بگیرد.",
                exercises = listOf(
                    "دو تمرین پایه از «$mathTopic» را روی کاغذ حل کن.",
                    "جواب یکی از تمرین‌ها را با روش معکوس یا جایگذاری بررسی کن.",
                    "یک نکته کلیدی که نباید فراموش شود در یادداشت روزانه بنویس."
                ),
                challenge = "سعی کن زمان حل مسئله را امروز ۱ دقیقه سریع‌تر از دیروز کنی بدون اینکه دقت کم شود.",
                masteryCheck = "وقتی توانستی روش حل را با صدای بلند برای خودت توضیح دهی، آماده تیک زدن هستی."
            )
        }

        val sampleCode = buildPythonSnippet(monthLoc.monthIndex + 1, pyTopic, day)
        val sampleOutput = buildPythonOutput(monthLoc.monthIndex + 1, day)

        val pythonLesson = if (isReviewDay) {
            LessonDetail(
                subject = SubjectType.PYTHON,
                day = day,
                title = "تمرین ترکیبی هفته: $pyTopic",
                durationMin = settings.pythonDurationMin,
                objective = "مرور کدهای این هفته و نزدیک شدن به پروژه «${roadmap.project}».",
                explanation = "در روز مرور، کدی که این هفته نوشتی را دوباره اجرا کن و حداقل دو تغییر کوچک در پیام‌ها یا اعداد آن بده. برنامه‌نویس‌های حرفه‌ای با دستکاری کردن کد، عمیق یاد می‌گیرند.",
                codeSnippet = sampleCode,
                codeOutput = sampleOutput,
                exercises = listOf(
                    "کد زیر را تایپ و اجرا کن (کپی نکن، دستی بنویس!).",
                    "یک خط print دیگر اضافه کن که اسم خودت یا نتیجه‌ای جدید نشان دهد.",
                    "اگر پیام خطا دیدی، خط شماره خطا را با آرامش بخوان و اصلاح کن."
                ),
                challenge = "یک بخش کوچک از پروژه ماهانه «${roadmap.project}» را همین امروز کامل کن.",
                masteryCheck = "کد باید بدون خطا اجرا شود و خروجی آن دقیقاً همان باشد که انتظار داشتی."
            )
        } else {
            LessonDetail(
                subject = SubjectType.PYTHON,
                day = day,
                title = pyTopic,
                durationMin = settings.pythonDurationMin,
                objective = "یادگیری عملی و بدون ترس مفهوم «$pyTopic».",
                explanation = "هر ابزار در پایتون برای حل یک مسئله واقعی ساخته شده است. امروز روی «$pyTopic» تمرکز می‌کنیم. کد کوتاه زیر را اجرا کن و ببین کامپیوتر چطور دقیقاً دستور تو را انجام می‌دهد.",
                codeSnippet = sampleCode,
                codeOutput = sampleOutput,
                exercises = listOf(
                    "کد نمونه را خط‌به‌خط بخوان و حدس بزن قبل از اجرا چه چاپی می‌دهد.",
                    "مقدار متغیرها یا عددها را عوض کن و دوباره اجرا کن.",
                    "یک کامنت فارسی با علامت # بالای کد بنویس که کار برنامه را توضیح دهد."
                ),
                challenge = "یک مثال جدید و خلاقانه با موضوع «$pyTopic» خودت طراحی کن.",
                masteryCheck = "اگر بدون نگاه کردن توانستی ساختار اصلی کد را بنویسی، یعنی یاد گرفتی!"
            )
        }

        val vocab = buildEnglishVocab(monthLoc.monthIndex + 1)
        val englishLesson = LessonDetail(
            subject = SubjectType.ENGLISH,
            day = day,
            title = if (isReviewDay) "مرور مکالمه و واژگان هفته: $enTopic" else enTopic,
            durationMin = settings.englishDurationMin,
            objective = "تقویت درک مطلب و مکالمه ساده با موضوع «$enTopic».",
            explanation = "برای اینکه در هوش مصنوعی و برنامه‌نویسی راحت مستندات بخوانی، فقط روزی ۲۰ تا ۲۵ دقیقه تمرین انگلیسی کافی است. امروز جملات را بلند بخوان و با مثال شخصی خودت ترکیب کن.",
            vocabList = vocab,
            grammarNote = "نکته کاربردی: جملات کوتاه بساز و فاعل + فعل + توضیح را همیشه مرتب کنار هم بگذار.",
            dialogueLines = buildEnglishDialogue(monthLoc.monthIndex + 1),
            exercises = listOf(
                "هر کدام از ۳ لغت بالا را ۲ بار با صدای بلند تلفظ کن.",
                "۲ جمله ساده انگلیسی درباره درس یا پروژه امروزت بنویس.",
                "مکالمه نمونه را یک بار با نقش A و یک بار با نقش B بخوان."
            ),
            challenge = "یک جمله جدید با ترکیب لغات امروز و واژگان پایتون بساز.",
            masteryCheck = "وقتی بدون ترجمه فارسی معنی لغات اصلی را گفتی، تیک امروز را بزن!"
        )

        return DayCurriculum(
            day = day,
            monthIndex = monthLoc.monthIndex,
            monthName = monthLoc.monthName,
            dayOfMonth = monthLoc.dayOfMonth,
            isReviewDay = isReviewDay,
            themeTitle = if (isReviewDay) "روز مرور هفتگی — $monthTitle" else monthTitle,
            mathLesson = mathLesson,
            pythonLesson = pythonLesson,
            englishLesson = englishLesson
        )
    }

    private fun buildPythonSnippet(month: Int, topic: String, day: Int): String = when (month) {
        1 -> """
            # Day $day: $topic
            name = "Student"
            goal = "AI Engineer"
            print("Hello,", name)
            print("My goal:", goal)
        """.trimIndent()
        2 -> """
            # Day $day: Numbers & f-string
            a = 12
            b = 4
            print(f"Sum = {a + b}")
            print(f"Division = {a / b}")
        """.trimIndent()
        3 -> """
            # Day $day: Decision with if / else
            score = 18
            if score >= 17:
                print("Great job!")
            elif score >= 10:
                print("Passed, keep going!")
            else:
                print("Let's review.")
        """.trimIndent()
        4 -> """
            # Day $day: Loop practice
            total = 0
            for i in range(1, 6):
                total += i
                print("Step", i, "-> total:", total)
        """.trimIndent()
        5 -> """
            # Day $day: Simple function
            def rectangle_area(width, height):
                return width * height

            area = rectangle_area(6, 4)
            print("Area:", area)
        """.trimIndent()
        6 -> """
            # Day $day: Lists & average
            scores = [18, 19, 17, 20]
            scores.append(16)
            avg = sum(scores) / len(scores)
            print("Scores:", scores)
            print(f"Average: {avg:.2f}")
        """.trimIndent()
        7 -> """
            # Day $day: Safe error handling
            text = "python ai 2026"
            print(text.upper())
            try:
                num = int("15")
                print("Double:", num * 2)
            except ValueError:
                print("Please enter a valid number!")
        """.trimIndent()
        8 -> """
            # Day $day: Simple statistics
            import numpy as np
            grades = np.array([15, 18, 19, 16, 20])
            print("Mean:", np.mean(grades))
            print("Max:", np.max(grades), "Min:", np.min(grades))
        """.trimIndent()
        9 -> """
            # Day $day: Table filtering with pandas
            import pandas as pd
            data = {"name": ["Ali", "Sara", "Reza"], "score": [17, 19, 14]}
            df = pd.DataFrame(data)
            print(df[df["score"] >= 16])
        """.trimIndent()
        10 -> """
            # Day $day: First AI feature/label split
            hours = [1, 2, 3, 4, 5]
            passed = [0, 0, 1, 1, 1]
            for h, p in zip(hours, passed):
                print(f"Hours: {h} -> Pass label: {p}")
        """.trimIndent()
        11 -> """
            # Day $day: Accuracy check
            real = [1, 0, 1, 1, 0]
            pred = [1, 0, 0, 1, 0]
            correct = sum(r == p for r, p in zip(real, pred))
            print(f"Accuracy: {(correct / len(real)) * 100:.0f}%")
        """.trimIndent()
        else -> """
            # Day $day: Mini Study Tracker
            tasks = ["Math", "Python", "English"]
            done = [True, True, True]
            progress = sum(done) / len(tasks) * 100
            print(f"Daily progress: {progress:.0f}%")
        """.trimIndent()
    }

    private fun buildPythonOutput(month: Int, day: Int): String = when (month) {
        1 -> "Hello, Student\nMy goal: AI Engineer"
        2 -> "Sum = 16\nDivision = 3.0"
        3 -> "Great job!"
        4 -> "Step 1 -> total: 1\nStep 2 -> total: 3\n...\nStep 5 -> total: 15"
        5 -> "Area: 24"
        6 -> "Scores: [18, 19, 17, 20, 16]\nAverage: 18.00"
        7 -> "PYTHON AI 2026\nDouble: 30"
        8 -> "Mean: 17.6\nMax: 20 Min: 15"
        9 -> "   name  score\n0   Ali     17\n1  Sara     19"
        10 -> "Hours: 1 -> Pass label: 0\n...\nHours: 5 -> Pass label: 1"
        11 -> "Accuracy: 80%"
        else -> "Daily progress: 100%"
    }

    private fun buildEnglishVocab(month: Int): List<VocabItem> = when (month) {
        1 -> listOf(
            VocabItem("Hello", "سلام", "Hello, my name is Amir."),
            VocabItem("Variable", "متغیر (ظرف داده)", "A variable stores a value."),
            VocabItem("Input", "ورودی", "Ask the user for input.")
        )
        2 -> listOf(
            VocabItem("Number", "عدد", "Type a small number."),
            VocabItem("Decimal", "اعشاری", "0.5 is a decimal number."),
            VocabItem("Habit", "عادت روزمره", "Coding daily is a great habit.")
        )
        3 -> listOf(
            VocabItem("Compare", "مقایسه کردن", "Compare two scores."),
            VocabItem("Condition", "شرط", "Check the condition first."),
            VocabItem("Negative", "منفی", "-5 is a negative number.")
        )
        4 -> listOf(
            VocabItem("Repeat", "تکرار کردن", "Loops repeat an action."),
            VocabItem("Guess", "حدس زدن", "Guess the secret number."),
            VocabItem("Yesterday", "دیروز", "I practiced yesterday.")
        )
        5 -> listOf(
            VocabItem("Function", "تابع", "This function returns the area."),
            VocabItem("Return", "برگرداندن نتیجه", "Use return to send data back."),
            VocabItem("Angle", "زاویه", "A right angle is 90 degrees.")
        )
        6 -> listOf(
            VocabItem("List", "لیست / فهرست", "Save scores inside a list."),
            VocabItem("Average", "میانگین", "Find the average score."),
            VocabItem("Future", "آینده", "I am going to build AI apps.")
        )
        7 -> listOf(
            VocabItem("File", "فایل / پرونده", "Open the text file safely."),
            VocabItem("Error", "خطا", "Read the error message."),
            VocabItem("Debug", "رفع خطا", "Let's debug this program.")
        )
        8 -> listOf(
            VocabItem("Data", "داده / اطلاعات", "Clean data gives better results."),
            VocabItem("Maximum", "بیشترین", "Find the maximum number."),
            VocabItem("Chance", "شانس / احتمال", "A coin has a 50% chance.")
        )
        9 -> listOf(
            VocabItem("Row", "سطر / ردیف", "Each row shows one student."),
            VocabItem("Column", "ستون", "Filter by the score column."),
            VocabItem("Chart", "نمودار", "Draw a simple bar chart.")
        )
        10 -> listOf(
            VocabItem("Model", "مدل هوش مصنوعی", "Train your first simple model."),
            VocabItem("Feature", "ویژگی ورودی", "Study hours is a feature."),
            VocabItem("Predict", "پیش‌بینی کردن", "The model predicts the label.")
        )
        11 -> listOf(
            VocabItem("Accuracy", "دقت پیش‌بینی", "Our accuracy reached 80%."),
            VocabItem("Result", "نتیجه", "Write down the test result."),
            VocabItem("Improve", "بهتر کردن", "Practice helps improve skills.")
        )
        else -> listOf(
            VocabItem("Project", "پروژه", "My final project is ready."),
            VocabItem("Summary", "خلاصه", "Write a short summary."),
            VocabItem("Goal", "هدف", "I reached my yearly goal!")
        )
    }

    private fun buildEnglishDialogue(month: Int): List<String> = when {
        month <= 3 -> listOf(
            "A: Hi! What are you learning today?",
            "B: I am learning Python and basic math!",
            "A: Nice! Is it fun?",
            "B: Yes, I wrote my first program."
        )
        month <= 6 -> listOf(
            "A: How did you solve this math problem?",
            "B: I used a simple equation and a Python function.",
            "A: That sounds super smart!",
            "B: Practice every day makes it easy."
        )
        month <= 9 -> listOf(
            "A: What does your chart show?",
            "B: It shows the average score of our class.",
            "A: Did you use pandas?",
            "B: Yes! I filtered the table and removed empty rows."
        )
        else -> listOf(
            "A: Tell me about your AI project.",
            "B: It predicts exam results using study hours.",
            "A: What is the accuracy of your model?",
            "B: It is about 80 percent right now!"
        )
    }

    /**
     * Hand-crafted first 14 days (EXACT_FIRST_14_DAYS) specifically tailored for Grade 7 beginners.
     */
    private val EXACT_FIRST_14_DAYS: Map<Int, DayCurriculum> = buildMap {
        put(
            1,
            exactDay(
                day = 1,
                themeTitle = "روز اول: شروع شیرین و بدون استرس!",
                mathTitle = "جمع ذهنی دو عدد ساده و روش‌های سریع",
                mathObjective = "یاد گرفتن شکستن عدد به دهگان و یکان برای جمع سریع ذهنی.",
                mathExplain = "مثلاً برای جمع ۲۷ + ۱۵، اول ۲۷ + ۱۰ = ۳۷، بعد ۳۷ + ۵ = ۴۲. همین تکنیک ساده پایه‌ی سرعت در ریاضی و برنامه‌نویسی است!",
                mathExercises = listOf("محاسبه ذهنی: ۳۴ + ۱۹ = ؟", "محاسبه ذهنی: ۴۸ + ۲۵ = ؟", "محاسبه ذهنی: ۱۲۰ + ۳۵ = ؟"),
                mathChallenge = "سه خرید روزانه (۱۵، ۲۸ و ۱۲ هزار تومان) را بدون کاغذ جمع بزن.",
                mathCheck = "اگر هر سه جمع را درست و بدون شمارش با انگشت حل کردی، عالی هستی!",
                pyTitle = "اولین دستور پایتون: print()",
                pyObjective = "چاپ کردن اولین پیام روی صفحه کامپیوتر.",
                pyExplain = "دستور print مثل بلندگوی کامپیوتر است! هر متنی که داخل گیومه \" \" بگذاری، دقیقاً روی صفحه نمایش چاپ می‌شود.",
                pyCode = "# اولین برنامه من\nprint(\"Salam Donya!\")\nprint(\"Man mohandes AI misham!\")",
                pyOut = "Salam Donya!\nMan mohandes AI misham!",
                pyExercises = listOf("اسم خودت را به جای پیام خط اول چاپ کن.", "یک خط جدید با نام شهر خودت اضافه کن.", "ببین اگر یکی از گیومه‌ها را پاک کنی چه پیامی می‌بینی."),
                pyChallenge = "یک کادر ساده با ستاره (*) دور اسمت چاپ کن.",
                pyCheck = "باید بدانی متن داخل print حتماً داخل گیومه قرار می‌گیرد.",
                enTitle = "سلام و احوال‌پرسی و معرفی خیلی ساده",
                enObjective = "معرفی اسم و پایه تحصیلی با دو جمله روان انگلیسی.",
                enExplain = "در انگلیسی برای معرفی خود خیلی ساده از I am یا My name is استفاده می‌کنیم. نیازی به حفظ کردن گرامر پیچیده نیست!",
                enVocab = listOf(
                    VocabItem("Hello / Hi", "سلام", "Hi, I am Reza."),
                    VocabItem("Name", "نام / اسم", "My name is Sara."),
                    VocabItem("Student", "دانش‌آموز", "I am a student.")
                ),
                enGrammar = "My name is + نام تو | I am + سن یا شغل تو",
                enDialogue = listOf("A: Hello! What is your name?", "B: Hi! My name is Ali. I am a student.", "A: Nice to meet you!", "B: Nice to meet you too!"),
                enExercises = listOf("یک بار اسمت را با My name is بگو.", "سن خودت را به شکل I am 13 years old بنویس.", "مکالمه بالا را بلند بخوان."),
                enChallenge = "یک جمله سوم اضافه کن که بگویی پایتون دوست داری: I like Python!",
                enCheck = "اگر معنی هر ۳ جمله را بدون نگاه کردن گفتی، تیک انگلیسی را بزن."
            )
        )
        put(
            2,
            exactDay(
                day = 2,
                themeTitle = "کامنت‌ها و تفریق راحت",
                mathTitle = "تفریق و قرض گرفتن به زبان ساده",
                mathObjective = "انجام تفریق با تبدیل آن به «فاصله روی خط عدد».",
                mathExplain = "برای ۶۲ - ۳۸ بپرس: از ۳۸ تا ۴۰ چقدر مانده؟ ۲ واحد. از ۴۰ تا ۶۲ چقدر مانده؟ ۲۲ واحد. پس جواب ۲۴ است!",
                mathExercises = listOf("۵۳ - ۲۷ = ؟", "۸۱ - ۴۶ = ؟", "۱۰۰ - ۳۷ = ؟"),
                mathChallenge = "اگر ۵۰ هزار تومان داشته باشی و ۲۸ هزار تومان خرج کنی، چقدر باقی می‌ماند؟",
                mathCheck = "جواب را با جمع کردن (باقی‌مانده + عدد کم‌شده) امتحان کن.",
                pyTitle = "یادداشت گذاشتن در کد با # (کامنت)",
                pyObjective = "توضیح دادن کد برای خودمان بدون اینکه کامپیوتر آن را اجرا کند.",
                pyExplain = "هر خطی که با # شروع شود کامنت نام دارد. پایتون آن را نادیده می‌گیرد، اما به خودت و دیگران کمک می‌کند کد را راحت بخوانی.",
                pyCode = "# این برنامه سن و پایه را چاپ می‌کند\nprint(\"Name: Amir\")\n# چاپ پایه تحصیلی\nprint(\"Grade: 7\")",
                pyOut = "Name: Amir\nGrade: 7",
                pyExercises = listOf("بالای دو خط print کامنت فارسی اضافه کن.", "یک خط print را با گذاشتن # جلویش موقتاً خاموش کن.", "ببین بعد از اجرا فقط خط‌های بدون # نمایش داده می‌شوند."),
                pyChallenge = "یک کارت معرفی ۳ خطی بساز که بالای هر خط کامنت توضیحی داشته باشد.",
                pyCheck = "باید بدانی # باعث می‌شود آن خط اجرا نشود.",
                enTitle = "ضمایر شخصی (I, You, He, She, We, They)",
                enObjective = "شناخت ۶ ضمیر پرکاربرد برای ساختن جملات روزمره.",
                enExplain = "به‌جای تکرار اسم افراد از ضمیر استفاده می‌کنیم: he برای پسر، she برای دختر، they برای جمع.",
                enVocab = listOf(
                    VocabItem("He", "او (پسر)", "He is my friend."),
                    VocabItem("She", "او (دختر)", "She is smart."),
                    VocabItem("We", "ما", "We are ready!")
                ),
                enGrammar = "I am | You/We/They are | He/She/It is",
                enDialogue = listOf("A: Who is he?", "B: He is my brother.", "A: Are you ready to study?", "B: Yes, we are ready!"),
                enExercises = listOf("با I، He و We سه جمله کوتاه بساز.", "فرق is و are را روی یک خط یادداشت کن."),
                enChallenge = "درباره یکی از دوستانت دو جمله با He is یا She is بگو.",
                enCheck = "امروز باید بدانی همراه he/she از is استفاده می‌کنیم."
            )
        )
        put(
            3,
            exactDay(
                day = 3,
                themeTitle = "متغیرها: جعبه‌های ذخیره اطلاعات",
                mathTitle = "جدول ضرب ۲، ۳، ۴ و ۵",
                mathObjective = "ساختن سرعت ذهنی بالا در ضرب‌های پایه.",
                mathExplain = "ضرب یعنی جمع تکراری! مثلاً ۴ × ۶ یعنی چهار بار ۶ را با هم جمع کنیم (۲۴). جدول ضرب ۲ تا ۵ را باید سریع‌تر از ماشین‌حساب بگویی.",
                mathExercises = listOf("۳ × ۷ = ؟ و ۴ × ۸ = ؟", "۵ × ۹ = ؟ و ۲ × ۱۲ = ؟", "۴ × ۶ + ۵ = ؟"),
                mathChallenge = "یک دقیقه تایمر بگذار و ۱۰ ضرب تصادفی از ۲ تا ۵ را حل کن.",
                mathCheck = "وقتی بدون مکث بالای ۲ ثانیه جواب دادی، عالی است.",
                pyTitle = "متغیر یعنی یک جعبه برچسب‌دار",
                pyObjective = "ذخیره کردن نام، سن و شهر داخل متغیرها.",
                pyExplain = "به‌جای اینکه هر بار نام یا عدد را تکرار کنیم، آن را داخل یک متغیر مثل name یا age می‌گذاریم.",
                pyCode = "name = \"Sara\"\nage = 13\ncity = \"Tehran\"\nprint(name, \"is\", age, \"from\", city)",
                pyOut = "Sara is 13 from Tehran",
                pyExercises = listOf("نام و سن خودت را داخل متغیرها بگذار.", "یک متغیر جدید به نام hobby بساز و چاپ کن.", "مقدار age را تغییر بده و دوباره اجرا کن."),
                pyChallenge = "دو متغیر a و b با مقادیر ۵ و ۹ بساز و حاصل a + b را چاپ کن.",
                pyCheck = "بدان برای گذاشتن مقدار در متغیر از علامت = استفاده می‌کنیم.",
                enTitle = "پرسیدن سوال با Are you...?",
                enObjective = "تبدیل جمله خبری به سوالی فقط با جابه‌جایی am/is/are.",
                enExplain = "برای سوال پرسیدن کافی است فعل بودن (are / is) را به اول جمله بیاوریم: You are ready -> Are you ready?",
                enVocab = listOf(
                    VocabItem("Ready", "آماده", "Are you ready?"),
                    VocabItem("Happy", "خوشحال", "I am happy today."),
                    VocabItem("Tired", "خسته", "Are you tired?")
                ),
                enGrammar = "Are you ...? -> Yes, I am. / No, I am not.",
                enDialogue = listOf("A: Are you a student?", "B: Yes, I am.", "A: Are you tired?", "B: No, I am happy!"),
                enExercises = listOf("۲ سوال با Are you بساز.", "جواب کوتاه مثبت و منفی برای هر کدام بنویس."),
                enChallenge = "جمله He is smart را سوالی کن.",
                enCheck = "وقتی سوال و جواب را بدون فکر زیاد گفتی، تیک بزن!"
            )
        )
        put(
            4,
            exactDay(
                day = 4,
                themeTitle = "فرق متن و عدد در پایتون",
                mathTitle = "جدول ضرب ۶، ۷ و ۸ (روش آسان)",
                mathObjective = "حفظ هوشمند ضرب‌های سخت‌تر با شکستن آن‌ها.",
                mathExplain = "مثلاً ۷ × ۸ اگر سخت است، یادت باشد ۵ × ۸ = ۴۰ و ۲ × ۸ = ۱۶، پس ۴۰ + ۱۶ = ۵۶! یا شعر معروف ۵-۶-۷-۸: ۵۶ = ۷ × ۸.",
                mathExercises = listOf("۶ × ۷ = ؟", "۷ × ۸ = ؟", "۸ × ۶ = ؟", "۷ × ۹ = ؟"),
                mathChallenge = "سخت‌ترین ضرب جدول را روی یک کاغذ کوچک بنویس و جلوی چشم بگذار.",
                mathCheck = "هر ۴ مثال بالا باید دقیق و سریع باشند.",
                pyTitle = "نوع داده متن (str) و عدد (int)",
                pyObjective = "فهمیدن فرق \"5\" + \"5\" با 5 + 5.",
                pyExplain = "در پایتون، عددی که داخل گیومه باشد متن است! اگر دو متن را جمع کنیم به هم می‌چسبند (\"5\"+\"5\" = \"55\") اما دو عدد با هم جمع ریاضی می‌شوند (5+5 = 10).",
                pyCode = "print(\"5\" + \"5\")  # متن کنار هم\nprint(5 + 5)      # جمع عدد\nprint(type(13))\nprint(type(\"AI\"))",
                pyOut = "55\n10\n<class 'int'>\n<class 'str'>",
                pyExercises = listOf("چاپ \"20\" + \"26\" و 20 + 26 را با هم مقایسه کن.", "با type() نوع اسم و سن خودت را بررسی کن."),
                pyChallenge = "پیش‌بینی کن نتیجه \"Hi \" * 3 در پایتون چیست و بعد امتحان کن!",
                pyCheck = "فرق str و int را با مثال عددی توضیح بده.",
                enTitle = "کلمات مدرسه و اتاق مطالعه",
                enObjective = "یادگیری لغات روزمره میز مطالعه و کامپیوتر.",
                enExplain = "اطراف خود را انگلیسی نام‌گذاری کن تا مغزت سریع‌تر واژه‌ها را به خاطره بلندمدت بسپارد.",
                enVocab = listOf(
                    VocabItem("Notebook", "دفترچه", "Open your notebook."),
                    VocabItem("Desk", "میز مطالعه", "My laptop is on the desk."),
                    VocabItem("Screen", "صفحه نمایش", "Look at the screen.")
                ),
                enGrammar = "This is my + اسم مفرد (این ... من است)",
                enDialogue = listOf("A: What is on your desk?", "B: My laptop and my notebook.", "A: Nice desk!", "B: Thanks!"),
                enExercises = listOf("۳ وسیله روی میزت را به انگلیسی بنویس.", "با This is my سه جمله بساز."),
                enChallenge = "یک برچسب ذهنی روی وسایل اتاقت بگذار و هر کدام را صدا بزن.",
                enCheck = "هر ۳ لغت را با دیکته درست به یاد بیاور."
            )
        )
        put(
            5,
            exactDay(
                day = 5,
                themeTitle = "حرف زدن با کاربر (input)",
                mathTitle = "تقسیم ساده (پخش کردن مساوی)",
                mathObjective = "درک تقسیم به عنوان عکس ضرب و تقسیم‌های بدون باقی‌مانده.",
                mathExplain = "۲۴ ÷ ۶ یعنی چند تا ۶ تایی در ۲۴ جا می‌شود؟ چون ۴ × ۶ = ۲۴، پس جواب ۴ است.",
                mathExercises = listOf("۳۵ ÷ ۵ = ؟", "۵۶ ÷ ۸ = ؟", "۴۲ ÷ ۶ = ؟", "۶۳ ÷ ۷ = ؟"),
                mathChallenge = "اگر ۲۸ عدد شکلات بین ۴ نفر مساوی تقسیم شود، سهم هر نفر چند تا است؟",
                mathCheck = "با ضرب جواب در مقسوم‌علیه، درستی حل را چک کن.",
                pyTitle = "گرفتن ورودی از کاربر با input()",
                pyObjective = "ساختن اولین برنامه تعاملی که اسم کاربر را می‌پرسد و سلام می‌دهد.",
                pyExplain = "دستور input برنامه را متوقف می‌کند، سوال را نشان می‌دهد و چیزی که کاربر تایپ می‌کند داخل متغیر ذخیره می‌کند.",
                pyCode = "user = input(\"What is your name? \")\nprint(\"Welcome,\", user, \"!\")",
                pyOut = "What is your name? Reza\nWelcome, Reza !",
                pyExercises = listOf("اسم و شهر کاربر را با دو input جداگانه بگیر.", "یک جمله خوشامدگویی دو خطی برای کاربر چاپ کن."),
                pyChallenge = "از کاربر رنگ مورد علاقه‌اش را بپرس و داخل جمله نمایش بده.",
                pyCheck = "بدان خروجی input همیشه متن (str) است.",
                enTitle = "مکالمه کوتاه با دوست جدید",
                enObjective = "انجام یک گفتگوی ۴ جمله‌ای بدون تپق.",
                enExplain = "همین مکالمه کوتاه را جلوی آینه با صدای بلند تمرین کن تا اعتمادبه‌نفست در صحبت کردن بالا برود.",
                enVocab = listOf(
                    VocabItem("Friend", "دوست", "You are my good friend."),
                    VocabItem("City", "شهر", "I live in a big city."),
                    VocabItem("Favorite", "مورد علاقه", "Python is my favorite.")
                ),
                enGrammar = "Where are you from? -> I am from ...",
                enDialogue = listOf("A: Hi! Where are you from?", "B: I am from Iran.", "A: What is your favorite game?", "B: I like brain games!"),
                enExercises = listOf("پاسخ ۲ سوال مکالمه را برای خودت شخصی‌سازی کن.", "دو بار با صدای بلند تمرین کن."),
                enChallenge = "یک سوال سوم درباره غذا یا ورزش اضافه کن.",
                enCheck = "اگر معنی تمام جملات را می‌دانی، تیک بزن!"
            )
        )
        put(
            6,
            exactDay(
                day = 6,
                themeTitle = "ترتیب عملیات ریاضی و مینی‌پروژه هفته",
                mathTitle = "ترتیب عملیات با پرانتز (PEMDAS)",
                mathObjective = "اشتباه نکردن در عبارت‌هایی که هم جمع و هم ضرب دارند.",
                mathExplain = "همیشه اول داخل پرانتز ( )، بعد ضرب و تقسیم (× ÷)، و در آخر جمع و تفریق (+ −)! مثلاً در ۲ + ۳ × ۴ اول ۳ × ۴ = ۱۲ حساب می‌شود و بعد ۲ + ۱۲ = ۱۴.",
                mathExercises = listOf("۲ + ۵ × ۳ = ؟", "(۲ + ۵) × ۳ = ؟", "۲۰ - ۱۲ ÷ ۴ = ؟"),
                mathChallenge = "چرا جواب ۲ + ۵ × ۳ با (۲ + ۵) × ۳ فرق دارد؟ در یک خط بنویس.",
                mathCheck = "اولویت پرانتز و ضرب باید همیشه یادت بماند.",
                pyTitle = "مینی‌پروژه کارت معرفی خودم",
                pyObjective = "ترکیب print، متغیرها، کامنت و input در یک برنامه شیک.",
                pyExplain = "امروز اولین ابزار کوچک خودت را می‌سازی! از کاربر اسم، سن و هدفش را بگیر و داخل یک کادر مرتب چاپ کن.",
                pyCode = "# کارت معرفی هوشمند\nname = input(\"Name: \")\ngrade = input(\"Grade: \")\nprint(\"================\")\nprint(\"Student:\", name)\nprint(\"Grade:\", grade)\nprint(\"Goal: AI Engineer\")\nprint(\"================\")",
                pyOut = "================\nStudent: Ali\nGrade: 7\nGoal: AI Engineer\n================",
                pyExercises = listOf("یک خط دیگر برای شهر یا علاقه اضافه کن.", "شکل کادر را با کاراکتر - یا * عوض کن."),
                pyChallenge = "نام این برنامه را در لیست پروژه‌ها پیدا کن و وضعیتش را به «در حال انجام» تغییر بده!",
                pyCheck = "باید برنامه بدون هیچ خطایی اجرا شود.",
                enTitle = "مرور جملات هفته اول و تلفظ",
                enObjective = "تثبیت لغات و مکالمه‌های روز ۱ تا ۵.",
                enExplain = "مرور کردن مهم‌ترین کلید فراموش نکردن است. امروز فقط ۵ دقیقه همه لغات هفته را مرور کن.",
                enVocab = listOf(
                    VocabItem("Welcome", "خوش آمدی", "Welcome to my program!"),
                    VocabItem("Goal", "هدف", "My goal is learning AI."),
                    VocabItem("Practice", "تمرین", "Daily practice works.")
                ),
                enGrammar = "مرور سریع am / is / are در جمله خبری و سوالی",
                enDialogue = listOf("A: Hello! Ready for week one review?", "B: Yes, I am ready!", "A: What is your goal?", "B: My goal is to learn Python and AI."),
                enExercises = listOf("خودت را در ۳ جمله انگلیسی معرفی کن.", "دیکته ۳ کلمه سخت‌تر هفته را یک بار بنویس."),
                enChallenge = "یک جمله تشویقی به انگلیسی برای خودت در یادداشت امروز بنویس.",
                enCheck = "آفرین! تقریباً هفته اول را کامل کردی."
            )
        )
        put(
            7,
            exactDay(
                day = 7,
                themeTitle = "روز مرور طلایی هفته اول!",
                mathTitle = "مرور سریع چهار عمل و اولویت پرانتز",
                mathObjective = "جشن پایان هفته اول و برطرف کردن کوچک‌ترین شک‌ها.",
                mathExplain = "امروز مطلب جدید نداریم! ۳ دقیقه روی جمع ذهنی، ۳ دقیقه ضرب‌های سخت‌تر و ۳ دقیقه تقسیم و پرانتز تمرین کن.",
                mathExercises = listOf("۴۵ + ۲۹ = ؟", "۷ × ۸ - ۶ = ؟", "(۱۵ + ۹) ÷ ۶ = ؟"),
                mathChallenge = "نتیجه امروز را در یادداشت بنویس و امتیاز خودت از ۱۰ را بده.",
                mathCheck = "وقتی بدون استرس همه را حل کردی، یعنی پایه عالی شده!",
                pyTitle = "مرور print، متغیر، نوع داده و input",
                pyObjective = "تایپ کد از حافظه بدون نگاه کردن به نمونه.",
                pyExplain = "یک فایل جدید باز کن و بدون تقلب از روزهای قبل، یک برنامه ۳ خطی بنویس که اسم کاربر را بگیرد و خوشامد بگوید.",
                pyCode = "# تمرین آزاد هفته اول\nmy_name = input(\"Your name? \")\nprint(\"Keep going,\", my_name, \"!\")",
                pyOut = "Your name? Sara\nKeep going, Sara !",
                pyExercises = listOf("کد بالا را از حفظ بنویس و اجرا کن.", "یک کامنت فارسی بالای برنامه اضافه کن."),
                pyChallenge = "اگر امروز باگ کوچک دیدی، لبخند بزن و خودت حلش کن!",
                pyCheck = "باید با مفهوم متغیر و input کاملاً راحت باشی.",
                enTitle = "مرور لغات کلیدی هفته اول",
                enObjective = "تلفظ روان لغات معرفی و وسایل اتاق.",
                enExplain = "همه لغات هفته اول را یک‌بار از چپ به راست بخوان و معنی فارسی هرکدام را سریع بگو.",
                enVocab = listOf(
                    VocabItem("Name / City / Friend", "نام / شهر / دوست", "My friend lives in my city."),
                    VocabItem("Ready / Happy", "آماده / خوشحال", "I am ready and happy."),
                    VocabItem("Screen / Notebook", "صفحه / دفتر", "Look at your notebook.")
                ),
                enGrammar = "Are you ...? | What is your ...? | Where are you from?",
                enDialogue = listOf("A: Hi! How are you?", "B: I am great! Week 1 is done!", "A: Congratulations!", "B: Thank you!"),
                enExercises = listOf("یک معرفی ۴ خطی برای خودت بنویس.", "آن را یک بار با صدای بلند اجرا کن."),
                enChallenge = "در تایمر تمرکز داشبورد یک جلسه ۱۵ دقیقه‌ای بزن.",
                enCheck = "هفته اول با موفقیت تمام شد! تو بی‌نظیری."
            )
        )
        for (d in 8..14) {
            val monthLoc = PersianUtils.getDayMonthInfo(d)
            val roadmap = RoadmapData.ROADMAP_MONTHS[monthLoc.monthIndex]
            val pyIdx = (d - 8).coerceIn(0, roadmap.pythonTopics.lastIndex)
            val mIdx = (d - 8).coerceIn(0, roadmap.mathTopics.lastIndex)
            val eIdx = (d - 8).coerceIn(0, roadmap.englishTopics.lastIndex)
            val isRev = d == 14
            put(
                d,
                exactDay(
                    day = d,
                    themeTitle = if (isRev) "روز مرور طلایی هفته دوم!" else "هفته دوم: تثبیت مهارت‌ها",
                    mathTitle = if (isRev) "مرور کامل جمع، تفریق، ضرب، تقسیم و پرانتز" else "تمرین عمیق: ${roadmap.mathTopics[mIdx]}",
                    mathObjective = "بالا بردن سرعت و دقت محاسباتی بدون ماشین‌حساب.",
                    mathExplain = "در هفته دوم هدف این است که ذهن‌ات بدون ترس با اعداد بازی کند. هر روز ۵ دقیقه بیشتر دقت کن تا اشتباهات بی‌دقتی صفر شود.",
                    mathExercises = listOf(
                        "۴ تمرین سریع از «${roadmap.mathTopics[mIdx]}» روی کاغذ حل کن.",
                        "دو تمرین ترکیبی با پرانتز بنویس و جواب را بررسی کن.",
                        "یکی از جواب‌ها را به صورت برعکس امتحان کن."
                    ),
                    mathChallenge = "تمام تمرین‌ها را بدون پاک‌کن و با خط‌کشی تمیز حل کن.",
                    mathCheck = "وقتی ۸۰٪ یا بیشتر تمرین‌ها را درست حل کردی، عالی است!",
                    pyTitle = if (isRev) "مرور کدهای هفته اول و دوم" else "کاربردی: ${roadmap.pythonTopics[pyIdx]}",
                    pyObjective = "تبدیل مفاهیم پایه پایتون به عادت واقعی کدنویسی.",
                    pyExplain = "هر بار که خودت کد را تایپ می‌کنی و تغییر می‌دهی، یک قدم بزرگ به ساخت برنامه‌های واقعی نزدیک‌تر می‌شوی.",
                    pyCode = "# تمرین روز $d\nname = \"Student\"\nday_num = $d\nprint(\"Day\", day_num, \"completed by\", name)",
                    pyOut = "Day $d completed by Student",
                    pyExercises = listOf(
                        "کد نمونه را تایپ و اجرا کن.",
                        "متغیر day_num را از کاربر با input() بگیر.",
                        "یک پیام تشویقی فارسی یا فینگلیش اضافه کن."
                    ),
                    pyChallenge = "یک فایل مرتب برای تمرین‌های هفته دوم درست کن.",
                    pyCheck = "باید بدانی چطور خطای تایپی را در خروجی پیدا کنی.",
                    enTitle = if (isRev) "مرور مکالمه و لغات هفته دوم" else roadmap.englishTopics[eIdx],
                    enObjective = "استفاده فعال از لغات در جملات واقعی.",
                    enExplain = "به جای فقط خواندن لغت، آن را در یک جمله واقعی درباره زندگی یا کدنویسی خودت به کار ببر.",
                    enVocab = listOf(
                        VocabItem("Learn", "یاد گرفتن", "I learn Python every day."),
                        VocabItem("Code", "کد / برنامه", "Write clean code."),
                        VocabItem("Easy", "آسان", "Math gets easy with practice.")
                    ),
                    enGrammar = "ترکیب ضمایر با افعال ساده روزمره (I learn / I write / I read)",
                    enDialogue = listOf(
                        "A: What day are you on?",
                        "B: I am on day $d of my AI journey!",
                        "A: Keep up the great work!",
                        "B: Thanks, I will!"
                    ),
                    enExercises = listOf("هر ۳ لغت را داخل جمله خودت بنویس.", "مکالمه بالا را دو بار بلند بخوان."),
                    enChallenge = "یک جمله از دیالوگ را با نام دوست یا هدف خودت عوض کن.",
                    enCheck = "اگر معنی لغات را روان گفتی، تیک انگلیسی را بزن!"
                )
            )
        }
    }

    private fun exactDay(
        day: Int,
        themeTitle: String,
        mathTitle: String,
        mathObjective: String,
        mathExplain: String,
        mathExercises: List<String>,
        mathChallenge: String,
        mathCheck: String,
        pyTitle: String,
        pyObjective: String,
        pyExplain: String,
        pyCode: String,
        pyOut: String,
        pyExercises: List<String>,
        pyChallenge: String,
        pyCheck: String,
        enTitle: String,
        enObjective: String,
        enExplain: String,
        enVocab: List<VocabItem>,
        enGrammar: String,
        enDialogue: List<String>,
        enExercises: List<String>,
        enChallenge: String,
        enCheck: String
    ): DayCurriculum {
        val loc = PersianUtils.getDayMonthInfo(day)
        return DayCurriculum(
            day = day,
            monthIndex = loc.monthIndex,
            monthName = loc.monthName,
            dayOfMonth = loc.dayOfMonth,
            isReviewDay = day % 7 == 0,
            themeTitle = themeTitle,
            mathLesson = LessonDetail(
                subject = SubjectType.MATH,
                day = day,
                title = mathTitle,
                durationMin = 35,
                objective = mathObjective,
                explanation = mathExplain,
                exercises = mathExercises,
                challenge = mathChallenge,
                masteryCheck = mathCheck
            ),
            pythonLesson = LessonDetail(
                subject = SubjectType.PYTHON,
                day = day,
                title = pyTitle,
                durationMin = 45,
                objective = pyObjective,
                explanation = pyExplain,
                codeSnippet = pyCode,
                codeOutput = pyOut,
                exercises = pyExercises,
                challenge = pyChallenge,
                masteryCheck = pyCheck
            ),
            englishLesson = LessonDetail(
                subject = SubjectType.ENGLISH,
                day = day,
                title = enTitle,
                durationMin = 25,
                objective = enObjective,
                explanation = enExplain,
                vocabList = enVocab,
                grammarNote = enGrammar,
                dialogueLines = enDialogue,
                exercises = enExercises,
                challenge = enChallenge,
                masteryCheck = enCheck
            )
        )
    }
}
