package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

import java.lang.reflect.Field;

@UtilityClass
public class ReflectionUtil {

    public Object getField(Object instance, String fieldName) {
        try {
            return instance.getClass().getField(fieldName).get(instance);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public Object getDeclaredField(Object instance, String fieldName) {
        Field field;

        try {
            field = instance.getClass().getDeclaredField(fieldName);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }

        field.setAccessible(true);

        try {
            return field.get(instance);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public void setField(Object instance, String fieldName, Object value) {
        Field field;

        try {
            field = instance.getClass().getField(fieldName);
        } catch (Exception ex) {
            ex.printStackTrace();
            return;
        }

        field.setAccessible(true);

        try {
            field.set(instance, value);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void setDeclaredField(Object instance, String fieldName, Object value) {
        Field field;

        try {
            field = instance.getClass().getDeclaredField(fieldName);
        } catch (Exception ex) {
            ex.printStackTrace();
            return;
        }

        field.setAccessible(true);

        try {
            field.set(instance, value);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

}
