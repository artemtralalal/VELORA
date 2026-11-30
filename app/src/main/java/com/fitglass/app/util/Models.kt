package com.fitglass.app.util

data class Exercise(
    val id: String,
    val title: String,
    val duration: String,
    val description: String,
    val illustration: String,
    val minAge: Int = 0,
    val maxAge: Int = 120
)

data class RewardItem(
    val id: String,
    val title: String,
    val description: String,
    val cost: Int,
    val emoji: String
)

object SampleData {
    val exercises = listOf(
        Exercise("walk", "Лёгкая прогулка", "10 минут", "Спокойная прогулка на свежем воздухе для бодрости.", "🚶"),
        Exercise("stretch", "Растяжка", "5 минут", "Мягкая растяжка рук, спины и ног.", "🤸"),
        Exercise("water", "Стакан воды", "1 минута", "Выпейте стакан воды и сделайте паузу.", "💧"),
        Exercise("breath", "Дыхание", "3 минуты", "Медленные вдохи и выдохи для спокойствия.", "🌬️"),
        Exercise("squat", "Приседания", "10 раз", "Аккуратные приседания в комфортном темпе.", "🏋️", minAge = 12),
        Exercise("dance", "Танец", "5 минут", "Включите любимую музыку и подвигайтесь.", "💃"),
        Exercise("posture", "Осанка", "2 минуты", "Выпрямите спину и расслабьте плечи.", "🧘"),
        Exercise("steps", "Шаги на месте", "3 минуты", "Лёгкие шаги на месте для разминки.", "👟"),
        Exercise("eyes", "Отдых для глаз", "2 минуты", "Посмотрите вдаль и дайте глазам отдохнуть.", "👀"),
        Exercise("smile", "Хорошее настроение", "1 минута", "Улыбнитесь и отметьте, как вы себя чувствуете.", "😊")
    )

    val rewards = listOf(
        RewardItem("theme_sunset", "Тема «Закат»", "Тёплый стеклянный акцент", 30, "🌅"),
        RewardItem("avatar_star", "Аватар «Звезда»", "Новый аватар профиля", 20, "⭐"),
        RewardItem("frame_glass", "Стеклянная рамка", "Рамка для профиля", 40, "🪟"),
        RewardItem("anim_sparkle", "Анимация «Искры»", "Больше блеска в интерфейсе", 50, "✨"),
        RewardItem("badge_active", "Значок «Активность»", "Награда за регулярность", 25, "🏅")
    )

    val updateHistory = listOf(
        "1.0.0" to "Первый релиз FitGlass: онбординг, график, упражнения, награды, настройки и уведомления."
    )
}
