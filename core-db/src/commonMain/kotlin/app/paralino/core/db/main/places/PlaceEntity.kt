package app.paralino.core.db.main.places

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Ignore
import androidx.room3.PrimaryKey
import app.paralino.core.models.base.GroupOrSpaceId
import app.paralino.core.models.base.asGroupOrSpaceId

@Entity(tableName = "placeEntity")
data class PlaceEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "groupId") val groupId: String,
    @ColumnInfo(name = "ownerUserId") val ownerUserId: String,
    @ColumnInfo(name = "groupKeyVersion") val groupKeyVersion: Long,
    @ColumnInfo(name = "userKeyVersion") val userKeyVersion: Long?,
    @ColumnInfo(name = "privatePlace") val privatePlace: Boolean,
    @ColumnInfo(name = "isInPersonalSpace") val isInPersonalSpace: Boolean,
    @ColumnInfo(name = "data") val data: String,
    @ColumnInfo(name = "eventKeys") val eventKeys: String,
    @ColumnInfo(name = "imagePath", defaultValue = "NULL") val imagePath: String?,
) {
    @Ignore
    val groupOrSpaceId: GroupOrSpaceId = if (isInPersonalSpace) {
        GroupOrSpaceId.groupPersonalDevicesId.asGroupOrSpaceId()
    } else {
        groupId.asGroupOrSpaceId()
    }
}
