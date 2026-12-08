package uz.sinnaq.game

object FootprintCollision {
    fun contains(x:Float,z:Float,polygon:FloatArray):Boolean {
        val count=polygon.size/2
        if(count<3)return false
        var inside=false
        var j=count-1
        for(i in 0 until count) {
            val xi=polygon[i*2]; val zi=polygon[i*2+1]
            val xj=polygon[j*2]; val zj=polygon[j*2+1]
            val crosses=(zi>z)!=(zj>z) && x<(xj-xi)*(z-zi)/(zj-zi+1e-8f)+xi
            if(crosses)inside=!inside
            j=i
        }
        return inside
    }

    fun blocks(x:Float,z:Float,radius:Float,minX:Float,maxX:Float,minZ:Float,maxZ:Float,polygon:FloatArray):Boolean {
        if(x<minX-radius||x>maxX+radius||z<minZ-radius||z>maxZ+radius)return false
        return contains(x-radius,z-radius,polygon)||contains(x+radius,z-radius,polygon)||
            contains(x-radius,z+radius,polygon)||contains(x+radius,z+radius,polygon)||contains(x,z,polygon)
    }
}
