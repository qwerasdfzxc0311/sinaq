package uz.sinnaq.game

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

object CombatEngine {
    fun canMeleeHit(playerX:Float,playerZ:Float,playerYaw:Float,targetX:Float,targetZ:Float,
                    range:Float=2.8f,minimumFacingDot:Float=.25f):Boolean {
        val dx=targetX-playerX; val dz=targetZ-playerZ
        val distance=hypot(dx,dz)
        if(distance<.25f||distance>range)return false
        val forwardX=sin(playerYaw); val forwardZ=-cos(playerYaw)
        val dot=(dx*forwardX+dz*forwardZ)/distance
        return dot>=minimumFacingDot
    }
    fun cooldownReady(nowSeconds:Float,lastAttackSeconds:Float,cooldownSeconds:Float=.65f):Boolean =
        nowSeconds-lastAttackSeconds>=cooldownSeconds
    fun damageWindowReady(nowSeconds:Float,lastDamageSeconds:Float,invulnerabilitySeconds:Float=.85f):Boolean =
        nowSeconds.isFinite() && lastDamageSeconds.isFinite() && invulnerabilitySeconds.isFinite() &&
            invulnerabilitySeconds.coerceIn(.1f,3f)>=0f && nowSeconds-lastDamageSeconds>=invulnerabilitySeconds.coerceIn(.1f,3f)

    fun applyDamage(currentHealth:Int,damage:Int):Int =
        (currentHealth-max(0,damage)).coerceAtLeast(0)
}
