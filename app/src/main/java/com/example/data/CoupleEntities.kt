package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.R

enum class MemoryCategory(val labelRes: Int) {
    TRIP(R.string.category_trip),
    DAILY(R.string.category_daily),
    OUTING(R.string.category_outing),
    CELEBRATION(R.string.category_celebration);

    companion object {
        fun fromName(name: String): MemoryCategory =
            entries.firstOrNull { it.name == name } ?: DAILY
    }
}

enum class WishCategory(val labelRes: Int) {
    TRAVEL(R.string.wish_category_travel),
    FOOD(R.string.wish_category_food),
    HOME(R.string.wish_category_home),
    ADVENTURE(R.string.wish_category_adventure);

    companion object {
        fun fromName(name: String): WishCategory =
            entries.firstOrNull { it.name == name } ?: TRAVEL
    }
}

@Entity(tableName = "couple_profile")
data class CoupleProfile(
    @PrimaryKey val id: Int = 1,
    val partnerOneName: String = "Clara",
    val partnerTwoName: String = "Léo",
    val tagline: String = "Collectionner chaque petit bonheur à deux",
    val anniversaryDateMillis: Long = defaultAnniversaryMillis()
)

private fun defaultAnniversaryMillis(): Long {
    val cal = java.util.Calendar.getInstance()
    cal.add(java.util.Calendar.DAY_OF_YEAR, -1042)
    cal.set(java.util.Calendar.HOUR_OF_DAY, 12)
    cal.set(java.util.Calendar.MINUTE, 0)
    cal.set(java.util.Calendar.SECOND, 0)
    cal.set(java.util.Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val story: String,
    val location: String = "",
    val dateMillis: Long,
    val photoRef: String? = null,
    val category: String = MemoryCategory.DAILY.name,
    val authorSlot: Int = 1, // 1 = partnerOne, 2 = partnerTwo
    val favorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "memory_notes",
    foreignKeys = [
        ForeignKey(
            entity = MemoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["memoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("memoryId")]
)
data class MemoryNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val memoryId: Long,
    val authorSlot: Int = 1,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "love_notes")
data class LoveNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val authorSlot: Int = 1,
    val content: String,
    val pinned: Boolean = false,
    val likesCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "milestones")
data class MilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val dateMillis: Long,
    val recurringYearly: Boolean = false,
    val iconKey: String = "heart", // heart, plane, home, cake, star
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishes")
data class WishEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val category: String = WishCategory.TRAVEL.name,
    val completed: Boolean = false,
    val addedBySlot: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)
