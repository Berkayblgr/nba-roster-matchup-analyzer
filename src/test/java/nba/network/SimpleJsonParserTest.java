package nba.network;

import nba.model.Coach;
import nba.model.Player;
import nba.model.ScheduledMatch;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimpleJsonParserTest {

    private static final String ROSTER_JSON = """
            {
              "team": {"recordSummary":"6-2"},
              "athletes": [
                {"uid":"s:40~l:46~a:1966","fullName":"LeBron James","age":41,"position":{"abbreviation":"F"},"injuries":[]},
                {"uid":"s:40~l:46~a:3945274","fullName":"Luka Doncic","age":27,"position":{"abbreviation":"G"},"injuries":[{"status":"Out"}]},
                {"uid":"s:40~l:46~a:4066457","fullName":"Austin Reaves","age":28,"position":{"abbreviation":"G"},"injuries":[]}
              ],
              "coach":[{"firstName":"JJ","lastName":"Redick"}]
            }
            """;

    private static final String OVERVIEW_JSON = """
            {
              "statistics": {
                "labels": ["GP","PTS","REB","AST","STL","BLK","TO","FG%"],
                "splits": [
                  {"displayName":"Regular Season","stats":["20","25.5","7.0","8.1","1.2","0.5","3.0","51.0"]}
                ]
              }
            }
            """;

    private static final String SCOREBOARD_JSON = """
            {
              "events": [
                {"date":"2026-12-12T22:00Z","shortName":"GS @ DEN","status":{"type":{"state":"post"}}},
                {"date":"2026-12-13T00:30Z","shortName":"BOS @ LAL","status":{"type":{"state":"pre"}}}
              ]
            }
            """;

    @Test
    void shouldExtractStringAndNumberValues() {
        String json = "{\"name\":\"LeBron James\",\"age\":41}";

        assertEquals("LeBron James", SimpleJsonParser.extractValue(json, "name"));
        assertEquals("41", SimpleJsonParser.extractValue(json, "age"));
    }

    @Test
    void shouldReturnEmptyStringWhenKeyIsMissing() {
        String json = "{\"name\":\"LeBron James\"}";

        assertEquals("", SimpleJsonParser.extractValue(json, "age"));
    }

    @Test
    void shouldExtractArrayValues() {
        String json = "{\"labels\":[\"GP\",\"PTS\",\"REB\"]}";

        assertArrayEquals(new String[]{"GP", "PTS", "REB"}, SimpleJsonParser.extractArray(json, "labels"));
    }

    @Test
    void shouldReturnEmptyArrayWhenArrayIsMissingOrEmpty() {
        assertEquals(0, SimpleJsonParser.extractArray("{\"other\":[1]}", "labels").length);
        assertEquals(0, SimpleJsonParser.extractArray("{\"labels\":[]}", "labels").length);
    }

    @Test
    void shouldParseCoachNameFromRoster() {
        Coach coach = SimpleJsonParser.parseCoach(ROSTER_JSON, "Offensive", 7.5);

        assertEquals("JJ Redick", coach.getName());
        assertEquals("Offensive", coach.getTacticalStyle());
        assertEquals(7.5, coach.getTacticalBonus(), 0.0001);
    }

    @Test
    void shouldUseDefaultCoachNameWhenCoachIsMissing() {
        Coach coach = SimpleJsonParser.parseCoach("{\"athletes\":[]}", "Balanced", 5.0);

        assertEquals("Head Coach", coach.getName());
    }

    @Test
    void shouldParseTeamRecord() {
        assertArrayEquals(new int[]{6, 2}, SimpleJsonParser.parseTeamRecord(ROSTER_JSON));
    }

    @Test
    void shouldReturnZeroRecordWhenRecordIsMissing() {
        assertArrayEquals(new int[]{0, 0}, SimpleJsonParser.parseTeamRecord("{\"team\":{}}"));
    }

    @Test
    void shouldParseRosterEntriesAndSkipPlayersMarkedOut() {
        List<String[]> entries = SimpleJsonParser.parseRosterEntries(ROSTER_JSON);

        assertEquals(2, entries.size());
        assertArrayEquals(new String[]{"1966", "LeBron James", "41", "F"}, entries.get(0));
        assertArrayEquals(new String[]{"4066457", "Austin Reaves", "28", "G"}, entries.get(1));
    }

    @Test
    void shouldUseDefaultAgeAndPositionWhenValuesAreInvalidOrMissing() {
        String json = "{\"athletes\":[{\"uid\":\"s:40~l:46~a:1\",\"fullName\":\"Old Player\",\"age\":70}]}";

        List<String[]> entries = SimpleJsonParser.parseRosterEntries(json);

        assertEquals(1, entries.size());
        assertEquals("25", entries.get(0)[2]);
        assertEquals("G", entries.get(0)[3]);
    }

    @Test
    void shouldParsePlayerStatsFromOverview() {
        Player player = SimpleJsonParser.parsePlayerStats("Luka Doncic", 27, "G", OVERVIEW_JSON);

        assertNotNull(player);
        assertEquals("Luka Doncic", player.getName());
        assertEquals(25.5, player.getPpg(), 0.0001);
        assertEquals(7.0, player.getRpg(), 0.0001);
        assertEquals(8.1, player.getApg(), 0.0001);
        assertEquals(1.2, player.getSpg(), 0.0001);
        assertEquals(0.5, player.getBpg(), 0.0001);
        assertEquals(3.0, player.getTopg(), 0.0001);
        assertEquals(51.0, player.getFgPct(), 0.0001);
    }

    @Test
    void shouldReturnNullWhenNoRegularSeasonStatsExist() {
        String json = OVERVIEW_JSON.replace("Regular Season", "Preseason");

        assertNull(SimpleJsonParser.parsePlayerStats("Rookie", 20, "G", json));
    }

    @Test
    void shouldReturnNullWhenPlayerHasNoGamesPlayed() {
        String json = OVERVIEW_JSON.replace("[\"20\",", "[\"0\",");

        assertNull(SimpleJsonParser.parsePlayerStats("Bench Player", 22, "G", json));
    }

    @Test
    void shouldParseScheduledMatchesAndSkipFinishedGames() {
        List<ScheduledMatch> matches = SimpleJsonParser.parseScheduledMatches(SCOREBOARD_JSON);

        assertEquals(1, matches.size());
        assertEquals("LAL", matches.get(0).homeTeamCode());
        assertEquals("BOS", matches.get(0).awayTeamCode());
        assertEquals("01:30 CET", matches.get(0).matchStatus());
    }

    @Test
    void shouldReturnEmptyListWhenScoreboardIsNullOrBlank() {
        assertTrue(SimpleJsonParser.parseScheduledMatches(null).isEmpty());
        assertTrue(SimpleJsonParser.parseScheduledMatches("  ").isEmpty());
    }

    @Test
    void shouldConvertUtcToBerlinWinterAndSummerTime() {
        assertEquals("01:30 CET", SimpleJsonParser.convertUtcToBerlinTime("2026-12-13T00:30Z"));
        assertEquals("20:00 CEST", SimpleJsonParser.convertUtcToBerlinTime("2026-07-01T18:00:00Z"));
    }

    @Test
    void shouldReturnFallbackLabelWhenTimestampIsInvalid() {
        assertEquals("Scheduled (CET)", SimpleJsonParser.convertUtcToBerlinTime("not a date"));
    }
}
