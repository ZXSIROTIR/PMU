package com.ip312.labs

class Position(
    var x: Float,
    var y: Float
)

enum class BugType(
    val baseSpeed: Float,
    val size: Float,
    val points: Int
) {
    NORMAL(
        baseSpeed = 150f,
        size = 40f,
        points = 10
    ),

    FAST(
        baseSpeed = 260f,
        size = 30f,
        points = 20
    ),

    RARE(
        baseSpeed = 100f,
        size = 52f,
        points = 50
    ),

    GOLD(
        baseSpeed = 200f,
        size = 44f,
        points = 0
    )
}

data class Bug(
    val id: Long,
    val position: Position,
    val speed: Float,
    val size: Float,
    val type: BugType,
    val points: Int,
    var directionX: Float,
    var directionY: Float,
    var driftX: Float = 0f,
    var driftY: Float = 0f,
    val expiresAt: Long = Long.MAX_VALUE
)
