package nba.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private Player createDefaultPlayer() {
        return new Player("Luka Doncic", 27, "G", 20.0, 10.0, 10.0, 2.0, 1.0, 2.0, 46.0);
    }

    @Test
    void shouldCreatePlayerWithValidStats() {
        // Arrange
        Player player = createDefaultPlayer();

        // Assert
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
        // Arrange
        Player player = createDefaultPlayer();

        // Act
        double actualImpact = player.calculateImpactScore();

        // Assert
        assertEquals(49.0, actualImpact, 0.00001);
    }

    @Test
    void shouldAdjustImpactScoreBasedOnShootingEfficiency() {
        // Arrange
        Player efficientPlayer = new Player("Tyrese Maxey", 25, "G", 20.0, 10.0, 10.0, 2.0, 1.0, 2.0, 56.0);
        Player averagePlayer = createDefaultPlayer();
        Player inefficientPlayer = new Player("Dennis Schröder", 33, "G", 20.0, 10.0, 10.0, 2.0, 1.0, 2.0, 36.0);

        // Act
        double efficientFgPct = efficientPlayer.calculateImpactScore();
        double averageFgPct = averagePlayer.calculateImpactScore();
        double inefficientFgPct = inefficientPlayer.calculateImpactScore();

        // Assert
        assertTrue(efficientFgPct > averageFgPct);
        assertTrue(averageFgPct > inefficientFgPct);
    }

    @Test
    void shouldThrowExceptionWhenStatIsNegative() {
        // Arrange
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
        assertThrows(IllegalArgumentException.class, () -> new Player("Victor Wembanyama", 22, "C", 20, 10, 10, 2, 1, 2, -1.0));
        assertThrows(IllegalArgumentException.class, () -> new Player("Victor Wembanyama", 22, "C", 20, 10, 10, 2, 1, 2, 101.0));
    }

    @Test
    void shouldThrowExceptionWhenPositionIsNullOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> new Player("Cooper Flag", 20, null, 20, 10, 10, 2, 1, 2, 46 ));
        assertThrows(IllegalArgumentException.class, () -> new Player("Cooper Flag", 20, "", 20, 10, 10, 2, 1, 2, 46 ));
    }

    @Test
    void shouldReturnFormattedRoleSummary() {
        // Arrange
        Player player = createDefaultPlayer();

        // Act
        String roleSummary = player.getRoleSummary();

        // Assert
        assertNotNull(roleSummary);
        assertTrue(roleSummary.startsWith("Player G"));
        assertTrue(roleSummary.contains("Impact Score:"));
    }

    @Test
    void shouldReturnFormattedToString() {
        Player player = createDefaultPlayer();
        String str = player.toString();

        assertNotNull(str);
        assertTrue(str.contains("Luka Doncic"));
        assertTrue(str.contains("Pos: G"));
        assertTrue(str.contains("PPG:"));
        assertTrue(str.contains("FG%:"));
        assertTrue(str.contains("Impact:"));
    }

}





















