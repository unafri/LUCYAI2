package com.example.lucyai.util

import android.content.Context
import java.io.File

object WordExporter {

    fun exportToWordFile(context: Context, documentTitle: String, textContent: String): File {
        val fileName = "${documentTitle.replace(" ", "_")}_${System.currentTimeMillis()}.doc"
        val file = File(context.getExternalFilesDir(null), fileName)

        val htmlBody = textContent
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .split("\n\n")
            .joinToString("\n") { paragraph ->
                val trimmed = paragraph.trim()
                when {
                    trimmed.startsWith("===") -> "<h2 style='text-align: center; margin-top: 18pt; margin-bottom: 12pt;'>${trimmed.replace("=", "").trim()}</h2>"
                    trimmed.startsWith("FORMAT:") || trimmed.startsWith("THIS IS YOUR TITLE") || trimmed.startsWith("IEEE TRANSACTIONS") || trimmed.startsWith("ANALISIS") -> "<h1 style='text-align: center; margin-bottom: 14pt;'>$trimmed</h1>"
                    trimmed.length < 60 && trimmed == trimmed.uppercase() -> "<h3 style='margin-top: 14pt; margin-bottom: 6pt;'>$trimmed</h3>"
                    else -> "<p style='text-align: justify; margin-bottom: 10pt; line-height: 1.5;'>${trimmed.replace("\n", "<br/>")}</p>"
                }
            }

        val wordDocumentHtml = """
            <html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:w='urn:schemas-microsoft-com:office:word' xmlns='http://www.w3.org/TR/REC-html40'>
            <head>
            <meta charset='utf-8'>
            <title>$documentTitle</title>
            <!--[if gte mso 9]>
            <xml>
            <w:WordDocument>
            <w:View>Print</w:View>
            <w:Zoom>100</w:Zoom>
            <w:DoNotOptimizeForBrowser/>
            </w:WordDocument>
            </xml>
            <![endif]-->
            <style>
            @page {
                size: 8.5in 11.0in;
                margin: 1.0in 1.0in 1.0in 1.0in;
            }
            body {
                font-family: 'Times New Roman', serif;
                font-size: 12pt;
                line-height: 1.5;
                color: #000000;
            }
            h1 {
                font-size: 16pt;
                font-weight: bold;
                text-align: center;
                margin-bottom: 12pt;
            }
            h2 {
                font-size: 14pt;
                font-weight: bold;
                margin-top: 16pt;
                margin-bottom: 8pt;
            }
            h3 {
                font-size: 12pt;
                font-weight: bold;
                margin-top: 12pt;
                margin-bottom: 6pt;
            }
            p {
                font-size: 12pt;
                text-align: justify;
                margin-bottom: 10pt;
            }
            </style>
            </head>
            <body>
            $htmlBody
            </body>
            </html>
        """.trimIndent()

        file.writeText(wordDocumentHtml, Charsets.UTF_8)
        return file
    }
}
