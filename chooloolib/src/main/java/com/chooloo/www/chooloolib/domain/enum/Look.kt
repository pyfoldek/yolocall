package com.chooloo.www.chooloolib.domain.enum

/** The seed hue and chroma of a palette; [SYSTEM] follows the wallpaper. */
enum class Accent(val hue: Float, val chroma: Float) {
    SYSTEM(0f, 0f),
    VIOLET(300f, 48f),
    BLUE(262f, 52f),
    TEAL(195f, 40f),
    GREEN(145f, 46f),
    YELLOW(95f, 48f),
    ORANGE(55f, 56f),
    RED(25f, 60f),
    PINK(350f, 50f),
    MONO(280f, 4f),
}

enum class Density { COMPACT, NORMAL, LARGE }

enum class Corners { SOFT, ROUND, MAX }

enum class AvatarShape { CIRCLE, SQUIRCLE, COOKIE, FLOWER }

enum class CallBackground { GRADIENT, PHOTO, PLAIN }

enum class AnswerStyle { BUTTONS, SLIDE }
