package nba.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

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
        Team team = new Team("Golden State Warriors", "  gsw  ", coach);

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
}
