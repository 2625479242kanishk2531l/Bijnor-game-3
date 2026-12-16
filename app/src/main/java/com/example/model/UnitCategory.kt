package com.example.model

enum class UnitCategory(val title: String) {
  LENGTH("Length"),
  WEIGHT("Weight"),
  TEMPERATURE("Temp"),
  SPEED("Speed"),
  VOLUME("Volume"),
  DATA("Data"),
}

data class MeasurementUnit(
  val id: String,
  val name: String,
  val symbol: String,
  val category: UnitCategory,
  val toBaseFactor: Double = 1.0,
)

object UnitCatalog {
  val unitsByCategory: Map<UnitCategory, List<MeasurementUnit>> = mapOf(
    UnitCategory.LENGTH to listOf(
      MeasurementUnit("m", "Meter", "m", UnitCategory.LENGTH, 1.0),
      MeasurementUnit("km", "Kilometer", "km", UnitCategory.LENGTH, 1000.0),
      MeasurementUnit("cm", "Centimeter", "cm", UnitCategory.LENGTH, 0.01),
      MeasurementUnit("mm", "Millimeter", "mm", UnitCategory.LENGTH, 0.001),
      MeasurementUnit("mi", "Mile", "mi", UnitCategory.LENGTH, 1609.344),
      MeasurementUnit("yd", "Yard", "yd", UnitCategory.LENGTH, 0.9144),
      MeasurementUnit("ft", "Foot", "ft", UnitCategory.LENGTH, 0.3048),
      MeasurementUnit("in", "Inch", "in", UnitCategory.LENGTH, 0.0254),
    ),
    UnitCategory.WEIGHT to listOf(
      MeasurementUnit("kg", "Kilogram", "kg", UnitCategory.WEIGHT, 1.0),
      MeasurementUnit("g", "Gram", "g", UnitCategory.WEIGHT, 0.001),
      MeasurementUnit("mg", "Milligram", "mg", UnitCategory.WEIGHT, 0.000001),
      MeasurementUnit("lb", "Pound", "lb", UnitCategory.WEIGHT, 0.45359237),
      MeasurementUnit("oz", "Ounce", "oz", UnitCategory.WEIGHT, 0.0283495231),
      MeasurementUnit("t", "Metric Ton", "t", UnitCategory.WEIGHT, 1000.0),
    ),
    UnitCategory.TEMPERATURE to listOf(
      MeasurementUnit("c", "Celsius", "°C", UnitCategory.TEMPERATURE),
      MeasurementUnit("f", "Fahrenheit", "°F", UnitCategory.TEMPERATURE),
      MeasurementUnit("k", "Kelvin", "K", UnitCategory.TEMPERATURE),
    ),
    UnitCategory.SPEED to listOf(
      MeasurementUnit("mps", "Meters / sec", "m/s", UnitCategory.SPEED, 1.0),
      MeasurementUnit("kmh", "Kilometers / hr", "km/h", UnitCategory.SPEED, 1.0 / 3.6),
      MeasurementUnit("mph", "Miles / hr", "mph", UnitCategory.SPEED, 0.44704),
      MeasurementUnit("kn", "Knot", "kn", UnitCategory.SPEED, 0.514444),
    ),
    UnitCategory.VOLUME to listOf(
      MeasurementUnit("l", "Liter", "L", UnitCategory.VOLUME, 1.0),
      MeasurementUnit("ml", "Milliliter", "mL", UnitCategory.VOLUME, 0.001),
      MeasurementUnit("gal", "US Gallon", "gal", UnitCategory.VOLUME, 3.785411784),
      MeasurementUnit("cup", "US Cup", "cup", UnitCategory.VOLUME, 0.2365882365),
      MeasurementUnit("floz", "Fluid Ounce", "fl oz", UnitCategory.VOLUME, 0.0295735296),
    ),
    UnitCategory.DATA to listOf(
      MeasurementUnit("b", "Byte", "B", UnitCategory.DATA, 1.0),
      MeasurementUnit("kb", "Kilobyte", "KB", UnitCategory.DATA, 1024.0),
      MeasurementUnit("mb", "Megabyte", "MB", UnitCategory.DATA, 1048576.0),
      MeasurementUnit("gb", "Gigabyte", "GB", UnitCategory.DATA, 1073741824.0),
      MeasurementUnit("tb", "Terabyte", "TB", UnitCategory.DATA, 1099511627776.0),
    ),
  )

  fun convert(value: Double, from: MeasurementUnit, to: MeasurementUnit): Double {
    if (from.id == to.id) return value
    if (from.category == UnitCategory.TEMPERATURE) {
      val celsius = when (from.id) {
        "c" -> value
        "f" -> (value - 32.0) * 5.0 / 9.0
        "k" -> value - 273.15
        else -> value
      }
      return when (to.id) {
        "c" -> celsius
        "f" -> celsius * 9.0 / 5.0 + 32.0
        "k" -> celsius + 273.15
        else -> celsius
      }
    }
    val baseValue = value * from.toBaseFactor
    return baseValue / to.toBaseFactor
  }
}
