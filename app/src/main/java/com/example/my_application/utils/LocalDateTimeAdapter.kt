package com.example.my_application.utils

import com.google.gson.*
import java.lang.reflect.Type
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

class LocalDateTimeAdapter : JsonDeserializer<LocalDateTime>,
    JsonSerializer<LocalDateTime> {

    override fun deserialize(
        json: JsonElement,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): LocalDateTime {
        val dateString = json.asString
        return try {
            // Z vagy +hh:mm végződés: UTC-ből helyi időre váltunk
            OffsetDateTime.parse(dateString)
                .atZoneSameInstant(ZoneId.systemDefault())
                .toLocalDateTime()
        } catch (e: Exception) {
            // időzóna nélküli string: úgy olvassuk, ahogy van
            LocalDateTime.parse(dateString)
        }
    }

    override fun serialize(
        src: LocalDateTime?,
        typeOfSrc: Type?,
        context: JsonSerializationContext?
    ): JsonElement {
        return JsonPrimitive(
            src?.atZone(ZoneId.systemDefault())?.toInstant()?.toString()
        )
    }
}