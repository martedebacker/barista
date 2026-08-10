package com.example.baristajob.utils;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import static com.example.baristajob.utils.DateTimeFormats.FORMATTER;

public class LocalDateTimeDeserializer extends ValueDeserializer<LocalDateTime> {

    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) {
        String valueAsString = p.getValueAsString();
        if (valueAsString == null || valueAsString.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(valueAsString, FORMATTER);
        } catch (DateTimeParseException e) {
            throw DatabindException.from(ctxt, "Invalid date format: %s".formatted(valueAsString), e);
        }
    }
}
