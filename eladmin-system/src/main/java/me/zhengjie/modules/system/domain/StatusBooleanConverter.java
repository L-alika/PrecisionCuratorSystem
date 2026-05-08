package me.zhengjie.modules.system.domain;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter
public class StatusBooleanConverter implements AttributeConverter<Boolean, String> {

    @Override
    public String convertToDatabaseColumn(Boolean attribute) {
        return Boolean.FALSE.equals(attribute) ? "1" : "0";
    }

    @Override
    public Boolean convertToEntityAttribute(String dbData) {
        return !"1".equals(dbData);
    }
}
