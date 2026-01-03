package be.kdg.ip3.arc.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQTopology {
    
    //EXCHANGE NAMES
    public static final String GAME_EVENTS_EXCHANGE = "game.events.topic";
    public static final String ANALYTICS_EVENTS_EXCHANGE = "analytics.events.fanout";

    //ROUTING KEYS - Game Events (Pattern: game.{gameType}.{eventType})
    public static final String ROUTING_KEY_TICTACTOE_MOVE_MADE = "game.tictactoe.move_made";
    public static final String ROUTING_KEY_TICTACTOE_GAME_ENDED = "game.tictactoe.game_ended";
    public static final String ROUTING_KEY_TICTACTOE_GAME_STARTED = "game.tictactoe.game_started";
    public static final String ROUTING_KEY_TICTACTOE_PLAYER_JOINED = "game.tictactoe.player_joined";

    public static final String ROUTING_KEY_CONNECTFOUR_MOVE_MADE = "game.connect_four.move_made";
    public static final String ROUTING_KEY_CONNECTFOUR_GAME_ENDED = "game.connect_four.game_ended";
    public static final String ROUTING_KEY_CONNECTFOUR_GAME_STARTED = "game.connect_four.game_started";
    public static final String ROUTING_KEY_CONNECTFOUR_PLAYER_JOINED = "game.connect_four.player_joined";
    public static final String ROUTING_KEY_CONNECTFOUR_ACHIEVEMENT_ACQUIRED = "game.connect_four.achievement_acquired";
    
    public static final String ROUTING_KEY_BLOKUS_MOVE_MADE = "game.blokus.move_made";
    public static final String ROUTING_KEY_BLOKUS_GAME_ENDED = "game.blokus.game_ended";
    public static final String ROUTING_KEY_BLOKUS_GAME_STARTED = "game.blokus.game_started";
    public static final String ROUTING_KEY_BLOKUS_ACHIEVEMENT_ACQUIRED = "game.blokus.achievement_acquired";

    public static final String ROUTING_KEY_TICTACTOE_ACHIEVEMENT_ACQUIRED = "game.tic-tac-toe.achievement_acquired";

    public static final String ROUTING_KEY_GO_MOVE_MADE = "game.go.move_made";
    public static final String ROUTING_KEY_GO_GAME_ENDED = "game.go.game_ended";
    public static final String ROUTING_KEY_GO_GAME_STARTED = "game.go.game_started";
    public static final String ROUTING_KEY_GO_PASS_MADE = "game.go.pass_made";
    public static final String ROUTING_KEY_GO_ACHIEVEMENT_ACQUIRED = "game.go.achievement_acquired";

    public static final String ROUTING_KEY_ROLIT_MOVE_MADE = "game.rolit.move_made";
    public static final String ROUTING_KEY_ROLIT_GAME_ENDED = "game.rolit.game_ended";
    public static final String ROUTING_KEY_ROLIT_GAME_STARTED = "game.rolit.game_started";
    public static final String ROUTING_KEY_ROLIT_ACHIEVEMENT_ACQUIRED = "game.rolit.achievement_acquired";


    public static final String ROUTING_KEY_CHESS_MOVE_MADE = "game.chess.move_made";
    public static final String ROUTING_KEY_CHESS_GAME_ENDED = "game.chess.game_ended";
    public static final String ROUTING_KEY_CHESS_GAME_STARTED = "game.chess.game_started";
    public static final String ROUTING_KEY_CHESS_ACHIEVEMENT_ACQUIRED = "game.chess.achievement_acquired";

    public static final String ROUTING_KEY_ACHIEVEMENT_ACQUIRED = "achievement.acquired";
    
    // Game Registration
    public static final String ROUTING_KEY_GAME_REGISTERED = "game.registered";
    public static final String ROUTING_KEY_BLOKUS_REGISTRATION_CONFIRMED = "game.blokus.registration_confirmed";
    public static final String ROUTING_KEY_GO_REGISTRATION_CONFIRMED = "game.go.registration_confirmed";
    public static final String ROUTING_KEY_ROLIT_REGISTRATION_CONFIRMED = "game.rolit.registration_confirmed";

    //QUEUE NAMES
    public static final String PLATFORM_GAME_EVENTS_QUEUE = "platform.game_events.queue";
    public static final String PLATFORM_MOVE_MADE_QUEUE = "platform.move_made.queue";
    public static final String PLATFORM_GAME_ENDED_QUEUE = "platform.game_ended.queue";
    public static final String PLATFORM_GAME_STARTED_QUEUE = "platform.game_started.queue";
    public static final String PLATFORM_PLAYER_JOINED_QUEUE = "platform.player_joined.queue";
    public static final String PLATFORM_STATISTICS_QUEUE = "platform.statistics.queue";
    public static final String PLATFORM_ACHIEVEMENT_QUEUE = "platform.achievements.queue";
    public static final String ANALYTICS_ALL_EVENTS_QUEUE = "analytics.all_events.queue";
    public static final String PLATFORM_GAME_REGISTRATION_QUEUE = "platform.game_registration.queue";

    //EXCHANGES
    @Bean
    public TopicExchange gameEventsExchange() {
        return new TopicExchange(GAME_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public FanoutExchange analyticsEventsExchange() {
        return new FanoutExchange(ANALYTICS_EVENTS_EXCHANGE, true, false);
    }

    //QUEUES
    @Bean
    public Queue platformGameEventsQueue() {
        return new Queue(PLATFORM_GAME_EVENTS_QUEUE, true);
    }

    @Bean
    public Queue platformMoveMadeQueue() {
        return new Queue(PLATFORM_MOVE_MADE_QUEUE, true);
    }

    @Bean
    public Queue platformGameEndedQueue() {
        return new Queue(PLATFORM_GAME_ENDED_QUEUE, true);
    }

    @Bean
    public Queue platformGameStartedQueue() {
        return new Queue(PLATFORM_GAME_STARTED_QUEUE, true);
    }

    @Bean
    public Queue platformPlayerJoinedQueue() {
        return new Queue(PLATFORM_PLAYER_JOINED_QUEUE, true);
    }

    @Bean
    public Queue platformStatisticsQueue() {
        return new Queue(PLATFORM_STATISTICS_QUEUE, true);
    }

    @Bean
    public Queue analyticsAllEventsQueue() {
        return new Queue(ANALYTICS_ALL_EVENTS_QUEUE, true);
    }

    @Bean
    public Queue platformAchievementQueue() {
        return new Queue(PLATFORM_ACHIEVEMENT_QUEUE, true);
    }

    //BINDINGS - Tic-Tac-Toe Events to Platform
    @Bean
    public Binding bindTicTacToeMoveMadeToPlatform() {
        return BindingBuilder
                .bind(platformMoveMadeQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_TICTACTOE_MOVE_MADE);
    }

    @Bean
    public Binding bindTicTacToeGameEndedToPlatform() {
        return BindingBuilder
                .bind(platformGameEndedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_TICTACTOE_GAME_ENDED);
    }

    @Bean
    public Binding bindTicTacToeGameStartedToPlatform() {
        return BindingBuilder
                .bind(platformGameStartedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_TICTACTOE_GAME_STARTED);
    }

    @Bean
    public Binding bindTicTacToePlayerJoinedToPlatform() {
        return BindingBuilder
                .bind(platformPlayerJoinedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_TICTACTOE_PLAYER_JOINED);
    }

    //BINDINGS - Connect Four Events to Platform
    @Bean
    public Binding bindConnectFourMoveMadeToPlatform() {
        return BindingBuilder
                .bind(platformMoveMadeQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_CONNECTFOUR_MOVE_MADE);
    }

    @Bean
    public Binding bindConnectFourGameEndedToPlatform() {
        return BindingBuilder
                .bind(platformGameEndedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_CONNECTFOUR_GAME_ENDED);
    }

    @Bean
    public Binding bindConnectFourGameStartedToPlatform() {
        return BindingBuilder
                .bind(platformGameStartedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_CONNECTFOUR_GAME_STARTED);
    }

    @Bean
    public Binding bindConnectFourPlayerJoinedToPlatform() {
        return BindingBuilder
                .bind(platformPlayerJoinedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_CONNECTFOUR_PLAYER_JOINED);
    }

    //BINDINGS - Blokus Events to Platform
    @Bean
    public Binding bindBlokusMoveMadeToPlatform() {
        return BindingBuilder
                .bind(platformMoveMadeQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_BLOKUS_MOVE_MADE);
    }

    @Bean
    public Binding bindBlokusGameEndedToPlatform() {
        return BindingBuilder
                .bind(platformGameEndedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_BLOKUS_GAME_ENDED);
    }

    @Bean
    public Binding bindBlokusGameStartedToPlatform() {
        return BindingBuilder
                .bind(platformGameStartedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_BLOKUS_GAME_STARTED);
    }

    //BINDINGS - Game Ended Events to Statistics
    @Bean
    public Binding bindTicTacToeGameEndedToStatistics() {
        return BindingBuilder
                .bind(platformStatisticsQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_TICTACTOE_GAME_ENDED);
    }

    @Bean
    public Binding bindConnectFourGameEndedToStatistics() {
        return BindingBuilder
                .bind(platformStatisticsQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_CONNECTFOUR_GAME_ENDED);
    }

    @Bean
    public Binding bindBlokusGameEndedToStatistics() {
        return BindingBuilder
                .bind(platformStatisticsQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_BLOKUS_GAME_ENDED);
    }

    @Bean
    public Binding bindGoMoveMadeToPlatform() {
        return BindingBuilder
                .bind(platformMoveMadeQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_GO_MOVE_MADE);
    }

    @Bean
    public Binding bindGoGameEndedToPlatform() {
        return BindingBuilder
                .bind(platformGameEndedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_GO_GAME_ENDED);
    }

    @Bean
    public Binding bindGoGameStartedToPlatform() {
        return BindingBuilder
                .bind(platformGameStartedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_GO_GAME_STARTED);
    }

    @Bean
    public Binding bindGoGameEndedToStatistics() {
        return BindingBuilder
                .bind(platformStatisticsQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_GO_GAME_ENDED);
    }

    // BINDINGS - Rolit Events to Platform
    @Bean
    public Binding bindRolitMoveMadeToPlatform() {
        return BindingBuilder
                .bind(platformMoveMadeQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_ROLIT_MOVE_MADE);
    }

    @Bean
    public Binding bindRolitGameEndedToPlatform() {
        return BindingBuilder
                .bind(platformGameEndedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_ROLIT_GAME_ENDED);
    }

    @Bean
    public Binding bindRolitGameStartedToPlatform() {
        return BindingBuilder
                .bind(platformGameStartedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_ROLIT_GAME_STARTED);
    }

    @Bean
    public Binding bindRolitGameEndedToStatistics() {
        return BindingBuilder
                .bind(platformStatisticsQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_ROLIT_GAME_ENDED);
    }

    @Bean
    public Binding bindRolitAchievementAcquiredToPlatform() {
        return BindingBuilder
                .bind(platformAchievementQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_ROLIT_ACHIEVEMENT_ACQUIRED);
    }


    //BINDINGS - Chess Events (External Game via ACL) to Platform
    @Bean
    public Binding bindChessMoveMadeToPlatform() {
        return BindingBuilder
                .bind(platformMoveMadeQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_CHESS_MOVE_MADE);
    }

    @Bean
    public Binding bindChessGameEndedToPlatform() {
        return BindingBuilder
                .bind(platformGameEndedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_CHESS_GAME_ENDED);
    }

    @Bean
    public Binding bindChessGameStartedToPlatform() {
        return BindingBuilder
                .bind(platformGameStartedQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_CHESS_GAME_STARTED);
    }

    @Bean
    public Binding bindChessGameEndedToStatistics() {
        return BindingBuilder
                .bind(platformStatisticsQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_CHESS_GAME_ENDED);
    }

    @Bean
    public Binding bindChessAchievementAcquiredToPlatform() {
        return BindingBuilder
                .bind(platformAchievementQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_CHESS_ACHIEVEMENT_ACQUIRED);
    }

    //BINDINGS - All Events to Analytics (Fanout)
    @Bean
    public Binding bindGameEventsToAnalytics() {
        return BindingBuilder
                .bind(analyticsAllEventsQueue())
                .to(analyticsEventsExchange());
    }

    //BINDING - Achievement Events to Platform
    @Bean
    public Binding bindAchievementAcquiredToPlatform() {
        return BindingBuilder
                .bind(platformAchievementQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_ACHIEVEMENT_ACQUIRED);
    }

    @Bean
    public Binding bindBlokusAchievementAcquiredToPlatform() {
        return BindingBuilder
                .bind(platformAchievementQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_BLOKUS_ACHIEVEMENT_ACQUIRED);
    }

    @Bean
    public Binding bindTicTacToeAchievementAcquiredToPlatform() {
        return BindingBuilder
                .bind(platformAchievementQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_TICTACTOE_ACHIEVEMENT_ACQUIRED);
    }

    @Bean
    public Binding bindGoAchievementAcquiredToPlatform() {
        return BindingBuilder
                .bind(platformAchievementQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_GO_ACHIEVEMENT_ACQUIRED);
    }

    @Bean
    public Binding bindConnectFourAchievementAcquiredToPlatform() {
        return BindingBuilder
                .bind(platformAchievementQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_CONNECTFOUR_ACHIEVEMENT_ACQUIRED);
    }

    // Game Registration Queue and Binding
    @Bean
    public Queue platformGameRegistrationQueue() {
        return new Queue(PLATFORM_GAME_REGISTRATION_QUEUE, true);
    }

    @Bean
    public Binding bindGameRegisteredToPlatform() {
        return BindingBuilder
                .bind(platformGameRegistrationQueue())
                .to(gameEventsExchange())
                .with(ROUTING_KEY_GAME_REGISTERED);
    }
}
