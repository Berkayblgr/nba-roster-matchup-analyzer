package nba.model;

import org.junit.jupiter.api.Test;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private Player createDefaultPlayer() {
        return new Player("Luka Doncic", 27, "G", 20.0, 10.0, 10.0, 2.0, 1.0, 2.0, 46.0);
    }

    @Test
    void shouldCreatePlayerWithValidStats() {
        Player player = createDefaultPlayer();

        assertEquals("Luka Doncic", player.getName());
        assertEquals(27, player.getAge());
        assertEquals("G", player.getPosition());
        assertEquals(20.0, player.getPpg());
        assertEquals(10.0, player.getRpg());
        assertEquals(10.0, player.getApg());
        assertEquals(2.0, player.getSpg());
        assertEquals(1.0, player.getBpg());
        assertEquals(2.0, player.getTopg());
        assertEquals(46.0, player.getFgPct());
    }

    @Test
    void shouldCalculateBaseImpactScoreAtLeagueAverageFgPct() {
        Player player = createDefaultPlayer();

        double actualImpact = player.calculateImpactScore();

        assertEquals(49.0, actualImpact, 0.00001);
    }

    @Test
    void shouldAdjustImpactScoreBasedOnShootingEfficiency() {
        Player efficientPlayer = new Player("Tyrese Maxey", 25, "G", 20.0, 10.0, 10.0, 2.0, 1.0, 2.0, 56.0);
        Player averagePlayer = createDefaultPlayer();
        Player inefficientPlayer = new Player("Dennis Schröder", 33, "G", 20.0, 10.0, 10.0, 2.0, 1.0, 2.0, 36.0);

        double efficientImpact = efficientPlayer.calculateImpactScore();
        double averageImpact = averagePlayer.calculateImpactScore();
        double inefficientImpact = inefficientPlayer.calculateImpactScore();

        assertTrue(efficientImpact > averageImpact);
        assertTrue(averageImpact > inefficientImpact);
    }

    @Test
    void shouldThrowExceptionWhenStatIsNegative() {
        Player player = createDefaultPlayer();

        assertThrows(IllegalArgumentException.class, () -> player.setPpg(-1.0));
        assertThrows(IllegalArgumentException.class, () -> player.setRpg(-1.0));
        assertThrows(IllegalArgumentException.class, () -> player.setApg(-1.0));
        assertThrows(IllegalArgumentException.class, () -> player.setSpg(-1.0));
        assertThrows(IllegalArgumentException.class, () -> player.setBpg(-1.0));
        assertThrows(IllegalArgumentException.class, () -> player.setTopg(-1.0));
    }

    @Test
    void shouldThrowExceptionWhenFgPctIsOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> new Player("Victor Wembanyama", 22, "C", 20, 10, 10, 2, 1, 2, -0.1));
        assertThrows(IllegalArgumentException.class, () -> new Player("Victor Wembanyama", 22, "C", 20, 10, 10, 2, 1, 2, 100.1));
    }

    @Test
    void shouldAcceptExactBoundaryValuesForFgPct() {
        Player minFgPctPlayer = new Player("Luka Doncic", 27, "G", 20.0, 10.0, 10.0, 2.0, 1.0, 2.0, 0.0);
        Player maxFgPctPlayer = new Player("Kyrie Irving", 27, "G", 20.0, 10.0, 10.0, 2.0, 1.0, 2.0, 100.0);

        assertEquals(0.0, minFgPctPlayer.getFgPct(), 0.00001);
        assertEquals(100.0, maxFgPctPlayer.getFgPct(), 0.00001);
    }

    @Test
    void shouldThrowExceptionWhenPositionIsNullOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> new Player("Cooper Flagg", 20, null, 20, 10, 10, 2, 1, 2, 46));
        assertThrows(IllegalArgumentException.class, () -> new Player("Cooper Flagg", 20, "", 20, 10, 10, 2, 1, 2, 46));
    }

    @Test
    void shouldReturnFormattedRoleSummary() {
        Player player = createDefaultPlayer();

        String roleSummary = player.getRoleSummary();

        assertTrue(roleSummary.startsWith("Player G"));
        assertTrue(roleSummary.contains("Impact Score:"));
    }

    @Test
    void shouldReturnFormattedToString() {
        Player player = createDefaultPlayer();
        String str = player.toString();

        assertTrue(str.contains("Luka Doncic"));
        assertTrue(str.contains("Pos: G"));
        assertTrue(str.contains("PPG:"));
        assertTrue(str.contains("FG%:"));
        assertTrue(str.contains("Impact:"));
    }

    @Test
    void shouldThrowExceptionWhenStatIsNaN() {
        assertThrows(IllegalArgumentException.class,
                () -> new Player("Test Player", 25, "G", Double.NaN, 0.0, 0.0, 0.0, 0.0, 0.0, 46.0));
        assertThrows(IllegalArgumentException.class,
                () -> new Player("Test Player", 25, "G", 0.0, 0.0, 0.0, 0.0, 0.0, Double.NaN, 46.0));
    }

    @Test
    void shouldThrowExceptionWhenFgPctIsNaN() {
        assertThrows(IllegalArgumentException.class,
                () -> new Player("Test Player", 25, "G", 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.NaN));
    }

    @Test
    void shouldFormatPlayerStatsWithDotRegardlessOfLocale() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);

        try {
            Player player = new Player("Test Player", 25, "G", 25.5, 0.0, 0.0, 0.0, 0.0, 0.0, 46.0);

            assertTrue(player.toString().contains("PPG: 25.5"));
            assertTrue(player.getRoleSummary().contains("Impact Score: 25.50"));
        } finally {
            Locale.setDefault(original);
        }
    }
}
