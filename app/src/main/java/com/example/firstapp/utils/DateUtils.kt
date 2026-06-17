package com.example.firstapp.utils 

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import java.time.YearMonth

data class CalendarDayModel(
    val dayName: String,   
    val dayNumber: String, 
    val fullDate: String   
)

object DateUtils {
    fun getCurrentWeekDays(): List<CalendarDayModel> {
        val today = LocalDate.now()
        
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

        
        return (0..6).map { i ->
            val date = monday.plusDays(i.toLong())
            CalendarDayModel(
                dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                dayNumber = date.dayOfMonth.toString(),
                fullDate = date.toString()
            )
        }
    }
    
    fun getWeekDaysForDate(targetDate: LocalDate = LocalDate.now()): List<CalendarDayModel> {
        
        val monday = targetDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

        
        return (0..6).map { i ->
            val date = monday.plusDays(i.toLong())
            CalendarDayModel(
                dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                dayNumber = date.dayOfMonth.toString(),
                fullDate = date.toString()
            )
        }
    }
    fun getMonthDays(yearMonth: YearMonth): List<CalendarDayModel> {
        val days = mutableListOf<CalendarDayModel>()

        
        val firstDayOfMonth = yearMonth.atDay(1)
        
        
        val dayOfWeekOfFirstDay = firstDayOfMonth.dayOfWeek.value
        val emptyDaysBefore = if (dayOfWeekOfFirstDay == 7) 0 else dayOfWeekOfFirstDay 

        
        for (i in 0 until emptyDaysBefore) {
            days.add(CalendarDayModel("", "", ""))
        }

        
        for (i in 1..yearMonth.lengthOfMonth()) {
            val date = yearMonth.atDay(i)
            days.add(CalendarDayModel(
                dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                dayNumber = i.toString(),
                fullDate = date.toString()
            ))
        }

        
        while (days.size % 7 != 0) {
            days.add(CalendarDayModel("", "", ""))
        }

        return days
    }
}
