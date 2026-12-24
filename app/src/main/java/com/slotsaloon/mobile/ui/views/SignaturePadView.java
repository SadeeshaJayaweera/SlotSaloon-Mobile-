package com.slotsaloon.mobile.ui.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.util.Base64;
import android.view.MotionEvent;
import android.view.View;
import java.io.ByteArrayOutputStream;

public class SignaturePadView extends View {
    private final Paint mPaint = new Paint();
    private final Path mPath = new Path();
    private Bitmap mBitmap;
    private Canvas mCanvas;
    private boolean mHasSignature = false;

    public SignaturePadView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mPaint.setAntiAlias(true);
        mPaint.setColor(Color.WHITE);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeJoin(Paint.Join.ROUND);
        mPaint.setStrokeCap(Paint.Cap.ROUND);
        mPaint.setStrokeWidth(6f);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            mBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            mCanvas = new Canvas(mBitmap);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (mBitmap != null) {
            canvas.drawBitmap(mBitmap, 0, 0, null);
        }
        canvas.drawPath(mPath, mPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Prevent parent NestedScrollView from intercepting signature drawing strokes
        if (getParent() != null) {
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                mPath.moveTo(x, y);
                return true;
            case MotionEvent.ACTION_MOVE:
                mPath.lineTo(x, y);
                mHasSignature = true;
                break;
            case MotionEvent.ACTION_UP:
                if (mCanvas != null) {
                    mCanvas.drawPath(mPath, mPaint);
                }
                mPath.reset();
                break;
        }
        invalidate();
        return true;
    }

    public boolean hasSignature() {
        return mHasSignature;
    }

    public void clear() {
        mPath.reset();
        mHasSignature = false;
        if (mBitmap != null) {
            mBitmap.eraseColor(Color.TRANSPARENT);
        }
        invalidate();
    }

    public String exportSignatureBase64() {
        if (mBitmap == null || !mHasSignature) return "";
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        mBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP);
    }
}
