final class ProfileTextValidation {
    static boolean isProblematicUnicode(int codePoint) {
        int type = Character.getType(codePoint);

        return type == Character.CONTROL
            || type == Character.FORMAT
            || type == Character.PRIVATE_USE
            || type == Character.SURROGATE
            || type == Character.UNASSIGNED
            || type == Character.LINE_SEPARATOR
            || type == Character.PARAGRAPH_SEPARATOR;
    }
}
