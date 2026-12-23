package com.callbackdev.passo.feature.ways

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.designsystem.components.SessionCardTags
import com.callbackdev.passo.core.designsystem.components.continentMapRatio
import com.callbackdev.passo.core.designsystem.theme.PassoTheme
import com.callbackdev.passo.core.domain.ways.Continents
import com.callbackdev.passo.core.domain.ways.WayProjection
import com.callbackdev.passo.core.domain.ways.WayStartChoice
import com.callbackdev.passo.core.domain.ways.Ways
import com.callbackdev.passo.core.model.Continent
import com.callbackdev.passo.core.model.SessionVoice
import com.callbackdev.passo.core.model.WayId
import com.callbackdev.passo.core.model.WayKind
import com.callbackdev.passo.core.testing.assertAccessible
import com.callbackdev.passo.core.testing.walkPage
import com.callbackdev.passo.core.testing.writeScreenshot
import com.callbackdev.passo.core.tracking.VoiceAvailability
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/** The Ways (PLANNING.md §11 Phase 11), drawn from made-up days rather than a database. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rUS-w411dp-h891dp-xxhdpi")
class WaysScreenTest {
    @get:Rule val compose = createComposeRule()

    private fun showList(
        state: WaysUiState = WaysSamples.state(),
        dark: Boolean = false,
        onOpenContinent: (Continent) -> Unit = {},
        onOpen: (WayId, Long?) -> Unit = {
                _,
                _,
            ->
        },
    ) {
        compose.setContent {
            PassoTheme(darkTheme = dark) {
                WaysScreen(state, onBack = {}, onOpenWay = onOpen, onOpenContinent = onOpenContinent)
            }
        }
        compose.waitForIdle()
    }

    private fun showContinent(
        continent: Continent,
        state: WaysUiState = WaysSamples.state(),
        dark: Boolean = false,
        onOpen: (WayId, Long?) -> Unit = {
                _,
                _,
            ->
        },
    ) {
        compose.setContent {
            PassoTheme(darkTheme = dark) { ContinentScreen(state, continent, onBack = {}, onOpenWay = onOpen) }
        }
        compose.waitForIdle()
    }

    private fun showWay(
        way: WayId,
        journeyId: Long? = null,
        state: WaysUiState = WaysSamples.state(),
        dark: Boolean = false,
        actions: WayActions = WayActions(),
    ) {
        compose.setContent {
            PassoTheme(darkTheme = dark) { WayScreen(state, way, journeyId, onBack = {}, actions = actions) }
        }
        compose.waitForIdle()
    }

    private fun snapshot(name: String) {
        compose.waitForIdle()
        compose.assertAccessible()
        compose.writeScreenshot(name)
    }

    private fun showAtCities(state: WaysUiState) {
        compose.setContent {
            PassoTheme {
                WaysScreen(state, onBack = {}, onOpenWay = { _, _ -> }, onOpenContinent = {}, atCities = true)
            }
        }
        compose.waitForIdle()
    }

    /**
     * The cities' header stands at the top of the list: at its very top where the page below it
     * fills the screen, a little lower where it does not, since a list ends at the screen's foot.
     * Either way the ways above it are out of sight.
     */
    private fun assertCitiesAtTop() {
        val list = compose.onNodeWithTag(WaysTags.LIST).getBoundsInRoot()
        val header = compose.onNodeWithTag(WaysTags.CITIES_HEADER).assertIsDisplayed().getBoundsInRoot()
        assertThat(header.top - list.top).isLessThan((list.bottom - list.top) / 5)
        compose.onNodeWithText("Walk a long way or a city", substring = true).assertIsNotDisplayed()
    }

    @Test
    fun `opened by the door to the city walks, the page starts at the cities`() {
        showAtCities(WaysSamples.state())
        assertCitiesAtTop()
        compose.onNodeWithTag(WaysTags.CITIES).assertIsDisplayed()
        snapshot("ways_at_cities")
    }

    @Test
    fun `at the cities with no way under way too, the ways a swipe up`() {
        showAtCities(WaysSamples.state(active = null))
        assertCitiesAtTop()
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.catalogue(Continent.EUROPE)))
        compose.onNodeWithTag(WaysTags.catalogue(Continent.EUROPE)).assertIsDisplayed()
    }

    @Test
    fun `the way under way leads the page, with where the reader stands`() {
        showList()
        compose.onNodeWithTag(WaysTags.ACTIVE).assertIsDisplayed()
        compose.onNodeWithText("Past Monteriggioni").assertIsDisplayed()
        compose.onNodeWithText("km to Rome", substring = true).assertIsDisplayed()
        snapshot("ways")
    }

    @Test
    fun `each way opens its page, and a finished way is kept`() {
        var opened: Pair<WayId, Long?>? = null
        showList(onOpen = { way, journey -> opened = way to journey })
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.way(WayId.CAMINO_FRANCES)))
        compose.onNodeWithTag(WaysTags.way(WayId.CAMINO_FRANCES)).performClick()
        assertThat(opened).isEqualTo(WayId.CAMINO_FRANCES to null)
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.YOURS))
        // The year once, with the day it ended.
        compose.onNodeWithText("Walked from Sep 1 to", substring = true).assertExists()
        compose.onNodeWithText("Sep 1, 2025", substring = true).assertDoesNotExist()
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.CREDIT))
        compose.onNodeWithText("OpenStreetMap contributors", substring = true).assertExists()
        snapshot("ways_catalogue")
    }

    @Test
    fun `the ways are grouped by continent, each by its length`() {
        showList(state = WaysSamples.state(active = null))
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.catalogue(Continent.EUROPE)))
        compose.onNode(hasText("Europe") and isHeading()).assertIsDisplayed()
        fun tops(continent: Continent) = Ways.waysIn(continent).map {
            compose.onNode(
                hasTestTag(WaysTags.way(it.id)) and hasAnyAncestor(hasTestTag(WaysTags.catalogue(continent))),
            )
                .getBoundsInRoot().top.value
        }
        val europe = tops(Continent.EUROPE)
        assertThat(europe).hasSize(5)
        assertThat(europe).isInStrictOrder()
        assertThat(Ways.waysIn(Continent.EUROPE).first().id).isEqualTo(WayId.VIA_DEGLI_DEI)
        snapshot("ways_by_continent")
        // Beyond Europe (Phase 14): the Inca Trail and the John Muir Trail under the Americas, the
        // Kumano Kodō and the Great Ocean Walk under Asia and Oceania, Kilimanjaro under Africa.
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.catalogue(Continent.AMERICAS)))
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.way(WayId.JOHN_MUIR_TRAIL)))
        compose.onNode(hasText("The Americas") and isHeading()).assertIsDisplayed()
        val americas = tops(Continent.AMERICAS)
        assertThat(americas).hasSize(2)
        assertThat(americas).isInStrictOrder()
        snapshot("ways_americas")
        compose.onNodeWithTag(WaysTags.LIST)
            .performScrollToNode(hasTestTag(WaysTags.catalogue(Continent.ASIA_OCEANIA)))
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.way(WayId.GREAT_OCEAN_WALK)))
        compose.onNode(hasText("Asia and Oceania") and isHeading()).assertIsDisplayed()
        val beyond = tops(Continent.ASIA_OCEANIA)
        assertThat(beyond).hasSize(2)
        assertThat(beyond).isInStrictOrder()
        snapshot("ways_beyond_europe")
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.catalogue(Continent.AFRICA)))
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.way(WayId.KILIMANJARO)))
        compose.onNode(hasText("Africa") and isHeading()).assertIsDisplayed()
        val africa = tops(Continent.AFRICA)
        assertThat(africa).hasSize(1)
        // Every continent of the cities now has its group, in the cities' order, and every way is in one.
        assertThat(europe.size + americas.size + beyond.size + africa.size).isEqualTo(Ways.all.size)
        val groups = Continent.entries.map {
            compose.onNodeWithTag(WaysTags.catalogue(it)).assertExists()
            tops(it).first()
        }
        assertThat(groups).isInStrictOrder()
        snapshot("ways_africa")
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size on a small phone, the ways' groups still read`() {
        showList(state = WaysSamples.state(active = null))
        compose.walkPage(hasTestTag(WaysTags.LIST), "ways_large_text", maxScreens = 10)
    }

    @Test
    fun `the Camino Portugués, the fifth way, is listed by its length`() {
        var opened: Pair<WayId, Long?>? = null
        showList(onOpen = { way, journey -> opened = way to journey })
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.way(WayId.CAMINO_PORTUGUES)))
        compose.onNodeWithText("One of the Caminos de Santiago, from Porto", substring = true).assertExists()
        compose.onNodeWithTag(WaysTags.way(WayId.CAMINO_PORTUGUES)).performClick()
        assertThat(opened).isEqualTo(WayId.CAMINO_PORTUGUES to null)
    }

    @Test
    fun `the Camino Portugués from Porto, drawn over Portugal and Galicia`() {
        showWay(WayId.CAMINO_PORTUGUES, state = WaysSamples.state(active = null))
        compose.onNodeWithText("Camino Portugués").assertIsDisplayed()
        snapshot("way_portugues")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Barcelos"))
        compose.onNodeWithText("a roast cock stood up", substring = true).assertExists()
        snapshot("way_portugues_stages")
    }

    @Test
    fun `a way under way shows the map, the stamps and the stages`() {
        showWay(WayId.VIA_FRANCIGENA)
        compose.onNodeWithText("Past Monteriggioni").assertIsDisplayed()
        snapshot("way")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasTestTag(WaysTags.STAMPS))
        snapshot("way_stamps")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Siena"))
        compose.onNodeWithText("Siena’s Piazza del Campo", substring = true).assertExists()
        snapshot("way_stages")
    }

    @Test
    fun `a way not started says what it would take and where a start would place the reader`() {
        var started: Pair<WayStartChoice, LocalDate?>? = null
        showWay(
            WayId.VIA_FRANCIGENA,
            state = WaysSamples.state(active = null),
            actions = WayActions(start = { choice, day -> started = choice to day }),
        )
        compose.onNodeWithText("at your usual pace", substring = true, ignoreCase = true).assertExists()
        snapshot("way_preview")
        compose.onNodeWithTag(WaysTags.START).performClick()
        compose.onNodeWithText("From 1 January").assertIsDisplayed()
        compose.onNodeWithText("You would already be past", substring = true).assertExists()
        snapshot("way_start")
        compose.onNodeWithText("From 1 January").performClick()
        compose.onNodeWithText("Start").performClick()
        assertThat(started).isEqualTo(WayStartChoice.THIS_YEAR to null)
    }

    @Test
    fun `one way at a time`() {
        showWay(WayId.CAMINO_FRANCES)
        compose.onNodeWithText("You are walking the Via Francigena", substring = true).assertExists()
        compose.onNodeWithTag(WaysTags.START).assertIsNotEnabled()
    }

    @Test
    fun `leaving asks first`() {
        var left: Long? = null
        showWay(WayId.VIA_FRANCIGENA, actions = WayActions(leave = { left = it }))
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasTestTag(WaysTags.LEAVE))
        compose.onNodeWithTag(WaysTags.LEAVE).performClick()
        compose.onNodeWithText("Leave this way?").assertIsDisplayed()
        snapshot("way_leave")
        compose.onNodeWithText("Leave").performClick()
        assertThat(left).isEqualTo(WaysSamples.francigena.id)
    }

    @Test
    fun `a finished way says when it was walked`() {
        showWay(WayId.VIA_DEGLI_DEI, journeyId = WaysSamples.dei.id)
        compose.onNodeWithText("Arrived in Florence").assertIsDisplayed()
        compose.onNodeWithText("days, from Sep 1, 2025", substring = true).assertExists()
        snapshot("way_finished")
    }

    @Test
    fun `the ways in the dark`() {
        showWay(WayId.VIA_FRANCIGENA, dark = true)
        snapshot("way_dark")
    }

    @Test
    fun `the Via di Francesco, down the Tiber's valley to Rome`() {
        showWay(WayId.VIA_DI_FRANCESCO, state = WaysSamples.state(active = null))
        compose.onNodeWithText("Via di Francesco").assertIsDisplayed()
        snapshot("way_francesco")
    }

    @Test
    fun `the French Way, across the rivers of the north of Spain, in the dark`() {
        showWay(WayId.CAMINO_FRANCES, state = WaysSamples.state(active = null), dark = true)
        snapshot("way_frances_dark")
    }

    @Test
    fun `the Kumano Kodō, from Takijiri-ōji over the mountains to Nachi`() {
        showWay(WayId.KUMANO_KODO, state = WaysSamples.state(active = null))
        compose.onNodeWithText("Kumano Kodō").assertIsDisplayed()
        snapshot("way_kumano")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Kumano Hongū Taisha"))
        compose.onNodeWithText("the largest torii in the world", substring = true).assertExists()
        snapshot("way_kumano_stages")
    }

    @Test
    fun `the Kumano Kodō in the dark`() {
        showWay(WayId.KUMANO_KODO, state = WaysSamples.state(active = null), dark = true)
        snapshot("way_kumano_dark")
    }

    @Test
    fun `the Great Ocean Walk, along the coast to the Twelve Apostles`() {
        showWay(WayId.GREAT_OCEAN_WALK, state = WaysSamples.state(active = null))
        compose.onNodeWithText("Great Ocean Walk").assertIsDisplayed()
        snapshot("way_great_ocean")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Cape Otway"))
        compose.onNodeWithText("the second built on the Australian mainland", substring = true).assertExists()
        snapshot("way_great_ocean_stages")
    }

    @Test
    fun `the Great Ocean Walk in the dark`() {
        showWay(WayId.GREAT_OCEAN_WALK, state = WaysSamples.state(active = null), dark = true)
        snapshot("way_great_ocean_dark")
    }

    @Test
    fun `the Inca Trail, from Km 82 over the pass to Machu Picchu`() {
        showWay(WayId.INCA_TRAIL, state = WaysSamples.state(active = null))
        compose.onNodeWithText("Inca Trail").assertIsDisplayed()
        snapshot("way_inca")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Warmiwañusqa"))
        compose.onNodeWithText("whose name means «dead woman»", substring = true).assertExists()
        snapshot("way_inca_stages")
    }

    @Test
    fun `the Inca Trail in the dark`() {
        showWay(WayId.INCA_TRAIL, state = WaysSamples.state(active = null), dark = true)
        snapshot("way_inca_dark")
    }

    @Test
    fun `the John Muir Trail, from Yosemite Valley to Mount Whitney`() {
        showWay(WayId.JOHN_MUIR_TRAIL, state = WaysSamples.state(active = null))
        compose.onNodeWithText("John Muir Trail").assertIsDisplayed()
        snapshot("way_john_muir")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Forester Pass"))
        compose.onNodeWithText("the highest point of the Pacific Crest Trail", substring = true).assertExists()
        snapshot("way_john_muir_stages")
    }

    @Test
    fun `the John Muir Trail in the dark`() {
        showWay(WayId.JOHN_MUIR_TRAIL, state = WaysSamples.state(active = null), dark = true)
        snapshot("way_john_muir_dark")
    }

    @Test
    fun `Kilimanjaro, up by Machame to Uhuru Peak and down by Mweka`() {
        showWay(WayId.KILIMANJARO, state = WaysSamples.state(active = null))
        compose.onNodeWithText("Kilimanjaro").assertIsDisplayed()
        snapshot("way_kilimanjaro")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Uhuru Peak"))
        compose.onNodeWithText("the highest point in Africa", substring = true).assertExists()
        snapshot("way_kilimanjaro_stages")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Mweka Gate"))
        snapshot("way_kilimanjaro_down")
    }

    @Test
    fun `Kilimanjaro in the dark`() {
        showWay(WayId.KILIMANJARO, state = WaysSamples.state(active = null), dark = true)
        snapshot("way_kilimanjaro_dark")
    }

    @Test
    fun `a hyphenated name that fits its line keeps its hyphens whole`() {
        showWay(WayId.CAMINO_FRANCES, state = WaysSamples.state(active = null))
        compose.onNodeWithText("One of the Caminos de Santiago, from Saint-Jean-Pied-de-Port").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 2f)
    fun `a hyphenated name wider than its line breaks at a hyphen, never inside a word`() {
        showWay(WayId.CAMINO_FRANCES, state = WaysSamples.state(active = null))
        compose.onNodeWithText(
            "from Saint-\u200BJean-\u200BPied-\u200Bde-\u200BPort",
            substring = true,
        ).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size on a small phone, every way still reads`() {
        showWay(WayId.CAMINO_FRANCES, state = WaysSamples.state(active = null))
        compose.walkPage(hasTestTag(WaysTags.PAGE), "way_large_text", maxScreens = 6)
    }

    @Test
    @Config(qualifiers = "en-rUS-w841dp-h701dp-xhdpi")
    fun `on an open foldable the ways are a column in the middle`() {
        showList()
        compose.walkPage(hasTestTag(WaysTags.LIST), "ways_foldable", maxScreens = 4)
    }

    // --- City walks (Phase 11, second part) ---------------------------------------------------

    @Test
    @Config(qualifiers = "it-rIT-w384dp-h832dp-xxhdpi")
    fun `a walk started on its page shows its card where Start was, whole`() {
        var current by mutableStateOf(WaysSamples.state(walks = emptyList(), live = null))
        compose.setContent {
            PassoTheme {
                WayScreen(
                    current,
                    WayId.LONDON_PALACE_TOWER,
                    null,
                    onBack = {},
                    actions = WayActions(
                        walk = WalkActions(start = {
                            current = WaysSamples.state(
                                walks = listOf(WaysSamples.london),
                                live = WaysSamples.live(WaysSamples.londonNow),
                            )
                        }),
                    ),
                )
            }
        }
        compose.onNodeWithTag(WaysTags.WALK_START).performClick()

        compose.onNodeWithTag(SessionCardTags.CARD).assertIsDisplayed()
        compose.onNodeWithTag(SessionCardTags.PAUSE).assertIsDisplayed()
    }

    @Test
    fun `the cities are listed by continent, with where their walks stand`() {
        var continent: Continent? = null
        showList(onOpenContinent = { continent = it })
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.CITIES))
        // London under way, Milan walked; Lima and Cusco not begun.
        compose.onNodeWithTag(WaysTags.continent(Continent.EUROPE))
            .assert(hasText("10 cities · 1 walked", substring = true))
            .assert(hasText("Under way: London", substring = true))
        compose.onNodeWithTag(WaysTags.continent(Continent.AMERICAS)).assert(hasText("10 cities", substring = true))
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.continent(Continent.ASIA_OCEANIA)))
        compose.onNodeWithTag(WaysTags.continent(Continent.ASIA_OCEANIA)).assert(hasText("10 cities", substring = true))
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.continent(Continent.AFRICA)))
        compose.onNodeWithTag(WaysTags.continent(Continent.AFRICA)).assert(hasText("10 cities", substring = true))
        compose.onNodeWithTag(WaysTags.way(WayId.LONDON_PALACE_TOWER)).assertDoesNotExist()
        snapshot("ways_cities")
        compose.onNodeWithTag(WaysTags.continent(Continent.AMERICAS)).performClick()
        assertThat(continent).isEqualTo(Continent.AMERICAS)
        // A city walked to its end is still kept in Your ways, on the Ways page itself.
        compose.onNodeWithTag(WaysTags.LIST).performScrollToNode(hasTestTag(WaysTags.YOURS))
        compose.onAllNodes(
            hasText("Walked on Sep\u00A012", substring = true) and hasAnyAncestor(hasTestTag(WaysTags.YOURS)),
        )
            .assertCountEquals(1)
    }

    @Test
    fun `a continent's page has its map, then its cities with where each walk stands`() {
        var opened: Pair<WayId, Long?>? = null
        showContinent(Continent.EUROPE, onOpen = { way, journey -> opened = way to journey })
        compose.onNodeWithContentDescription("Europe on the map: 10 cities, 1 under way, 1 walked.").assertIsDisplayed()
        compose.onNodeWithTag(WaysTags.way(WayId.LONDON_PALACE_TOWER)).assert(hasText("Under way:", substring = true))
        compose.onNodeWithTag(WaysTags.way(WayId.MILAN_DUOMO_NAVIGLI))
            .assert(hasText("Walked on Sep 12", substring = true))
        snapshot("continent_europe")
        compose.onNodeWithTag(WaysTags.CONTINENT_PAGE).performScrollToNode(hasTestTag(WaysTags.CREDIT))
        snapshot("continent_europe_cities")
        compose.onNodeWithTag(WaysTags.CONTINENT_PAGE)
            .performScrollToNode(hasTestTag(WaysTags.way(WayId.LONDON_PALACE_TOWER)))
        compose.onNodeWithTag(WaysTags.way(WayId.LONDON_PALACE_TOWER)).performClick()
        assertThat(opened).isEqualTo(WayId.LONDON_PALACE_TOWER to null)
    }

    @Test
    fun `every city has its walk, under its continent`() {
        val byContinent = mapOf(
            Continent.EUROPE to listOf(
                WayId.MILAN_DUOMO_NAVIGLI,
                WayId.ROME_COLOSSEUM_VATICAN,
                WayId.PARIS_VOSGES_EIFFEL,
                WayId.LONDON_PALACE_TOWER,
                WayId.MADRID_DEBOD_RETIRO,
                WayId.BERLIN_WALL_VICTORY,
                WayId.VIENNA_BELVEDERE_PRATER,
                WayId.PORTO_SE_PILAR,
                WayId.AMSTERDAM_CENTRAAL_WESTERKERK,
                WayId.PRAGUE_CASTLE_WENCESLAS,
            ),
            Continent.AMERICAS to listOf(
                WayId.LIMA_SAN_MARTIN_RESERVA,
                WayId.CUSCO_ARMAS_QORIKANCHA,
                WayId.NEW_YORK_PARK_BRIDGE,
                WayId.RIO_CENTRO_SUGARLOAF,
                WayId.MEXICO_CITY_ZOCALO_CHAPULTEPEC,
                WayId.BUENOS_AIRES_MAYO_RECOLETA,
                WayId.SAN_FRANCISCO_FERRY_PALACE,
                WayId.QUEBEC_PARLEMENT_BASSE_VILLE,
                WayId.HAVANA_CAPITOLIO_PAULA,
                WayId.CARTAGENA_RELOJ_SAN_FELIPE,
            ),
            Continent.ASIA_OCEANIA to listOf(
                WayId.TOKYO_SENSOJI_PALACE,
                WayId.SYDNEY_LUNA_PARK_GARDEN,
                WayId.SEOUL_GWANGHWAMUN_NAMSAN,
                WayId.BEIJING_TIANANMEN_YONGHE,
                WayId.HONG_KONG_VICTORIA_WESTERN,
                WayId.SINGAPORE_CHINATOWN_GARDENS,
                WayId.BANGKOK_SWING_ARUN,
                WayId.KYOTO_KIYOMIZU_NISHIKI,
                WayId.HANOI_VAN_MIEU_LONG_BIEN,
                WayId.MELBOURNE_FLINDERS_EXHIBITION,
            ),
            Continent.AFRICA to listOf(
                WayId.CAIRO_MUSEUM_CITADEL,
                WayId.CAPE_TOWN_LIGHTHOUSE_BO_KAAP,
                WayId.MARRAKECH_MAJORELLE_SI_SAID,
                WayId.TUNIS_CLOCK_BELVEDERE,
                WayId.ALEXANDRIA_SHOQAFA_QAITBAY,
                WayId.DAKAR_MUSEUM_UNIVERSITY,
                WayId.ADDIS_ABABA_MESKEL_TAITU,
                WayId.FEZ_PALACE_ANDALUSIANS,
                WayId.ZANZIBAR_MICHENZANI_DISPENSARY,
                WayId.LUXOR_TEMPLE_KARNAK,
            ),
        )
        assertThat(byContinent.keys).containsExactlyElementsIn(Continent.entries)
        var continent by mutableStateOf(Continent.EUROPE)
        var opened: Pair<WayId, Long?>? = null
        compose.setContent {
            PassoTheme {
                ContinentScreen(WaysSamples.state(), continent, onBack = {
                }, onOpenWay = { way, j -> opened = way to j })
            }
        }
        for ((shown, walks) in byContinent) {
            continent = shown
            compose.waitForIdle()
            for (walk in walks) {
                compose.onNodeWithTag(WaysTags.CONTINENT_PAGE).performScrollToNode(hasTestTag(WaysTags.way(walk)))
                compose.onNodeWithTag(WaysTags.way(walk)).assertExists()
            }
            for (other in WayId.entries.filter { it.kind == WayKind.WALK && it !in walks }) {
                compose.onNodeWithTag(WaysTags.way(other)).assertDoesNotExist()
            }
        }
        snapshot("continent_africa_cities")
        continent = Continent.ASIA_OCEANIA
        compose.waitForIdle()
        snapshot("continent_asia_oceania_cities")
        continent = Continent.AMERICAS
        compose.waitForIdle()
        snapshot("continent_americas_cities")
        // Ten cities run past the screen: back up to Cusco's row before touching it.
        compose.onNodeWithTag(WaysTags.CONTINENT_PAGE)
            .performScrollToNode(hasTestTag(WaysTags.way(WayId.CUSCO_ARMAS_QORIKANCHA)))
        compose.onNodeWithTag(WaysTags.way(WayId.CUSCO_ARMAS_QORIKANCHA)).performClick()
        assertThat(opened).isEqualTo(WayId.CUSCO_ARMAS_QORIKANCHA to null)
    }

    @Test
    fun `the Americas' map, none of its cities begun, in the dark`() {
        showContinent(Continent.AMERICAS, dark = true)
        compose.onNodeWithContentDescription("The Americas on the map: 10 cities.").assertIsDisplayed()
        snapshot("continent_americas_dark")
    }

    @Test
    fun `Asia and Oceania's map, from Beijing to Sydney`() {
        showContinent(Continent.ASIA_OCEANIA)
        compose.onNodeWithContentDescription("Asia and Oceania on the map: 10 cities.").assertIsDisplayed()
        snapshot("continent_asia_oceania")
    }

    @Test
    fun `Africa's map, from Cairo to Cape Town`() {
        showContinent(Continent.AFRICA)
        compose.onNodeWithContentDescription("Africa on the map: 10 cities.").assertIsDisplayed()
        snapshot("continent_africa")
    }

    @Test
    fun `touching a city on the map names it`() {
        showContinent(Continent.EUROPE, state = WaysSamples.state(walks = emptyList(), live = null))
        val map = compose.onNodeWithTag(WaysTags.CONTINENT_MAP)
        val frame = Continents.map(Continent.EUROPE).frame
        val prague = Ways.of(WayId.PRAGUE_CASTLE_WENCESLAS).stops.first()
        // The map's box has its frame's shape, so the frame fills it to the margin on each side.
        assertThat(continentMapRatio(frame)).isGreaterThan(1f)
        map.performTouchInput {
            val inset = 12.dp.toPx()
            val projection = WayProjection(frame, width.toFloat(), height.toFloat(), inset)
            click(Offset(projection.x(prague.longitude), projection.y(prague.latitude)))
        }
        // The name is drawn on the map, not put in the tree: the picture shows it.
        snapshot("continent_touched")
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size on a small phone, a continent still reads`() {
        showContinent(Continent.EUROPE)
        compose.walkPage(hasTestTag(WaysTags.CONTINENT_PAGE), "continent_large_text", maxScreens = 8)
    }

    @Test
    @Config(qualifiers = "en-rUS-w841dp-h701dp-xhdpi")
    fun `on an open foldable a continent is a column in the middle`() {
        showContinent(Continent.EUROPE)
        compose.walkPage(hasTestTag(WaysTags.CONTINENT_PAGE), "continent_foldable", maxScreens = 4)
    }

    @Test
    fun `Rome's walk, with the Tiber and its parks`() {
        showWay(WayId.ROME_COLOSSEUM_VATICAN, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Colosseum to St Peter’s", substring = true).assertExists()
        snapshot("walk_rome")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Piazza Navona"))
        compose.onNodeWithText("Domitian’s stadium", substring = true).assertExists()
        snapshot("walk_rome_places")
    }

    @Test
    fun `Paris's walk, with the Seine, in the dark`() {
        showWay(WayId.PARIS_VOSGES_EIFFEL, state = WaysSamples.state(walks = emptyList(), live = null), dark = true)
        compose.onNodeWithText("From Place des Vosges to the Eiffel Tower", substring = true).assertExists()
        snapshot("walk_paris_dark")
    }

    @Test
    fun `Madrid's walk, with the Retiro`() {
        showWay(WayId.MADRID_DEBOD_RETIRO, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Temple of Debod to the Retiro", substring = true).assertExists()
        snapshot("walk_madrid")
    }

    @Test
    fun `Berlin's walk, from the Wall along the Spree to the Tiergarten`() {
        showWay(WayId.BERLIN_WALL_VICTORY, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Wall to the Victory Column", substring = true).assertExists()
        snapshot("walk_berlin")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Checkpoint Charlie"))
        compose.onNodeWithText("Soviet and American tanks", substring = true).assertExists()
        snapshot("walk_berlin_places")
    }

    @Test
    fun `Vienna's walk, round the Ring and over the Danube Canal, in the dark`() {
        showWay(WayId.VIENNA_BELVEDERE_PRATER, state = WaysSamples.state(walks = emptyList(), live = null), dark = true)
        compose.onNodeWithText("From the Belvedere to the Prater", substring = true).assertExists()
        snapshot("walk_vienna_dark")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Giant Ferris Wheel"))
        compose.onNodeWithText("The Third Man", substring = true).assertExists()
    }

    @Test
    fun `Porto's short walk, across the Douro`() {
        showWay(WayId.PORTO_SE_PILAR, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the cathedral to the Serra do Pilar", substring = true).assertExists()
        // A short walk says so by its numbers alone: no badge.
        compose.onNodeWithText("About 7,", substring = true).assertExists()
        snapshot("walk_porto")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Dom Luís I Bridge"))
        compose.onNodeWithText("once Gustave Eiffel’s partner", substring = true).assertExists()
        snapshot("walk_porto_places")
    }

    @Test
    fun `Amsterdam's short walk, along the canals`() {
        showWay(WayId.AMSTERDAM_CENTRAAL_WESTERKERK, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From Centraal Station to the Westerkerk", substring = true).assertExists()
        snapshot("walk_amsterdam")
    }

    @Test
    fun `Prague's short walk, over Charles Bridge, in the dark`() {
        showWay(WayId.PRAGUE_CASTLE_WENCESLAS, state = WaysSamples.state(walks = emptyList(), live = null), dark = true)
        compose.onNodeWithText("From the Castle to Wenceslas Square", substring = true).assertExists()
        snapshot("walk_prague_dark")
    }

    @Test
    fun `New York's walk, Manhattan between its two rivers`() {
        showWay(WayId.NEW_YORK_PARK_BRIDGE, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From Central Park to the Brooklyn Bridge", substring = true).assertExists()
        snapshot("walk_new_york")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Haughwout Building"))
        snapshot("walk_new_york_places")
    }

    @Test
    fun `Rio's walk, along the bay to the Sugarloaf, in the dark`() {
        showWay(WayId.RIO_CENTRO_SUGARLOAF, state = WaysSamples.state(walks = emptyList(), live = null), dark = true)
        compose.onNodeWithText("From the Museum of Tomorrow to the Sugarloaf", substring = true).assertExists()
        snapshot("walk_rio_dark")
    }

    @Test
    fun `Rio's walk in the light`() {
        showWay(WayId.RIO_CENTRO_SUGARLOAF, state = WaysSamples.state(walks = emptyList(), live = null))
        snapshot("walk_rio")
    }

    @Test
    fun `Mexico City's walk, from the Zócalo along the Reforma to Chapultepec`() {
        showWay(WayId.MEXICO_CITY_ZOCALO_CHAPULTEPEC, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Zócalo to Chapultepec", substring = true).assertExists()
        snapshot("walk_mexico_city")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Museum of Anthropology"))
        compose.onNodeWithText("Aztec Sun Stone", substring = true).assertExists()
    }

    @Test
    fun `Buenos Aires's walk, by the Río de la Plata, in the dark`() {
        showWay(
            WayId.BUENOS_AIRES_MAYO_RECOLETA,
            state = WaysSamples.state(walks = emptyList(), live = null),
            dark = true,
        )
        compose.onNodeWithText("From the Plaza de Mayo to Recoleta", substring = true).assertExists()
        snapshot("walk_buenos_aires_dark")
    }

    @Test
    fun `Buenos Aires's walk in the light`() {
        showWay(WayId.BUENOS_AIRES_MAYO_RECOLETA, state = WaysSamples.state(walks = emptyList(), live = null))
        snapshot("walk_buenos_aires")
    }

    @Test
    fun `San Francisco's walk, along the bay from the Ferry Building`() {
        showWay(WayId.SAN_FRANCISCO_FERRY_PALACE, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Ferry Building to the Palace of Fine Arts", substring = true).assertExists()
        snapshot("walk_san_francisco")
    }

    @Test
    fun `Québec's short walk, from the Upper Town to the Lower, in the dark`() {
        showWay(
            WayId.QUEBEC_PARLEMENT_BASSE_VILLE,
            state = WaysSamples.state(walks = emptyList(), live = null),
            dark = true,
        )
        compose.onNodeWithText("From the Parliament to the Lower Town", substring = true).assertExists()
        snapshot("walk_quebec_dark")
    }

    @Test
    fun `Havana's short walk, by the Malecón and the old squares`() {
        showWay(WayId.HAVANA_CAPITOLIO_PAULA, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Capitolio to the Alameda de Paula", substring = true).assertExists()
        snapshot("walk_havana")
    }

    @Test
    fun `Cartagena's short walk, inside the walls and out to San Felipe`() {
        showWay(WayId.CARTAGENA_RELOJ_SAN_FELIPE, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Clock Tower to San Felipe", substring = true).assertExists()
        snapshot("walk_cartagena")
    }

    @Test
    fun `Tokyo's walk, from Sensō-ji by Ueno and Akihabara to the Imperial Palace`() {
        showWay(WayId.TOKYO_SENSOJI_PALACE, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From Sensō-ji to the Imperial Palace", substring = true).assertExists()
        snapshot("walk_tokyo")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Nihonbashi"))
        compose.onNodeWithText("five great roads", substring = true).assertExists()
        snapshot("walk_tokyo_places")
    }

    @Test
    fun `Sydney's walk, over the Harbour Bridge to Darling Harbour, in the dark`() {
        showWay(WayId.SYDNEY_LUNA_PARK_GARDEN, state = WaysSamples.state(walks = emptyList(), live = null), dark = true)
        compose.onNodeWithText("From Luna Park to the Chinese Garden", substring = true).assertExists()
        snapshot("walk_sydney_dark")
    }

    @Test
    fun `Seoul's walk, from Gwanghwamun by the palaces up to N Seoul Tower`() {
        showWay(WayId.SEOUL_GWANGHWAMUN_NAMSAN, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From Gwanghwamun Square to N Seoul Tower", substring = true).assertExists()
        snapshot("walk_seoul")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Cheonggyecheon"))
        compose.onNodeWithText("brought back to light in 2005", substring = true).assertExists()
        snapshot("walk_seoul_places")
    }

    @Test
    fun `Beijing's walk, through the Forbidden City to the Lama Temple, in the dark`() {
        showWay(
            WayId.BEIJING_TIANANMEN_YONGHE,
            state = WaysSamples.state(walks = emptyList(), live = null),
            dark = true,
        )
        compose.onNodeWithText("From Tiananmen Square to the Lama Temple", substring = true).assertExists()
        snapshot("walk_beijing_dark")
        // In by the Meridian Gate, out by the Gate of Divine Might, the palace's places between.
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Meridian Gate"))
        compose.onNodeWithText("you enter the Forbidden City", substring = true).assertExists()
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Gate of Divine Might"))
        compose.onNodeWithText("you leave the Forbidden City", substring = true).assertExists()
        snapshot("walk_beijing_palace_dark")
    }

    @Test
    fun `Hong Kong's walk, from Victoria Park along the harbour to Central and Sheung Wan`() {
        showWay(WayId.HONG_KONG_VICTORIA_WESTERN, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From Victoria Park to Western Market", substring = true).assertExists()
        snapshot("walk_hong_kong")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Noonday Gun"))
        compose.onNodeWithText("Every day at noon", substring = true).assertExists()
        snapshot("walk_hong_kong_places")
    }

    @Test
    fun `Singapore's walk, from Chinatown by the river to Marina Bay, in the dark`() {
        showWay(
            WayId.SINGAPORE_CHINATOWN_GARDENS,
            state = WaysSamples.state(walks = emptyList(), live = null),
            dark = true,
        )
        compose.onNodeWithText("From Chinatown to Gardens by the Bay", substring = true).assertExists()
        snapshot("walk_singapore_dark")
    }

    @Test
    fun `Bangkok's walk, from the Giant Swing over the river to Wat Arun`() {
        showWay(WayId.BANGKOK_SWING_ARUN, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Giant Swing to Wat Arun", substring = true).assertExists()
        snapshot("walk_bangkok")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Wat Pho"))
        compose.onNodeWithText("46 metres long", substring = true).assertExists()
        snapshot("walk_bangkok_places")
    }

    @Test
    fun `Kyoto's short walk, from Kiyomizu-dera through Gion, in the dark`() {
        showWay(WayId.KYOTO_KIYOMIZU_NISHIKI, state = WaysSamples.state(walks = emptyList(), live = null), dark = true)
        compose.onNodeWithText("From Kiyomizu-dera to the Nishiki market", substring = true).assertExists()
        snapshot("walk_kyoto_dark")
    }

    @Test
    fun `Hanoi's short walk, round Hoàn Kiếm Lake to the Long Biên Bridge`() {
        showWay(WayId.HANOI_VAN_MIEU_LONG_BIEN, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Temple of Literature to the Long Biên Bridge", substring = true).assertExists()
        snapshot("walk_hanoi")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Hoàn Kiếm Lake"))
        compose.onNodeWithText("magic sword", substring = true).assertExists()
        snapshot("walk_hanoi_places")
    }

    @Test
    fun `Melbourne's short walk, from Flinders Street to the Exhibition Building, in the dark`() {
        showWay(
            WayId.MELBOURNE_FLINDERS_EXHIBITION,
            state = WaysSamples.state(walks = emptyList(), live = null),
            dark = true,
        )
        compose.onNodeWithText("From Flinders Street to the Royal Exhibition Building", substring = true).assertExists()
        snapshot("walk_melbourne_dark")
    }

    @Test
    fun `Cairo's walk, from the Egyptian Museum by Al-Muizz Street to the Citadel`() {
        showWay(WayId.CAIRO_MUSEUM_CITADEL, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Egyptian Museum to the Citadel", substring = true).assertExists()
        snapshot("walk_cairo")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Bab al-Nasr"))
        compose.onNodeWithText("names of Napoleon", substring = true).assertExists()
        snapshot("walk_cairo_places")
    }

    @Test
    fun `Cape Town's walk, from the Green Point Lighthouse to Bo-Kaap, in the dark`() {
        showWay(
            WayId.CAPE_TOWN_LIGHTHOUSE_BO_KAAP,
            state = WaysSamples.state(walks = emptyList(), live = null),
            dark = true,
        )
        compose.onNodeWithText("From the Green Point Lighthouse to Bo-Kaap", substring = true).assertExists()
        snapshot("walk_cape_town_dark")
    }

    @Test
    fun `Marrakech's walk, from the Majorelle Garden by Jemaa el-Fnaa to Dar Si Said`() {
        showWay(WayId.MARRAKECH_MAJORELLE_SI_SAID, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Majorelle Garden to Dar Si Said", substring = true).assertExists()
        snapshot("walk_marrakech")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Koutoubia Mosque"))
        compose.onNodeWithText("Giralda", substring = true).assertExists()
        snapshot("walk_marrakech_places")
    }

    @Test
    fun `Fez's short walk, through the medina to the Andalusian Mosque, in the dark`() {
        showWay(
            WayId.FEZ_PALACE_ANDALUSIANS,
            state = WaysSamples.state(walks = emptyList(), live = null),
            dark = true,
        )
        compose.onNodeWithText("From the Royal Palace to the Andalusian Mosque", substring = true).assertExists()
        snapshot("walk_fez_dark")
    }

    @Test
    fun `Tunis's walk, from the Clock Tower through the medina to the Belvedere`() {
        showWay(WayId.TUNIS_CLOCK_BELVEDERE, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From the Clock Tower to the Belvedere Park", substring = true).assertExists()
        snapshot("walk_tunis")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Zitouna Mosque"))
        compose.onNodeWithText("columns from Carthage", substring = true).assertExists()
        snapshot("walk_tunis_places")
    }

    @Test
    fun `Alexandria's walk, from Kom el Shoqafa along the Corniche to Qaitbay, in the dark`() {
        showWay(
            WayId.ALEXANDRIA_SHOQAFA_QAITBAY,
            state = WaysSamples.state(walks = emptyList(), live = null),
            dark = true,
        )
        compose.onNodeWithText("to the Citadel of Qaitbay", substring = true).assertExists()
        snapshot("walk_alexandria_dark")
    }

    @Test
    fun `Dakar's walk, from the Museum of Black Civilisations by the Médina to the University`() {
        showWay(WayId.DAKAR_MUSEUM_UNIVERSITY, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText(
            "From the Museum of Black Civilisations to the University",
            substring = true,
        ).assertExists()
        snapshot("walk_dakar")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Dakar station"))
        compose.onNodeWithText("Demba and Dupont", substring = true).assertExists()
        snapshot("walk_dakar_places")
    }

    @Test
    fun `Addis Ababa's walk, from Meskel Square by Arat Kilo to the Taitu Hotel, in the dark`() {
        showWay(
            WayId.ADDIS_ABABA_MESKEL_TAITU,
            state = WaysSamples.state(walks = emptyList(), live = null),
            dark = true,
        )
        compose.onNodeWithText("From Meskel Square to the Taitu Hotel", substring = true).assertExists()
        snapshot("walk_addis_ababa_dark")
    }

    @Test
    fun `Zanzibar's short walk, through Stone Town to the Old Dispensary`() {
        showWay(WayId.ZANZIBAR_MICHENZANI_DISPENSARY, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("From Michenzani through Stone Town", substring = true).assertExists()
        snapshot("walk_zanzibar")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("House of Wonders"))
        compose.onNodeWithText("shortest war in history", substring = true).assertExists()
        snapshot("walk_zanzibar_places")
    }

    @Test
    fun `Luxor's short walk, along the Avenue of Sphinxes to Karnak, in the dark`() {
        showWay(
            WayId.LUXOR_TEMPLE_KARNAK,
            state = WaysSamples.state(walks = emptyList(), live = null),
            dark = true,
        )
        compose.onNodeWithText("From Luxor Temple to Karnak", substring = true).assertExists()
        snapshot("walk_luxor_dark")
    }

    @Test
    fun `Lima's historic centre, across the Rímac`() {
        showWay(WayId.LIMA_SAN_MARTIN_RESERVA, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.onNodeWithText("The historic centre, from Plaza San Martín", substring = true).assertExists()
        snapshot("walk_lima")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Puente de Piedra"))
        compose.onNodeWithText("Built in 1610", substring = true).assertExists()
        snapshot("walk_lima_places")
    }

    @Test
    fun `Cusco's walk, up to Sacsayhuamán, in the dark`() {
        showWay(WayId.CUSCO_ARMAS_QORIKANCHA, state = WaysSamples.state(walks = emptyList(), live = null), dark = true)
        compose.onNodeWithText("up to Sacsayhuamán", substring = true).assertExists()
        snapshot("walk_cusco_dark")
    }

    @Test
    fun `a walk under way shows its outing, with the place ahead`() {
        showWay(WayId.LONDON_PALACE_TOWER)
        compose.onNodeWithTag(SessionCardTags.CARD).assertExists()
        // The place ahead is the card's headline, with how far it is under it.
        compose.onNode(hasTestTag(SessionCardTags.SENTENCE) and hasText("Royal Festival Hall")).assertExists()
        compose.onNodeWithText("The next place, 230\u00A0m ahead", substring = true).assertExists()
        // The page has the walk's map: the card does not draw its own.
        compose.onNodeWithTag(SessionCardTags.MAP).assertDoesNotExist()
        snapshot("walk_live")
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Tate Modern"))
        snapshot("walk_places")
    }

    @Test
    fun `a walk begun continues from where it stands, or begins again after asking`() {
        var started: Boolean? = null
        showWay(
            WayId.LONDON_PALACE_TOWER,
            state = WaysSamples.state(outings = listOf(WaysSamples.londonYesterday), live = null),
            actions = WayActions(walk = WalkActions(start = { started = it })),
        )
        compose.onNodeWithText("Past Houses of Parliament").assertIsDisplayed()
        compose.onNodeWithText("Next: Westminster Bridge, 200\u00A0m", substring = true).assertExists()
        snapshot("walk_under_way")
        compose.onNodeWithText("Continue from Houses of Parliament").performClick()
        assertThat(started).isFalse()
        compose.onNodeWithTag(WaysTags.WALK_AGAIN).performClick()
        compose.onNodeWithText("Start again from the beginning?").assertIsDisplayed()
        snapshot("walk_again")
        compose.onNode(hasText("Start again") and !hasTestTag(WaysTags.WALK_AGAIN)).performClick()
        assertThat(started).isTrue()
    }

    @Test
    fun `a walk begun can be left, after asking, and goes back to its start, its outings kept`() {
        var left: Long? = null
        showWay(
            WayId.LONDON_PALACE_TOWER,
            state = WaysSamples.state(outings = listOf(WaysSamples.londonYesterday), live = null),
            actions = WayActions(walk = WalkActions(leave = { left = it })),
        )
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasTestTag(WaysTags.LEAVE))
        compose.onNodeWithTag(WaysTags.LEAVE).performClick()
        compose.onNodeWithText("Leave this walk?").assertIsDisplayed()
        compose.onNodeWithText("stay in History", substring = true).assertExists()
        snapshot("walk_leave")
        compose.onNodeWithText("Leave").performClick()
        assertThat(left).isEqualTo(WaysSamples.london.id)
    }

    @Test
    fun `during an outing a walk cannot be left, the outing ends first`() {
        showWay(WayId.LONDON_PALACE_TOWER)
        compose.onNodeWithTag(SessionCardTags.CARD).assertExists()
        compose.onNodeWithTag(WaysTags.LEAVE).assertDoesNotExist()
    }

    @Test
    fun `a walk not begun says its length, its places and its steps, and keeps its voice`() {
        var started: Boolean? = null
        var voice: SessionVoice? = null
        showWay(
            WayId.MILAN_DUOMO_NAVIGLI,
            state = WaysSamples.state(walks = listOf(WaysSamples.london), live = null),
            actions = WayActions(walk = WalkActions(start = { started = it }, voice = { voice = it })),
        )
        compose.onNodeWithText("9.32\u00A0km · 14 places").assertIsDisplayed()
        compose.onNodeWithText("About 13,300 steps, in one outing or a few.").assertExists()
        // Nothing begun, nothing to leave.
        compose.onNodeWithTag(WaysTags.LEAVE).assertDoesNotExist()
        snapshot("walk_preview")
        compose.onNodeWithTag(WaysTags.WALK_START).performClick()
        assertThat(started).isFalse()
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasTestTag(WaysTags.WALK_VOICE))
        compose.onNodeWithTag("${WaysTags.WALK_VOICE}-${SessionVoice.ALWAYS.name}").performClick()
        assertThat(voice).isEqualTo(SessionVoice.ALWAYS)
    }

    @Test
    fun `on a phone its counter cannot wake, a walk's page says it keeps the phone awake`() {
        showWay(
            WayId.MILAN_DUOMO_NAVIGLI,
            state = WaysSamples.state(walks = listOf(WaysSamples.london), live = null).copy(wakeUpCounter = false),
        )
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasTestTag(WaysTags.WALK_AWAKE))
        compose.onNodeWithText("Passo keeps it awake during the walk", substring = true).assertIsDisplayed()
        snapshot("walk_awake")
    }

    @Test
    fun `on a phone its counter can wake, nothing is said`() {
        showWay(WayId.MILAN_DUOMO_NAVIGLI, state = WaysSamples.state(walks = listOf(WaysSamples.london), live = null))
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasTestTag(WaysTags.WALK_VOICE))
        compose.onNodeWithTag(WaysTags.WALK_AWAKE).assertDoesNotExist()
    }

    @Test
    fun `a walk walked to its end says when, and can be walked again`() {
        showWay(WayId.MILAN_DUOMO_NAVIGLI, journeyId = WaysSamples.milan.id)
        compose.onNodeWithText("The walk is done: Naviglio Grande.").assertIsDisplayed()
        compose.onNodeWithText("Walked on Sep 12: 9.32\u00A0km.").assertExists()
        compose.onNodeWithText("Walk it again").assertExists()
        snapshot("walk_finished")
    }

    @Test
    fun `one outing at a time, a walk included`() {
        showWay(
            WayId.MILAN_DUOMO_NAVIGLI,
            state = WaysSamples.state(walks = emptyList(), live = WaysSamples.live(WaysSamples.brisk)),
        )
        compose.onNodeWithText("An outing is under way", substring = true).assertExists()
        compose.onNodeWithTag(WaysTags.WALK_START).assertIsNotEnabled()
    }

    @Test
    fun `a walk in the dark`() {
        showWay(WayId.LONDON_PALACE_TOWER, dark = true)
        snapshot("walk_dark")
    }

    @Test
    fun `a city's parks and canals in the dark`() {
        showWay(WayId.MILAN_DUOMO_NAVIGLI, state = WaysSamples.state(walks = emptyList(), live = null), dark = true)
        snapshot("walk_milan_dark")
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size on a small phone, a walk still reads`() {
        showWay(WayId.LONDON_PALACE_TOWER)
        compose.walkPage(hasTestTag(WaysTags.PAGE), "walk_large_text", maxScreens = 8)
    }

    @Test
    @Config(qualifiers = "en-rUS-w841dp-h701dp-xhdpi")
    fun `on an open foldable a walk is a column in the middle`() {
        showWay(WayId.MILAN_DUOMO_NAVIGLI, state = WaysSamples.state(walks = emptyList(), live = null))
        compose.walkPage(hasTestTag(WaysTags.PAGE), "walk_foldable", maxScreens = 6)
    }

    @Test
    fun `a walk walked to its end says so from any door, and can be walked again`() {
        showWay(WayId.MILAN_DUOMO_NAVIGLI)

        compose.onNodeWithText("Walk it again").assertIsDisplayed()
        // Its voice can still be chosen for the next time, and nothing here deletes the last.
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Stamps"))
        compose.onNodeWithText("Delete", substring = true).assertDoesNotExist()
    }

    @Test
    fun `a way finished or left can be deleted from Your ways, after a warning`() {
        var deleted: Long? = null
        showWay(WayId.VIA_DEGLI_DEI, journeyId = WaysSamples.dei.id, actions = WayActions(delete = { deleted = it }))
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasTestTag(WaysTags.DELETE))
        compose.onNodeWithTag(WaysTags.DELETE).performClick()
        compose.onNodeWithText("Delete this way?").assertIsDisplayed()
        compose.onNodeWithText("for good", substring = true).assertExists()
        snapshot("way_delete")
        compose.onNodeWithText("Delete").performClick()
        assertThat(deleted).isEqualTo(WaysSamples.dei.id)
    }

    @Test
    fun `the way under way has no delete, only leave`() {
        showWay(WayId.VIA_FRANCIGENA)
        compose.onNodeWithTag(WaysTags.DELETE).assertDoesNotExist()
    }

    @Test
    fun `a walk walked to its end can be deleted, its outings kept`() {
        var deleted: Long? = null
        showWay(
            WayId.MILAN_DUOMO_NAVIGLI,
            journeyId = WaysSamples.milan.id,
            actions = WayActions(walk = WalkActions(delete = { deleted = it })),
        )
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasTestTag(WaysTags.DELETE))
        compose.onNodeWithTag(WaysTags.DELETE).performClick()
        compose.onNodeWithText("Its outings stay in History", substring = true).assertExists()
        compose.onNodeWithText("Delete").performClick()
        assertThat(deleted).isEqualTo(WaysSamples.milan.id)
    }

    @Test
    fun `a walk's voice can be heard before it starts, and changed`() {
        var heard = false
        showWay(
            WayId.MILAN_DUOMO_NAVIGLI,
            state = WaysSamples.state(
                walks = emptyList(),
                live = null,
            ).copy(voiceAvailability = VoiceAvailability.READY),
            actions = WayActions(walk = WalkActions(tryVoice = { heard = true })),
        )
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasTestTag(WaysTags.WALK_TRY_VOICE))
        compose.onNodeWithText("Change voice").assertExists()
        snapshot("walk_voice")
        compose.onNodeWithTag(WaysTags.WALK_TRY_VOICE).performClick()
        assertThat(heard).isTrue()
    }

    @Test
    fun `with no offline voice, a walk's page says so`() {
        showWay(
            WayId.MILAN_DUOMO_NAVIGLI,
            state = WaysSamples.state(walks = emptyList(), live = null)
                .copy(voiceAvailability = VoiceAvailability.NO_OFFLINE_VOICE),
        )
        compose.onNodeWithTag(WaysTags.PAGE).performScrollToNode(hasText("Install a voice"))
        compose.onNodeWithTag(WaysTags.WALK_TRY_VOICE).assertDoesNotExist()
    }
}
