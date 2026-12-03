package com.christmastown.gifts;

public class GiftAllocator {
    private int totalGifts = 0;

    public int allocate(String childName, int age, boolean isNice) {
        int gifts = 1;

        if (isNice) {
            gifts += 2;
        }

        if (age < 13) {
            gifts += 1;
        }

        boolean isMayorSon = childName.equals("Timmy");
        if (isMayorSon) {
            gifts = gifts * 2;
        }

        if (isNice && age < 10) {
            gifts += 1;
        }
        totalGifts += gifts;
        return gifts;
    }

    public int getTotalGifts() {
        return totalGifts;
    }
}
