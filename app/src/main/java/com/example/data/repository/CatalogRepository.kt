package com.example.data.repository

import com.example.data.model.EpisodeModel
import com.example.data.model.EpgProgramModel
import com.example.data.model.GenreKey
import com.example.data.model.LiveCategoryKey
import com.example.data.model.LiveChannelModel
import com.example.data.model.LocalizedText
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.data.model.SeasonModel

class CatalogRepository {

    private object Streams {
        const val TEARS_OF_STEEL_HLS = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
        const val SINTEL_HLS = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8"
        const val BIG_BUCK_HLS = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        const val BIPBOP_HLS = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8"
        const val LIVE_TEST_HLS = "https://cph-p2p-msl.akamaized.net/hls/live/2000341/test/master.m3u8"

        const val MP4_BIG_BUCK = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
        const val MP4_ELEPHANTS = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
        const val MP4_BLAZES = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
        const val MP4_ESCAPES = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
        const val MP4_FUN = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4"
        const val MP4_JOY = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4"
        const val MP4_MELTDOWNS = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4"
        const val MP4_SINTEL = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
        const val MP4_SUBARU = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4"
        const val MP4_TEARS = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
        const val MP4_BULLRUN = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4"
        const val MP4_GRAND = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WhatCarCanYouGetForAGrand.mp4"
    }

    private object Images {
        const val IMG_TEARS = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/TearsOfSteel.jpg"
        const val IMG_SINTEL = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/Sintel.jpg"
        const val IMG_BIG_BUCK = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg"
        const val IMG_ELEPHANTS = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ElephantsDream.jpg"
        const val IMG_BLAZES = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerBlazes.jpg"
        const val IMG_ESCAPES = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerEscapes.jpg"
        const val IMG_FUN = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerFun.jpg"
        const val IMG_JOY = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerJoy.jpg"
        const val IMG_MELTDOWNS = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerMeltdowns.jpg"
        const val IMG_SUBARU = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/SubaruOutbackOnStreetAndDirt.jpg"
        const val IMG_BULLRUN = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/WeAreGoingOnBullrun.jpg"
        const val IMG_GRAND = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/WhatCarCanYouGetForAGrand.jpg"
    }

