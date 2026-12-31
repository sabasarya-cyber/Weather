package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.CurrentWeather
import com.example.data.model.DailyForecastPoint
import com.example.data.model.HourlyForecastPoint
import com.example.data.model.WeatherFormatter
import com.example.ui.theme.CoolFrostAccent
import com.example.ui.theme.SunWarmHighlight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun RegionArtworkImage(
  @DrawableRes resId: Int,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(resId)
  } else {
    null
  }
  AsyncImage(
    model = resId,
    contentDescription = contentDescription,
    placeholder = previewPainter,
    error = previewPainter,
    contentScale = ContentScale.Crop,
    modifier = modifier,
  )
}

@Composable
fun HourlyTemperatureCard(
  hourly: List<HourlyForecastPoint>,
  useFahrenheit: Boolean,
  modifier: Modifier = Modifier,
) {
  if (hourly.isEmpty()) return

  val accentColor = MaterialTheme.colorScheme.secondary
  val primaryColor = MaterialTheme.colorScheme.primary
  val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
  val temps = hourly.map { it.temperatureC }
  val minT = (temps.minOrNull() ?: 0.0)
  val maxT = (temps.maxOrNull() ?: 1.0)
  val span = (maxT - minT).coerceAtLeast(2.0)

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(vertical = 18.dp)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "پێشبینیی ٢٤ کاتژمێری داهاتوو",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${WeatherFormatter.formatTemp(minT, useFahrenheit)} / ${WeatherFormatter.formatTemp(maxT, useFahrenheit)}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      val scrollState = rememberScrollState()
      val itemWidth = 60.dp
      val displayPoints = hourly.take(18)

      Column(
        modifier = Modifier
          .horizontalScroll(scrollState)
          .padding(horizontal = 12.dp),
      ) {
        val totalWidth = itemWidth * displayPoints.size

        // Curve Canvas
        Canvas(
          modifier = Modifier
            .width(totalWidth)
            .height(92.dp),
        ) {
          val n = displayPoints.size
          if (n < 2) return@Canvas
          val stepX = size.width / n
          val topPad = 16.dp.toPx()
          val bottomPad = 14.dp.toPx()
          val usableHeight = size.height - topPad - bottomPad

          val points = displayPoints.mapIndexed { idx, pt ->
            val x = stepX * idx + stepX / 2f
            val normalized = ((pt.temperatureC - minT) / span).toFloat().coerceIn(0f, 1f)
            val y = topPad + (1f - normalized) * usableHeight
            Offset(x, y)
          }

          // Subtle horizontal reference line
          drawLine(
            color = gridColor,
            start = Offset(0f, size.height - bottomPad + 4.dp.toPx()),
            end = Offset(size.width, size.height - bottomPad + 4.dp.toPx()),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
          )

          val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
              val p0 = points[i]
              val p1 = points[i + 1]
              val cx = (p0.x + p1.x) / 2f
              cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
          }

          val fillPath = Path().apply {
            addPath(linePath)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
          }

          drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
              colors = listOf(accentColor.copy(alpha = 0.28f), accentColor.copy(alpha = 0.0f)),
            ),
          )

          drawPath(
            path = linePath,
            brush = Brush.horizontalGradient(listOf(accentColor, primaryColor)),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
          )

          points.forEachIndexed { idx, pt ->
            drawCircle(
              color = if (idx == 0) accentColor else primaryColor,
              radius = if (idx == 0) 5.5.dp.toPx() else 3.2.dp.toPx(),
              center = pt,
            )
            if (idx == 0) {
              drawCircle(
                color = Color.White,
                radius = 2.5.dp.toPx(),
                center = pt,
              )
            }
          }
        }

        // Hour rows matching exact column widths
        Row(modifier = Modifier.width(totalWidth)) {
          displayPoints.forEachIndexed { idx, pt ->
            val condition = WeatherFormatter.conditionFor(pt.weatherCode, pt.isDay)
            Column(
              modifier = Modifier.width(itemWidth),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = WeatherFormatter.formatTemp(pt.temperatureC, useFahrenheit),
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Icon(
                imageVector = condition.icon,
                contentDescription = condition.labelKu,
                tint = if (idx == 0) accentColor else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.height(4.dp))
              if (pt.precipitationProbability > 5) {
                Text(
                  text = "${pt.precipitationProbability}%",
                  style = MaterialTheme.typography.labelSmall,
                  color = CoolFrostAccent,
                )
              } else {
                Spacer(modifier = Modifier.height(14.dp))
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = if (idx == 0) "ئێستا" else WeatherFormatter.formatHour(pt.isoTime),
                style = MaterialTheme.typography.labelSmall,
                color = if (idx == 0) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun DailyForecastCard(
  daily: List<DailyForecastPoint>,
  useFahrenheit: Boolean,
  modifier: Modifier = Modifier,
) {
  if (daily.isEmpty()) return

  val globalMin = daily.minOfOrNull { it.minTempC } ?: 0.0
  val globalMax = daily.maxOfOrNull { it.maxTempC } ?: 1.0
  val totalSpan = (globalMax - globalMin).coerceAtLeast(1.0)
  val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Text(
        text = "پێشبینیی ٧ ڕۆژی داهاتوو",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(12.dp))

      daily.forEachIndexed { index, day ->
        val condition = WeatherFormatter.conditionFor(day.weatherCode, true)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = WeatherFormatter.formatDayNameKu(day.isoDate, index),
            style = MaterialTheme.typography.bodyMedium.copy(
              fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(84.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.width(66.dp),
          ) {
            Icon(
              imageVector = condition.icon,
              contentDescription = condition.labelKu,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            if (day.precipitationProbabilityMax > 10) {
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${day.precipitationProbabilityMax}%",
                style = MaterialTheme.typography.labelSmall,
                color = CoolFrostAccent,
              )
            }
          }

          Text(
            text = WeatherFormatter.formatTemp(day.minTempC, useFahrenheit),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(34.dp),
          )

          val startFrac = ((day.minTempC - globalMin) / totalSpan).toFloat().coerceIn(0f, 1f)
          val endFrac = ((day.maxTempC - globalMin) / totalSpan).toFloat().coerceIn(startFrac, 1f)

          Canvas(
            modifier = Modifier
              .weight(1f)
              .height(8.dp)
              .padding(horizontal = 6.dp),
          ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
              color = trackColor,
              size = size,
              cornerRadius = radius,
            )
            val barStart = startFrac * size.width
            val barWidth = ((endFrac - startFrac) * size.width).coerceAtLeast(8.dp.toPx())
            drawRoundRect(
              brush = Brush.horizontalGradient(listOf(CoolFrostAccent, SunWarmHighlight)),
              topLeft = Offset(barStart, 0f),
              size = Size(barWidth.coerceAtMost(size.width - barStart), size.height),
              cornerRadius = radius,
            )
          }

          Text(
            text = WeatherFormatter.formatTemp(day.maxTempC, useFahrenheit),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(34.dp),
          )
        }
        if (index != daily.lastIndex) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
      }
    }
  }
}

@Composable
fun WeatherMetricsGrid(
  current: CurrentWeather,
  useFahrenheit: Boolean,
  useMps: Boolean,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MetricTile(
        icon = Icons.Rounded.Thermostat,
        label = "هەستپێکردن",
        value = WeatherFormatter.formatTempWithUnit(current.feelsLikeC, useFahrenheit),
        subtitle = if (current.feelsLikeC > current.temperatureC + 1) "گەرمتر هەست دەکرێت" else "لەگەڵ پلەی گەرمی گونجاوە",
        modifier = Modifier.weight(1f),
      )
      MetricTile(
        icon = Icons.Rounded.WaterDrop,
        label = "شێی هەوا",
        value = "${current.humidityPercent}%",
        subtitle = when {
          current.humidityPercent < 30 -> "هەوای وشک"
          current.humidityPercent <= 65 -> "مامناوەند و گونجاو"
          else -> "شێی بەرز"
        },
        modifier = Modifier.weight(1f),
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MetricTile(
        icon = Icons.Rounded.Air,
        label = "خێرایی با",
        value = WeatherFormatter.formatWind(current.windSpeedKmh, useMps),
        subtitle = "ئاڕاستە: ${WeatherFormatter.windDirectionKu(current.windDirectionDeg)}",
        modifier = Modifier.weight(1f),
      )
      MetricTile(
        icon = Icons.Rounded.Compress,
        label = "پەستانی هەوا",
        value = "${current.pressureHpa.roundToInt()} hPa",
        subtitle = if (current.pressureHpa >= 1013) "پەستانی سەقامگیر" else "پەستانی نزم",
        modifier = Modifier.weight(1f),
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MetricTile(
        icon = Icons.Rounded.WbSunny,
        label = "تیشکی UV",
        value = String.format(java.util.Locale.US, "%.1f", current.uvIndex),
        subtitle = WeatherFormatter.uvLabelKu(current.uvIndex),
        modifier = Modifier.weight(1f),
      )
      MetricTile(
        icon = Icons.Rounded.CloudQueue,
        label = "ڕێژەی هەور",
        value = "${current.cloudCoverPercent}%",
        subtitle = if (current.precipitationMm > 0.0) "باران: ${current.precipitationMm} ملم" else "بێ باران ئێستا",
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun MetricTile(
  icon: ImageVector,
  label: String,
  value: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun SunArcCard(
  sunriseIso: String,
  sunsetIso: String,
  modifier: Modifier = Modifier,
) {
  if (sunriseIso.isBlank() || sunsetIso.isBlank()) return
  val progress = WeatherFormatter.sunProgress(sunriseIso, sunsetIso)
  val trackColor = MaterialTheme.colorScheme.outlineVariant

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.WbTwilight,
          contentDescription = "خۆرهەڵاتن و خۆرئاوابوون",
          tint = SunWarmHighlight,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "خۆرهەڵاتن و خۆرئاوابوون",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(92.dp),
      ) {
        val marginX = 24.dp.toPx()
        val horizonY = size.height - 14.dp.toPx()
        val radiusX = (size.width - marginX * 2) / 2f
        val radiusY = horizonY - 14.dp.toPx()
        val centerX = size.width / 2f

        // Horizon line
        drawLine(
          color = trackColor,
          start = Offset(marginX - 8.dp.toPx(), horizonY),
          end = Offset(size.width - marginX + 8.dp.toPx(), horizonY),
          strokeWidth = 1.5.dp.toPx(),
        )

        // Full arc dashed
        val arcPath = Path()
        val steps = 40
        for (i in 0..steps) {
          val t = i.toFloat() / steps
          val angle = PI * (1.0 - t)
          val x = centerX + (radiusX * cos(angle)).toFloat()
          val y = horizonY - (radiusY * sin(angle)).toFloat()
          if (i == 0) arcPath.moveTo(x, y) else arcPath.lineTo(x, y)
        }
        drawPath(
          path = arcPath,
          color = trackColor,
          style = Stroke(
            width = 2.5.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
          ),
        )

        // Passed arc solid gold
        val passedSteps = (steps * progress).toInt().coerceAtLeast(1)
        val passedPath = Path()
        for (i in 0..passedSteps) {
          val t = i.toFloat() / steps
          val angle = PI * (1.0 - t)
          val x = centerX + (radiusX * cos(angle)).toFloat()
          val y = horizonY - (radiusY * sin(angle)).toFloat()
          if (i == 0) passedPath.moveTo(x, y) else passedPath.lineTo(x, y)
        }
        drawPath(
          path = passedPath,
          color = SunWarmHighlight,
          style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
        )

        // Sun orb position
        val orbAngle = PI * (1.0 - progress)
        val orbX = centerX + (radiusX * cos(orbAngle)).toFloat()
        val orbY = horizonY - (radiusY * sin(orbAngle)).toFloat()
        drawCircle(
          color = SunWarmHighlight.copy(alpha = 0.25f),
          radius = 14.dp.toPx(),
          center = Offset(orbX, orbY),
        )
        drawCircle(
          color = SunWarmHighlight,
          radius = 7.dp.toPx(),
          center = Offset(orbX, orbY),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(horizontalAlignment = Alignment.Start) {
          Text(
            text = "خۆرهەڵاتن",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = WeatherFormatter.formatSunTime(sunriseIso),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "خۆرئاوابوون",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = WeatherFormatter.formatSunTime(sunsetIso),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}
