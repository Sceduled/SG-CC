package com.simats.sentinal_guardian2.ui.monitoring

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class PoseOverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    
    private var boundingBox: RectF? = null
    private var isFallDetected: Boolean = false
    private var imageWidth: Int = 1
    private var imageHeight: Int = 1
    
    private val paint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 8f
    }
    
    private val textPaint = Paint().apply {
        textSize = 60f
        style = Paint.Style.FILL
    }

    fun updateBoundingBox(box: RectF?, isFall: Boolean, imgWidth: Int, imgHeight: Int) {
        boundingBox = box
        isFallDetected = isFall
        // Depending on rotation, image width and height might be swapped compared to the view.
        imageWidth = imgWidth
        imageHeight = imgHeight
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val box = boundingBox ?: return
        
        // Calculate scaling factors assuming the PreviewView uses FILL_CENTER scale type
        val scaleX = width.toFloat() / imageWidth.toFloat()
        val scaleY = height.toFloat() / imageHeight.toFloat()
        
        val scale = Math.max(scaleX, scaleY)
        
        val offsetX = (width - imageWidth * scale) / 2f
        val offsetY = (height - imageHeight * scale) / 2f

        val left = box.left * scale + offsetX
        val top = box.top * scale + offsetY
        val right = box.right * scale + offsetX
        val bottom = box.bottom * scale + offsetY
        
        if (isFallDetected) {
            paint.color = Color.RED
            textPaint.color = Color.RED
            canvas.drawRect(left, top, right, bottom, paint)
            canvas.drawText("Fall Detected!", left, top - 20f, textPaint)
        } else {
            paint.color = Color.GREEN
            textPaint.color = Color.GREEN
            canvas.drawRect(left, top, right, bottom, paint)
            canvas.drawText("Monitoring", left, top - 20f, textPaint)
        }
    }
}
