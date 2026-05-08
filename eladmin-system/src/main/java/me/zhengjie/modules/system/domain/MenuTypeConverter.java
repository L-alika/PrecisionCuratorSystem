package me.zhengjie.modules.system.domain;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter
public class MenuTypeConverter implements AttributeConverter<Integer, String> {

    @Override
    public String convertToDatabaseColumn(Integer attribute) {
        if (attribute == null) {
            return null;
        }
        switch (attribute) {
            case 0:
                return "M";
            case 1:
                return "C";
            case 2:
                return "F";
            default:
                return attribute.toString();
        }
    }

    @Override
    public Integer convertToEntityAttribute(String dbData) {
        if ("M".equals(dbData)) {
            return 0;
        }
        if ("C".equals(dbData)) {
            return 1;
        }
        if ("F".equals(dbData)) {
            return 2;
        }
        return null;
    }
}
