package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [
        CoupleProfile::class,
        MemoryEntity::class,
        MemoryNoteEntity::class,
        LoveNoteEntity::class,
        MilestoneEntity::class,
        WishEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CoupleDatabase : RoomDatabase() {
    abstract fun coupleProfileDao(): CoupleProfileDao
    abstract fun memoryDao(): MemoryDao
    abstract fun memoryNoteDao(): MemoryNoteDao
    abstract fun loveNoteDao(): LoveNoteDao
    abstract fun milestoneDao(): MilestoneDao
    abstract fun wishDao(): WishDao

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (coupleProfileDao().count() > 0) return@withContext

        coupleProfileDao().upsertProfile(CoupleProfile())

        fun daysAgo(days: Int): Long = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -days)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        fun daysFromNow(days: Int): Long = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, days)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val parisId = memoryDao().insert(
            MemoryEntity(
                title = "Matin calme au café de quartier",
                story = "Deux cafés serrés, des croissants encore tièdes et un rayon de soleil qui traversait toute la rue. On avait promis de rester vingt minutes, on a refait le monde jusqu’à midi.",
                location = "Paris, Le Marais",
                dateMillis = daysAgo(5),
                photoRef = "res://img_memory_paris",
                category = MemoryCategory.DAILY.name,
                authorSlot = 1,
                favorite = true,
                createdAt = System.currentTimeMillis() - 500_000L
            )
        )

        val beachId = memoryDao().insert(
            MemoryEntity(
                title = "Nos pas sur le sable doré",
                story = "La plage presque déserte juste avant que le ciel ne devienne rose abricot. L’eau était douce et on a gardé nos chaussures à la main tout le chemin du retour.",
                location = "Côte d’Opale",
                dateMillis = daysAgo(38),
                photoRef = "res://img_memory_beach",
                category = MemoryCategory.TRIP.name,
                authorSlot = 2,
                favorite = true,
                createdAt = System.currentTimeMillis() - 400_000L
            )
        )

        memoryDao().insert(
            MemoryEntity(
                title = "Pique-nique sous les chênes",
                story = "Un plaid en lin, des pêches bien mûres, ton vieil appareil argentique et zéro programme pour tout l’après-midi. Exactement le genre de dimanche qu’on veut garder pour toujours.",
                location = "Vallée de Chevreuse",
                dateMillis = daysAgo(76),
                photoRef = "res://img_memory_picnic",
                category = MemoryCategory.OUTING.name,
                authorSlot = 1,
                favorite = false,
                createdAt = System.currentTimeMillis() - 300_000L
            )
        )

        memoryNoteDao().insert(
            MemoryNoteEntity(
                memoryId = parisId,
                authorSlot = 2,
                text = "Mon petit-déjeuner préféré de toute l’année ♥",
                createdAt = System.currentTimeMillis() - 250_000L
            )
        )
        memoryNoteDao().insert(
            MemoryNoteEntity(
                memoryId = beachId,
                authorSlot = 1,
                text = "On y retourne dès les beaux jours !",
                createdAt = System.currentTimeMillis() - 200_000L
            )
        )

        loveNoteDao().insert(
            LoveNoteEntity(
                authorSlot = 2,
                content = "Merci de rendre même les lundis pluvieux légers comme un dimanche matin. Hâte de te retrouver ce soir.",
                pinned = true,
                likesCount = 3,
                createdAt = System.currentTimeMillis() - 180_000L
            )
        )
        loveNoteDao().insert(
            LoveNoteEntity(
                authorSlot = 1,
                content = "J’ai encore souri toute seule en repensant à notre fou rire devant la boulangerie hier.",
                pinned = false,
                likesCount = 2,
                createdAt = System.currentTimeMillis() - 120_000L
            )
        )

        milestoneDao().insert(
            MilestoneEntity(
                title = "Notre prochain anniversaire",
                dateMillis = daysFromNow(53),
                recurringYearly = true,
                iconKey = "heart"
            )
        )
        milestoneDao().insert(
            MilestoneEntity(
                title = "Week-end à Lisbonne",
                dateMillis = daysFromNow(18),
                recurringYearly = false,
                iconKey = "plane"
            )
        )
        milestoneDao().insert(
            MilestoneEntity(
                title = "Premier dîner dans notre chez-nous",
                dateMillis = daysAgo(124),
                recurringYearly = false,
                iconKey = "home"
            )
        )

        wishDao().insert(
            WishEntity(
                title = "Regarder le lever du soleil sur la mer",
                category = WishCategory.TRAVEL.name,
                completed = true,
                addedBySlot = 1
            )
        )
        wishDao().insert(
            WishEntity(
                title = "Prendre un cours de pâtes fraîches à deux",
                category = WishCategory.FOOD.name,
                completed = false,
                addedBySlot = 2
            )
        )
        wishDao().insert(
            WishEntity(
                title = "Dormir dans une cabane perchée en forêt",
                category = WishCategory.ADVENTURE.name,
                completed = false,
                addedBySlot = 1
            )
        )
        wishDao().insert(
            WishEntity(
                title = "Créer notre mur de photos encadrées",
                category = WishCategory.HOME.name,
                completed = true,
                addedBySlot = 2
            )
        )
    }

    companion object {
        @Volatile
        private var INSTANCE: CoupleDatabase? = null

        fun getInstance(context: Context): CoupleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CoupleDatabase::class.java,
                    "nous_deux_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
