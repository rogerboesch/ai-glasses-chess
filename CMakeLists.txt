cmake_minimum_required(VERSION 3.22.1)
project(chess C)

set(CHESS_SOURCE_DIR ${CMAKE_CURRENT_SOURCE_DIR}/../../sandbox/pitrex-chess)

set(GAME_SOURCES
    ${CHESS_SOURCE_DIR}/chess_main.c
    ${CHESS_SOURCE_DIR}/chess_engine.c
)

set(PLATFORM_SOURCES
    platform_aiglasses.c
    jni_bridge.c
)

add_library(chess SHARED
    ${GAME_SOURCES}
    ${PLATFORM_SOURCES}
)

target_include_directories(chess PRIVATE
    ${CHESS_SOURCE_DIR}
    ${CMAKE_CURRENT_SOURCE_DIR}
)

target_compile_definitions(chess PRIVATE AIGLASSES)

target_link_libraries(chess
    android
    log
    m
)

# 16KB page alignment for Android 15+ compatibility
if(ANDROID_ABI STREQUAL "arm64-v8a" OR ANDROID_ABI STREQUAL "x86_64")
    target_link_options(chess PRIVATE "-Wl,-z,max-page-size=16384")
endif()
