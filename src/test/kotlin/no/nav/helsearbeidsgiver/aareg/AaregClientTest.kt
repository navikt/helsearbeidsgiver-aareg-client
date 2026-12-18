package no.nav.helsearbeidsgiver.aareg

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrowExactly
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.maps.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.JsonConvertException
import kotlinx.coroutines.test.runTest
import no.nav.helsearbeidsgiver.utils.json.toJson
import no.nav.helsearbeidsgiver.utils.test.date.april
import no.nav.helsearbeidsgiver.utils.test.date.januar
import no.nav.helsearbeidsgiver.utils.test.date.juli
import no.nav.helsearbeidsgiver.utils.test.date.juni
import no.nav.helsearbeidsgiver.utils.test.date.mars
import no.nav.helsearbeidsgiver.utils.test.date.september
import no.nav.helsearbeidsgiver.utils.test.wrapper.genererGyldig
import no.nav.helsearbeidsgiver.utils.wrapper.Fnr
import no.nav.helsearbeidsgiver.utils.wrapper.Orgnr

class AaregClientTest :
    FunSpec({

        test("hentAnsettelsesperioder gir ikke-tom liste med perioder") {
            val mockAaregClient = mockAaregClient(HttpStatusCode.OK to MockResponse.arbeidsforholdOversikt)

            val response = mockAaregClient.hentAnsettelsesperioder(Fnr.genererGyldig().verdi)

            val expectedAnsettelsesperioder =
                mapOf(
                    Orgnr("910825518") to
                        setOf(
                            Periode(fom = 1.januar(2014), tom = null),
                        ),
                    Orgnr("972674818") to
                        setOf(
                            Periode(fom = 1.januar(2020), tom = null),
                        ),
                    Orgnr("896929119") to
                        setOf(
                            Periode(fom = 15.mars(2012), tom = null),
                        ),
                    Orgnr("824771332") to
                        setOf(
                            Periode(fom = 1.januar(2020), tom = 30.april(2021)),
                            Periode(fom = 10.mars(2022), tom = 4.juli(2022)),
                        ),
                )

            response shouldContainExactly expectedAnsettelsesperioder
        }

        test("hentAnsettelsesperioder filtrerer ut arbeidsforhold der arbeidsgiver ikke har gyldig orgnr") {
            val orgnr = Orgnr.genererGyldig()
            val arbeidsforholdOversikt =
                ArbeidsforholdOversikt(
                    arbeidsforholdoversikter =
                        listOf(
                            mockArbeidsforhold(orgnr),
                            mockArbeidsforhold().medPersonArbeidssted(),
                        ),
                )

            val mockAaregClient = mockAaregClient(HttpStatusCode.OK to arbeidsforholdOversikt.toJson(ArbeidsforholdOversikt.serializer()).toString())

            val response = mockAaregClient.hentAnsettelsesperioder(Fnr.genererGyldig().verdi)

            val expectedAnsettelsesperioder =
                mapOf(
                    orgnr to
                        setOf(
                            Periode(3.januar(2021), 7.september(2021)),
                        ),
                )

            response shouldContainExactly expectedAnsettelsesperioder
        }

        test("hentAnsettelsesforhold gir ikke-tom liste med ansettelsesinfo") {
            val mockAaregClient = mockAaregClient(HttpStatusCode.OK to MockResponse.arbeidsforholdOversikt)

            val response = mockAaregClient.hentAnsettelsesforhold(Fnr.genererGyldig().verdi)

            val expectedAnsettelsesforhold =
                mapOf(
                    Orgnr("910825518") to
                        listOf(
                            Ansettelsesforhold(
                                startdato = 1.januar(2014),
                                sluttdato = null,
                                yrkeskode = "1231119",
                                yrkesbeskrivelse = "KONTORLEDER",
                                stillingsprosent = 100.0,
                            ),
                        ),
                    Orgnr("972674818") to
                        listOf(
                            Ansettelsesforhold(
                                startdato = 1.januar(2020),
                                sluttdato = null,
                                yrkeskode = "1233101",
                                yrkesbeskrivelse = "ABONNEMENTSJEF",
                                stillingsprosent = 100.0,
                            ),
                        ),
                    Orgnr("896929119") to
                        listOf(
                            Ansettelsesforhold(
                                startdato = 15.mars(2012),
                                sluttdato = null,
                                yrkeskode = "6411104",
                                yrkesbeskrivelse = "FISKER",
                                stillingsprosent = 100.0,
                            ),
                        ),
                    Orgnr("824771332") to
                        listOf(
                            Ansettelsesforhold(
                                startdato = 1.januar(2020),
                                sluttdato = 30.april(2021),
                                yrkeskode = "1210160",
                                yrkesbeskrivelse = "STYREMEDLEM",
                                stillingsprosent = 0.0,
                            ),
                            Ansettelsesforhold(
                                startdato = 10.mars(2022),
                                sluttdato = 4.juli(2022),
                                yrkeskode = "9120105",
                                yrkesbeskrivelse = "DOKTOR PROKTOR",
                                stillingsprosent = 45.0,
                            ),
                        ),
                )

            response shouldContainExactly expectedAnsettelsesforhold
        }

        test("hentAnsettelsesforhold filtrerer ut arbeidsforhold der arbeidsgiver ikke har gyldig orgnr") {
            val orgnr = Orgnr.genererGyldig()
            val arbeidsforholdOversikt =
                ArbeidsforholdOversikt(
                    arbeidsforholdoversikter =
                        listOf(
                            mockArbeidsforhold(orgnr),
                            mockArbeidsforhold(orgnr).medPersonArbeidssted(),
                        ),
                )

            val mockAaregClient = mockAaregClient(HttpStatusCode.OK to arbeidsforholdOversikt.toJson(ArbeidsforholdOversikt.serializer()).toString())

            val response = mockAaregClient.hentAnsettelsesforhold(Fnr.genererGyldig().verdi)

            val expectedAnsettelsesforhold =
                mapOf(
                    orgnr to
                        listOf(
                            Ansettelsesforhold(
                                startdato = 3.januar(2021),
                                sluttdato = 7.september(2021),
                                yrkeskode = "45774",
                                yrkesbeskrivelse = "Mekker",
                                stillingsprosent = 92.3,
                            ),
                        ),
                )

            response shouldContainExactly expectedAnsettelsesforhold
        }

        test("kaster exception ved uventet JSON") {
            val mockAaregClient = mockAaregClient(HttpStatusCode.OK to MockResponse.error)

            shouldThrowExactly<JsonConvertException> {
                mockAaregClient.hentAnsettelsesperioder(Fnr.genererGyldig().verdi)
            }
        }

        test("feiler ved 4xx-feil") {
            val mockAaregClient = mockAaregClient(HttpStatusCode.BadRequest to "")

            val e =
                shouldThrowExactly<ClientRequestException> {
                    mockAaregClient.hentAnsettelsesperioder(Fnr.genererGyldig().verdi)
                }

            e.response.status shouldBe HttpStatusCode.BadRequest
        }

        test("lykkes ved færre 5xx-feil enn max retries (3)") {
            val mockAaregClient =
                mockAaregClient(
                    HttpStatusCode.InternalServerError to "",
                    HttpStatusCode.InternalServerError to "",
                    HttpStatusCode.InternalServerError to "",
                    HttpStatusCode.OK to MockResponse.arbeidsforholdOversikt,
                )

            runTest {
                shouldNotThrowAny {
                    mockAaregClient.hentAnsettelsesperioder(Fnr.genererGyldig().verdi)
                }
            }
        }

        test("feiler ved flere 5xx-feil enn max retries (3)") {
            val mockAaregClient =
                mockAaregClient(
                    HttpStatusCode.InternalServerError to "",
                    HttpStatusCode.InternalServerError to "",
                    HttpStatusCode.InternalServerError to "",
                    HttpStatusCode.InternalServerError to "",
                )

            runTest {
                val e =
                    shouldThrowExactly<ServerResponseException> {
                        mockAaregClient.hentAnsettelsesperioder(Fnr.genererGyldig().verdi)
                    }

                e.response.status shouldBe HttpStatusCode.InternalServerError
            }
        }

        test("kall feiler og prøver på nytt ved timeout") {
            // TODO: runTest skipper ikke delay i mock-klienten, så denne testen tar 3*10 sekunder å kjøre inntil vi finner en skikkelig løsning
            val mockAaregClient =
                mockAaregClient(
                    HttpStatusCode.OK to "timeout",
                    HttpStatusCode.OK to "timeout",
                    HttpStatusCode.OK to "timeout",
                    HttpStatusCode.OK to MockResponse.arbeidsforholdOversikt,
                )
            runTest {
                shouldNotThrowAny {
                    mockAaregClient.hentAnsettelsesperioder(Fnr.genererGyldig().verdi)
                }
            }
        }
    })

private fun mockArbeidsforhold(orgnr: Orgnr = Orgnr.genererGyldig()): Arbeidsforhold =
    Arbeidsforhold(
        arbeidssted =
            Arbeidssted(
                type = Arbeidssted.TYPE_UNDERENHET,
                identer =
                    listOf(
                        Ident(
                            type = Ident.TYPE_ORGANISASJONSNUMMER,
                            ident = orgnr.verdi,
                        ),
                    ),
            ),
        startdato = 3.januar(2021),
        sluttdato = 7.september(2021),
        yrke =
            Yrke(
                kode = "45774",
                beskrivelse = "Mekker",
            ),
        avtaltStillingsprosent = 92.3,
    )

private fun Arbeidsforhold.medPersonArbeidssted(): Arbeidsforhold =
    copy(
        arbeidssted =
            Arbeidssted(
                type = "Person",
                identer =
                    listOf(
                        Ident(
                            type = "FOLKEREGISTERIDENT",
                            ident = Fnr.genererGyldig().toString(),
                        ),
                    ),
            ),
        startdato = 8.juni(2021),
        sluttdato = 8.juli(2021),
    )
