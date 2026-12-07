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

@Configuration
public class InfrastructureConfiguration {

    @Bean
    public MazeSource mazeSource() {
        return new JsonMazeSource();
    }

    @Bean
    public EnemyFactory enemyFactory() {
        return new EnemyFactory();
    }

    @Bean
    @Scope("prototype")
    public GameSessionBuilder gameSessionBuilder(EnemyFactory factory) {
        return new GameSessionBuilder(factory);
    }

    @Bean
    public GameRepository gameRepository() {
        return new InMemoryGameRepository();
    }

    @Bean
    public EnemyStrategyRegistry enemyStrategyRegistry() {
        EnemyStrategyRegistry registry = new EnemyStrategyRegistry();
        registry.register("EASY", new RandomWalkStrategy());
        registry.register("MEDIUM", new GreedyChaseStrategy());
        registry.register("HARD", new ShortestPathChaseStrategy());
        return registry;
    }
}