    val movies: List<MediaItemModel> = listOf(
        MediaItemModel(
            id = "mov_orbital_horizon",
            type = MediaType.MOVIE,
            title = LocalizedText(
                en = "Orbital Horizon",
                fr = "Horizon Orbital",
                ar = "أفق المدار"
            ),
            description = LocalizedText(
                en = "When a deep-space relay goes silent above Kepler-186f, commander Elena Vance leads a daring solo descent across a decaying ring system to save the orbital colony.",
                fr = "Lorsqu'un relais spatial cesse d'émettre au-dessus de Kepler-186f, la commandante Elena Vance entreprend une mission périlleuse à travers des anneaux instables.",
                ar = "عندما ينقطع الاتصال بمحطة الفضاء العميق فوق كوكب كيبلر، تقود القائدة إيلينا فانس مهمة إنقاذ محفوفة بالمخاطر عبر نظام الحلقات المدارية."
            ),
            releaseYear = 2025,
            genres = listOf(GenreKey.SCI_FI, GenreKey.THRILLER),
            rating = 9.1,
            durationMinutes = 132,
            director = "Nadia Al-Mansoor",
            cast = listOf("Claire Moreau", "Tariq Zayd", "Julian Vance", "Hana Sato"),
            posterUrl = Images.IMG_TEARS,
            backdropUrl = Images.IMG_TEARS,
            streamUrl = Streams.TEARS_OF_STEEL_HLS,
            isFeatured = true,
            isTrending = true,
            isRecentlyAdded = true,
            isRecommended = true,
            isPopular = true,
            useLocalHeroDrawable = true
        ),
        MediaItemModel(
            id = "mov_tears_of_steel",
            type = MediaType.MOVIE,
            title = LocalizedText(
                en = "Tears of Steel",
                fr = "Larmes d'Acier",
                ar = "دموع الفولاذ"
            ),
            description = LocalizedText(
                en = "In a dystopian Amsterdam overrun by rogue machines, a group of scientists and warriors gather at the Oude Kerk to stage a desperate technological miracle.",
                fr = "Dans un Amsterdam futuriste dominé par les machines, un groupe de scientifiques tente une ultime expérience pour sauver l'humanité.",
                ar = "في مدينة أمستردام المستقبلية التي تسيطر عليها الآلات، يجتمع فريق من العلماء والمحاربين في محاولة أخيرة لتغيير مصير البشرية."
            ),
            releaseYear = 2024,
            genres = listOf(GenreKey.SCI_FI, GenreKey.ACTION),
            rating = 8.6,
            durationMinutes = 98,
            director = "Ian Hubert",
            cast = listOf("Derek de Lint", "Sergio Hasselbaink", "Denise Rebergen"),
            posterUrl = Images.IMG_TEARS,
            backdropUrl = Images.IMG_TEARS,
            streamUrl = Streams.MP4_TEARS,
            isFeatured = true,
            isTrending = true,
            isRecommended = true,
            isPopular = true
        ),
        MediaItemModel(
            id = "mov_sintel",
            type = MediaType.MOVIE,
            title = LocalizedText(
                en = "Sintel: The Dragon's Oath",
                fr = "Sintel : Le Serment du Dragon",
                ar = "سينتل: عهد التنين"
            ),
            description = LocalizedText(
                en = "A lone wanderer journeys across frozen peaks and ancient desert citadels in relentless pursuit of the young dragon stolen from her side.",
                fr = "Une voyageuse solitaire traverse montagnes glacées et citadelles oubliées pour retrouver le jeune dragon qui lui a été arraché.",
                ar = "تخوض رحالة شجاعة رحلة ملحمية عبر القمم الجليدية والمدن القديمة بحثاً عن التنين الصغير الذي فُقد منها."
            ),
            releaseYear = 2025,
            genres = listOf(GenreKey.ANIMATION, GenreKey.ADVENTURE),
            rating = 8.9,
            durationMinutes = 105,
            director = "Colin Levy",
            cast = listOf("Halina Reijn", "Thom Hoffman", "Eleanor Bennett"),
            posterUrl = Images.IMG_SINTEL,
            backdropUrl = Images.IMG_SINTEL,
            streamUrl = Streams.SINTEL_HLS,
            isFeatured = true,
            isTrending = true,
            isRecentlyAdded = true,
            isPopular = true
        ),
        MediaItemModel(
            id = "mov_big_buck_bunny",
            type = MediaType.MOVIE,
            title = LocalizedText(
                en = "Forest Guardians",
                fr = "Les Gardiens de la Forêt",
                ar = "حراس الغابة"
            ),
            description = LocalizedText(
                en = "A gentle giant rabbit's peaceful meadow morning is disrupted by three mischievous woodland rodents, sparking an unforgettable comedy of clever traps.",
                fr = "La matinée paisible d'un lapin géant au cœur de la prairie est bouleversée par trois rongeurs espiègles.",
                ar = "ينقلب صباح هادئ في الغابة إلى مغامرة كوميدية مذهلة عندما يواجه أرنب لطيف ثلاثة مشاكسين."
            ),
            releaseYear = 2024,
            genres = listOf(GenreKey.ANIMATION, GenreKey.ADVENTURE),
            rating = 8.4,
            durationMinutes = 86,
            director = "Sacha Goedegebure",
            cast = listOf("Lucas Laurent", "Amira Haddad", "Leo Martin"),
            posterUrl = Images.IMG_BIG_BUCK,
            backdropUrl = Images.IMG_BIG_BUCK,
            streamUrl = Streams.BIG_BUCK_HLS,
            isRecentlyAdded = true,
            isRecommended = true
        ),
        MediaItemModel(
            id = "mov_elephants_dream",
            type = MediaType.MOVIE,
            title = LocalizedText(
                en = "Clockwork Labyrinth",
                fr = "Le Labyrinthe Mécanique",
                ar = "متاهة التروس"
            ),
            description = LocalizedText(
                en = "Two explorers navigate an infinite surrealist machine of shifting gears, cables, and memories where reality bends to imagination.",
                fr = "Deux explorateurs parcourent une machine surréaliste infinie faite d'engrenages et de souvenirs mouvants.",
                ar = "يستكشف مسافران آلة سريالية لا متناهية من التروس والذكريات حيث يمتزج الواقع بالخيال."
            ),
            releaseYear = 2023,
            genres = listOf(GenreKey.SCI_FI, GenreKey.DRAMA),
            rating = 8.2,
            durationMinutes = 94,
            director = "Bassam Kurdali",
            cast = listOf("Cas Jansen", "Tygo Gernandt", "Sami Nabil"),
            posterUrl = Images.IMG_ELEPHANTS,
            backdropUrl = Images.IMG_ELEPHANTS,
            streamUrl = Streams.MP4_ELEPHANTS,
            isRecommended = true
        ),
        MediaItemModel(
            id = "mov_crimson_blazes",
            type = MediaType.MOVIE,
            title = LocalizedText(
                en = "Crimson Velocity",
                fr = "Vélocité Pourpre",
                ar = "السرعة القرمزية"
            ),
            description = LocalizedText(
                en = "Underground street racers and elite telemetry engineers risk everything during a midnight cross-continental endurance run.",
                fr = "Des pilotes nocturnes et ingénieurs de télémétrie risquent tout lors d'une course d'endurance à travers le continent.",
                ar = "يخاطر متسابقون محترفون ومهندسو قياس عن بُعد بكل شيء في سباق تحمّل ليلي عابر للقارات."
            ),
            releaseYear = 2025,
            genres = listOf(GenreKey.ACTION, GenreKey.THRILLER),
            rating = 8.5,
            durationMinutes = 118,
            director = "Karim Benali",
            cast = listOf("Omar Sharif Jr.", "Sofia Rossi", "Marcus Cole"),
            posterUrl = Images.IMG_BLAZES,
            backdropUrl = Images.IMG_BLAZES,
            streamUrl = Streams.MP4_BLAZES,
            isTrending = true,
            isRecentlyAdded = true
        ),
        MediaItemModel(
            id = "mov_arctic_escapes",
            type = MediaType.MOVIE,
            title = LocalizedText(
                en = "Midnight Escapes",
                fr = "Évasions Nocturnes",
                ar = "هروب منتصف الليل"
            ),
            description = LocalizedText(
                en = "An investigative journalist uncovers a classified satellite network and must cross three borders before dawn.",
                fr = "Une journaliste d'investigation découvre un réseau satellite classifié et doit franchir trois frontières avant l'aube.",
                ar = "تكشف صحفية استقصائية عن شبكة أقمار صناعية سرية وعليها عبور ثلاث حدود قبل بزوغ الفجر."
            ),
            releaseYear = 2024,
            genres = listOf(GenreKey.THRILLER, GenreKey.DRAMA),
            rating = 8.3,
            durationMinutes = 112,
            director = "Camille Laurent",
            cast = listOf("Léa Seydoux", "Youssef Chahine", "Daniel Craig"),
            posterUrl = Images.IMG_ESCAPES,
            backdropUrl = Images.IMG_ESCAPES,
            streamUrl = Streams.MP4_ESCAPES,
            isRecommended = true
        ),
        MediaItemModel(
            id = "mov_alpine_expedition",
            type = MediaType.MOVIE,
            title = LocalizedText(
                en = "Wild Trails: Outback",
                fr = "Pistes Sauvages",
                ar = "دروب البرية"
            ),
            description = LocalizedText(
                en = "A documentary crew tracks all-terrain explorers conquering uncharted mountain passes and coastal storms.",
                fr = "Une équipe documentaire suit des explorateurs affrontant cols montagneux et tempêtes côtières.",
                ar = "يتابع طاقم وثائقي رحلة مستكشفين يعبرون الممرات الجبلية الوعرة والعواصف الساحلية."
            ),
            releaseYear = 2025,
            genres = listOf(GenreKey.DOCUMENTARY, GenreKey.ADVENTURE),
            rating = 8.7,
            durationMinutes = 92,
            director = "Maya Lin",
            cast = listOf("David Atten", "Rami Malek", "Chloe Zhao"),
            posterUrl = Images.IMG_SUBARU,
            backdropUrl = Images.IMG_SUBARU,
            streamUrl = Streams.MP4_SUBARU,
            isTrending = true,
            isRecentlyAdded = true
        )
    )

