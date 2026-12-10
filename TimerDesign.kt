package com.shubxfocus.app.data

enum class TimerDesign(val key: String) {
    CIRCULAR("circular"), MINIMAL("minimal"), IMMERSIVE("immersive");

    companion object {
        fun fromKey(key: String?): TimerDesign = entries.firstOrNull { it.key == key } ?: CIRCULAR
    }
}
