package com.walid.fundamentals;

public class RolloutUtilTest {

    public static void main(String[] args) {

        testZeroPercentage();
        testHundredPercentage();
        testNullUser();
        testNullFeature();
        testDeterministic();
        testUniformity();
        System.out.println("All RolloutUtil tests passed.");
    }

    private static void testZeroPercentage() {

        assertFalse(
                RolloutUtil.isInRollout("user1","feature",0),
                "0% rollout"
        );
    }

    private static void testHundredPercentage() {

        assertTrue(
                RolloutUtil.isInRollout("user1","feature",100),
                "100% rollout"
        );
    }

    private static void testNullUser() {

        assertFalse(
                RolloutUtil.isInRollout(null,"feature",50),
                "Null user"
        );
    }

    private static void testNullFeature() {

        assertFalse(
                RolloutUtil.isInRollout("user",null,50),
                "Null feature"
        );
    }

    private static void testDeterministic() {

        boolean first =
                RolloutUtil.isInRollout(
                        "user1",
                        "feature",
                        50
                );

        boolean second =
                RolloutUtil.isInRollout(
                        "user1",
                        "feature",
                        50
                );

        assertTrue(
                first == second,
                "Deterministic rollout"
        );
    }

    private static void testUniformity() {

        int inside = 0;

        for(int i=0;i<10000;i++){

            if(RolloutUtil.isInRollout(
                    "user"+i,
                    "feature",
                    25)){

                inside++;
            }
        }

        assertTrue(
                inside > 2200 && inside < 2800,
                "Uniform distribution (" + inside + ")"
        );
    }

    private static void assertTrue(
            boolean condition,
            String message){

        if(!condition){
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(
            boolean condition,
            String message){

        assertTrue(!condition,message);
    }

}