package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/** The enemy in the pre-turn list at enemyIndex died at collisionPosition.
 * A non-null replacementPosition is the new enemy's spawn in the same slot.
 */
/**
 * Event describing a guardian removed after colliding with the hero.
 *
 * @param enemyIndex enemy slot before removal
 * @param collisionPosition position where contact occurred
 * @param replacementPosition new enemy position, or null when no replacement is possible
 */
public record EnemyDefeated(int enemyIndex, Position collisionPosition, Position replacementPosition)
        implements GameEvent {}
