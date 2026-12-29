package com.kanai.gymapp

import java.util.Calendar

data class Exercise(
    val name: String,
    val sets: Int,
    val target: String,
    val equipment: String,
    val cues: List<String>
)

object Plan {

    private val push = listOf(
        Exercise("Chest press", 3, "10-12 reps", "Chest press machine",
            listOf("Shoulders back and down", "Push smoothly, no lockout", "Lower slowly")),
        Exercise("Incline dumbbell press", 3, "10-12 reps", "Incline bench, dumbbells",
            listOf("Bench at a low incline", "Elbows about 45 degrees", "Control the way down")),
        Exercise("Pec deck", 3, "10-12 reps", "Pec deck machine",
            listOf("Chest up, back flat on pad", "Squeeze in front of chest", "Do not let the weight slam")),
        Exercise("Triceps pushdown", 2, "12 reps", "Cable machine, rope or bar",
            listOf("Elbows pinned to sides", "Straighten fully", "Do not swing the body")),
        Exercise("Overhead extension", 2, "12 reps", "Dumbbell or cable",
            listOf("Elbows pointing forward", "Lower behind the head slowly", "Keep ribs down")),
        Exercise("Crunch", 3, "12 reps", "Mat",
            listOf("Lift shoulders, not the neck", "Exhale as you curl up", "Slow and controlled")),
        Exercise("Plank", 3, "20 sec", "Mat",
            listOf("Straight line head to heels", "Squeeze glutes and abs", "Breathe normally"))
    )

    private val pull = listOf(
        Exercise("Lat pulldown", 3, "10-12 reps", "Lat pulldown machine",
            listOf("Pull to upper chest", "Elbows down, chest up", "Do not lean far back")),
        Exercise("Cable row", 3, "10-12 reps", "Seated cable row",
            listOf("Back straight", "Pull elbows back", "Pause and squeeze")),
        Exercise("One-arm row", 3, "10-12 reps", "Dumbbell, bench",
            listOf("Back flat", "Pull to the hip", "No twisting")),
        Exercise("Dumbbell curl", 2, "12 reps", "Dumbbells",
            listOf("Elbows by your sides", "No swinging", "Lower slowly")),
        Exercise("Hammer curl", 2, "12 reps", "Dumbbells",
            listOf("Palms face each other", "Elbows still", "Full range")),
        Exercise("Dead bug", 3, "8 per side", "Mat",
            listOf("Lower back pressed down", "Move opposite arm and leg", "Slow and controlled")),
        Exercise("Knee raise", 3, "10 reps", "Captain's chair or hanging bar",
            listOf("No swinging", "Curl the pelvis up", "Lower slowly"))
    )

    private val legs = listOf(
        Exercise("Shoulder press", 3, "10-12 reps", "Dumbbells or machine",
            listOf("Ribs down, core tight", "Press straight up", "Do not shrug")),
        Exercise("Leg press", 3, "10-12 reps", "Leg press machine",
            listOf("Feet shoulder width", "Knees follow toes", "Do not lock knees")),
        Exercise("Lateral raise", 2, "12 reps", "Dumbbells",
            listOf("Lead with the elbows", "Raise to shoulder height", "Light weight, no swinging")),
        Exercise("Leg curl", 2, "12 reps", "Leg curl machine",
            listOf("Hips stay down", "Curl fully", "Return slowly")),
        Exercise("Leg extension", 2, "12 reps", "Leg extension machine",
            listOf("Back against the pad", "Squeeze at the top", "Lower slowly")),
        Exercise("Biceps curl", 2, "12 reps", "Dumbbells or bar",
            listOf("Elbows by your sides", "No swinging", "Full range")),
        Exercise("Triceps pushdown", 2, "12 reps", "Cable machine, rope or bar",
            listOf("Elbows pinned to sides", "Straighten fully", "Do not swing the body")),
        Exercise("Calf raise", 3, "15 reps", "Step or calf machine",
            listOf("Full stretch at the bottom", "Pause at the top", "Slow and controlled"))
    )

    fun title(day: Int): String = when (day) {
        Calendar.MONDAY, Calendar.FRIDAY -> "Push"
        Calendar.TUESDAY, Calendar.SATURDAY -> "Pull"
        Calendar.THURSDAY, Calendar.SUNDAY -> "Shoulders + Legs"
        else -> "Rest day"
    }

    fun exercises(day: Int): List<Exercise> = when (day) {
        Calendar.MONDAY, Calendar.FRIDAY -> push
        Calendar.TUESDAY, Calendar.SATURDAY -> pull
        Calendar.THURSDAY, Calendar.SUNDAY -> legs
        else -> emptyList()
    }

    fun today(): Int = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)

    fun tomorrow(day: Int): Int = if (day == Calendar.SATURDAY) Calendar.SUNDAY else day + 1

    val weekOrder = listOf(
        Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY,
        Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY
    )

    fun shortName(day: Int): String = when (day) {
        Calendar.MONDAY -> "Mon"
        Calendar.TUESDAY -> "Tue"
        Calendar.WEDNESDAY -> "Wed"
        Calendar.THURSDAY -> "Thu"
        Calendar.FRIDAY -> "Fri"
        Calendar.SATURDAY -> "Sat"
        else -> "Sun"
    }
}
