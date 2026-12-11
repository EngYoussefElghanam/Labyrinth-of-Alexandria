package com.alexu.cse223.labyrinth.adapter.hud;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Position;

/** Immutable HUD read model shared by the projector and facade. */
/** Values displayed by the game HUD.
 * @param lives current hero lives
 * @param gemsCollected total gems collected in this game
 * @param turns completed turn count
 * @param position current hero position
 * @param status current game status
 * @param levelId current difficulty id
 * @param compass direction from the hero toward the nearest exit
 */
public record HudSnapshot(
        int lives,
        int gemsCollected,
        int turns,
        Position position,
        GameStatus status,
        String levelId,
        String compass) {}
