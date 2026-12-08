package ro.sensoriulian.expirari.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

enum class DocumentCategory { AUTO, ACTE, CARDURI, CASA, ALTELE }

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,                    // ex: "RCA Auto", "Card Bancar BT"
    val subtitle: String = "",            // ex: "B 123 ABC" sau "**** 4821"
    val category: DocumentCategory,
    val templateKey: String = "",         // rca, itp, ci, card ...
    val issueDateMillis: Long? = null,    // opțional, pentru bara de progres
    val expiryDateMillis: Long,           // data expirării (miezul nopții, ora locală)
    val leadWeeksBefore: Int = 6,         // prima alertă cu N săptămâni înainte
    val repeatIntervalDays: Int = 14,     // recurență
    val notifyHour: Int = 9,
    val notifyMinute: Int = 0,
    val isArchived: Boolean = false,      // true după reînnoire (Istoric)
    val renewedAtMillis: Long? = null,
    val lastNotifiedMillis: Long? = null,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val owner: String = "",               // persoană / vehicul (ex. "Andrei", "Logan")
    val cost: Double? = null,             // cost plătit pentru acest termen (lei)
    val photoFront: String? = null,       // fișier în filesDir/photos
    val photoBack: String? = null
)

class Converters {
    @TypeConverter
    fun fromCategory(c: DocumentCategory): String = c.name

    @TypeConverter
    fun toCategory(s: String): DocumentCategory =
        runCatching { DocumentCategory.valueOf(s) }.getOrDefault(DocumentCategory.ALTELE)
}
