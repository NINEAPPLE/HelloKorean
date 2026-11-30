package xyz.nineapple.hellokorean.client;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;

import java.lang.reflect.Field;

public final class FocusedTextFieldFinder {
    private FocusedTextFieldFinder() {
    }

    public static TextFieldWidget find(Screen screen) {
        Class<?> currentClass = screen.getClass();
        while (currentClass != null && currentClass != Object.class) {
            for (Field field : currentClass.getDeclaredFields()) {
                if (!TextFieldWidget.class.isAssignableFrom(field.getType())) {
                    continue;
                }

                try {
                    field.setAccessible(true);
                    TextFieldWidget textField = (TextFieldWidget) field.get(screen);
                    if (textField != null && textField.isFocused()) {
                        return textField;
                    }
                } catch (IllegalAccessException ignored) {
                }
            }
            currentClass = currentClass.getSuperclass();
        }
        return null;
    }

    public static int getX(TextFieldWidget textField) {
        return readIntField(textField, "x");
    }

    public static int getY(TextFieldWidget textField) {
        return readIntField(textField, "y");
    }

    private static int readIntField(TextFieldWidget textField, String fieldName) {
        Class<?> currentClass = textField.getClass();
        while (currentClass != null && currentClass != Object.class) {
            try {
                Field field = currentClass.getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(textField);
                if (value instanceof Integer) {
                    return ((Integer) value).intValue();
                }
            } catch (NoSuchFieldException ignored) {
                currentClass = currentClass.getSuperclass();
                continue;
            } catch (IllegalAccessException ignored) {
            }
            break;
        }
        return 0;
    }
}
