package app.paralino.core.db.main.groups

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "contactEntity")
data class ContactEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "ownerUserId") val ownerUserId: String,
    @ColumnInfo(name = "contactUserId") val contactUserId: String,
    @ColumnInfo(name = "groupId") val groupId: String,
    @ColumnInfo(name = "data") val data: String,
    @ColumnInfo(name = "userKeyVersion") val userKeyVersion: Long,
    @ColumnInfo(name = "imagePath") val imagePath: String?,
)
