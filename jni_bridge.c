#include <jni.h>
#include <string.h>
#include <stdio.h>

// From chess_main.c
extern void game_start(void);
extern int game_frame(void);

// From platform_aiglasses.c
extern void platform_set_control_state(int code, int press);
extern int chess_get_screen_width(void);
extern int chess_get_screen_height(void);
extern int chess_get_line_count(void);
extern int chess_get_text_count(void);

typedef struct {
	int x0, y0, x1, y1;
	int color;
} line2d_t;

typedef struct {
	int x, y, size, color;
	char text[64];
} text_entry_t;

extern const line2d_t *chess_get_line_buffer(void);
extern const text_entry_t *chess_get_text_buffer(void);

// From platform.h
extern void platform_init(char* name, int width, int height, int hz);
extern void platform_start_remote_input(void);

static int initialized = 0;

// --- Lifecycle ---

JNIEXPORT void JNICALL
Java_com_rogerboesch_chess_ChessEngine_nativeInit(JNIEnv *env, jobject thiz) {
	if (!initialized) {
		platform_start_remote_input();
		platform_init("chess", 362, 482, 50);
		game_start();
		initialized = 1;
	}
}

JNIEXPORT void JNICALL
Java_com_rogerboesch_chess_ChessEngine_nativeUpdate(JNIEnv *env, jobject thiz) {
	game_frame();
}

// --- Screen size ---

JNIEXPORT jint JNICALL
Java_com_rogerboesch_chess_ChessEngine_nativeGetScreenWidth(JNIEnv *env, jobject thiz) {
	return chess_get_screen_width();
}

JNIEXPORT jint JNICALL
Java_com_rogerboesch_chess_ChessEngine_nativeGetScreenHeight(JNIEnv *env, jobject thiz) {
	return chess_get_screen_height();
}

// --- Line buffer: [count, x0,y0,x1,y1,color, ...] ---

JNIEXPORT jintArray JNICALL
Java_com_rogerboesch_chess_ChessEngine_nativeGetLines(JNIEnv *env, jobject thiz) {
	int count = chess_get_line_count();
	const line2d_t *lines = chess_get_line_buffer();

	int total = 1 + count * 5;
	jintArray result = (*env)->NewIntArray(env, total);
	if (!result) return NULL;

	jint *buf = (*env)->GetIntArrayElements(env, result, NULL);
	buf[0] = count;

	for (int i = 0; i < count; i++) {
		int offset = 1 + i * 5;
		buf[offset + 0] = lines[i].x0;
		buf[offset + 1] = lines[i].y0;
		buf[offset + 2] = lines[i].x1;
		buf[offset + 3] = lines[i].y1;
		buf[offset + 4] = lines[i].color;
	}

	(*env)->ReleaseIntArrayElements(env, result, buf, 0);
	return result;
}

// --- Text buffer: returns array of strings "x,y,size,color,text" ---

JNIEXPORT jobjectArray JNICALL
Java_com_rogerboesch_chess_ChessEngine_nativeGetTexts(JNIEnv *env, jobject thiz) {
	int count = chess_get_text_count();
	const text_entry_t *texts = chess_get_text_buffer();

	jclass stringClass = (*env)->FindClass(env, "java/lang/String");
	jobjectArray result = (*env)->NewObjectArray(env, count, stringClass, NULL);
	if (!result) return NULL;

	char buf[256];
	for (int i = 0; i < count; i++) {
		snprintf(buf, sizeof(buf), "%d,%d,%d,%d,%s",
			texts[i].x, texts[i].y, texts[i].size, texts[i].color, texts[i].text);
		jstring str = (*env)->NewStringUTF(env, buf);
		(*env)->SetObjectArrayElement(env, result, i, str);
		(*env)->DeleteLocalRef(env, str);
	}

	return result;
}

// --- Input: code 1-8 matching platform_set_control_state ---

JNIEXPORT void JNICALL
Java_com_rogerboesch_chess_ChessEngine_nativeInputSet(JNIEnv *env, jobject thiz, jint code, jboolean pressed) {
	platform_set_control_state((int)code, pressed ? 1 : 0);
}
