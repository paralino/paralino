package app.paralino.core.db.main.groups

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {

    @Transaction
    suspend fun recreateContacts(contacts: List<ContactEntity>) {
        clearAll()
        insertContacts(contacts)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<ContactEntity>)

    @Query("SELECT * FROM contactEntity")
    fun observeAll(): Flow<List<ContactEntity>>

    @Query("DELETE FROM contactEntity WHERE id = :id")
    suspend fun remove(id: String)

    @Query("DELETE FROM contactEntity")
    suspend fun clearAll()
}
