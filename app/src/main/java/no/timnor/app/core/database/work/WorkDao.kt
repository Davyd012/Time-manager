package no.timnor.app.core.database.work

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import androidx.room.Insert
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkDao {
    @Insert
    suspend fun insert(work: Work): Long
    @Query("SELECT * FROM work ORDER BY id")
    suspend fun getAll(): List<Work>

    @Query("SELECT * FROM work WHERE date >= :start AND date < :endExclusive ORDER BY id")
    suspend fun getWorksInDay(start: Long, endExclusive: Long): List<Work>

    @Query("SELECT EXISTS(SELECT 1 FROM work WHERE date >= :start AND date < :endExclusive)")
    suspend fun hasWorkInDay(start: Long, endExclusive: Long): Boolean

    @Query("DELETE FROM work")
    suspend fun deleteAll()

    @Upsert
    suspend fun upsertAll(works: List<Work>)

    @Upsert
    suspend fun upsert(work: Work)

    @Delete
    suspend fun delete(work: Work)

    @Query("SELECT * FROM work WHERE date >= :startOfDay AND date <= :endOfDay")
    fun getAllWorks(startOfDay: Long, endOfDay: Long): Flow<List<Work>>

    @Query("SELECT * FROM work WHERE date >= :startOfDay AND date <= :endOfDay AND project IN (:ids)")
    fun getAllWorksForProjects(startOfDay: Long, endOfDay: Long, ids: List<Int>): Flow<List<Work>>

    @Query("SELECT SUM(time) FROM work WHERE date >= :startOfDay AND date <= :endOfDay")
    fun getHoursByDay(startOfDay: Long, endOfDay: Long): Int

    @Query("SELECT SUM(time) FROM work WHERE date >= :startOfDay AND date <= :endOfDay AND project IN (:ids)")
    fun getHoursByDayAndProject(startOfDay: Long, endOfDay: Long, ids: List<Int>): Int
}
