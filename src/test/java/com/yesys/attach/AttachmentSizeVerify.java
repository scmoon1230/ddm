package com.yesys.attach;
public class AttachmentSizeVerify {
    public static void main(String[] args) {
        Object[][] cases = {{31546L,"30.81"}, {0L,"0.00"}, {1024L,"1.00"},
            {128L,"0.13"}, {new java.math.BigDecimal("1264.64"),"1.24"}, {null,"0.00"}};
        for (Object[] test : cases) {
            String actual = AttachService.formatTotalMb(test[0]);
            if (!test[1].equals(actual)) throw new AssertionError(test[0] + ": " + actual);
        }
        System.out.println("PASS: 31546 KB -> 30.81 MB; HALF_UP rounding and two fixed decimal places");
    }
}