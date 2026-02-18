package com.rogerboesch.chess

object ChessEngine {
    init {
        System.loadLibrary("chess")
    }

    // Input codes matching platform_set_control_state
    const val INPUT_LEFT = 1
    const val INPUT_RIGHT = 2
    const val INPUT_DOWN = 3
    const val INPUT_UP = 4
    const val INPUT_BUTTON_1 = 5
    const val INPUT_BUTTON_2 = 6
    const val INPUT_BUTTON_3 = 7
    const val INPUT_BUTTON_4 = 8  // Select

    // Virtual screen size (set by chess_main.c)
    const val SCREEN_WIDTH = 362
    const val SCREEN_HEIGHT = 482

    @JvmStatic external fun nativeInit()
    @JvmStatic external fun nativeUpdate()
    @JvmStatic external fun nativeGetScreenWidth(): Int
    @JvmStatic external fun nativeGetScreenHeight(): Int
    @JvmStatic external fun nativeGetLines(): IntArray
    @JvmStatic external fun nativeGetTexts(): Array<String>
    @JvmStatic external fun nativeInputSet(code: Int, pressed: Boolean)
}
