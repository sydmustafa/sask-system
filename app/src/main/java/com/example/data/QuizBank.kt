package com.example.data

data class QuizQuestion(
    val id: Int,
    val category: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

object QuizBank {
    val questions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = 1,
            category = "الكيبل الضوئي",
            question = "ما هو أفضل نطاق لقراءة الإشارة الضوئية (RX Power) على جهاز الـ ONU؟",
            options = listOf(
                "من -15 dBm إلى -23 dBm",
                "من -30 dBm إلى -38 dBm",
                "أقل من -40 dBm",
                "أعلى من +5 dBm"
            ),
            correctIndex = 0
        ),
        QuizQuestion(
            id = 2,
            category = "الأونيو والضوء",
            question = "ماذا يعني وميض لمبة LOS باللون الأحمر في جهاز الـ ONU؟",
            options = listOf(
                "ضعف في إشارة الواي فاي",
                "انقطاع في الإشارة الضوئية القادمة من الكيبل",
                "كلمة مرور PPPoE خاطئة",
                "نفاذ باقة المشترك"
            ),
            correctIndex = 1
        ),
        QuizQuestion(
            id = 3,
            category = "الراوتر",
            question = "أي تردد للواي فاي يوفر سرعة أعلى ومدى أقصر وأقل تشويشاً؟",
            options = listOf(
                "2.4 GHz",
                "5 GHz",
                "900 MHz",
                "3 GHz"
            ),
            correctIndex = 1
        ),
        QuizQuestion(
            id = 4,
            category = "الدخوليات (PPPoE)",
            question = "عند ظهور خطأ Authentication Failed في اتصال PPPoE، ما السبب الأكثر احتمالاً؟",
            options = listOf(
                "كسر في الكيبل الضوئي",
                "خطأ في اسم المستخدم أو كلمة المرور أو الحساب معطل",
                "تداخل قنوات الواي فاي",
                "انخفاض الفولتية في الراوتر"
            ),
            correctIndex = 1
        ),
        QuizQuestion(
            id = 5,
            category = "الراوتر والشبكات",
            question = "ما هي القيمة القياسية الموصى بها لـ MTU في اتصالات PPPoE لتجنب تقطيع التصفح؟",
            options = listOf(
                "1500",
                "1480 أو 1492",
                "1200",
                "1600"
            ),
            correctIndex = 1
        ),
        QuizQuestion(
            id = 6,
            category = "الكيبل الضوئي",
            question = "ما هي وظيفة فيشة (Connector) من نوع SC/APC ذات اللون الأخضر؟",
            options = listOf(
                "تستخدم مع كيبلات الشبكة النحاسية Cat6",
                "تقليل الانعكاس الضوئي العكسي بزاوية قطع مائلة 8 درجات",
                "زيادة قوة الواي فاي",
                "تحويل الكهرباء إلى ضوء"
            ),
            correctIndex = 1
        ),
        QuizQuestion(
            id = 7,
            category = "استكشاف الأعطال",
            question = "إذا كان البينك (Ping) إلى الراوتر 1ms ولكن إلى 8.8.8.8 مرتفع جداً (+250ms)، أين المشكلة غالباً؟",
            options = listOf(
                "بطاقة الشبكة في هاتف المشترك",
                "كابل الباور الخاص بالراوتر",
                "اختناق أو ضعف في وصلة الشبكة الخارجية / الكيبل / المزود",
                "تطبيق المتصفح على الهاتف"
            ),
            correctIndex = 2
        ),
        QuizQuestion(
            id = 8,
            category = "الراوتر",
            question = "أي من الخيارات التالية يقلل التشويش على تردد 2.4GHz في المناطق المزدحمة؟",
            options = listOf(
                "تثبيت القناة على 1 أو 6 أو 11 وعرض قناة 20MHz",
                "رفع عرض القناة إلى 160MHz",
                "تغيير اسم الشبكة إلى أرقام",
                "إيقاف التشفير WPA2"
            ),
            correctIndex = 0
        )
    )
}
