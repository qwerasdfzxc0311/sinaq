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
        val left=x-radius; val right=x+radius; val top=z-radius; val bottom=z+radius
        if(right<minX||left>maxX||bottom<minZ||top>maxZ)return false
        if(contains(x,z,polygon)||contains(left,top,polygon)||contains(right,top,polygon)||
            contains(left,bottom,polygon)||contains(right,bottom,polygon))return true
        val count=polygon.size/2
        for(i in 0 until count) {
            val j=(i+1)%count
            val ax=polygon[i*2]; val az=polygon[i*2+1]
            val bx=polygon[j*2]; val bz=polygon[j*2+1]
            if(ax in left..right && az in top..bottom)return true
            if(segmentsIntersect(ax,az,bx,bz,left,top,right,top)||
                segmentsIntersect(ax,az,bx,bz,right,top,right,bottom)||
                segmentsIntersect(ax,az,bx,bz,right,bottom,left,bottom)||
                segmentsIntersect(ax,az,bx,bz,left,bottom,left,top))return true
        }
        return false
    }
    private fun segmentsIntersect(ax:Float,ay:Float,bx:Float,by:Float,cx:Float,cy:Float,dx:Float,dy:Float):Boolean {
        if(maxOf(ax,bx)<minOf(cx,dx)||minOf(ax,bx)>maxOf(cx,dx)||maxOf(ay,by)<minOf(cy,dy)||minOf(ay,by)>maxOf(cy,dy))return false
        fun orient(px:Float,py:Float,qx:Float,qy:Float,rx:Float,ry:Float)=(qx-px)*(ry-py)-(qy-py)*(rx-px)
        val o1=orient(ax,ay,bx,by,cx,cy); val o2=orient(ax,ay,bx,by,dx,dy)
        val o3=orient(cx,cy,dx,dy,ax,ay); val o4=orient(cx,cy,dx,dy,bx,by)
        return ((o1<=0f&&o2>=0f)||(o1>=0f&&o2<=0f)) && ((o3<=0f&&o4>=0f)||(o3>=0f&&o4<=0f))
    }
}
