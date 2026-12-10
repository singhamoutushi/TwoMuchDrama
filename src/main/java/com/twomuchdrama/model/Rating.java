package com.twomuchdrama.model;

public class Rating {
    public static final int MIN = 1;
    public static final int MAX = 10;

    private int id;
    private int userId;
    private int titleId;
    private int value;

    public Rating(int value) {
        setValue(value);
    }

    public Rating(int id, int userId, int titleId, int value) {
        this(value);
        this.id = id;
        this.userId = userId;
        this.titleId = titleId;
    }

    public static boolean isValid(int value) {
        return value >= MIN && value <= MAX;
    }

    public String toStars() {
        StringBuilder sb = new StringBuilder();
        int full = value / 2;
        boolean half = value % 2 == 1;
        sb.append("★".repeat(full));
        if (half) sb.append("½");
        sb.append("☆".repeat(5 - full - (half ? 1 : 0)));
        return sb.toString();
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public int getTitleId() {
        return titleId;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        if (!isValid(value)) {
            throw new IllegalArgumentException("Rating must be between " + MIN + " and " + MAX + ".");
        }
        this.value = value;
    }

    @Override
    public String toString() {
        return value + "/" + MAX;
    }
}
