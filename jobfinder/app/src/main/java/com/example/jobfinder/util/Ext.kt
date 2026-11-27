package com.example.jobfinder.util

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager

// скрыть клавиатуру
fun hideKeyboard(activity: Activity, view: View) {
    val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(view.windowToken, 0)
}

// подписи опыта работы (порядок как на сервере)
object Labels {

    val EXPERIENCE = listOf(
        "NO_EXPERIENCE" to "Без опыта",
        "FROM_1_TO_3_YEARS" to "От 1 года до 3 лет",
        "FROM_3_TO_6_YEARS" to "От 3 до 6 лет",
        "MORE_THAN_6_YEARS" to "Более 6 лет"
    )

    val SCHEDULE = listOf(
        "FULL_DAY" to "Полный день",
        "SHIFT_SCHEDULE" to "Сменный график",
        "FLEXIBLE_SCHEDULE" to "Гибкий график",
        "REMOTE_WORK" to "Удалённая работа",
        "HYBRID_WORK" to "Гибридный формат"
    )

    fun experienceLabel(name: String): String =
        EXPERIENCE.firstOrNull { it.first == name }?.second ?: name

    fun scheduleLabel(name: String): String =
        SCHEDULE.firstOrNull { it.first == name }?.second ?: name

    fun experienceName(label: String): String? =
        EXPERIENCE.firstOrNull { it.second == label }?.first

    fun scheduleName(label: String): String? =
        SCHEDULE.firstOrNull { it.second == label }?.first
}

// зарплатная вилка в виде строки
fun salaryRangeText(min: Int?, max: Int?): String = when {
    min != null && max != null && min != max -> "от $min до $max руб."
    min != null && max != null -> "$min руб."
    min != null -> "от $min руб."
    max != null -> "до $max руб."
    else -> ""
}

// число с разделителями разрядов
fun formatMoney(value: Int): String = "%,d".format(java.util.Locale.getDefault(), value)
    .replace("\u00A0", " ")