    val series: List<MediaItemModel> = listOf(
        MediaItemModel(
            id = "ser_echoes_of_atlas",
            type = MediaType.SERIES,
            title = LocalizedText(
                en = "Echoes of Atlas",
                fr = "Les Échos de l'Atlas",
                ar = "أصداء الأطلس"
            ),
            description = LocalizedText(
                en = "An elite archaeological unit discovers subterranean broadcasts echoing beneath the High Atlas peaks, unraveling a millennium-old mystery.",
                fr = "Une unité archéologique découvre des signaux souterrains sous les sommets du Haut Atlas, révélant un mystère millénaire.",
                ar = "تكتشف بعثة أثرية إشارات غامضة تنبعث من أعماق جبال الأطلس، لتكشف أسراراً تمتد لآلاف السنين."
            ),
            releaseYear = 2025,
            genres = listOf(GenreKey.DRAMA, GenreKey.THRILLER),
            rating = 9.2,
            durationMinutes = 48,
            director = "Yassine El-Khoury",
            cast = listOf("Nadia Fares", "Adam Bessa", "Lucas Bravo"),
            posterUrl = Images.IMG_ESCAPES,
            backdropUrl = Images.IMG_ESCAPES,
            streamUrl = Streams.MP4_ESCAPES,
            isFeatured = true,
            isPopular = true,
            isRecentlyAdded = true,
            seasons = listOf(
                SeasonModel(
                    seasonNumber = 1,
                    episodes = listOf(
                        EpisodeModel(
                            id = "ser_atlas_s1e1",
                            seasonNumber = 1,
                            episodeNumber = 1,
                            title = LocalizedText("The Frequency Below", "La Fréquence Souterraine", "التردد الخفي"),
                            synopsis = LocalizedText(
                                "Seismic sensors trigger an emergency expedition into an uncharted cavern.",
                                "Des capteurs sismiques déclenchent une expédition vers une grotte inexplorée.",
                                "تطلق أجهزة الاستشعار الزلزالية رحلة استكشافية عاجلة داخل كهف غير مكتشف."
                            ),
                            durationMinutes = 46,
                            thumbnailUrl = Images.IMG_ESCAPES,
                            streamUrl = Streams.MP4_ESCAPES
                        ),
                        EpisodeModel(
                            id = "ser_atlas_s1e2",
                            seasonNumber = 1,
                            episodeNumber = 2,
                            title = LocalizedText("Obsidian Cipher", "Le Chiffre d'Obsidienne", "شيفرة الأوبسيديان"),
                            synopsis = LocalizedText(
                                "Decoding the metallic glyphs reveals coordinates across the Mediterranean.",
                                "Le décodage des glyphes révèle des coordonnées en Méditerranée.",
                                "يكشف فك رموز النقوش المعدنية عن إحداثيات عبر البحر المتوسط."
                            ),
                            durationMinutes = 49,
                            thumbnailUrl = Images.IMG_BLAZES,
                            streamUrl = Streams.MP4_BLAZES
                        ),
                        EpisodeModel(
                            id = "ser_atlas_s1e3",
                            seasonNumber = 1,
                            episodeNumber = 3,
                            title = LocalizedText("Meridian Signal", "Signal Méridien", "إشارة خط الطول"),
                            synopsis = LocalizedText(
                                "A sudden blackout isolates the base camp during a fierce snowstorm.",
                                "Une panne soudaine isole le camp de base en pleine tempête.",
                                "يعزل انقطاع مفاجئ للتيار المخيم الرئيسي أثناء عاصفة ثلجية عاتية."
                            ),
                            durationMinutes = 52,
                            thumbnailUrl = Images.IMG_TEARS,
                            streamUrl = Streams.TEARS_OF_STEEL_HLS
                        )
                    )
                ),
                SeasonModel(
                    seasonNumber = 2,
                    episodes = listOf(
                        EpisodeModel(
                            id = "ser_atlas_s2e1",
                            seasonNumber = 2,
                            episodeNumber = 1,
                            title = LocalizedText("Return to the Summit", "Retour au Sommet", "العودة إلى القمة"),
                            synopsis = LocalizedText(
                                "Six months later, a satellite anomaly reopens the Atlas investigation.",
                                "Six mois plus tard, une anomalie satellite relance l'enquête.",
                                "بعد ستة أشهر، تعيد ظاهرة فضائية فتح التحقيق في جبال الأطلس."
                            ),
                            durationMinutes = 50,
                            thumbnailUrl = Images.IMG_SUBARU,
                            streamUrl = Streams.MP4_SUBARU
                        ),
                        EpisodeModel(
                            id = "ser_atlas_s2e2",
                            seasonNumber = 2,
                            episodeNumber = 2,
                            title = LocalizedText("The Vault Door", "La Porte du Caveau", "بوابة القبو"),
                            synopsis = LocalizedText(
                                "The team breaches the sealed chamber and confronts its true purpose.",
                                "L'équipe ouvre la chambre scellée et découvre sa véritable fonction.",
                                "يخترق الفريق الغرفة المغلقة ويكتشف الغرض الحقيقي من بنائها."
                            ),
                            durationMinutes = 54,
                            thumbnailUrl = Images.IMG_SINTEL,
                            streamUrl = Streams.SINTEL_HLS
                        )
                    )
                )
            )
        ),
        MediaItemModel(
            id = "ser_cyber_protocol",
            type = MediaType.SERIES,
            title = LocalizedText(
                en = "Neon Protocol",
                fr = "Protocole Néon",
                ar = "بروتوكول النيون"
            ),
            description = LocalizedText(
                en = "In 2049, a forensic AI auditor uncovers a ghost network manipulating global satellite broadcasts from beneath Tokyo Bay.",
                fr = "En 2049, un auditeur découvre un réseau fantôme manipulant les transmissions mondiales sous la baie de Tokyo.",
                ar = "في عام 2049، يكتشف محقق رقمي شبكة خفية تتحكم في البث الفضائي العالمي من أسفل خليج طوكيو."
            ),
            releaseYear = 2025,
            genres = listOf(GenreKey.SCI_FI, GenreKey.ACTION),
            rating = 8.9,
            durationMinutes = 44,
            director = "Kenji Takahashi",
            cast = listOf("Rinko Kikuchi", "John Boyega", "Eva Green"),
            posterUrl = Images.IMG_MELTDOWNS,
            backdropUrl = Images.IMG_MELTDOWNS,
            streamUrl = Streams.MP4_MELTDOWNS,
            isFeatured = true,
            isPopular = true,
            isRecentlyAdded = true,
            seasons = listOf(
                SeasonModel(
                    seasonNumber = 1,
                    episodes = listOf(
                        EpisodeModel(
                            id = "ser_neon_s1e1",
                            seasonNumber = 1,
                            episodeNumber = 1,
                            title = LocalizedText("Ghost Packet", "Paquet Fantôme", "الحزمة الشبحية"),
                            synopsis = LocalizedText(
                                "An unauthorized frame appears inside every live broadcast on Earth.",
                                "Une image non autorisée apparaît dans chaque diffusion en direct.",
                                "تظهر إشارة غير مصرح بها داخل كل بث مباشر حول العالم."
                            ),
                            durationMinutes = 44,
                            thumbnailUrl = Images.IMG_MELTDOWNS,
                            streamUrl = Streams.MP4_MELTDOWNS
                        ),
                        EpisodeModel(
                            id = "ser_neon_s1e2",
                            seasonNumber = 1,
                            episodeNumber = 2,
                            title = LocalizedText("Zero Latency", "Latence Zéro", "زمن استجابة صفري"),
                            synopsis = LocalizedText(
                                "Tracing the uplink leads into an abandoned underwater server vault.",
                                "Le traçage mène vers une salle serveur sous-marine abandonnée.",
                                "يقود تتبع الإشارة إلى مركز خوادم مهجور تحت الماء."
                            ),
                            durationMinutes = 47,
                            thumbnailUrl = Images.IMG_FUN,
                            streamUrl = Streams.MP4_FUN
                        )
                    )
                )
            )
        ),
        MediaItemModel(
            id = "ser_apex_grand_tour",
            type = MediaType.SERIES,
            title = LocalizedText(
                en = "Apex Circuit",
                fr = "Circuit Apex",
                ar = "حلبة القمة"
            ),
            description = LocalizedText(
                en = "Go inside the high-stakes paddock where rival engineers and fearless drivers chase milliseconds across legendary mountain rallies.",
                fr = "Plongez dans les coulisses des rallyes mythiques où ingénieurs et pilotes luttent pour chaque milliseconde.",
                ar = "جولة داخل كواليس سباقات الرالي الأسطورية حيث يتنافس المهندسون والسائقون على أجزاء من الثانية."
            ),
            releaseYear = 2024,
            genres = listOf(GenreKey.DOCUMENTARY, GenreKey.ACTION),
            rating = 8.6,
            durationMinutes = 40,
            director = "Marco Bellini",
            cast = listOf("Carlos Sainz", "Claire Williams", "Tarek Mansour"),
            posterUrl = Images.IMG_BULLRUN,
            backdropUrl = Images.IMG_BULLRUN,
            streamUrl = Streams.MP4_BULLRUN,
            isPopular = true,
            seasons = listOf(
                SeasonModel(
                    seasonNumber = 1,
                    episodes = listOf(
                        EpisodeModel(
                            id = "ser_apex_s1e1",
                            seasonNumber = 1,
                            episodeNumber = 1,
                            title = LocalizedText("Redline Dawn", "Aube en Zone Rouge", "فجر السرعة القصوى"),
                            synopsis = LocalizedText(
                                "Pre-season testing pushes prototype chassis to breaking limits.",
                                "Les essais de pré-saison poussent les prototypes à leurs limites.",
                                "تختبر تجارب ما قبل الموسم الهياكل الجديدة حتى أقصى حدود التحمل."
                            ),
                            durationMinutes = 41,
                            thumbnailUrl = Images.IMG_BULLRUN,
                            streamUrl = Streams.MP4_BULLRUN
                        ),
                        EpisodeModel(
                            id = "ser_apex_s1e2",
                            seasonNumber = 1,
                            episodeNumber = 2,
                            title = LocalizedText("Rain at Monza", "Pluie sur Monza", "أمطار مونزا"),
                            synopsis = LocalizedText(
                                "Monsoon strategy divides the pit wall in the final ten laps.",
                                "La stratégie sous la pluie divise l'équipe dans les dix derniers tours.",
                                "تنقسم استراتيجيات الفرق تحت المطر الغزير في اللفات العشر الأخيرة."
                            ),
                            durationMinutes = 43,
                            thumbnailUrl = Images.IMG_GRAND,
                            streamUrl = Streams.MP4_GRAND
                        )
                    )
                )
            )
        ),
        MediaItemModel(
            id = "ser_starlight_stories",
            type = MediaType.SERIES,
            title = LocalizedText(
                en = "Starlight Chronicles",
                fr = "Chroniques Stellaire",
                ar = "حكايات ضوء النجوم"
            ),
            description = LocalizedText(
                en = "An animated anthology celebrating curiosity, friendship, and wondrous worlds built by young inventors.",
                fr = "Une anthologie animée célébrant la curiosité, l'amitié et les mondes merveilleux créés par de jeunes inventeurs.",
                ar = "سلسلة رسوم متحركة تحتفي بالفضول والصداقة والعوالم المدهشة التي يبتكرها المخترعون الصغار."
            ),
            releaseYear = 2025,
            genres = listOf(GenreKey.ANIMATION, GenreKey.ADVENTURE),
            rating = 8.8,
            durationMinutes = 30,
            director = "Lina Haddad",
            cast = listOf("Zoe Saldana", "Amir Khan", "Mila Jovovich"),
            posterUrl = Images.IMG_JOY,
            backdropUrl = Images.IMG_JOY,
            streamUrl = Streams.MP4_JOY,
            isPopular = true,
            isRecentlyAdded = true,
            seasons = listOf(
                SeasonModel(
                    seasonNumber = 1,
                    episodes = listOf(
                        EpisodeModel(
                            id = "ser_star_s1e1",
                            seasonNumber = 1,
                            episodeNumber = 1,
                            title = LocalizedText("The Paper Telescope", "Le Télescope de Papier", "التلسكوب الورقي"),
                            synopsis = LocalizedText(
                                "Maya builds a rooftop observatory that catches signals from a comet.",
                                "Maya construit un observatoire qui capte les signaux d'une comète.",
                                "تبني مايا مرصداً فوق السطح يلتقط إشارات من مذنب عابر."
                            ),
                            durationMinutes = 28,
                            thumbnailUrl = Images.IMG_JOY,
                            streamUrl = Streams.MP4_JOY
                        ),
                        EpisodeModel(
                            id = "ser_star_s1e2",
                            seasonNumber = 1,
                            episodeNumber = 2,
                            title = LocalizedText("Cloud Harbor", "Le Port des Nuages", "ميناء السحاب"),
                            synopsis = LocalizedText(
                                "A solar glider carries the crew above an ocean of golden mist.",
                                "Un planeur solaire porte l'équipage au-dessus d'une mer de brume dorée.",
                                "تحمل طائرة شمسية الفريق فوق بحر من الضباب الذهبي."
                            ),
                            durationMinutes = 31,
                            thumbnailUrl = Images.IMG_BIG_BUCK,
                            streamUrl = Streams.MP4_BIG_BUCK
                        )
                    )
                )
            )
        )
    )

