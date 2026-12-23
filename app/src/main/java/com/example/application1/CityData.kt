package com.example.application1

data class Place(
    val id: Int,
    val name: String,
    val category: String,
    val description: String,
    val emoji: String,
    val colorHex: String
)

enum class CityCategory(val label: String, val emoji: String) {
    RESTAURANTS("Рестораны", "🍽️"),
    PARKS("Парки", "🌳"),
    CAFES("Кофейни", "☕"),
    CINEMAS("Кинотеатры", "🎬"),
    MALLS("Торговые центры", "🛍️")
}

object CityDataSource {
    val places = listOf(
        // Рестораны
        Place(1, "Сквозь Туман", "RESTAURANTS", "Тёмная кухня с акцентом на дым и угли.", "🍽️", "#3E2723"),
        Place(2, "Пепел", "RESTAURANTS", "Авторские стейки и красное вино.", "🥩", "#4E342E"),
        Place(3, "Глубина", "RESTAURANTS", "Морепродукты в спокойной обстановке.", "🦞", "#37474F"),
        Place(4, "Ржавчина", "RESTAURANTS", "Индастриал-бар с крафтовым пивом.", "🍺", "#5D4037"),
        //Парки
        Place(5, "Чёрный Лес", "PARKS", "Хвойные тропы и тишина.", "🌲", "#1B5E20"),
        Place(6, "Туманные Аллеи", "PARKS", "Осенние парки с фонарями.", "🍂", "#33691E"),
        Place(7, "Затон", "PARKS", "Набережный парк с видом на воду.", "🌊", "#004D40"),
        //Кофейни
        Place(8, "Оссарий", "CAFES", "Тёмная обжарка, винил, дум-лист.", "☕", "#212121"),
        Place(9, "Горечь", "CAFES", "Спешелти без сахара и пафоса.", "🖤", "#263238"),
        Place(10, "Пепельная", "CAFES", "Кофе, свечи, тишина для работы.", "🕯️", "#3E2723"),
        //Кинотеатры
        Place(11, "Экран №13", "CINEMAS", "Авторское кино и хоррор-показы.", "🎬", "#4A148C"),
        Place(12, "Тьма", "CINEMAS", "Залы с идеальным звуком.", "🎥", "#311B92"),
        Place(13, "Проекция", "CINEMAS", "Ретро-кино по выходным.", "📽️", "#1A237E"),
        //Торговые центры
        Place(14, "Мегаполис", "MALLS", "Одежда, электроника, фудкорт.", "🛍️", "#880E4F"),
        Place(15, "Галерея Теней", "MALLS", "Локальные бренды и винтаж.", "🏬", "#4A148C"),
        Place(16, "Куб", "MALLS", "Минималистичный ТЦ с книжным.", "🏢", "#263238")
    )

    fun placesByCategory(category: CityCategory): List<Place> =
        places.filter { it.category == category.name }

    fun placeById(id: Int): Place? = places.firstOrNull { it.id == id }
}