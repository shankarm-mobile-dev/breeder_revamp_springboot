package com.suguna.breeder_revamp.utils;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ResultSetMapper {

    public static <T> T mapResultSetToObject(ResultSet rs, Class<T> outputClass) throws SQLException {
        T obj = null;
        try {
            obj = outputClass.getDeclaredConstructor().newInstance();
            Field[] fields = outputClass.getDeclaredFields();
            Map<String, Integer> columnMap = getColumnMap(rs);

            for (Field field : fields) {
                if (field.isAnnotationPresent(Column.class)) {
                    Column column = field.getAnnotation(Column.class);
                    String columnName = column.name();
                    Class<?> columnType = column.type();

                    Integer colIndex = columnMap.get(columnName.toUpperCase());
                    if (colIndex != null) {
                        Object value = getValueByIndex(rs, colIndex, columnType);
                        if (value != null) {
                            field.setAccessible(true);
                            field.set(obj, value);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    private static Map<String, Integer> getColumnMap(ResultSet rs) {
        Map<String, Integer> map = new HashMap<>();
        try {
            ResultSetMetaData metaData = rs.getMetaData();
            int count = metaData.getColumnCount();
            for (int i = 1; i <= count; i++) {
                map.put(metaData.getColumnLabel(i).toUpperCase(), i);
            }
        } catch (Exception ignored) {
        }
        return map;
    }

    private static Object getValueByIndex(ResultSet rs, int colIndex, Class<?> columnType) throws SQLException {
        try {
            if (columnType == String.class) {
                String value = rs.getString(colIndex);
                return (value == null || value.isEmpty()) ? null : value;
            } else if (columnType == UUID.class) {
                Object value = rs.getObject(colIndex);
                return value == null ? null : String.valueOf(value);
            } else if (columnType == int.class || columnType == Integer.class) {
                return rs.getInt(colIndex);
            } else if (columnType == long.class || columnType == Long.class) {
                return rs.getLong(colIndex);
            } else if (columnType == double.class || columnType == Double.class) {
                return rs.getDouble(colIndex);
            } else if (columnType == float.class || columnType == Float.class) {
                return rs.getFloat(colIndex);
            } else if (columnType == boolean.class || columnType == Boolean.class) {
                return rs.getBoolean(colIndex);
            } else if (columnType == Date.class) {
                return rs.getDate(colIndex);
            } else if (columnType == Timestamp.class) {
                Timestamp ts = rs.getTimestamp(colIndex);
                return ts != null ? ts.toLocalDateTime() : null;
            } else {
                return rs.getObject(colIndex);
            }
        } catch (Exception ex) {
            return null;
        }
    }
}
