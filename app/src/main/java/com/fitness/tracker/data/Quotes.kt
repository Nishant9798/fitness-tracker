package com.fitness.tracker.data

import java.time.LocalDate

object MotivationalQuotes {
    private val quotes = listOf(
        "The only bad workout is the one that didn't happen." to "Unknown",
        "Take care of your body. It's the only place you have to live." to "Jim Rohn",
        "Fitness is not about being better than someone else. It's about being better than you used to be." to "Khloe Kardashian",
        "The body achieves what the mind believes." to "Napoleon Hill",
        "Success isn't always about greatness. It's about consistency." to "Dwayne Johnson",
        "Don't count the days, make the days count." to "Muhammad Ali",
        "Your body can stand almost anything. It's your mind you have to convince." to "Unknown",
        "Strength does not come from the body. It comes from the will." to "Gandhi",
        "The secret of getting ahead is getting started." to "Mark Twain",
        "It's never too early or too late to work towards being the healthiest you." to "Unknown",
        "A healthy outside starts from the inside." to "Robert Urich",
        "Motivation is what gets you started. Habit is what keeps you going." to "Jim Ryun",
        "The greatest wealth is health." to "Virgil",
        "Exercise is a celebration of what your body can do, not a punishment for what you ate." to "Unknown",
        "Small daily improvements are the key to staggering long-term results." to "Unknown",
        "Push yourself because no one else is going to do it for you." to "Unknown",
        "Every step is progress, no matter how small." to "Unknown",
        "The pain you feel today will be the strength you feel tomorrow." to "Arnold Schwarzenegger",
        "You don't have to be great to start, but you have to start to be great." to "Zig Ziglar",
        "If it doesn't challenge you, it doesn't change you." to "Fred DeVito",
        "Health is not about the weight you lose, but about the life you gain." to "Unknown",
        "Today's effort is tomorrow's result." to "Unknown",
        "One workout at a time. One day at a time. One meal at a time." to "Unknown",
        "Sweat is just fat crying." to "Unknown",
        "Fall in love with taking care of yourself." to "Unknown",
        "Believe you can and you're halfway there." to "Theodore Roosevelt",
        "Be stronger than your excuses." to "Unknown",
        "Strive for progress, not perfection." to "Unknown",
        "Your only limit is you." to "Unknown",
        "Good things come to those who sweat." to "Unknown",
    )

    fun getTodayQuote(): Pair<String, String> {
        val dayOfYear = LocalDate.now().dayOfYear
        return quotes[dayOfYear % quotes.size]
    }
}
