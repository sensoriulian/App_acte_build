package ro.sensoriulian.expirari.data

import androidx.annotation.StringRes
import ro.sensoriulian.expirari.R

data class DocTemplate(
    val key: String,
    @StringRes val nameRes: Int,
    val category: DocumentCategory,
    val defaultMonths: Int
)

object Templates {
    val all = listOf(
        DocTemplate("rca", R.string.tpl_rca, DocumentCategory.AUTO, 12),
        DocTemplate("itp", R.string.tpl_itp, DocumentCategory.AUTO, 12),
        DocTemplate("rovinieta", R.string.tpl_rovinieta, DocumentCategory.AUTO, 12),
        DocTemplate("casco", R.string.tpl_casco, DocumentCategory.AUTO, 12),
        DocTemplate("trusa", R.string.tpl_trusa, DocumentCategory.AUTO, 24),
        DocTemplate("ci", R.string.tpl_ci, DocumentCategory.ACTE, 120),
        DocTemplate("permis", R.string.tpl_permis, DocumentCategory.ACTE, 120),
        DocTemplate("pasaport", R.string.tpl_pasaport, DocumentCategory.ACTE, 120),
        DocTemplate("card", R.string.tpl_card, DocumentCategory.CARDURI, 48)
    )

    fun byCategory(c: DocumentCategory) = all.filter { it.category == c }
}
