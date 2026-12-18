package nba.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Locale;

class TeamTest {

    private Coach createDefaultCoach() {
        return new Coach("Steve Kerr", 59, "Motion Offense", 5.0);
    }

    private Team createDefaultTeam() {
        return new Team("Golden State Warriors", "GSW", createDefaultCoach());
    }

    private Player createDefaultPlayer() {
        return new Player("Luka Doncic", 27, "G", 20.0, 10.0, 10.0, 2.0, 1.0, 2.0, 46.0);
    }

    @Test
    void shouldCreateTeamWithValidData() {
        Team team = createDefaultTeam();

        assertEquals("Golden State Warriors", team.getName());
        assertEquals("GSW", team.getAbbreviation());
        assertEquals("Steve Kerr", team.getCoach().getName());
        assertEquals(0, team.getRosterSize());
        assertEquals(0, team.getWins());
        assertEquals(0, team.getLosses());
    }

    @Test
    void shouldTrimAndUppercaseAbbreviation() {
        Coach coach = createDefaultCoach();
        Team team = new Team("Golden State Warriors", "gsw", coach);

        assertEquals("GSW", team.getAbbreviation());
    }

    @Test
    void shouldThrowExceptionWhenConstructorArgsAreInvalid() {
        assertThrows(IllegalArgumentException.class, () -> new Team(null, "GSW", createDefaultCoach()));
        assertThrows(IllegalArgumentException.class, () -> new Team("Golden State Warriors", " ", createDefaultCoach()));
        assertThrows(IllegalArgumentException.class, () -> new Team("Golden State Warriors", "GSW", null));
    }

    @Test
    void shouldAddPlayerToRoster() {
        Player player = createDefaultPlayer();
        Team team = createDefaultTeam();

        team.addPlayer(player);

        assertEquals(1, team.getRosterSize());
        assertTrue(team.getPlayers().contains(player));
    }

    @Test
    void shouldThrowExceptionWhenAddingNullOrDuplicatePlayer() {
        Player player = createDefaultPlayer();
        Team team = createDefaultTeam();

        team.addPlayer(player);

        assertThrows(IllegalArgumentException.class, () -> team.addPlayer(null));
        assertThrows(IllegalArgumentException.class, () -> team.addPlayer(player));
    }

    @Test
    void shouldPreventExternalModificationOfRoster() {
        Player player = createDefaultPlayer();
        Team team = createDefaultTeam();

        assertThrows(UnsupportedOperationException.class, () -> team.getPlayers().add(player));
    }

    @Test
    void shouldReturnZeroPowerWhenRosterIsEmpty() {
        Team team = createDefaultTeam();

        assertEquals(0.0, team.calculateTeamPower(), 0.0001);
    }

    @Test
    void shouldApplyNoRecordBonusForEvenRecord() {
        Player player = createDefaultPlayer();
        Team team = createDefaultTeam();

        team.addPlayer(player);
        team.setRecord(5, 5);
        double actualTeamPower = team.calculateTeamPower();

        assertEquals(54.0, actualTeamPower, 0.0001);
    }

    @Test
    void shouldAddRecordBonusForWinningRecord() {
        Player player = createDefaultPlayer();
        Team team = createDefaultTeam();

        team.addPlayer(player);
        team.setRecord(6, 2);
        double actualTeamPower = team.calculateTeamPower();

        assertEquals(57.5, actualTeamPower, 0.0001);
    }

    @Test
    void shouldSubtractRecordPenaltyForLosingRecord() {
        Player player = createDefaultPlayer();
        Team team = createDefaultTeam();

        team.addPlayer(player);
        team.setRecord(2, 6);
        double actualTeamPower = team.calculateTeamPower();

        assertEquals(50.5, actualTeamPower, 0.0001);
    }

    @Test
    void shouldWeightStartersHigherThanBenchPlayers() {
        Player player1 = new Player("Luka Doncic", 25, "G", 10, 0, 0, 0, 0, 0, 46.0);
        Player player2 = new Player("LeBron James", 25, "F", 10, 0, 0, 0, 0, 0, 46.0);
        Player player3 = new Player("Kevin Durant", 25, "F", 10, 0, 0, 0, 0, 0, 46.0);
        Player player4 = new Player("Alperen Sengün", 25, "C", 10, 0, 0, 0, 0, 0, 46.0);
        Player player5 = new Player("Nikola Jokic", 25, "C", 10, 0, 0, 0, 0, 0, 46.0);
        Player player6 = new Player("Klay Thompson", 25, "G", 4, 0, 0, 0, 0, 0, 46.0);

        Team team = createDefaultTeam();

        team.addPlayer(player1);
        team.addPlayer(player2);
        team.addPlayer(player3);
        team.addPlayer(player4);
        team.addPlayer(player5);
        team.addPlayer(player6);

        double actualTeamPower = team.calculateTeamPower();

        assertEquals(62.4 / 6.6 + 5.0, actualTeamPower, 0.00001);
    }

    @Test
    void shouldIgnorePlayersBeyondTopEightRotation() {
        Team team = createDefaultTeam();
        for (int i = 1; i <= 8; i++) {
            team.addPlayer(new Player("Player " + i, 25, "G", 10, 0, 0, 0, 0, 0, 46.0));
        }
        double powerWithEightPlayers = team.calculateTeamPower();

        team.addPlayer(new Player("Player 9", 25, "F", 1, 0, 0, 0, 0, 0, 46.0));
        double powerWithNinePlayers = team.calculateTeamPower();

        assertEquals(powerWithEightPlayers, powerWithNinePlayers, 0.00001);
    }

    @Test
    void shouldThrowExceptionWhenWinsOrLosesAreNegative() {
        Team team = createDefaultTeam();

        assertThrows(IllegalArgumentException.class, () -> team.setRecord(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> team.setRecord(0, -1));
    }

    @Test
    void shouldBeEqualWhenNameAndAbbreviationAreSame() {
        Team team1 = new Team("Golden State Warriors", "GSW", createDefaultCoach());
        Team team2 = new Team("Golden State Warriors", "GSW", createDefaultCoach());

        assertEquals(team1, team2);
        assertEquals(team1.hashCode(), team2.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenNameOrAbbreviationDiffers() {
        Team team = new Team("Golden State Warriors", "GSW", createDefaultCoach());
        Team sameNameDiffAbbreviation = new Team("Golden State Warriors", "GS", createDefaultCoach());
        Team sameAbbreviationDiffName = new Team("Boston Celtics", "GSW", createDefaultCoach());

        assertNotEquals(team, sameNameDiffAbbreviation);
        assertNotEquals(team, sameAbbreviationDiffName);
    }

    @Test
    void shouldNotBeEqualToNullOrDifferentType() {
        Team team = createDefaultTeam();

        assertFalse(team.equals(null));
        assertFalse(team.equals("Golden State Warriors"));
    }

    @Test
    void shouldFormatTeamPowerWithDotRegardlessOfLocale() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);

        try {
            Team team = createDefaultTeam();
            team.addPlayer(new Player("Test Player", 25, "G", 10.0, 0.0, 0.0, 0.0, 0.0, 0.0, 46.0));

            assertTrue(team.toString().contains("Power: 15.00"));
        } finally {
            Locale.setDefault(original);
        }
    }
}
