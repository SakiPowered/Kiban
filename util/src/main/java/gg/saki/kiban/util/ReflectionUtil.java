package gg.saki.kiban.util;

import java.util.logging.Logger;
import java.util.logging.Level;
import lombok.experimental.UtilityClass;

import java.lang.reflect.Field;

/**
 * @author ROH0N
 */
@UtilityClass
public class ReflectionUtil {

    private final Logger LOGGER = Logger.getLogger("Kiban");


    public Object getField(Object instance, String fieldName) {
        try {
            return instance.getClass().getField(fieldName).get(instance);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to read field " + fieldName, e);
            return null;
        }
    }

    public Object getDeclaredField(Object instance, String fieldName) {
        Field field;

        try {
            field = instance.getClass().getDeclaredField(fieldName);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to read field " + fieldName, e);
            return null;
        }

        field.setAccessible(true);

        try {
            return field.get(instance);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to read field " + fieldName, e);
            return null;
        }
    }

    public void setField(Object instance, String fieldName, Object value) {
        Field field;

        try {
            field = instance.getClass().getField(fieldName);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to set field " + fieldName, e);
            return;
        }

        field.setAccessible(true);

        try {
            field.set(instance, value);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to set field " + fieldName, e);
        }
    }

    public void setDeclaredField(Object instance, String fieldName, Object value) {
        Field field;

        try {
            field = instance.getClass().getDeclaredField(fieldName);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to set field " + fieldName, e);
            return;
        }

        field.setAccessible(true);

        try {
            field.set(instance, value);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to set field " + fieldName, e);
        }
    }

}
