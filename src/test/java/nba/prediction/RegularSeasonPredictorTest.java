package nba.prediction;

import nba.model.Coach;
import nba.model.Player;
import nba.model.Team;
import org.junit.jupiter.api.Test;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class RegularSeasonPredictorTest {

    private Coach createDefaultCoach() {
        return new Coach("Steve Kerr", 59, "Motion Offense", 5.0);
    }

    private Team createTeam(String name, String abbreviation, double ppg) {
        Team team = new Team(name, abbreviation, createDefaultCoach());
        team.addPlayer(new Player("Test Player", 25, "G", ppg, 0.0, 0.0, 0.0, 0.0, 0.0, 46.0));
        return team;
    }

    @Test
    void shouldThrowExceptionWhenTeamIsNull() {
        Team lakers = createTeam("Los Angeles Lakers", "LAL", 10.0);

        RegularSeasonPredictor predictor = new RegularSeasonPredictor();

        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(null, lakers));
        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(lakers, null));
    }

    @Test
    void shouldThrowExceptionWhenTeamIsEmpty() {
        Team emptyTeam = new Team("Golden State Warriors", "GSW", createDefaultCoach());
        Team celtics = createTeam("Boston Celtics", "BOS", 20.0);

        RegularSeasonPredictor predictor = new RegularSeasonPredictor();

        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(emptyTeam, celtics));
        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(celtics, emptyTeam));
    }

    @Test
    void shouldThrowExceptionWhenTeamsAreSame() {
        Team celtics = createTeam("Boston Celtics", "BOS", 20.0);
        Team celticsCopy = createTeam("Boston Celtics", "BOS", 20.0);

        RegularSeasonPredictor predictor = new RegularSeasonPredictor();

        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(celtics, celtics));
        assertThrows(IllegalArgumentException.class, () -> predictor.predictWinner(celticsCopy, celtics));
    }

    @Test
    void shouldPredictHomeTeamWhenTeamsAreEqual() {
        Team lakers = createTeam("Los Angeles Lakers", "LAL", 10.0);
        Team celtics = createTeam("Boston Celtics", "BOS", 10.0);

        RegularSeasonPredictor predictor = new RegularSeasonPredictor();
        MatchPredictionResult result = predictor.predictWinner(lakers, celtics);

        assertSame(lakers, result.getPredictedWinner());
        assertTrue(result.getWinProbability() > 50);
    }

    @Test
    void shouldPredictAwayTeamWhenAwayTeamIsMuchStronger() {
        Team lakers = createTeam("Los Angeles Lakers", "LAL", 10.0);
        Team celtics = createTeam("Boston Celtics", "BOS", 20.0);

        RegularSeasonPredictor predictor = new RegularSeasonPredictor();
        MatchPredictionResult result = predictor.predictWinner(lakers, celtics);

        assertSame(celtics, result.getPredictedWinner());
        assertTrue(result.getWinProbability() > 50);
    }

    @Test
    void shouldCalculateWinProbabilityUsingPythagoreanExpectation() {
        Team lakers = createTeam("Los Angeles Lakers", "LAL", 10.0);
        Team celtics = createTeam("Boston Celtics", "BOS", 10.0);

        RegularSeasonPredictor predictor = new RegularSeasonPredictor();
        MatchPredictionResult result = predictor.predictWinner(lakers, celtics);

        // team power = 10 PPG + 5 coach bonus = 15.0; home team gets +2.2 home court bonus
        double homeExp = Math.pow(15.0 + 2.2, 2.8);
        double awayExp = Math.pow(15.0, 2.8);
        double expectedProbability = homeExp / (homeExp + awayExp) * 100.0;

        assertEquals(expectedProbability, result.getWinProbability(), 0.0001);
    }

    @Test
    void shouldReturnPredictorName() {
        RegularSeasonPredictor predictor = new RegularSeasonPredictor();

        assertEquals("Regular Season Predictor", predictor.getPredictorName());
    }

    @Test
    void shouldFormatSummaryWithDotRegardlessOfLocale() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);

        try {
            Team lakers = createTeam("Los Angeles Lakers", "LAL", 10.0);
            Team celtics = createTeam("Boston Celtics", "BOS", 10.0);

            MatchPredictionResult result = new RegularSeasonPredictor().predictWinner(lakers, celtics);

            assertTrue(result.getAnalysisSummary().contains("+2.2 Court Bonus"));
            assertTrue(result.getAnalysisSummary().contains("17.20 rating"));
        } finally {
            Locale.setDefault(original);
        }
    }
}
