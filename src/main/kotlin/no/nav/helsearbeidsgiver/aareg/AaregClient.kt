package no.nav.helsearbeidsgiver.aareg

import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.contentType
import no.nav.helsearbeidsgiver.utils.cache.LocalCache
import no.nav.helsearbeidsgiver.utils.collection.mapKeysNotNull
import no.nav.helsearbeidsgiver.utils.wrapper.Orgnr

/** [API Swagger](https://aareg-services.intern.dev.nav.no/swagger-ui/index.html?urls.primaryName=aareg.api.v2). */
class AaregClient(
    baseUrl: String,
    cacheConfig: LocalCache.Config,
    private val getAccessToken: () -> String,
) {
    private val url = "$baseUrl/api/v2/arbeidstaker/arbeidsforholdoversikt?arbeidsforholdstatus=AVSLUTTET,AKTIV"
    private val httpClient = createHttpClient()
    private val cache = LocalCache<ArbeidsforholdOversikt>(cacheConfig)

    suspend fun hentAnsettelsesperioder(fnr: String): Map<Orgnr, Set<Periode>> =
        hentArbeidsforholdPerOrgnr(fnr)
            .mapValues { (_, arbeidsforholdListe) ->
                arbeidsforholdListe
                    .map { Periode(fom = it.startdato, tom = it.sluttdato) }
                    .toSet()
            }

    suspend fun hentAnsettelsesforhold(fnr: String): Map<Orgnr, List<Ansettelsesforhold>> =
        hentArbeidsforholdPerOrgnr(fnr)
            .mapValues { (_, arbeidsforholdListe) ->
                arbeidsforholdListe
                    .map {
                        Ansettelsesforhold(
                            startdato = it.startdato,
                            sluttdato = it.sluttdato,
                            yrkeskode = it.yrke.kode,
                            yrkesbeskrivelse = it.yrke.beskrivelse,
                            stillingsprosent = it.avtaltStillingsprosent,
                        )
                    }
            }

    private suspend fun hentArbeidsforholdPerOrgnr(fnr: String): Map<Orgnr, List<Arbeidsforhold>> =
        cache
            .getOrPut(fnr) {
                httpClient
                    .get(url) {
                        contentType(ContentType.Application.Json)
                        bearerAuth(getAccessToken())
                        header("Nav-Personident", fnr)
                    }.body<ArbeidsforholdOversikt>()
            }.arbeidsforholdoversikter
            .groupBy { it.arbeidssted.organisasjonsnummer() }
            .mapKeysNotNull {
                if (it != null && Orgnr.erGyldig(it)) {
                    Orgnr(it)
                } else {
                    null
                }
            }
}