    val allVodItems: List<MediaItemModel> = movies + series

    val liveChannels: List<LiveChannelModel> = listOf(
        LiveChannelModel(
            id = "ch_cinetra_news_24",
            number = 101,
            name = "Cinetra World News",
            category = LiveCategoryKey.NEWS,
            logoInitials = "CWN",
            accentColorHex = 0xFFF43F5E,
            thumbnailUrl = Images.IMG_TEARS,
            streamUrl = Streams.BIPBOP_HLS,
            fallbackStreamUrl = Streams.BIG_BUCK_HLS,
            resolutionBadge = "HD 1080p",
            epgSchedule = listOf(
                EpgProgramModel(
                    id = "epg_101_1",
                    title = LocalizedText("Global Morning Briefing", "Journal du Matin", "نشرة الأخبار العالمية"),
                    description = LocalizedText(
                        "Live international headlines, markets, and technology dispatches.",
                        "L'actualité internationale, les marchés et la tech en direct.",
                        "عناوين الأخبار الدولية والأسواق والتقنية على الهواء مباشرة."
                    ),
                    startHourOffsetMinutes = -25,
                    durationMinutes = 60,
                    category = LocalizedText("Live News", "Actualités", "أخبار مباشرة")
                ),
                EpgProgramModel(
                    id = "epg_101_2",
                    title = LocalizedText("Tech & Future Forum", "Forum Tech & Futur", "منتدى التقنية والمستقبل"),
                    description = LocalizedText(
                        "In-depth roundtable on aerospace, AI, and clean energy breakthroughs.",
                        "Débat approfondi sur l'aérospatiale, l'IA et l'énergie propre.",
                        "حوار معمق حول الفضاء والذكاء الاصطناعي والطاقة النظيفة."
                    ),
                    startHourOffsetMinutes = 35,
                    durationMinutes = 60,
                    category = LocalizedText("Analysis", "Analyse", "تحليل")
                ),
                EpgProgramModel(
                    id = "epg_101_3",
                    title = LocalizedText("Evening World Report", "Édition du Soir", "التقرير المسائي"),
                    description = LocalizedText(
                        "Comprehensive prime-time coverage from bureaus worldwide.",
                        "Couverture complète depuis nos rédactions mondiales.",
                        "تغطية مسائية شاملة من مكاتبنا حول العالم."
                    ),
                    startHourOffsetMinutes = 95,
                    durationMinutes = 60,
                    category = LocalizedText("Prime News", "Grand Journal", "نشرة رئيسية")
                )
            )
        ),
        LiveChannelModel(
            id = "ch_apex_sports_hd",
            number = 102,
            name = "Apex Sports HD",
            category = LiveCategoryKey.SPORTS,
            logoInitials = "APX",
            accentColorHex = 0xFF10B981,
            thumbnailUrl = Images.IMG_BULLRUN,
            streamUrl = Streams.LIVE_TEST_HLS,
            fallbackStreamUrl = Streams.TEARS_OF_STEEL_HLS,
            resolutionBadge = "4K UHD",
            epgSchedule = listOf(
                EpgProgramModel(
                    id = "epg_102_1",
                    title = LocalizedText("Grand Prix Qualifying Live", "Qualifications Grand Prix", "التصفيات المباشرة للجائزة الكبرى"),
                    description = LocalizedText(
                        "Trackside telemetry and live lap-by-lap commentary.",
                        "Télémétrie en direct et commentaires tour par tour.",
                        "بث مباشر مع بيانات الحلبة والتعليق اللحظي."
                    ),
                    startHourOffsetMinutes = -15,
                    durationMinutes = 75,
                    category = LocalizedText("Motorsport", "Sport Auto", "رياضة السيارات")
                ),
                EpgProgramModel(
                    id = "epg_102_2",
                    title = LocalizedText("Champions Matchday Studio", "Studio Avant-Match", "استوديو ما قبل المباراة"),
                    description = LocalizedText(
                        "Tactical breakdowns and squad updates ahead of kickoff.",
                        "Analyses tactiques et compositions d'équipes.",
                        "تحليلات تكتيكية وتشكيلات الفرق قبل انطلاق المباراة."
                    ),
                    startHourOffsetMinutes = 60,
                    durationMinutes = 45,
                    category = LocalizedText("Football", "Football", "كرة القدم")
                )
            )
        ),
        LiveChannelModel(
            id = "ch_cine_premiere",
            number = 103,
            name = "CinePremiere One",
            category = LiveCategoryKey.CINEMA,
            logoInitials = "CP1",
            accentColorHex = 0xFFF59E0B,
            thumbnailUrl = Images.IMG_SINTEL,
            streamUrl = Streams.SINTEL_HLS,
            fallbackStreamUrl = Streams.MP4_SINTEL,
            resolutionBadge = "HD 1080p",
            epgSchedule = listOf(
                EpgProgramModel(
                    id = "epg_103_1",
                    title = LocalizedText("Director's Cut Showcase", "Sélection du Réalisateur", "عرض المخرج الخاص"),
                    description = LocalizedText(
                        "Curated modern sci-fi and fantasy feature presentations.",
                        "Sélection de longs-métrages fantastiques et science-fiction.",
                        "مختارات سينمائية من أفلام الخيال العلمي والفانتازيا."
                    ),
                    startHourOffsetMinutes = -20,
                    durationMinutes = 90,
                    category = LocalizedText("Cinema", "Cinéma", "سينما")
                ),
                EpgProgramModel(
                    id = "epg_103_2",
                    title = LocalizedText("Midnight Noir Classics", "Classiques Noir", "كلاسيكيات منتصف الليل"),
                    description = LocalizedText(
                        "Restored thriller masterpieces in widescreen.",
                        "Chefs-d'œuvre restaurés du cinéma à suspense.",
                        "روائع أفلام الإثارة المرممة بجودة عالية."
                    ),
                    startHourOffsetMinutes = 70,
                    durationMinutes = 90,
                    category = LocalizedText("Thriller", "Thriller", "إثارة")
                )
            )
        ),
        LiveChannelModel(
            id = "ch_terra_docs",
            number = 104,
            name = "Terra Horizon Docs",
            category = LiveCategoryKey.DOCUMENTARY,
            logoInitials = "THD",
            accentColorHex = 0xFF22D3EE,
            thumbnailUrl = Images.IMG_SUBARU,
            streamUrl = Streams.TEARS_OF_STEEL_HLS,
            fallbackStreamUrl = Streams.MP4_SUBARU,
            resolutionBadge = "4K UHD",
            epgSchedule = listOf(
                EpgProgramModel(
                    id = "epg_104_1",
                    title = LocalizedText("Oceans of Twilight", "Océans du Crépuscule", "محيطات الشفق"),
                    description = LocalizedText(
                        "Deep-sea expedition revealing bioluminescent reefs.",
                        "Expédition abyssale à la découverte des récifs bioluminescents.",
                        "رحلة استكشافية في أعماق البحار والشعاب المرجانية المضيئة."
                    ),
                    startHourOffsetMinutes = -10,
                    durationMinutes = 55,
                    category = LocalizedText("Nature", "Nature", "طبيعة")
                ),
                EpgProgramModel(
                    id = "epg_104_2",
                    title = LocalizedText("Cosmic Engineers", "Ingénieurs du Cosmos", "مهندسو الفضاء"),
                    description = LocalizedText(
                        "Inside the orbital telescopes mapping distant exoplanets.",
                        "Dans les coulisses des télescopes cartographiant les exoplanètes.",
                        "داخل التلسكوبات المدارية التي ترسم خرائط الكواكب البعيدة."
                    ),
                    startHourOffsetMinutes = 45,
                    durationMinutes = 60,
                    category = LocalizedText("Science", "Science", "علوم")
                )
            )
        ),
        LiveChannelModel(
            id = "ch_nova_music",
            number = 105,
            name = "Nova Pulse Music",
            category = LiveCategoryKey.MUSIC,
            logoInitials = "NPM",
            accentColorHex = 0xFFA855F7,
            thumbnailUrl = Images.IMG_FUN,
            streamUrl = Streams.BIG_BUCK_HLS,
            fallbackStreamUrl = Streams.MP4_FUN,
            resolutionBadge = "HD Audio+",
            epgSchedule = listOf(
                EpgProgramModel(
                    id = "epg_105_1",
                    title = LocalizedText("Synthwave Sessions Live", "Sessions Synthwave", "جلسات موسيقية مباشرة"),
                    description = LocalizedText(
                        "Continuous live studio concerts and visualizers.",
                        "Concerts studio en direct et visuels immersifs.",
                        "حفلات استوديو مباشرة وعروض بصرية متواصلة."
                    ),
                    startHourOffsetMinutes = -30,
                    durationMinutes = 60,
                    category = LocalizedText("Live Stage", "Scène Live", "حفل مباشر")
                ),
                EpgProgramModel(
                    id = "epg_105_2",
                    title = LocalizedText("Acoustic Rooftop", "Acoustique sur les Toits", "جلسة صوتية"),
                    description = LocalizedText(
                        "Intimate unplugged performances from emerging artists.",
                        "Performances acoustiques intimistes d'artistes émergents.",
                        "عروض موسيقية هادئة لفنانين صاعدين."
                    ),
                    startHourOffsetMinutes = 30,
                    durationMinutes = 60,
                    category = LocalizedText("Acoustic", "Acoustique", "موسيقى هادئة")
                )
            )
        ),
        LiveChannelModel(
            id = "ch_lumina_kids",
            number = 106,
            name = "Lumina Kids",
            category = LiveCategoryKey.KIDS,
            logoInitials = "LKD",
            accentColorHex = 0xFF38BDF8,
            thumbnailUrl = Images.IMG_BIG_BUCK,
            streamUrl = Streams.MP4_BIG_BUCK,
            fallbackStreamUrl = Streams.BIPBOP_HLS,
            resolutionBadge = "HD 1080p",
            epgSchedule = listOf(
                EpgProgramModel(
                    id = "epg_106_1",
                    title = LocalizedText("Woodland Tales", "Contes de la Forêt", "حكايات الغابة"),
                    description = LocalizedText(
                        "Animated adventures promoting teamwork and kindness.",
                        "Aventures animées célébrant l'entraide et l'amitié.",
                        "مغامرات رسوم متحركة ممتعة تعزز التعاون والصداقة."
                    ),
                    startHourOffsetMinutes = -18,
                    durationMinutes = 45,
                    category = LocalizedText("Family", "Famille", "عائلي")
                ),
                EpgProgramModel(
                    id = "epg_106_2",
                    title = LocalizedText("Junior Inventors Club", "Club des Jeunes Inventeurs", "نادي المخترعين الصغار"),
                    description = LocalizedText(
                        "Creative science stories for curious minds.",
                        "Histoires scientifiques créatives pour esprits curieux.",
                        "قصص علمية مبتكرة للعقول الفضولية."
                    ),
                    startHourOffsetMinutes = 27,
                    durationMinutes = 45,
                    category = LocalizedText("Education", "Éducatif", "تعليمي")
                )
            )
        )
    )

    fun findMediaById(id: String): MediaItemModel? = allVodItems.firstOrNull { it.id == id }

    fun findChannelById(id: String): LiveChannelModel? = liveChannels.firstOrNull { it.id == id }

    fun getRelatedMedia(item: MediaItemModel): List<MediaItemModel> {
        return allVodItems.filter { candidate ->
            candidate.id != item.id && candidate.genres.any { it in item.genres }
        }.ifEmpty { allVodItems.filter { it.id != item.id } }.take(6)
    }

    fun getFeaturedBanner(): MediaItemModel = movies.first { it.isFeatured }
}
