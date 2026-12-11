package com.alexu.cse223.labyrinth.config;

import com.alexu.cse223.labyrinth.adapter.maze.JsonMazeSource;
import com.alexu.cse223.labyrinth.adapter.maze.MazeSource;
import com.alexu.cse223.labyrinth.domain.creation.EnemyFactory;
import com.alexu.cse223.labyrinth.domain.creation.GameSessionBuilder;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyStrategyRegistry;
import com.alexu.cse223.labyrinth.domain.strategy.GreedyChaseStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.RandomWalkStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.ShortestPathChaseStrategy;
import com.alexu.cse223.labyrinth.repository.GameRepository;
import com.alexu.cse223.labyrinth.repository.InMemoryGameRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

/** Creates the maze, game storage, and movement strategy beans. */
@Configuration
public class InfrastructureConfiguration {

    /** Creates the Spring infrastructure configuration. */
    public InfrastructureConfiguration() {}

    /** Creates the JSON-backed maze source.
     * @return maze source that reads bundled maze files
     */
    @Bean
    public MazeSource mazeSource() {
        return new JsonMazeSource();
    }

    /** Creates the enemy factory.
     * @return factory for game enemies
     */
    @Bean
    public EnemyFactory enemyFactory() {
        return new EnemyFactory();
    }

    /** Creates a fresh builder for each game session.
     * @param factory factory used to create enemies
     * @return session builder
     */
    @Bean
    @Scope("prototype")
    public GameSessionBuilder gameSessionBuilder(EnemyFactory factory) {
        return new GameSessionBuilder(factory);
    }

    /** Creates the in-memory game repository.
     * @return repository for active sessions
     */
    @Bean
    public GameRepository gameRepository() {
        return new InMemoryGameRepository();
    }

    /** Registers the movement strategy for each difficulty.
     * @return registry containing Easy, Medium, and Hard strategies
     */
    @Bean
    public EnemyStrategyRegistry enemyStrategyRegistry() {
        EnemyStrategyRegistry registry = new EnemyStrategyRegistry();
        registry.register("EASY", new RandomWalkStrategy());
        registry.register("MEDIUM", new GreedyChaseStrategy());
        registry.register("HARD", new ShortestPathChaseStrategy());
        return registry;
    }
}
