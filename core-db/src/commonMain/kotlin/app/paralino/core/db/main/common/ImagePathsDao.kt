package app.paralino.core.db.main.common

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

private const val ALL_IMAGE_PATHS = """
    SELECT imagePath FROM groupEntity WHERE imagePath IS NOT NULL
    UNION SELECT imagePath FROM memberEntity WHERE imagePath IS NOT NULL
    UNION SELECT imagePath FROM placeEntity WHERE imagePath IS NOT NULL
    UNION SELECT imagePath FROM personalCodeEntity WHERE imagePath IS NOT NULL
    UNION SELECT user_data_imagePath FROM userEntity WHERE user_data_imagePath IS NOT NULL
    UNION SELECT imagePath FROM contactEntity WHERE imagePath IS NOT NULL
"""

@Dao
interface ImagePathsDao {

    // every image path referenced by any row
    @Query(ALL_IMAGE_PATHS)
    fun observeAll(): Flow<List<String>>

    @Query(ALL_IMAGE_PATHS)
    suspend fun getAll(): List<String>
}
