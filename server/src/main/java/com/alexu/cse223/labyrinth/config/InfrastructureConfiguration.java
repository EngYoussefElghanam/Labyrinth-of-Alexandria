package com.alexu.cse223.labyrinth.config;

import com.alexu.cse223.labyrinth.domain.strategy.EnemyStrategyRegistry;
import com.alexu.cse223.labyrinth.domain.strategy.GreedyChaseStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.RandomWalkStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.ShortestPathChaseStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InfrastructureConfiguration {


    @Bean
    public EnemyStrategyRegistry enemyStrategyRegistry() {
        EnemyStrategyRegistry registry = new EnemyStrategyRegistry();
        registry.register("EASY", new RandomWalkStrategy());
        registry.register("MEDIUM", new GreedyChaseStrategy());
        registry.register("HARD", new ShortestPathChaseStrategy());
        return registry;
    }

}
