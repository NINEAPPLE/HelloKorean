package xyz.nineapple.hellokorean.client;

import java.util.HashMap;
import java.util.Map;

public class HangulComposer {
    private static final char[] CHOSEONG_TO_COMPAT = {
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ', 'ㅅ',
        'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    };

    private static final char[] JUNGSEONG_TO_COMPAT = {
        'ㅏ', 'ㅐ', 'ㅑ', 'ㅒ', 'ㅓ', 'ㅔ', 'ㅕ', 'ㅖ', 'ㅗ', 'ㅘ',
        'ㅙ', 'ㅚ', 'ㅛ', 'ㅜ', 'ㅝ', 'ㅞ', 'ㅟ', 'ㅠ', 'ㅡ', 'ㅢ', 'ㅣ'
    };

    private static final Map<Character, ConsonantKey> CONSONANTS = new HashMap<Character, ConsonantKey>();
    private static final Map<Character, Integer> VOWELS = new HashMap<Character, Integer>();

    static {
        registerConsonant('r', 0, 1);
        registerConsonant('R', 1, 2);
        registerConsonant('s', 2, 4);
        registerConsonant('e', 3, 7);
        registerConsonant('E', 4, -1);
        registerConsonant('f', 5, 8);
        registerConsonant('a', 6, 16);
        registerConsonant('q', 7, 17);
        registerConsonant('Q', 8, -1);
        registerConsonant('t', 9, 19);
        registerConsonant('T', 10, 20);
        registerConsonant('d', 11, 21);
        registerConsonant('w', 12, 22);
        registerConsonant('W', 13, -1);
        registerConsonant('c', 14, 23);
        registerConsonant('z', 15, 24);
        registerConsonant('x', 16, 25);
        registerConsonant('v', 17, 26);
        registerConsonant('g', 18, 27);

        VOWELS.put('k', 0);
        VOWELS.put('o', 1);
        VOWELS.put('i', 2);
        VOWELS.put('O', 3);
        VOWELS.put('j', 4);
        VOWELS.put('p', 5);
        VOWELS.put('u', 6);
        VOWELS.put('P', 7);
        VOWELS.put('h', 8);
        VOWELS.put('y', 12);
        VOWELS.put('n', 13);
        VOWELS.put('b', 17);
        VOWELS.put('m', 18);
        VOWELS.put('l', 20);
    }

    private int choseong = -1;
    private int jungseong = -1;
    private int jongseong = 0;

    public Result input(char keyChar) {
        ConsonantKey consonant = CONSONANTS.get(keyChar);
        if (consonant != null) {
            return handleConsonant(consonant);
        }

        Integer vowel = VOWELS.get(keyChar);
        if (vowel != null) {
            return handleVowel(vowel.intValue());
        }

        return Result.notHandled();
    }

    public Result backspace() {
        if (!hasComposition()) {
            return Result.notHandled();
        }

        if (jongseong != 0) {
            int[] split = splitFinalConsonant(jongseong);
            jongseong = split[0];
            return new Result(true, "", previewText());
        }

        if (jungseong != -1) {
            int reverted = splitCompositeVowel(jungseong);
            if (reverted != -1) {
                jungseong = reverted;
                return new Result(true, "", previewText());
            }

            jungseong = -1;
            return new Result(true, "", previewText());
        }

        choseong = -1;
        return new Result(true, "", "");
    }

    public boolean hasComposition() {
        return choseong != -1 || jungseong != -1;
    }

    public void reset() {
        choseong = -1;
        jungseong = -1;
        jongseong = 0;
    }

    private Result handleConsonant(ConsonantKey consonant) {
        String commit = "";

        if (choseong == -1 && jungseong == -1) {
            choseong = consonant.initialIndex;
            return new Result(true, commit, previewText());
        }

        if (choseong != -1 && jungseong == -1) {
            commit = previewText();
            choseong = consonant.initialIndex;
            return new Result(true, commit, previewText());
        }

        if (choseong != -1 && jungseong != -1) {
            if (jongseong == 0) {
                if (consonant.finalIndex > 0) {
                    jongseong = consonant.finalIndex;
                    return new Result(true, commit, previewText());
                }

                commit = composeSyllable(choseong, jungseong, 0);
                choseong = consonant.initialIndex;
                jungseong = -1;
                jongseong = 0;
                return new Result(true, commit, previewText());
            }

            int combinedFinal = combineFinalConsonant(jongseong, consonant.finalIndex);
            if (combinedFinal != -1) {
                jongseong = combinedFinal;
                return new Result(true, commit, previewText());
            }

            commit = composeSyllable(choseong, jungseong, jongseong);
            choseong = consonant.initialIndex;
            jungseong = -1;
            jongseong = 0;
            return new Result(true, commit, previewText());
        }

        choseong = consonant.initialIndex;
        jungseong = -1;
        jongseong = 0;
        return new Result(true, commit, previewText());
    }

    private Result handleVowel(int vowelIndex) {
        String commit = "";

        if (choseong == -1 && jungseong == -1) {
            jungseong = vowelIndex;
            return new Result(true, commit, previewText());
        }

        if (choseong != -1 && jungseong == -1) {
            jungseong = vowelIndex;
            return new Result(true, commit, previewText());
        }

        if (choseong == -1 && jungseong != -1) {
            int merged = combineVowel(jungseong, vowelIndex);
            if (merged != -1) {
                jungseong = merged;
                return new Result(true, commit, previewText());
            }

            commit = previewText();
            choseong = -1;
            jungseong = vowelIndex;
            jongseong = 0;
            return new Result(true, commit, previewText());
        }

        if (jongseong == 0) {
            int merged = combineVowel(jungseong, vowelIndex);
            if (merged != -1) {
                jungseong = merged;
                return new Result(true, commit, previewText());
            }

            commit = composeSyllable(choseong, jungseong, 0);
            choseong = -1;
            jungseong = vowelIndex;
            jongseong = 0;
            return new Result(true, commit, previewText());
        }

        int[] split = splitFinalConsonant(jongseong);
        int leftFinal = split[0];
        int rightFinal = split[1];

        if (rightFinal == 0) {
            commit = composeSyllable(choseong, jungseong, 0);
            choseong = finalToInitial(jongseong);
        } else {
            commit = composeSyllable(choseong, jungseong, leftFinal);
            choseong = finalToInitial(rightFinal);
        }

        jungseong = vowelIndex;
        jongseong = 0;
        return new Result(true, commit, previewText());
    }

    private String previewText() {
        if (choseong == -1 && jungseong == -1) {
            return "";
        }

        if (choseong != -1 && jungseong == -1) {
            return String.valueOf(CHOSEONG_TO_COMPAT[choseong]);
        }

        if (choseong == -1) {
            return String.valueOf(JUNGSEONG_TO_COMPAT[jungseong]);
        }

        return composeSyllable(choseong, jungseong, jongseong);
    }

    private static String composeSyllable(int initial, int medial, int fin) {
        int codePoint = 0xAC00 + ((initial * 21) + medial) * 28 + fin;
        return String.valueOf((char) codePoint);
    }

    private static void registerConsonant(char key, int initialIndex, int finalIndex) {
        CONSONANTS.put(key, new ConsonantKey(initialIndex, finalIndex));
    }

    private static int combineVowel(int first, int second) {
        if (first == 8 && second == 0) {
            return 9;
        }
        if (first == 8 && second == 1) {
            return 10;
        }
        if (first == 8 && second == 20) {
            return 11;
        }
        if (first == 13 && second == 4) {
            return 14;
        }
        if (first == 13 && second == 5) {
            return 15;
        }
        if (first == 13 && second == 20) {
            return 16;
        }
        if (first == 18 && second == 20) {
            return 19;
        }
        return -1;
    }

    private static int splitCompositeVowel(int value) {
        if (value == 9 || value == 10 || value == 11) {
            return 8;
        }
        if (value == 14 || value == 15 || value == 16) {
            return 13;
        }
        if (value == 19) {
            return 18;
        }
        return -1;
    }

    private static int combineFinalConsonant(int first, int second) {
        if (second <= 0) {
            return -1;
        }
        if (first == 1 && second == 19) {
            return 3;
        }
        if (first == 4 && second == 22) {
            return 5;
        }
        if (first == 4 && second == 27) {
            return 6;
        }
        if (first == 8 && second == 1) {
            return 9;
        }
        if (first == 8 && second == 16) {
            return 10;
        }
        if (first == 8 && second == 17) {
            return 11;
        }
        if (first == 8 && second == 19) {
            return 12;
        }
        if (first == 8 && second == 25) {
            return 13;
        }
        if (first == 8 && second == 26) {
            return 14;
        }
        if (first == 8 && second == 27) {
            return 15;
        }
        if (first == 17 && second == 19) {
            return 18;
        }
        return -1;
    }

    private static int[] splitFinalConsonant(int value) {
        if (value == 3) {
            return new int[]{1, 19};
        }
        if (value == 5) {
            return new int[]{4, 22};
        }
        if (value == 6) {
            return new int[]{4, 27};
        }
        if (value == 9) {
            return new int[]{8, 1};
        }
        if (value == 10) {
            return new int[]{8, 16};
        }
        if (value == 11) {
            return new int[]{8, 17};
        }
        if (value == 12) {
            return new int[]{8, 19};
        }
        if (value == 13) {
            return new int[]{8, 25};
        }
        if (value == 14) {
            return new int[]{8, 26};
        }
        if (value == 15) {
            return new int[]{8, 27};
        }
        if (value == 18) {
            return new int[]{17, 19};
        }
        return new int[]{0, value};
    }

    private static int finalToInitial(int finalIndex) {
        switch (finalIndex) {
            case 1:
                return 0;
            case 2:
                return 1;
            case 4:
                return 2;
            case 7:
                return 3;
            case 8:
                return 5;
            case 16:
                return 6;
            case 17:
                return 7;
            case 19:
                return 9;
            case 20:
                return 10;
            case 21:
                return 11;
            case 22:
                return 12;
            case 23:
                return 14;
            case 24:
                return 15;
            case 25:
                return 16;
            case 26:
                return 17;
            case 27:
                return 18;
            default:
                return 11;
        }
    }

    private static final class ConsonantKey {
        private final int initialIndex;
        private final int finalIndex;

        private ConsonantKey(int initialIndex, int finalIndex) {
            this.initialIndex = initialIndex;
            this.finalIndex = finalIndex;
        }
    }

    public static final class Result {
        public final boolean handled;
        public final String commit;
        public final String preview;

        private Result(boolean handled, String commit, String preview) {
            this.handled = handled;
            this.commit = commit;
            this.preview = preview;
        }

        public static Result notHandled() {
            return new Result(false, "", "");
        }
    }
}
