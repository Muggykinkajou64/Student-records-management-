package com.student.management;

public enum YearLevel {
    FIRST_YEAR,
    SECOND_YEAR,
    THIRD_YEAR,
    FOURTH_YEAR;

    @Override
    public String toString() {
        switch (this) {
            case FIRST_YEAR: return "1st Year";
            case SECOND_YEAR: return "2nd Year";
            case THIRD_YEAR: return "3rd Year";
            case FOURTH_YEAR: return "4th Year";
            default: return "";
        }
    }

    public static String fromInt(int value) {
        switch (value) {
            case 1: return FIRST_YEAR.toString();
            case 2: return SECOND_YEAR.toString();
            case 3: return THIRD_YEAR.toString();
            case 4: return FOURTH_YEAR.toString();
            default: return "Unknown";
        }
    }
}


