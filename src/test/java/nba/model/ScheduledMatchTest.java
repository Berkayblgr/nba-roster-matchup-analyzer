package nba.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ScheduledMatchTest {

    @Test
    void shouldCreateScheduledMatchAndNormalizeTeamCodes() {
        ScheduledMatch scheduledMatch = new ScheduledMatch("lal", "hou", "Scheduled");

        assertEquals("LAL", scheduledMatch.homeTeamCode());
        assertEquals("HOU", scheduledMatch.awayTeamCode());
        assertEquals("Scheduled", scheduledMatch.matchStatus());
    }



    @Test
    void shouldDefaultMatchStatusToScheduledWhenNullOrBlank() {
        ScheduledMatch scheduledMatch1 = new ScheduledMatch("LAL", "HOU", null);
        ScheduledMatch scheduledMatch2 = new ScheduledMatch("SAS", "NYK", "  ");

        assertEquals("Scheduled", scheduledMatch1.matchStatus());
        assertEquals("Scheduled", scheduledMatch2.matchStatus());
    }



    @Test
    void shouldThrowExceptionWhenHomeTeamCodeIsNullOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduledMatch(null, "HOU", "Scheduled"));
        assertThrows(IllegalArgumentException.class, () -> new ScheduledMatch("  ", "BOS", "Scheduled"));
    }



    @Test
    void shouldThrowExceptionWhenAwayTeamCodeIsNullOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduledMatch("LAL", null, "Scheduled"));
        assertThrows(IllegalArgumentException.class, () -> new ScheduledMatch("BOS", "  ", "Scheduled"));
    }



    @Test
    void shouldBeEqualWhenAllComponentsMatch() {
        ScheduledMatch scheduledMatch1 = new ScheduledMatch("LAL", "HOU", "Scheduled");
        ScheduledMatch scheduledMatch2 = new ScheduledMatch("LAL", "HOU", "Scheduled");
        ScheduledMatch diffMatch = new ScheduledMatch("SAS", "BOS", "Scheduled");

        assertEquals(scheduledMatch1, scheduledMatch2);
        assertEquals(scheduledMatch1.hashCode(), scheduledMatch2.hashCode());
        assertNotEquals(scheduledMatch1, diffMatch);
    }
}