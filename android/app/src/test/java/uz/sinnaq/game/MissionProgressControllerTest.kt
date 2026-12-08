package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MissionProgressControllerTest {
    private fun step(
        action: MissionActionType,
        choices: List<MissionChoice> = emptyList(),
        dialogue: List<MissionDialogueLine> = listOf(
            MissionDialogueLine("A", "First line"),
            MissionDialogueLine("B", "Second line")
        )
    ) = MissionStep("C1-M1", 0, "Qaytish", "Test", "Objective", emptySet(), choices, action, dialogue)

    @Test fun driveMissionRequiresVehicleBeforeDialogue() {
        val state = MissionRuntimeState()
        val mission = step(MissionActionType.DRIVE)
        assertTrue(MissionProgressController.interact(mission, state, false, 0) is MissionInteractionResult.Blocked)
        assertEquals(0, state.dialogueIndex)
        assertTrue(MissionProgressController.interact(mission, state, true, 0) is MissionInteractionResult.Dialogue)
    }

    @Test fun onFootMissionRequiresPlayerToExitVehicle() {
        val state = MissionRuntimeState()
        val mission = step(MissionActionType.TALK)
        assertTrue(MissionProgressController.interact(mission, state, true, 0) is MissionInteractionResult.Blocked)
        assertEquals(0, state.dialogueIndex)
        assertTrue(MissionProgressController.interact(mission, state, false, 0) is MissionInteractionResult.Dialogue)
    }

    @Test fun combatMissionCannotCompleteWhileHostilesRemain() {
        val state = MissionRuntimeState()
        val mission = step(MissionActionType.COMBAT, dialogue = emptyList())
        assertTrue(MissionProgressController.interact(mission, state, false, 2) is MissionInteractionResult.Blocked)
        assertTrue(MissionProgressController.interact(mission, state, false, 0) is MissionInteractionResult.Complete)
    }

    @Test fun dialogueAdvancesOneLinePerInteractionThenCompletes() {
        val state = MissionRuntimeState()
        val mission = step(MissionActionType.INVESTIGATE, dialogue = listOf(
            MissionDialogueLine("A", "First"),
            MissionDialogueLine("B", "Second")
        ))
        val first = MissionProgressController.interact(mission, state, false, 0) as MissionInteractionResult.Dialogue
        val second = MissionProgressController.interact(mission, state, false, 0) as MissionInteractionResult.Dialogue
        assertEquals("First", first.line.text)
        assertEquals("Second", second.line.text)
        assertTrue(MissionProgressController.interact(mission, state, false, 0) is MissionInteractionResult.Complete)
    }

    @Test fun choiceAppearsOnlyAfterDialogueIsFinished() {
        val state = MissionRuntimeState()
        val choices = listOf(MissionChoice("a", "Option A", "a", "A"), MissionChoice("b", "Option B", "b", "B"))
        val mission = step(MissionActionType.CHOICE, choices)
        assertTrue(MissionProgressController.interact(mission, state, false, 0) is MissionInteractionResult.Dialogue)
        assertTrue(MissionProgressController.interact(mission, state, false, 0) is MissionInteractionResult.Dialogue)
        val result = MissionProgressController.interact(mission, state, false, 0)
        assertTrue(result is MissionInteractionResult.Choice)
        assertEquals(2, (result as MissionInteractionResult.Choice).choices.size)
    }
}

class MissionDialogueCatalogTest {
    @Test fun allThirtyMissionsHaveActionsAndDialogue() {
        assertEquals(30, NativeMissionCatalog.steps.size)
        NativeMissionCatalog.steps.forEachIndexed { index, step ->
            assertEquals(MissionDialogueCatalog.action(index), step.actionType)
            assertTrue("Mission $index needs at least two dialogue lines", step.dialogue.size >= 2)
        }
    }

    @Test fun storyFlagsChangeLaterDialogue() {
        val local = NativeMissionCatalog.step(11, setOf("trust_local"))
        val official = NativeMissionCatalog.step(11, setOf("trust_contact"))
        assertTrue(local.dialogue.first().text != official.dialogue.first().text)

        val published = NativeMissionCatalog.step(15, setOf("evidence_public"))
        val protected = NativeMissionCatalog.step(15, setOf("source_protected"))
        assertTrue(published.dialogue.first().text != protected.dialogue.first().text)
    }

    @Test fun actionCatalogIncludesDrivingCombatRescueAndProtection() {
        val actions = NativeMissionCatalog.steps.map { it.actionType }.toSet()
        assertTrue(MissionActionType.DRIVE in actions)
        assertTrue(MissionActionType.COMBAT in actions)
        assertTrue(MissionActionType.RESCUE in actions)
        assertTrue(MissionActionType.PROTECT in actions)
        assertTrue(MissionActionType.CHOICE in actions)
    }
}
