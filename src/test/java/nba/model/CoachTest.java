package nba.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Locale;

class CoachTest {

    @Test
    void shouldCreateCoachWithValidData() {
        Coach coach = new Coach("Steve Kerr", 59, "Motion Offense", 8.5);

        assertEquals("Steve Kerr", coach.getName());
        assertEquals(59, coach.getAge());
        assertEquals("Motion Offense", coach.getTacticalStyle());
        assertEquals(8.5, coach.getTacticalBonus());
    }



    @Test
    void shouldThrowIllegalArgumentExceptionWhenTacticalStyleIsNullOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> new Coach("Steve Kerr",59,null,8.5));
        assertThrows(IllegalArgumentException.class, () -> new Coach("Steve Kerr",59,"  ",8.5));
    }



    @Test
    void shouldThrowIllegalArgumentExceptionWhenTacticalBonusIsOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> new Coach("Steve Kerr",59,"Motion Offense", -1));
        assertThrows(IllegalArgumentException.class, () -> new Coach("Steve Kerr",59,"Motion Offense", 15.1));
    }



    @Test
    void shouldAcceptExactBoundaryValuesForTacticalBonus() {
        Coach coach1 = new Coach("Steve Kerr", 59, "Motion Offense", 0.0);
        Coach coach2 = new Coach("Steve Kerr", 59, "Motion Offense", 15.0);

        assertEquals(0, coach1.getTacticalBonus(), 0.0001);
        assertEquals(15, coach2.getTacticalBonus(), 0.0001);
    }



    @Test
    void shouldReturnFormattedRoleSummary() {
        Coach coach = new Coach("Steve Kerr", 59, "Motion Offense", 8.5);

        String roleSummary = coach.getRoleSummary();

        assertNotNull(roleSummary);
        assertTrue(roleSummary.startsWith("Head Coach: "));
        assertTrue(roleSummary.contains("Tactical Bonus: "));
    }



    @Test
    void shouldReturnFormattedToString() {
        Coach coach = new Coach("Steve Kerr", 59, "Motion Offense", 8.5);

        String coachDetails = coach.toString();

        assertNotNull(coachDetails);
        assertTrue(coachDetails.contains("Steve Kerr"));
        assertTrue(coachDetails.contains("Motion Offense"));
        assertTrue(coachDetails.contains("Bonus: "));
    }

    @Test
    void shouldFormatTacticalBonusWithDotRegardlessOfLocale() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);

        try {
            Coach coach = new Coach("Steve Kerr", 59, "Motion Offense", 7.5);

            assertTrue(coach.getRoleSummary().contains("+7.5"));
            assertTrue(coach.toString().contains("+7.5"));
        } finally {
            Locale.setDefault(original);
        }
    }
}
