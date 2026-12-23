@file:UseSerializers(LocalDateSerializer::class)

package no.nav.helsearbeidsgiver.aareg

import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import no.nav.helsearbeidsgiver.utils.json.serializer.LocalDateSerializer
import java.time.LocalDate

@Serializable
internal data class ArbeidsforholdOversikt(
    val arbeidsforholdoversikter: List<Arbeidsforhold>,
)

@Serializable
internal data class Arbeidsforhold(
    val arbeidssted: Arbeidssted,
    val startdato: LocalDate,
    val sluttdato: LocalDate? = null,
    val yrke: Yrke,
    val avtaltStillingsprosent: Double? = null,
)

@Serializable
internal data class Yrke(
    val kode: String,
    val beskrivelse: String? = null,
)

@Serializable
internal data class Arbeidssted(
    private val type: String,
    private val identer: List<Ident>,
) {
    companion object {
        const val TYPE_UNDERENHET = "Underenhet"
    }

    fun organisasjonsnummer(): String? =
        if (type == TYPE_UNDERENHET) {
            identer
                .firstOrNull { it.type == Ident.TYPE_ORGANISASJONSNUMMER }
                ?.ident
        } else {
            null
        }
}

@Serializable
internal data class Ident(
    val type: String,
    val ident: String,
) {
    companion object {
        const val TYPE_ORGANISASJONSNUMMER = "ORGANISASJONSNUMMER"
    }
}
