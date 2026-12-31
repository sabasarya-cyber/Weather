package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CityWeather
import com.example.data.model.KurdistanCity
import com.example.data.model.WeatherFormatter
import com.example.ui.theme.VazirmatnFontFamily
import kotlin.math.hypot

@Composable
fun KurdistanInteractiveAtlasMap(
  cities: List<KurdistanCity>,
  weatherByCity: Map<String, CityWeather>,
  selectedCityId: String,
  useFahrenheit: Boolean,
  onSelectCity: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()
  val bgTop = MaterialTheme.colorScheme.surfaceContainerHigh
  val bgBottom = MaterialTheme.colorScheme.surfaceContainer
  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
  val labelColor = MaterialTheme.colorScheme.onSurface

  // Greater Kurdistan geographical bounding box
  val minLon = 36.0
  val maxLon = 48.0
  val minLat = 33.0
  val maxLat = 39.8

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(310.dp)
      .clip(RoundedCornerShape(24.dp))
      .background(Brush.verticalGradient(listOf(bgTop, bgBottom))),
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(cities) {
          detectTapGestures { tapOffset ->
            val padX = 28.dp.toPx()
            val padY = 26.dp.toPx()
            val usableW = size.width - padX * 2
            val usableH = size.height - padY * 2
            var closest: KurdistanCity? = null
            var minDist = 36.dp.toPx()
            cities.forEach { city ->
              val nx = ((city.longitude - minLon) / (maxLon - minLon)).toFloat()
              val ny = (1.0 - (city.latitude - minLat) / (maxLat - minLat)).toFloat()
              val px = padX + nx * usableW
              val py = padY + ny * usableH
              val d = hypot(tapOffset.x - px, tapOffset.y - py)
              if (d < minDist) {
                minDist = d
                closest = city
              }
            }
            closest?.let { onSelectCity(it.id) }
          }
        },
    ) {
      val padX = 28.dp.toPx()
      val padY = 26.dp.toPx()
      val usableW = size.width - padX * 2
      val usableH = size.height - padY * 2

      // Topographic stylized Zagros curves
      val contourPath = Path().apply {
        moveTo(size.width * 0.1f, size.height * 0.15f)
        cubicTo(
          size.width * 0.4f, size.height * 0.05f,
          size.width * 0.72f, size.height * 0.18f,
          size.width * 0.92f, size.height * 0.48f,
        )
        cubicTo(
          size.width * 0.96f, size.height * 0.78f,
          size.width * 0.75f, size.height * 0.92f,
          size.width * 0.56f, size.height * 0.72f,
        )
        cubicTo(
          size.width * 0.35f, size.height * 0.58f,
          size.width * 0.12f, size.height * 0.68f,
          size.width * 0.05f, size.height * 0.46f,
        )
        close()
      }
      drawPath(
        path = contourPath,
        color = Color(0xFF2B6E52).copy(alpha = 0.08f),
      )
      drawPath(
        path = contourPath,
        color = Color(0xFF2B6E52).copy(alpha = 0.22f),
        style = Stroke(width = 1.5.dp.toPx()),
      )

      // Subtle lat/lon grid
      for (i in 1..4) {
        val x = padX + (usableW * i / 5f)
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
      }
      for (i in 1..3) {
        val y = padY + (usableH * i / 4f)
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
      }

      // Draw major non-selected pins first, then selected city on top
      val ordered = cities.sortedBy { it.id == selectedCityId }
      val keyLabelIds = setOf(
        "erbil", "sulaymaniyah", "duhok", "kirkuk", "halabja",
        "sanandaj", "kermanshah", "mahabad", "urmia", "ilam",
        "amed", "wan", "mardin", "riha", "dersim", "colemerg",
        "qamishlo", "afrin", "kobane",
      )

      ordered.forEach { city ->
        val nx = ((city.longitude - minLon) / (maxLon - minLon)).toFloat()
        val ny = (1.0 - (city.latitude - minLat) / (maxLat - minLat)).toFloat()
        val cx = padX + nx * usableW
        val cy = padY + ny * usableH
        val isSelected = city.id == selectedCityId
        val pinColor = city.region.accentColor

        if (isSelected) {
          drawCircle(
            color = pinColor.copy(alpha = 0.26f),
            radius = 18.dp.toPx(),
            center = Offset(cx, cy),
          )
          drawCircle(
            color = Color.White,
            radius = 9.dp.toPx(),
            center = Offset(cx, cy),
          )
          drawCircle(
            color = pinColor,
            radius = 6.5.dp.toPx(),
            center = Offset(cx, cy),
          )
        } else {
          drawCircle(
            color = pinColor.copy(alpha = 0.20f),
            radius = 8.dp.toPx(),
            center = Offset(cx, cy),
          )
          drawCircle(
            color = pinColor,
            radius = 4.5.dp.toPx(),
            center = Offset(cx, cy),
          )
        }

        if (isSelected || city.id in keyLabelIds) {
          val tempText = weatherByCity[city.id]?.current?.temperatureC?.let {
            " ${WeatherFormatter.formatTemp(it, useFahrenheit)}"
          }.orEmpty()
          val text = if (isSelected) "${city.nameKu}$tempText" else city.nameKu
          val result = textMeasurer.measure(
            text = text,
            style = TextStyle(
              fontFamily = VazirmatnFontFamily,
              fontSize = if (isSelected) 12.sp else 9.5.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = labelColor,
            ),
          )
          val textX = (cx - result.size.width / 2f)
            .coerceIn(4.dp.toPx(), size.width - result.size.width - 4.dp.toPx())
          val textY = if (cy > size.height * 0.82f) {
            cy - result.size.height - 9.dp.toPx()
          } else {
            cy + if (isSelected) 11.dp.toPx() else 6.dp.toPx()
          }
          drawText(
            textLayoutResult = result,
            topLeft = Offset(textX, textY),
          )
        }
      }
    }
  }
}
