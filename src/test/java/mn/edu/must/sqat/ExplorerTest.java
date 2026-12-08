package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.assertEquals;


class ExplorerTest {

    static final String[] NAMES = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIALS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            case 3 -> m.refill(2);
        }
    }

    /** @return зөрчигдсөн инвариантын нэр, эсвэл null */
    static String check(GumballMachine m) {
        if (m.getGumballs() < 0) return "I1";
        if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0)) return "I2";
        if (m.hasCoin() != (m.getState() == READY)) return "I3";
        return null;
    }

    @Test
    void boundedExploration() {
        int total = 0, violations = 0;
        String firstCex = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {   // iterative deepening
            long combos = 1;
            for (int i = 0; i < depth; i++) combos *= NAMES.length;

            for (int init : INITIALS) {
                for (long code = 0; code < combos; code++) {
                    int[] seq = new int[depth];
                    long c = code;
                    for (int i = depth - 1; i >= 0; i--) {
                        seq[i] = (int) (c % NAMES.length);
                        c /= NAMES.length;
                    }

                    GumballMachine m = new GumballMachine(init);
                    StringBuilder sb = new StringBuilder();
                    for (int e : seq) {
                        apply(m, e);
                        sb.append(NAMES[e]).append(' ');
                    }

                    total++;
                    String bad = check(m);
                    if (bad != null) {
                        violations++;
                        if (firstCex == null) {   // эхнийх = хамгийн богино
                            firstCex = "initial=" + init + " seq=[" + sb.toString().trim()
                                     + "] violates " + bad;
                        }
                    }
                }
            }
        }

        System.out.println("Checked sequences (depth 0.." + MAX_DEPTH + "): " + total);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: " + (firstCex == null ? "none" : firstCex));

        assertEquals(0, violations, "Counterexample: " + firstCex);
    }
}
