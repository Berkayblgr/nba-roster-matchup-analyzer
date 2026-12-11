package nba.prediction;

import nba.model.Coach;
import nba.model.Player;
import nba.model.Team;
import org.junit.jupiter.api.Test;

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

}