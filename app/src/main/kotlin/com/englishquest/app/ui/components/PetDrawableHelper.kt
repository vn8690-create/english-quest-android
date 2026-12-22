package com.englishquest.app.ui.components

import androidx.annotation.DrawableRes
import com.englishquest.app.R
import com.englishquest.core.model.PetSpecies

@DrawableRes
fun petDrawableRes(species: PetSpecies): Int = when (species) {
    PetSpecies.MOCHI -> R.drawable.pet_mochi
    PetSpecies.BOBA -> R.drawable.pet_boba
    PetSpecies.PIKO -> R.drawable.pet_piko
}
