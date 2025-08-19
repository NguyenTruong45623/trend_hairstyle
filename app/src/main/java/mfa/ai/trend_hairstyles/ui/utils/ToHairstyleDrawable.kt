package mfa.ai.trend_hairstyles.ui.utils

import mfa.ai.trend_hairstyles.R

fun String.toHairstyleDrawable(): Int? {
    return when(this.lowercase()) {
        "spiky_hair" -> R.drawable.spiky_hair
        "side_part" -> R.drawable.side_part
        "crew_cut" -> R.drawable.crew_cut
        "man_bun" -> R.drawable.man_bun
        "mullet" -> R.drawable.mullet
        "afro" -> R.drawable.afro
        "wavy_hair" -> R.drawable.wavy_hair
        "layered_hair" -> R.drawable.layered_hair
        "lob" -> R.drawable.lob
        "bob_cut" -> R.drawable.bob_cut
        "pixie_cut" -> R.drawable.pixie_cut
        "two_block" -> R.drawable.two_block
        "buzz_cut" -> R.drawable.buzz_cut
        "pompadour" -> R.drawable.pompadour
        "undercut" -> R.drawable.undercut
        else -> null
    }
}