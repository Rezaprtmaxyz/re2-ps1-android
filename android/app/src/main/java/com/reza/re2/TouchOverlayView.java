package com.reza.re2;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.HashMap;
import java.util.Map;

public class TouchOverlayView extends View {

    public static final int BTN_CROSS = 0;
    public static final int BTN_SQUARE = 1;
    public static final int BTN_TRIANGLE = 2;
    public static final int BTN_CIRCLE = 3;
    public static final int BTN_L1 = 4;
    public static final int BTN_R1 = 5;
    public static final int BTN_SELECT = 6;
    public static final int BTN_START = 7;

    private static native void nativeSendButton(int buttonId, boolean pressed);
    private static native void nativeSendAnalog(float x, float y);

    private static class TouchButton {
        int id;
        String label;
        float relX, relY, relRadius;
        boolean isMenuIcon;
        boolean pressed;
        int pointerId = -1;

        TouchButton(int id, String label, float relX, float relY, float relRadius, boolean isMenuIcon) {
            this.id = id;
            this.label = label;
            this.relX = relX;
            this.relY = relY;
            this.relRadius = relRadius;
            this.isMenuIcon = isMenuIcon;
        }
    }

    private final TouchButton[] buttons = new TouchButton[] {
        new TouchButton(BTN_CROSS,    "TEMBAK", 0.90f, 0.77f, 0.105f, false),
        new TouchButton(BTN_SQUARE,   "LARI",   0.92f, 0.44f, 0.075f, false),
        new TouchButton(BTN_R1,       "BIDIK",  0.77f, 0.85f, 0.078f, false),
        new TouchButton(BTN_TRIANGLE, "TAS",    0.83f, 0.56f, 0.068f, false),
        new TouchButton(BTN_L1,       "TARGET", 0.75f, 0.37f, 0.062f, false),
        new TouchButton(BTN_SELECT,   "PETA",   0.69f, 0.68f, 0.060f, false),
        new TouchButton(BTN_START,    "",       0.50f, 0.91f, 0.048f, true)
    };

    private final Map<Integer, TouchButton> activePointers = new HashMap<>();
    private int analogPointerId = -1;
    private float analogX = 0f, analogY = 0f;

    private float analogCenterRelX = 0.15f;
    private float analogCenterRelY = 0.72f;
    private float analogOuterRelRadius = 0.145f;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPressedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringOuterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringInnerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint analogKnobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public TouchOverlayView(Context context) {
        super(context);
        init();
    }

    public TouchOverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        fillPaint.setColor(Color.argb(145, 58, 22, 16));
        fillPaint.setStyle(Paint.Style.FILL);

        fillPressedPaint.setColor(Color.argb(200, 120, 48, 24));
        fillPressedPaint.setStyle(Paint.Style.FILL);

        ringOuterPaint.setColor(Color.argb(235, 242, 214, 150));
        ringOuterPaint.setStyle(Paint.Style.STROKE);

        ringInnerPaint.setColor(Color.argb(170, 242, 214, 150));
        ringInnerPaint.setStyle(Paint.Style.STROKE);

        analogKnobPaint.setColor(Color.argb(225, 242, 214, 150));
        analogKnobPaint.setStyle(Paint.Style.FILL);

        textPaint.setColor(Color.argb(245, 255, 245, 220));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        iconPaint.setColor(Color.argb(245, 255, 245, 220));
        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        int minDim = Math.min(w, h);

        float acx = analogCenterRelX * w;
        float acy = analogCenterRelY * h;
        float ar = analogOuterRelRadius * minDim;

        ringOuterPaint.setStrokeWidth(Math.max(3f, minDim * 0.0055f));
        ringInnerPaint.setStrokeWidth(Math.max(1.5f, minDim * 0.0025f));

        fillPaint.setAlpha(95);
        canvas.drawCircle(acx, acy, ar, fillPaint);
        canvas.drawCircle(acx, acy, ar, ringOuterPaint);
        fillPaint.setAlpha(145);

        float knobX = acx + analogX * (ar * 0.52f);
        float knobY = acy + analogY * (ar * 0.52f);
        canvas.drawCircle(knobX, knobY, ar * 0.30f, analogKnobPaint);

