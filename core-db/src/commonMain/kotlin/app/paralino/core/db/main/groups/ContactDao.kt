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

    @Transaction
    suspend fun replaceContactsForUsers(contactUserIds: List<String>, contacts: List<ContactEntity>) {
        removeForUsers(contactUserIds)
        insertContacts(contacts)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<ContactEntity>)

    @Query("SELECT * FROM contactEntity")
    fun observeAll(): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contactEntity")
    suspend fun getAllOnce(): List<ContactEntity>

    @Query("SELECT * FROM contactEntity WHERE contactUserId = :contactUserId")
    fun observeForUser(contactUserId: String): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contactEntity WHERE contactUserId = :contactUserId")
    suspend fun getForUserOnce(contactUserId: String): List<ContactEntity>

    @Query("DELETE FROM contactEntity WHERE id = :id")
    suspend fun remove(id: String)

    @Query("DELETE FROM contactEntity WHERE contactUserId IN (:contactUserIds)")
    suspend fun removeForUsers(contactUserIds: List<String>)

    @Query("DELETE FROM contactEntity")
    suspend fun clearAll()
}
