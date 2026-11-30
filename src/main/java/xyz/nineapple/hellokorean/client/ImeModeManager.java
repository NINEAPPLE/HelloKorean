package xyz.nineapple.hellokorean.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import xyz.nineapple.hellokorean.mixin.ScreenGradientInvoker;

import java.util.Arrays;

import org.lwjgl.input.Keyboard;

public class ImeModeManager {
    private static final String KEY_CATEGORY = "Hello Korean";
    private static final String KEY_TOGGLE = "한/영 전환";

    public static final ImeModeManager INSTANCE = new ImeModeManager();

    private final KeyBinding toggleKey;
    private final HangulComposer composer;

    private boolean initialized;
    private boolean koreanMode = true;
    private boolean previousToggleDown;
    private TextFieldWidget activeField;
    private int compositionStart = -1;
    private int previewLength = 0;

    private ImeModeManager() {
        this.toggleKey = new KeyBinding(KEY_TOGGLE, Keyboard.KEY_RMENU, KEY_CATEGORY);
        this.composer = new HangulComposer();
    }

    public void initialize() {
        if (initialized) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.options == null || client.options.allKeys == null) {
            return;
        }

        GameOptions settings = client.options;
        KeyBinding[] copied = Arrays.copyOf(settings.allKeys, settings.allKeys.length + 1);
        copied[copied.length - 1] = toggleKey;
        settings.allKeys = copied;
        KeyBinding.updateKeysByCode();
        initialized = true;
    }

    public void onClientTick() {
        initialize();
        pollToggleKey();
    }

    public boolean isToggleKey(int keyCode) {
        return keyCode == toggleKey.getCode();
    }

    public boolean onTextFieldKeyPressed(TextFieldWidget field, char typedChar, int keyCode) {
        if (!field.isFocused()) {
            return false;
        }

        syncField(field);

        if (keyCode == toggleKey.getCode()) {
            return true;
        }

        if (keyCode == Keyboard.KEY_BACK) {
            return handleBackspace(field);
        }

        if (keyCode == Keyboard.KEY_SPACE) {
            commitComposition(field);
            insertText(field, " ");
            return true;
        }

        if (!koreanMode) {
            resetComposition();
            return false;
        }

        if (typedChar == 0) {
            return false;
        }

        HangulComposer.Result result = composer.input(typedChar);
        if (!result.handled) {
            return false;
        }

        replacePreview(field, result.commit, result.preview);
        return true;
    }

    public void onGuiDraw(Screen screen) {
        TextFieldWidget focusedField = FocusedTextFieldFinder.find(screen);
        if (focusedField == null) {
            return;
        }

        String modeText = koreanMode ? "한글" : "영어";

        MinecraftClient client = MinecraftClient.getInstance();
        int x = FocusedTextFieldFinder.getX(focusedField);
        int y = FocusedTextFieldFinder.getY(focusedField) - 14;

        int textWidth = client.textRenderer.getStringWidth(modeText);
        int paddingLeft = 5;
        int paddingRight = 2;
        int paddingY = 3;
        int boxLeft = x;
        int boxTop = y;
        int boxRight = boxLeft + textWidth + paddingLeft + paddingRight;
        int boxBottom = boxTop + client.textRenderer.fontHeight + (paddingY * 2);

        int bgColor = 0xC0000000;
        int borderColor = koreanMode ? 0xFFE34D4D : 0xFF49D66D;

        drawGradientRect(screen, boxLeft, boxTop, boxRight, boxBottom, bgColor, bgColor);
        drawGradientRect(screen, boxLeft, boxTop, boxRight, boxTop + 1, borderColor, borderColor);
        drawGradientRect(screen, boxLeft, boxBottom - 1, boxRight, boxBottom, borderColor, borderColor);
        drawGradientRect(screen, boxLeft, boxTop, boxLeft + 1, boxBottom, borderColor, borderColor);
        drawGradientRect(screen, boxRight - 1, boxTop, boxRight, boxBottom, borderColor, borderColor);

        client.textRenderer.draw(modeText, boxLeft + paddingLeft, boxTop + paddingY, 0xFFFFFF);
    }

    private void pollToggleKey() {
        boolean toggleDown = Keyboard.isKeyDown(toggleKey.getCode());
        if (toggleDown && !previousToggleDown) {
            koreanMode = !koreanMode;
            resetComposition();
        }
        previousToggleDown = toggleDown;
    }

    private void drawGradientRect(Screen screen, int left, int top, int right, int bottom, int startColor, int endColor) {
        ((ScreenGradientInvoker) screen).helloKorean$fillGradient(left, top, right, bottom, startColor, endColor);
    }

    private boolean handleBackspace(TextFieldWidget field) {
        if (!composer.hasComposition()) {
            return false;
        }

        if (!isCursorOnComposition(field)) {
            resetComposition();
            return false;
        }

        HangulComposer.Result result = composer.backspace();
        if (!result.handled) {
            return false;
        }

        replacePreview(field, "", result.preview);
        return true;
    }

    private void commitComposition(TextFieldWidget field) {
        if (!composer.hasComposition()) {
            return;
        }

        String fullText = field.getText();
        int start = compositionStart >= 0 ? compositionStart : field.getCursor();
        int end = start + previewLength;

        if (start < 0) {
            start = 0;
        }
        if (start > fullText.length()) {
            start = fullText.length();
        }
        if (end < start) {
            end = start;
        }
        if (end > fullText.length()) {
            end = fullText.length();
        }

        String preview = previewTextFromField(field, start, end);
        field.setText(fullText.substring(0, start) + preview + fullText.substring(end));

        int committedCursor = start + preview.length();
        compositionStart = committedCursor;
        previewLength = 0;
        setCursorAndSelection(field, committedCursor);
    }

    private String previewTextFromField(TextFieldWidget field, int start, int end) {
        String text = field.getText();
        if (start < text.length() && end <= text.length()) {
            return text.substring(start, end);
        }
        return "";
    }

    private void insertText(TextFieldWidget field, String text) {
        int cursor = field.getCursor();
        String fullText = field.getText();

        if (cursor < 0) {
            cursor = 0;
        }
        if (cursor > fullText.length()) {
            cursor = fullText.length();
        }

        field.setText(fullText.substring(0, cursor) + text + fullText.substring(cursor));
        int newCursor = cursor + text.length();
        setCursorAndSelection(field, newCursor);
        compositionStart = newCursor;
        previewLength = 0;
        composer.reset();
    }

    private void replacePreview(TextFieldWidget field, String commitText, String previewText) {
        int cursor = field.getCursor();
        int start = compositionStart >= 0 ? compositionStart : cursor;

        String fullText = field.getText();

        int replaceEnd = start + previewLength;
        if (start < 0) {
            start = 0;
        }
        if (start > fullText.length()) {
            start = fullText.length();
        }
        if (replaceEnd < start) {
            replaceEnd = start;
        }
        if (replaceEnd > fullText.length()) {
            replaceEnd = fullText.length();
        }

        String before = fullText.substring(0, start);
        String after = fullText.substring(replaceEnd);
        String replacement = commitText + previewText;

        field.setText(before + replacement + after);

        int replacementEnd = start + replacement.length();

        if (previewText.isEmpty()) {
            compositionStart = replacementEnd;
            previewLength = 0;
        } else {
            compositionStart = start + commitText.length();
            previewLength = previewText.length();
        }

        setCursorAndSelection(field, replacementEnd);
    }

    private void setCursorAndSelection(TextFieldWidget field, int cursor) {
        field.setCursor(cursor);
        field.setSelectionEnd(cursor);
    }

    private boolean isCursorOnComposition(TextFieldWidget field) {
        if (compositionStart < 0) {
            return false;
        }
        return field.getCursor() == compositionStart + previewLength;
    }

    private void syncField(TextFieldWidget field) {
        if (activeField == field) {
            return;
        }
        activeField = field;
        resetComposition();
    }

    private void resetComposition() {
        composer.reset();
        compositionStart = -1;
        previewLength = 0;
    }
}
