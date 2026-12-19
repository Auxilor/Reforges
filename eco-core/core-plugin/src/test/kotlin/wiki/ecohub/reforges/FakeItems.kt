package wiki.ecohub.reforges

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.fast
import java.util.concurrent.ConcurrentHashMap

/** A persistent data container that keeps values in memory. */
fun fakeContainer(): PersistentDataContainer {
    val values = ConcurrentHashMap<NamespacedKey, Any>()

    return mockk {
        every { get(any(), any<PersistentDataType<Any, Any>>()) } answers { values[firstArg()] }
        every { set(any(), any<PersistentDataType<Any, Any>>(), any()) } answers {
            values[firstArg()] = thirdArg()
        }
        every { remove(any()) } answers { values.remove(firstArg<NamespacedKey>()) }
        every { has(any(), any<PersistentDataType<Any, Any>>()) } answers {
            values.containsKey(firstArg<NamespacedKey>())
        }
    }
}

/** An item whose `fast()` container keeps values in memory. */
fun fakeItem(): ItemStack {
    offlineKeys()
    mockkStatic("wiki.ecohub.game.item.ItemStacksKt")

    val container = fakeContainer()
    val fastItem = mockk<FastItemStack> { every { persistentDataContainer } returns container }

    return mockk(relaxed = true) {
        every { fast() } returns fastItem
    }
}
