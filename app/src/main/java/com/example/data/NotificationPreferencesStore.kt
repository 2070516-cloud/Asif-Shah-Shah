package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.MatchFormat
import com.example.model.NotificationPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shah_sports_prefs")

class NotificationPreferencesStore(private val context: Context) {

    private object Keys {
        val PUSH_ENABLED = booleanPreferencesKey("push_enabled")
        val WICKETS = booleanPreferencesKey("alert_wickets")
        val BOUNDARIES = booleanPreferencesKey("alert_boundaries")
        val MILESTONES = booleanPreferencesKey("alert_milestones")
        val TOSS_AND_START = booleanPreferencesKey("alert_toss_start")
        val MATCH_RESULTS = booleanPreferencesKey("alert_match_results")
        val WORLD_CUP_ALERTS = booleanPreferencesKey("alert_world_cup")
        val FOLLOWED_TEAMS = stringSetPreferencesKey("followed_teams")
        val FAVORITE_FORMAT = stringPreferencesKey("favorite_format")
        val REMINDED_MATCHES = stringSetPreferencesKey("reminded_matches")
    }

    val preferencesFlow: Flow<NotificationPreferences> = context.dataStore.data.map { prefs ->
        NotificationPreferences(
            pushEnabled = prefs[Keys.PUSH_ENABLED] ?: true,
            wickets = prefs[Keys.WICKETS] ?: true,
            boundaries = prefs[Keys.BOUNDARIES] ?: false,
            milestones = prefs[Keys.MILESTONES] ?: true,
            tossAndStart = prefs[Keys.TOSS_AND_START] ?: true,
            matchResults = prefs[Keys.MATCH_RESULTS] ?: true,
            worldCupAlerts = prefs[Keys.WORLD_CUP_ALERTS] ?: true,
            followedTeams = prefs[Keys.FOLLOWED_TEAMS] ?: setOf("IND", "AUS", "ENG", "PAK")
        )
    }

    val favoriteFormatFlow: Flow<MatchFormat> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.FAVORITE_FORMAT]
        MatchFormat.entries.firstOrNull { it.name == raw } ?: MatchFormat.T20
    }

    val remindedMatchIdsFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.REMINDED_MATCHES] ?: emptySet()
    }

    suspend fun updatePreferences(transform: (NotificationPreferences) -> NotificationPreferences) {
        context.dataStore.edit { prefs ->
            val current = NotificationPreferences(
                pushEnabled = prefs[Keys.PUSH_ENABLED] ?: true,
                wickets = prefs[Keys.WICKETS] ?: true,
                boundaries = prefs[Keys.BOUNDARIES] ?: false,
                milestones = prefs[Keys.MILESTONES] ?: true,
                tossAndStart = prefs[Keys.TOSS_AND_START] ?: true,
                matchResults = prefs[Keys.MATCH_RESULTS] ?: true,
                worldCupAlerts = prefs[Keys.WORLD_CUP_ALERTS] ?: true,
                followedTeams = prefs[Keys.FOLLOWED_TEAMS] ?: setOf("IND", "AUS", "ENG", "PAK")
            )
            val updated = transform(current)
            prefs[Keys.PUSH_ENABLED] = updated.pushEnabled
            prefs[Keys.WICKETS] = updated.wickets
            prefs[Keys.BOUNDARIES] = updated.boundaries
            prefs[Keys.MILESTONES] = updated.milestones
            prefs[Keys.TOSS_AND_START] = updated.tossAndStart
            prefs[Keys.MATCH_RESULTS] = updated.matchResults
            prefs[Keys.WORLD_CUP_ALERTS] = updated.worldCupAlerts
            prefs[Keys.FOLLOWED_TEAMS] = updated.followedTeams
        }
    }

    suspend fun setFavoriteFormat(format: MatchFormat) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FAVORITE_FORMAT] = format.name
        }
    }

    suspend fun toggleMatchReminder(matchId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.REMINDED_MATCHES] ?: emptySet()
            prefs[Keys.REMINDED_MATCHES] = if (matchId in current) current - matchId else current + matchId
        }
    }
}
