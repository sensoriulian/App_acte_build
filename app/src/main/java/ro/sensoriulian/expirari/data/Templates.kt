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
        DocTemplate("revizie", R.string.tpl_revizie, DocumentCategory.AUTO, 12),
        DocTemplate("ci", R.string.tpl_ci, DocumentCategory.ACTE, 120),
        DocTemplate("permis", R.string.tpl_permis, DocumentCategory.ACTE, 120),
        DocTemplate("pasaport", R.string.tpl_pasaport, DocumentCategory.ACTE, 120),
        DocTemplate("card", R.string.tpl_card, DocumentCategory.CARDURI, 48),
        DocTemplate("pad", R.string.tpl_pad, DocumentCategory.CASA, 12),
        DocTemplate("locuinta", R.string.tpl_locuinta, DocumentCategory.CASA, 12),
        DocTemplate("iscir", R.string.tpl_iscir, DocumentCategory.CASA, 24),
        DocTemplate("gaze_verif", R.string.tpl_gaze_verif, DocumentCategory.CASA, 24),
        DocTemplate("gaze_rev", R.string.tpl_gaze_rev, DocumentCategory.CASA, 120),
        DocTemplate("garantie", R.string.tpl_garantie, DocumentCategory.ALTELE, 24),
        DocTemplate("abonament", R.string.tpl_abonament, DocumentCategory.ALTELE, 12)
    )

    fun byCategory(c: DocumentCategory) = all.filter { it.category == c }
}