        for (TouchButton b : buttons) {
            float bx = b.relX * w;
            float by = b.relY * h;
            float br = b.relRadius * minDim;

            canvas.drawCircle(bx, by, br, b.pressed ? fillPressedPaint : fillPaint);
            canvas.drawCircle(bx, by, br, ringOuterPaint);
            canvas.drawCircle(bx, by, br * 0.87f, ringInnerPaint);

            if (b.isMenuIcon) {
                float lineW = br * 0.72f;
                float gap = br * 0.28f;
                iconPaint.setStrokeWidth(Math.max(3f, br * 0.14f));
                canvas.drawLine(bx - lineW / 2f, by - gap, bx + lineW / 2f, by - gap, iconPaint);
                canvas.drawLine(bx - lineW / 2f, by,       bx + lineW / 2f, by,       iconPaint);
                canvas.drawLine(bx - lineW / 2f, by + gap, bx + lineW / 2f, by + gap, iconPaint);
            } else {
                float ts = br * 0.30f;
                textPaint.setTextSize(ts);
                canvas.drawText(b.label, bx, by + br * 0.42f, textPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        int idx = event.getActionIndex();
        int pointerId = event.getPointerId(idx);
        int w = getWidth();
        int h = getHeight();
        int minDim = Math.min(w, h);

        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            float x = event.getX(idx);
            float y = event.getY(idx);

            TouchButton hit = findButton(x, y, w, h, minDim);
            if (hit != null) {
                hit.pressed = true;
                hit.pointerId = pointerId;
                activePointers.put(pointerId, hit);
                safeSendButton(hit.id, true);
                invalidate();
                return true;
            }

            float acx = analogCenterRelX * w;
            float acy = analogCenterRelY * h;
            float ar = analogOuterRelRadius * minDim;
            if (analogPointerId == -1 && dist(x, y, acx, acy) <= ar * 1.45f) {
                analogPointerId = pointerId;
                updateAnalog(x, y, acx, acy, ar);
                invalidate();
                return true;
            }
        } else if (action == MotionEvent.ACTION_MOVE) {
            boolean changed = false;
            if (analogPointerId != -1) {
                int aIdx = event.findPointerIndex(analogPointerId);
                if (aIdx >= 0) {
                    float acx = analogCenterRelX * w;
                    float acy = analogCenterRelY * h;
                    float ar = analogOuterRelRadius * minDim;
                    updateAnalog(event.getX(aIdx), event.getY(aIdx), acx, acy, ar);
                    changed = true;
                }
            }
            if (changed) invalidate();
            return true;
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP || action == MotionEvent.ACTION_CANCEL) {
            TouchButton b = activePointers.remove(pointerId);
            if (b != null) {
                b.pressed = false;
                b.pointerId = -1;
                safeSendButton(b.id, false);
                invalidate();
            }
            if (pointerId == analogPointerId) {
                analogPointerId = -1;
                analogX = 0f;
                analogY = 0f;
                safeSendAnalog(0f, 0f);
                invalidate();
            }
            return true;
        }
        return true;
    }

    private TouchButton findButton(float x, float y, int w, int h, int minDim) {
        for (TouchButton b : buttons) {
            float bx = b.relX * w;
            float by = b.relY * h;
            float br = b.relRadius * minDim;
            if (dist(x, y, bx, by) <= br * 1.15f) {
                return b;
            }
        }
        return null;
    }

    private void updateAnalog(float x, float y, float acx, float acy, float ar) {
        float dx = (x - acx) / ar;
        float dy = (y - acy) / ar;
        float mag = (float) Math.sqrt(dx * dx + dy * dy);
        if (mag > 1f) {
            dx /= mag;
            dy /= mag;
        }
        analogX = dx;
        analogY = dy;
        safeSendAnalog(analogX, analogY);
    }

    private float dist(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2;
        float dy = y1 - y2;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    private void safeSendButton(int id, boolean pressed) {
        try {
            nativeSendButton(id, pressed);
        } catch (UnsatisfiedLinkError ignored) {}
    }

    private void safeSendAnalog(float x, float y) {
        try {
            nativeSendAnalog(x, y);
        } catch (UnsatisfiedLinkError ignored) {}
    }
}
