package com.christmastown.gifts;

import org.approvaltests.Approvals;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GiftAllocatorApprovalTest {

    @Test
    void allocationMatchesApprovedBaseline() {
        GiftAllocator a = new GiftAllocator();
        String report = "";
        report += "ALLOC|Carol|20|0|" + a.allocate("Carol", 20, false) + "\n";
        report += "ALLOC|Alice|20|1|" + a.allocate("Alice", 20, true) + "\n";
        report += "ALLOC|Bob|20|0|" + a.allocate("Bob", 20, false) + "\n";
        report += "TOTAL|" + a.getTotalGifts();
        Approvals.verify(report);
    }

    @ParameterizedTest(name = "{4}")
    @CsvSource(delimiterString = "|", useHeadersInDisplayName = true, textBlock = """
             name    | age | nice  | result | description
             Bob     | 20  | false |   1    | default without condition get 1 gifts
             Karen   | 20  | true  |   3    | nice kid 3 gifts
             Paul    | 12  | false |   2    | kid under 13 get 2 gifts
             Eddy    | 9   | false |   2    | kid under 10 get 2 gifts
             Tom     | 9   | true  |   5    | nice kid under 10 get 5 gifts
             Timmy   | 20  | false |   2    | mayor's sons get 2 gifts
             Timmy   | 9   | true  |   9    | nice mayor's son under 10 get 9 gifts
            """
    )
    void allocationTest(String name, int age, boolean isNice, int result, String description) {
        GiftAllocator a = new GiftAllocator();
        a.allocate(name, age, isNice);
        Assertions.assertEquals(result,a.allocate(name, age, isNice), description);
    }

}
