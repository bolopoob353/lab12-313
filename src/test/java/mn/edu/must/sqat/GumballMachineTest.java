package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;


class GumballMachineTest {

    // ---------- Эхлэл (2) ----------

    @Test void init_positive_toIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    @Test void init_zero_toSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    // ---------- IDLE (4) ----------

    @Test void idle_insertCoin_toReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test void idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test void idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void idle_refill_addsGumballs() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---------- READY (5) ----------

    @Test void ready_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertFalse(m.insertCoin());
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test void ready_ejectCoin_toIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void ready_turnCrank_manyLeft_toIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    @Test void ready_turnCrank_lastOne_toSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    @Test void ready_refill_staysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.refill(2));
        assertEquals(READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertTrue(m.hasCoin());
    }

    // ---------- SOLD_OUT (4) ----------

    @Test void soldOut_insertCoin_rejected() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test void soldOut_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test void soldOut_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void soldOut_refill_toIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    // ---------- refill(n <= 0) (1) ----------

    @Test void refill_nonPositive_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }
    
        // ---------- Регресс (Хэсэг C-ийн сөрөг жишээ) ----------

    @Test void regression_insertCoin_turnCrank_fromOne_clearsCoin() {
        // checker: initial=1, [insertCoin, turnCrank] violates I3
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }
}
