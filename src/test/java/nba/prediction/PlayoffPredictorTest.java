package nba.prediction;

import nba.model.Coach;
import nba.model.Player;
import nba.model.Team;
import org.junit.jupiter.api.Test;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class PlayoffPredictorTest {

    private Coach createDefaultCoach() {
        return new Coach("Steve Kerr", 59, "Motion Offense", 5.0);
    }

    private Team createTeam(String name, String abbreviation, double ppg) {
        Team team = new Team(name, abbreviation, createDefaultCoach());
        team.addPlayer(new Player("Test Player", 25, "G", ppg, 0.0, 0.0, 0.0, 0.0, 0.0, 46.0));
        return team;
    }

    private Team createTeamWithTurnoverPlayer(String name, String abbreviation) {
        Team team = new Team(name, abbreviation, createDefaultCoach());
        team.addPlayer(new Player("Turnover Player", 25, "G", 0.0, 0.0, 0.0, 0.0, 0.0, 10.0, 46.0));
        return team;
    }

    @Test
    void shouldThrowExceptionWhenTeamIsNull() {
        Team lakers = createTeam("Los Angeles Lakers", "LAL", 10.0);

        PlayoffPredictor predictor = new PlayoffPredictor();

        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(null, lakers));
        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(lakers, null));
    }

    @Test
    void shouldThrowExceptionWhenTeamIsEmpty() {
        Team emptyTeam = new Team("Golden State Warriors", "GSW", createDefaultCoach());
        Team celtics = createTeam("Boston Celtics", "BOS", 20.0);

        PlayoffPredictor predictor = new PlayoffPredictor();

        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(emptyTeam, celtics));
        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(celtics, emptyTeam));
    }

    @Test
    void shouldThrowExceptionWhenTeamsAreSame() {
        Team celtics = createTeam("Boston Celtics", "BOS", 20.0);
        Team celticsCopy = createTeam("Boston Celtics", "BOS", 20.0);

        PlayoffPredictor predictor = new PlayoffPredictor();

        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(celtics, celtics));
        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(celticsCopy, celtics));
    }

    @Test
    void shouldPredictHomeTeamWhenTeamsAreEqual() {
        Team lakers = createTeam("Los Angeles Lakers", "LAL", 10.0);
        Team celtics = createTeam("Boston Celtics", "BOS", 10.0);

        PlayoffPredictor predictor = new PlayoffPredictor();
        MatchPredictionResult result = predictor.predictWinner(lakers, celtics);

        assertSame(lakers, result.getPredictedWinner());
        assertTrue(result.getWinProbability() > 50);
    }

    @Test
    void shouldPredictAwayTeamWhenAwayTeamIsMuchStronger() {
        Team lakers = createTeam("Los Angeles Lakers", "LAL", 10.0);
        Team celtics = createTeam("Boston Celtics", "BOS", 20.0);

        PlayoffPredictor predictor = new PlayoffPredictor();
        MatchPredictionResult result = predictor.predictWinner(lakers, celtics);

        assertSame(celtics, result.getPredictedWinner());
        assertTrue(result.getWinProbability() > 50);
    }

    @Test
    void shouldCalculateWinProbabilityUsingPythagoreanExpectation() {
        Team lakers = createTeam("Los Angeles Lakers", "LAL", 10.0);
        Team celtics = createTeam("Boston Celtics", "BOS", 10.0);

        PlayoffPredictor predictor = new PlayoffPredictor();
        MatchPredictionResult result = predictor.predictWinner(lakers, celtics);

        // team power = 10 PPG + 5 coach bonus = 15.0; home team gets +3.2 home court bonus
        double teamPower = 15.0;
        double star = 10.0;
        double coachBonus = 5.0;
        double playoffPower = teamPower + (0.35 * star) + (0.5 * coachBonus);
        double homeExp = Math.pow(playoffPower + 3.2, 2.8);
        double awayExp = Math.pow(playoffPower, 2.8);
        double expectedProbability = homeExp / (homeExp + awayExp) * 100.0;

        assertEquals(expectedProbability, result.getWinProbability(), 0.0001);
    }

    @Test
    void shouldReturnPredictorName() {
        PlayoffPredictor predictor = new PlayoffPredictor();

        assertEquals("Playoff Predictor", predictor.getPredictorName());
    }

    @Test
    void shouldPredictTeamCorrectlyWhenOneTeamHasStarPlayer() {
        Team lakers = createTeam("Los Angeles Lakers", "LAL", 20.0);
        Team celtics = createTeam("Boston Celtics", "BOS", 10.0);

        lakers.addPlayer(new Player("Average Player", 24, "G", 20, 0.0, 0.0, 0.0, 0.0, 0.0, 46.0));
        celtics.addPlayer(new Player("Star Player", 28, "C", 30, 0.0, 0.0, 0.0, 0.0, 0.0, 46.0));

        PlayoffPredictor predictor = new PlayoffPredictor();
        MatchPredictionResult result = predictor.predictWinner(lakers, celtics);

        assertSame(celtics, result.getPredictedWinner());
        assertTrue(result.getWinProbability() > 50);
    }

    @Test
    void shouldReturnValidProbabilityWhenTeamPowerIsNegative() {
        Team lakers = createTeamWithTurnoverPlayer("Los Angeles Lakers", "LAL");
        Team celtics = createTeamWithTurnoverPlayer("Boston Celtics", "BOS");

        PlayoffPredictor predictor = new PlayoffPredictor();
        MatchPredictionResult result = predictor.predictWinner(lakers, celtics);

        assertSame(lakers, result.getPredictedWinner());
        assertEquals(50.0, result.getWinProbability(), 0.0001);
    }

    @Test
    void shouldFormatSummaryWithDotRegardlessOfLocale() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);

        try {
            Team lakers = createTeam("Los Angeles Lakers", "LAL", 10.0);
            Team celtics = createTeam("Boston Celtics", "BOS", 10.0);

            MatchPredictionResult result = new PlayoffPredictor().predictWinner(lakers, celtics);

            assertTrue(result.getAnalysisSummary().contains("24.20 rating"));
            assertTrue(result.getAnalysisSummary().contains("21.00 rating"));
        } finally {
            Locale.setDefault(original);
        }
    }
}
