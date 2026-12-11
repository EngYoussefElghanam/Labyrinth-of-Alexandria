package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/** The enemy in the pre-turn list at enemyIndex died at collisionPosition.
 * A non-null replacementPosition is the new enemy's spawn in the same slot.
 */
public record EnemyDefeated(int enemyIndex, Position collisionPosition, Position replacementPosition)
        implements GameEvent {}
