package com.lovelycatv.aster.generator

import com.lovelycatv.aster.crypto.randomBytes
import kotlin.math.ln

/** 密码与口令生成器，随机源取自平台安全随机数并按拒绝采样消除取模偏差。 */
object PasswordGenerator {
    /** 密码默认长度。 */
    const val DEFAULT_LENGTH = 16

    /** 密码长度下限，低于字符集数量时无法为每个字符集取到字符。 */
    const val MIN_LENGTH = 6

    /** 密码长度上限。 */
    const val MAX_LENGTH = 64

    /** 口令默认单词数量。 */
    const val DEFAULT_WORD_COUNT = 6

    /** 口令单词数量下限。 */
    const val MIN_WORD_COUNT = 4

    /** 口令单词数量上限。 */
    const val MAX_WORD_COUNT = 10

    // 易混淆字符在开启排除时从字符集剔除
    private const val AMBIGUOUS_CHARACTERS = "0O1lI"

    // 单词表固定 256 词，每个单词提供 8 bit 熵
    private const val WORD_COUNT = 256

    // 两位数字取值 10–99 共 90 种，符号后缀共 8 种
    private const val DIGIT_SUFFIX_RANGE = 90
    private const val SYMBOL_SUFFIX = "!@#$%&*?"

    // 单词表内置且长度固定为 WORD_COUNT，改表须同步该常量以保持熵估计有效
    private val WORDS: List<String> = """
        acorn amber anchor apron arrow aspen badge bamboo barrel beacon bench blade
        bloom board bottle branch brave brick bridge bronze bubble bucket butter cabin
        cable candle canoe canyon carpet castle cedar cello chalk cherry chess chimney
        cinder circle clay cloak clock clover cobalt coconut compass copper coral couch
        crane crater crystal cube daisy dance desert dolphin donkey dragon drum dungeon
        ember emerald engine falcon feather fence field flame flint flute forest fountain
        frost funnel garden garlic geyser glacier glass glove granite grape guitar
        gutter hammer harvest hazel helmet hollow honey hurdle iceberg igloo island
        ivory jacket jaguar jasmine jelly journal jungle kernel kitten knight ladder
        lagoon lantern latch lattice lens lever light lizard lobby lotus magnet mango
        maple marker market meadow melon meteor mitten mortar moss muffin mural napkin
        nectar needle noodle north nozzle oasis ocean olive opal orange orchid otter
        oven palace panther parcel peach pearl pebble pepper pillow planet plaster
        plume polish portal powder prism puppet quail quarry quartz quilt quiver rabbit
        raven ribbon ridge robot rocket ruby rudder saddle satin scarf scepter shard
        shell shield signal silver slate sleigh slipper solar spade spark sponge spool
        spruce square squirrel star statue steam storm stream summit swallow sweater
        talon tangle tapestry temple thimble thorn tiger timber token tomato topaz
        tower trail train tray treasure trellis trinket trophy tulip tumble tunnel
        twilight umber umbrella uniform upland urchin valley vanilla vessel violet
        violin visor voyage wagon walrus wand water weasel whale whistle widget willow
        winter wizard wolf wool wreath yacht yarn yellow yogurt zebra zenith zinc zipper
    """.trimIndent().split(' ', '\n')

    /** 按 [spec] 生成随机密码，无可用字符集时返回 null。 */
    fun generate(spec: PasswordSpec): GeneratedSecret? {
        // 1. 逐字符集剔除易混淆字符，保留仍有字符可用的集合
        val sets = PasswordCharset.entries
            .filter { charset -> charset in spec.charsets }
            .map { charset ->
                if (spec.excludeAmbiguous) {
                    charset.characters.filter { character -> character !in AMBIGUOUS_CHARACTERS }
                } else {
                    charset.characters
                }
            }
            .filter { characters -> characters.isNotEmpty() }
        if (sets.isEmpty()) return null

        // 2. 每个字符集各取一个字符，其余从全集补齐到目标长度
        val pool = sets.joinToString("")
        val length = spec.length.coerceAtLeast(sets.size)
        val characters = sets.mapTo(mutableListOf()) { set -> set[randomIndex(set.length)] }
        while (characters.size < length) {
            characters.add(pool[randomIndex(pool.length)])
        }

        // 3. 打乱位置避免字符集位置可预测，截取目标长度并按全集规模计算熵
        shuffle(characters)
        return GeneratedSecret(
            value = characters.take(length).joinToString(""),
            entropyBits = length * log2(pool.length),
        )
    }

    /** 按 [spec] 生成随机口令。 */
    fun generatePassphrase(spec: PassphraseSpec): GeneratedSecret {
        // 1. 按单词数量随机取词，按需首字母大写
        val count = spec.wordCount.coerceAtLeast(1)
        val picked = List(count) {
            val word = WORDS[randomIndex(WORDS.size)]
            if (spec.capitalize) word.replaceFirstChar { character -> character.uppercase() } else word
        }

        // 2. 连字符连接后按需追加两位数字与一位符号，并累计各自的熵
        val value = StringBuilder(picked.joinToString("-"))
        var entropyBits = count * log2(WORDS.size)
        if (spec.appendDigits) {
            value.append('-').append(10 + randomIndex(DIGIT_SUFFIX_RANGE))
            entropyBits += log2(DIGIT_SUFFIX_RANGE)
        }
        if (spec.appendSymbol) {
            value.append(SYMBOL_SUFFIX[randomIndex(SYMBOL_SUFFIX.length)])
            entropyBits += log2(SYMBOL_SUFFIX.length)
        }
        return GeneratedSecret(value = value.toString(), entropyBits = entropyBits)
    }

    // 拒绝采样取 [0, bound) 的下标，丢弃落入末尾不完整区间的字节以消除取模偏差
    private fun randomIndex(bound: Int): Int {
        val limit = (256 / bound) * bound
        while (true) {
            val value = randomBytes(1)[0].toInt() and 0xFF
            if (value < limit) return value % bound
        }
    }

    // Fisher–Yates 洗牌，与字符抽取共用同一安全随机源
    private fun shuffle(characters: MutableList<Char>) {
        for (index in characters.lastIndex downTo 1) {
            val target = randomIndex(index + 1)
            val swap = characters[index]
            characters[index] = characters[target]
            characters[target] = swap
        }
    }

    private fun log2(value: Int): Double = ln(value.toDouble()) / ln(2.0)
}
