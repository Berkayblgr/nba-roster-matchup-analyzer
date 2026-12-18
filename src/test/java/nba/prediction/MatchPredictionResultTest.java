package nba.prediction;

import nba.model.Coach;
import nba.model.Team;
import org.junit.jupiter.api.Test;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class MatchPredictionResultTest {

    private Coach createDefaultCoach() {
        return new Coach("Steve Kerr", 59, "Motion Offense", 5.0);
    }
    private Team createDefaultTeam() {
        return new Team("Golden State Warriors", "GSW", createDefaultCoach());
    }

    @Test
    void shouldCreateResultWithValidData() {
        Team team = createDefaultTeam();
        MatchPredictionResult result = new MatchPredictionResult(team, 65.6, "Some summary");

        assertSame(team, result.getPredictedWinner());
        assertEquals(65.6, result.getWinProbability(), 0.01);
        assertEquals("Some summary", result.getAnalysisSummary());
    }

    @Test
    void shouldThrowExceptionWhenPredictedWinnerIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new MatchPredictionResult(null, 65.5, "Some summary"));
    }

    @Test
    void shouldThrowExceptionWhenWinProbabilityIsOutOfBounds() {
        assertThrows(IllegalArgumentException.class,
                () -> new MatchPredictionResult(createDefaultTeam(), -0.1, "Some summary"));
        assertThrows(IllegalArgumentException.class,
                () -> new MatchPredictionResult(createDefaultTeam(), 100.1, "Some summary"));
    }

    @Test
    void shouldThrowExceptionWhenWinProbabilityIsNaN() {
        assertThrows(IllegalArgumentException.class,
                () -> new MatchPredictionResult(createDefaultTeam(), Double.NaN, "Some summary"));
    }

    @Test
    void shouldAcceptBoundaryValuesForWinProbability() {
        MatchPredictionResult minProbabilityResult = new MatchPredictionResult(createDefaultTeam(), 0.0, "Some summary");
        MatchPredictionResult maxProbabilityResult = new MatchPredictionResult(createDefaultTeam(), 100.0, "Some summary");

        assertEquals(0.0, minProbabilityResult.getWinProbability(), 0.01);
        assertEquals(100.0, maxProbabilityResult.getWinProbability(), 0.01);
    }


    @Test
    void shouldThrowExceptionWhenAnalysisSummaryIsNullOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> new MatchPredictionResult(createDefaultTeam(), 40.0, null));
        assertThrows(IllegalArgumentException.class, () -> new MatchPredictionResult(createDefaultTeam(), 40.0, " "));
    }

    @Test
    void shouldFormatProbabilityWithDotRegardlessOfLocale() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);

        try {
            MatchPredictionResult result = new MatchPredictionResult(createDefaultTeam(), 62.5, "summary");

            assertTrue(result.toString().contains("62.5%"));
        } finally {
            Locale.setDefault(original);
        }
    }
}
