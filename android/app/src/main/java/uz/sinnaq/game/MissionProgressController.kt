package uz.sinnaq.game

data class MissionRuntimeState(var dialogueIndex: Int = 0)

sealed class MissionInteractionResult {
    data class Dialogue(val line: MissionDialogueLine) : MissionInteractionResult()
    data class Blocked(val message: String) : MissionInteractionResult()
    data class Choice(val choices: List<MissionChoice>) : MissionInteractionResult()
    object Complete : MissionInteractionResult()
}

object MissionProgressController {
    fun interact(
        step: MissionStep,
        state: MissionRuntimeState,
        inVehicle: Boolean,
        hostilesRemaining: Int
    ): MissionInteractionResult {
        if (step.actionType == MissionActionType.DRIVE && !inVehicle) {
            return MissionInteractionResult.Blocked("Bul tapsırma ushın kólikke miniń.")
        }
        if (step.actionType != MissionActionType.DRIVE && inVehicle) {
            return MissionInteractionResult.Blocked("Kólikten túsip, nısanaǵa jaqınlań.")
        }
        if ((step.actionType == MissionActionType.COMBAT || step.actionType == MissionActionType.PROTECT) &&
            hostilesRemaining > 0
        ) {
            return MissionInteractionResult.Blocked("Aldıńǵı qarsılaslardı jeńiń.")
        }
        if (state.dialogueIndex < step.dialogue.size) {
            val line = step.dialogue[state.dialogueIndex]
            state.dialogueIndex += 1
            return MissionInteractionResult.Dialogue(line)
        }
        if (step.choices.isNotEmpty()) {
            return MissionInteractionResult.Choice(step.choices)
        }
        return MissionInteractionResult.Complete
    }
}
