package nba.prediction;

import nba.model.Coach;
import nba.model.Team;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MatchPredictionResultTest {

    private Coach createDefaultCoach() {
        return new Coach("Steve Kerr", 59, "Motion Offense", 5.0);
    }
    private Team createDefaultTeam() {
        return new Team("Golden State Warriors", "GSW", createDefaultCoach());
    }

/*
    @Test
    @DisplayName("")
    void test1 {
        MatchPredictionResult m = new MatchPredictionResult(createDefaultTeam(), 65.5, Stra)
    }

*/
}