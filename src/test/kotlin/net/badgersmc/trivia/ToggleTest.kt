package net.badgersmc.trivia

import io.mockk.every
import io.mockk.mockk
import net.badgersmc.trivia.infrastructure.bukkit.TriviaBukkitCommand
import net.badgersmc.trivia.infrastructure.di.ServiceModule
import net.badgersmc.trivia.infrastructure.persistence.ParticipationPreferences
import org.bukkit.entity.Player
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.UUID
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ToggleTest {
    @Test
    fun ordinaryPlayersCanDiscoverBothCommands() {
        val player = mockk<Player>(relaxed = true)
        every { player.hasPermission("lumatrivia.use") } returns true
        val command = TriviaBukkitCommand(mockk(), mockk(), mockk(), mockk(relaxed = true))
        assertTrue(command.tabComplete(player, "trivia", arrayOf("")).containsAll(listOf("off", "on")))
    }

    @Test
    fun commandPersistsChangesWithoutClearingOtherOptOuts(@TempDir dir: File) {
        val file = File(dir, "preferences.yml")
        val other = UUID.randomUUID()
        file.writeText("opted-out:\n- $other\n")
        val id = UUID.randomUUID()
        val player = mockk<Player>(relaxed = true)
        every { player.uniqueId } returns id
        every { player.hasPermission("lumatrivia.use") } returns true
        val services = mockk<ServiceModule>(relaxed = true)
        every { services.participation } returns ParticipationPreferences(file)
        val command = TriviaBukkitCommand(mockk(), mockk(), mockk(relaxed = true), services)
        command.execute(player, "trivia", arrayOf("off"))
        assertFalse(ParticipationPreferences(file).isOptedIn(id))
        command.execute(player, "trivia", arrayOf("on"))
        assertTrue(ParticipationPreferences(file).isOptedIn(id))
        assertFalse(ParticipationPreferences(file).isOptedIn(other))
    }
}
