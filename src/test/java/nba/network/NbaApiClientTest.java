package nba.network;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NbaApiClientTest {

    @Test
    void shouldNormalizeEspnAbbreviationsToCatalogCodes() {
        NbaApiClient client = new NbaApiClient();

        assertEquals("GSW", client.normalizeTeamCode("GS"));
        assertEquals("NOP", client.normalizeTeamCode("NO"));
        assertEquals("UTA", client.normalizeTeamCode("UTAH"));
        assertEquals("SAS", client.normalizeTeamCode("SA"));
        assertEquals("NYK", client.normalizeTeamCode("NY"));
        assertEquals("WAS", client.normalizeTeamCode("WSH"));
        assertEquals("BKN", client.normalizeTeamCode("BRK"));
    }

    @Test
    void shouldTrimAndUppercaseTeamCode() {
        NbaApiClient client = new NbaApiClient();

        assertEquals("LAL", client.normalizeTeamCode("  lal "));
    }

    @Test
    void shouldReturnEmptyStringWhenTeamCodeIsNull() {
        NbaApiClient client = new NbaApiClient();

        assertEquals("", client.normalizeTeamCode(null));
    }

    @Test
    void shouldRecognizeSupportedTeams() {
        NbaApiClient client = new NbaApiClient();

        assertTrue(client.isSupportedTeam("LAL"));
        assertTrue(client.isSupportedTeam("gs"));
    }

    @Test
    void shouldRejectUnsupportedTeams() {
        NbaApiClient client = new NbaApiClient();

        assertFalse(client.isSupportedTeam("XYZ"));
        assertFalse(client.isSupportedTeam(""));
        assertFalse(client.isSupportedTeam(null));
    }

    @Test
    void shouldListAllThirtyTeams() {
        NbaApiClient client = new NbaApiClient();

        List<String> teams = client.getSupportedTeamsSummary();

        assertEquals(30, teams.size());
        assertTrue(teams.contains("LAL - Los Angeles Lakers"));
    }

    @Test
    void shouldThrowExceptionWhenFetchingUnsupportedTeam() {
        NbaApiClient client = new NbaApiClient();

        assertThrows(IllegalArgumentException.class, () -> client.fetchTeam("XYZ"));
    }
}
