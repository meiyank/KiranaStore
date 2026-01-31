package com.example.kiranastore.screens

import android.content.Context
import android.os.Build
import com.example.kiranastore.R
import com.example.kiranastore.data.CartItem

class BillingService(private val context: Context) {
    fun generateAndPrintBill(cartItems: List<CartItem>, total: Int){
        val pdfDocument = android.graphics.pdf.PdfDocument()

    // Setup Paints
    val paint = android.graphics.Paint()
    val titlePaint = android.graphics.Paint().apply {
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        textSize = 22f
    }

    val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = pdfDocument.startPage(pageInfo)
    val canvas = page.canvas

    // --- DRAW LOGO ---
    val drawable = context.resources.getDrawable(android.R.drawable.ic_menu_compass, null)
    val bitmap = android.graphics.Bitmap.createBitmap(80, 80, android.graphics.Bitmap.Config.ARGB_8888)
    val logoCanvas = android.graphics.Canvas(bitmap)
    drawable.setBounds(0, 0, logoCanvas.width, logoCanvas.height)
    drawable.draw(logoCanvas)

    // Position logo at top left
    canvas.drawBitmap(bitmap, 50f, 30f, paint)

    // --- DRAW HEADER ---
    canvas.drawText("KIRANA STORE OFFICIAL", 150f, 60f, titlePaint)
    paint.textSize = 12f
    canvas.drawText("123, Market Road, Bengaluru", 150f, 80f, paint)
    canvas.drawText("GSTIN: 29AAAAA0000A1Z5", 150f, 100f, paint)

    // Horizontal Line
    canvas.drawLine(50f, 130f, 550f, 130f, paint)

    // --- DRAW ITEMS ---
    var yPosition = 160f
    canvas.drawText("Description", 50f, yPosition, titlePaint.apply { textSize = 14f })
    canvas.drawText("Qty", 350f, yPosition, titlePaint)
    canvas.drawText("Total", 480f, yPosition, titlePaint)

    yPosition += 30f
    cartItems.forEach { item ->
        canvas.drawText("${item.productName} (${item.weight})", 50f, yPosition, paint.apply { textSize = 12f })
        canvas.drawText(item.quantity.toString(), 350f, yPosition, paint)
        canvas.drawText("₹${item.price * item.quantity}", 480f, yPosition, paint)
        yPosition += 25f

        // Basic page overflow check
        if (yPosition > 750f) return@forEach
    }

    // --- DRAW TOTAL ---
    canvas.drawLine(50f, yPosition + 10f, 550f, yPosition + 10f, paint)
    canvas.drawText("Grand Total:", 350f, yPosition + 50f, titlePaint.apply { textSize = 18f })
    canvas.drawText("₹$total", 480f, yPosition + 50f, titlePaint)

    pdfDocument.finishPage(page)
    printPdf(pdfDocument)
}

    private fun printPdf(pdfDocument: android.graphics.pdf.PdfDocument) {
        val printManager =
            context.getSystemService(Context.PRINT_SERVICE) as android.print.PrintManager
        val jobName = "Kirana_Store_Bill_${System.currentTimeMillis()}"

        // Save PDF to a temporary file for the PrintManager
        val file = java.io.File(context.cacheDir, "bill.pdf")
        pdfDocument.writeTo(java.io.FileOutputStream(file))
        pdfDocument.close()

        // Trigger Android Print UI
        printManager.print(jobName, object : android.print.PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: android.print.PrintAttributes?,
                newAttributes: android.print.PrintAttributes?,
                cancellationSignal: android.os.CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: android.os.Bundle?
            ) {
                callback?.onLayoutFinished(
                    android.print.PrintDocumentInfo.Builder(jobName)
                        .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .build(),
                    true
                )
            }

            override fun onWrite(
                pages: Array<out android.print.PageRange>?,
                destination: android.os.ParcelFileDescriptor?,
                cancellationSignal: android.os.CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                java.io.FileInputStream(file).use { input ->
                    java.io.FileOutputStream(destination?.fileDescriptor).use { output ->
                        input.copyTo(output)
                    }
                }
                callback?.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
            }
        }, null)
    }
}