package com.example.lucyai.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles ORDER BY ROWID DESC LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles ORDER BY ROWID DESC LIMIT 1")
    suspend fun getUserProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profiles")
    suspend fun clearProfile(): Int
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journals WHERE LOWER(userEmail) = LOWER(:userEmail) OR :userEmail = '' ORDER BY year DESC")
    fun getAllJournalsFlow(userEmail: String): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journals ORDER BY year DESC")
    fun getAllJournalsFlow(): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journals WHERE title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY year DESC")
    fun searchJournals(query: String): Flow<List<JournalEntity>>

    @Query("SELECT COUNT(*) FROM journals WHERE doi = :doi OR title = :title")
    suspend fun existsJournal(doi: String, title: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(journal: JournalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllJournals(journals: List<JournalEntity>)

    @Delete
    suspend fun deleteJournal(journal: JournalEntity)

    @Query("DELETE FROM journals")
    suspend fun clearAll(): Int
}

@Dao
interface ReferenceDao {
    @Query("SELECT * FROM reference_items WHERE LOWER(userEmail) = LOWER(:userEmail) OR :userEmail = '' ORDER BY year DESC")
    fun getAllReferencesFlow(userEmail: String): Flow<List<ReferenceEntity>>

    @Query("SELECT * FROM reference_items ORDER BY year DESC")
    fun getAllReferencesFlow(): Flow<List<ReferenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReference(ref: ReferenceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllReferences(refs: List<ReferenceEntity>)

    @Delete
    suspend fun deleteReference(ref: ReferenceEntity)

    @Query("DELETE FROM reference_items")
    suspend fun clearAll(): Int
}

@Dao
interface JournalUpdateDao {
    @Query("SELECT * FROM journal_updates ORDER BY id DESC")
    fun getAllUpdatesFlow(): Flow<List<JournalUpdateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpdate(update: JournalUpdateEntity)

    @Query("DELETE FROM journal_updates")
    suspend fun clearAll(): Int
}
