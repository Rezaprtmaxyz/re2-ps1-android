#include <jni.h>
#include <android/log.h>

#define LOG_TAG "RE2Native"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

static volatile int g_buttons = 0;
static volatile float g_analog_x = 0.0f;
static volatile float g_analog_y = 0.0f;

extern "C" JNIEXPORT void JNICALL
Java_com_reza_re2_TouchOverlayView_nativeSendButton(JNIEnv *env, jclass clazz, jint buttonId, jboolean pressed) {
    if (pressed) {
        g_buttons |= (1 << buttonId);
    } else {
        g_buttons &= ~(1 << buttonId);
    }
    LOGI("Button %d -> %d (mask=%d)", buttonId, pressed ? 1 : 0, g_buttons);
}

extern "C" JNIEXPORT void JNICALL
Java_com_reza_re2_TouchOverlayView_nativeSendAnalog(JNIEnv *env, jclass clazz, jfloat x, jfloat y) {
    g_analog_x = x;
    g_analog_y = y;
}
