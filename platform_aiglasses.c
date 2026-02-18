#include "platform.h"
#include <stdio.h>
#include <string.h>
#include <time.h>
#include <stdatomic.h>

// --- Double-buffered line storage ---

typedef struct {
	int x0, y0, x1, y1;
	int color;
} line2d_t;

#define MAX_LINES 4096

static line2d_t line_buffers[2][MAX_LINES];
static int line_counts[2] = {0, 0};

// --- Double-buffered text storage ---

typedef struct {
	int x, y, size, color;
	char text[64];
} text_entry_t;

#define MAX_TEXTS 32

static text_entry_t text_buffers[2][MAX_TEXTS];
static int text_counts[2] = {0, 0};

static atomic_int write_index = 0;

// --- Input state (set from JNI, read by game) ---

static int joy_x = 0;
static int joy_y = 0;
static int button_state = 0;

// --- Screen ---

static int screen_width = 0;
static int screen_height = 0;

// --- Platform implementation ---

void platform_init(char* name, int width, int height, int hz) {
	screen_width = width;
	screen_height = height;
	printf("chess> platform_init: %s (%dx%d @ %dhz)\n", name, width, height, hz);
}

void platform_frame(void) {
	// Swap buffers: completed write buffer becomes read buffer
	int wi = atomic_load(&write_index);
	atomic_store(&write_index, 1 - wi);

	// Clear the new write buffer
	int new_wi = 1 - wi;
	line_counts[new_wi] = 0;
	text_counts[new_wi] = 0;
}

// --- Input ---

boolean platform_input_is_left(void) {
	return joy_x < -50;
}

boolean platform_input_is_right(void) {
	return joy_x > 50;
}

boolean platform_input_is_up(void) {
	return joy_y > 50;
}

boolean platform_input_is_down(void) {
	return joy_y < -50;
}

boolean platform_button_is_pressed(int number) {
	switch (number) {
		case 1: return (button_state & 0x01) != 0;
		case 2: return (button_state & 0x02) != 0;
		case 3: return (button_state & 0x04) != 0;
		case 4: return (button_state & 0x08) != 0;
		default: return false;
	}
}

boolean platform_get_control_state(int code) {
	switch (code) {
		case 1: return platform_button_is_pressed(1);
		case 2: return platform_button_is_pressed(2);
		case 3: return platform_button_is_pressed(3);
		case 4: return platform_button_is_pressed(4);
		case 5: return platform_input_is_left();
		case 6: return platform_input_is_right();
		case 7: return platform_input_is_up();
		case 8: return platform_input_is_down();
		default: return false;
	}
}

void platform_set_control_state(int code, boolean press) {
	switch (code) {
		case 1:  // Left
			joy_x = press ? -127 : 0;
			break;
		case 2:  // Right
			joy_x = press ? 127 : 0;
			break;
		case 3:  // Down
			joy_y = press ? -127 : 0;
			break;
		case 4:  // Up
			joy_y = press ? 127 : 0;
			break;
		case 5:  // Button 1
			if (press) button_state |= 0x01; else button_state &= ~0x01;
			break;
		case 6:  // Button 2
			if (press) button_state |= 0x02; else button_state &= ~0x02;
			break;
		case 7:  // Button 3
			if (press) button_state |= 0x04; else button_state &= ~0x04;
			break;
		case 8:  // Button 4 (select)
			if (press) button_state |= 0x08; else button_state &= ~0x08;
			break;
	}
}

// --- Drawing ---

void platform_draw_line(int x1, int y1, int x2, int y2, int color) {
	int wi = atomic_load(&write_index);
	int count = line_counts[wi];
	if (count >= MAX_LINES) return;

	line2d_t *line = &line_buffers[wi][count];
	line->x0 = x1;
	line->y0 = screen_height - y1;
	line->x1 = x2;
	line->y1 = screen_height - y2;
	line->color = color;

	line_counts[wi] = count + 1;
}

void platform_draw_lines(int* points, int count, int color) {
	int index = 2;
	int* offset = points;

	if (count < 2) return;
	if (count % 2 != 0) return;

	int x1 = *offset; offset++;
	int y1 = *offset; offset++;

	if (count == 2) {
		platform_draw_line(x1, y1, x1, y1, color);
		return;
	}

	while (index < count) {
		int x2 = *offset + x1; offset++;
		int y2 = *offset + y1; offset++;

		platform_draw_line(x1, y1, x2, y2, color);

		x1 = x2;
		y1 = y2;
		index += 2;
	}
}

void platform_msg(char* msg, int x, int y, int size, int color) {
	int wi = atomic_load(&write_index);
	int count = text_counts[wi];
	if (count >= MAX_TEXTS) return;

	text_entry_t *entry = &text_buffers[wi][count];
	entry->x = x;
	entry->y = screen_height - y;
	entry->size = size;
	entry->color = color;
	strncpy(entry->text, msg, sizeof(entry->text) - 1);
	entry->text[sizeof(entry->text) - 1] = '\0';

	text_counts[wi] = count + 1;
}

void platform_raster_msg(char* msg, int x, int y, int size, int color) {
	platform_msg(msg, x, y, size, color);
}

// --- Remote input (no-op on Android, input comes from JNI) ---

void platform_start_remote_input(void) {}

// --- Timing ---

double platform_get_ms(void) {
	struct timespec ts;
	clock_gettime(CLOCK_MONOTONIC, &ts);
	return (double)ts.tv_sec * 1000.0 + (double)ts.tv_nsec / 1.0e6;
}

const char* platform_bundle_file_path(const char* filename, const char* extension) {
	static char full_path[256];
	snprintf(full_path, sizeof(full_path), "%s.%s", filename, extension);
	return full_path;
}

// --- Buffer access (called from JNI) ---

int chess_get_screen_width(void) { return screen_width; }
int chess_get_screen_height(void) { return screen_height; }

int chess_get_line_count(void) {
	int ri = 1 - atomic_load(&write_index);
	return line_counts[ri];
}

const line2d_t *chess_get_line_buffer(void) {
	int ri = 1 - atomic_load(&write_index);
	return line_buffers[ri];
}

int chess_get_text_count(void) {
	int ri = 1 - atomic_load(&write_index);
	return text_counts[ri];
}

const text_entry_t *chess_get_text_buffer(void) {
	int ri = 1 - atomic_load(&write_index);
	return text_buffers[ri];
}
