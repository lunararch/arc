package be.kdg.ip3.arc.testutil;

import be.kdg.ip3.arc.achievement.domain.Achievement;
import be.kdg.ip3.arc.chat.domain.ChatMessage;
import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.chat.domain.ChatRoomType;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.shared.FriendshipId;
import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import be.kdg.ip3.arc.shop.domain.GamePurchase;

import java.math.BigDecimal;
import java.util.*;

public class TestDataBuilder {

    // Profile Builders

    public static ProfileBuilder aProfile() {
        return new ProfileBuilder();
    }

    public static class ProfileBuilder {
        private String keycloakId = "kc-" + UUID.randomUUID();
        private String username = "testuser";
        private String email = "test@example.com";
        private String displayName = "Test User";
        private String firstName = "Test";
        private String lastName = "User";
        private String avatarUrl = null;
        private String bio = null;

        public ProfileBuilder withKeycloakId(String keycloakId) {
            this.keycloakId = keycloakId;
            return this;
        }

        public ProfileBuilder withUsername(String username) {
            this.username = username;
            return this;
        }

        public ProfileBuilder withEmail(String email) {
            this.email = email;
            return this;
        }

        public ProfileBuilder withDisplayName(String displayName) {
            this.displayName = displayName;
            return this;
        }

        public ProfileBuilder withFirstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public ProfileBuilder withLastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public ProfileBuilder withAvatarUrl(String avatarUrl) {
            this.avatarUrl = avatarUrl;
            return this;
        }

        public ProfileBuilder withBio(String bio) {
            this.bio = bio;
            return this;
        }

        public Profile build() {
            return new Profile(
                    keycloakId,
                    username,
                    email,
                    displayName,
                    firstName,
                    lastName,
                    avatarUrl,
                    bio,
                    ArcDateTime.now(),
                    ArcDateTime.now()
            );
        }
    }

    // Game Builder

    public static GameBuilder aGame() {
        return new GameBuilder();
    }

    public static class GameBuilder {
        private String name = "Test Game";
        private String description = "A test game for testing purposes";
        private String version = "1.0.0";
        private String iconUrl = "https://example.com/icon.png";
        private String gameUrl = "https://example.com/game";
        private List<AchievementDefinition> achievementDefinitions = new ArrayList<>();
        private BigDecimal price = new BigDecimal("9.99");
        private String currency = "EUR";

        public GameBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public GameBuilder withDescription(String description) {
            this.description = description;
            return this;
        }

        public GameBuilder withVersion(String version) {
            this.version = version;
            return this;
        }

        public GameBuilder withIconUrl(String iconUrl) {
            this.iconUrl = iconUrl;
            return this;
        }

        public GameBuilder withGameUrl(String gameUrl) {
            this.gameUrl = gameUrl;
            return this;
        }

        public GameBuilder withAchievementDefinitions(List<AchievementDefinition> definitions) {
            this.achievementDefinitions = definitions;
            return this;
        }

        public GameBuilder withPrice(BigDecimal price) {
            this.price = price;
            return this;
        }

        public GameBuilder withCurrency(String currency) {
            this.currency = currency;
            return this;
        }

        public GameBuilder asTicTacToe() {
            this.name = "Tic-Tac-Toe";
            this.description = "Classic Tic-Tac-Toe game";
            this.gameUrl = "https://localhost:8081";
            return this;
        }

        public GameBuilder asChess() {
            this.name = "Chess";
            this.description = "Classic Chess game";
            this.gameUrl = "https://localhost:8082";
            return this;
        }

        public Game build() {
            return Game.create(name, description, version, iconUrl, gameUrl, achievementDefinitions, price, currency);
        }
    }

    // Lobby Builders

    public static LobbyBuilder aLobby() {
        return new LobbyBuilder();
    }

    public static class LobbyBuilder {
        private GameId gameId = GameId.generate();
        private ProfileId hostUserId = ProfileId.generate();
        private String name = "Test Lobby";
        private int minPlayers = 2;
        private int maxPlayers = 4;

        public LobbyBuilder withGameId(GameId gameId) {
            this.gameId = gameId;
            return this;
        }

        public LobbyBuilder withHostUserId(ProfileId hostUserId) {
            this.hostUserId = hostUserId;
            return this;
        }

        public LobbyBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public LobbyBuilder withMinPlayers(int minPlayers) {
            this.minPlayers = minPlayers;
            return this;
        }

        public LobbyBuilder withMaxPlayers(int maxPlayers) {
            this.maxPlayers = maxPlayers;
            return this;
        }

        public LobbyBuilder forTicTacToe() {
            this.minPlayers = 2;
            this.maxPlayers = 2;
            this.name = "Tic-Tac-Toe Match";
            return this;
        }

        public LobbyBuilder forChess() {
            this.minPlayers = 2;
            this.maxPlayers = 2;
            this.name = "Chess Match";
            return this;
        }

        public Lobby build() {
            return new Lobby(gameId, hostUserId, name, minPlayers, maxPlayers);
        }
    }

    // Achievement Builders

    public static AchievementBuilder anAchievement() {
        return new AchievementBuilder();
    }

    public static class AchievementBuilder {
        private ProfileId profileId = ProfileId.generate();
        private GameId gameId = GameId.generate();
        private String achievementCode = "FIRST_WIN";
        private String description = "Won your first game!";

        public AchievementBuilder withProfileId(ProfileId profileId) {
            this.profileId = profileId;
            return this;
        }

        public AchievementBuilder withGameId(GameId gameId) {
            this.gameId = gameId;
            return this;
        }

        public AchievementBuilder withAchievementCode(String achievementCode) {
            this.achievementCode = achievementCode;
            return this;
        }

        public AchievementBuilder withDescription(String description) {
            this.description = description;
            return this;
        }

        public Achievement build() {
            return new Achievement(profileId, gameId, achievementCode, description);
        }
    }

    // GamePurchase Builders

    public static GamePurchaseBuilder aGamePurchase() {
        return new GamePurchaseBuilder();
    }

    public static class GamePurchaseBuilder {
        private ProfileId profileId = ProfileId.generate();
        private GameId gameId = GameId.generate();
        private java.math.BigDecimal amount = new java.math.BigDecimal("9.99");
        private String currency = "EUR";
        private String stripeSessionId = "cs_test_" + java.util.UUID.randomUUID();

        public GamePurchaseBuilder withProfileId(ProfileId profileId) {
            this.profileId = profileId;
            return this;
        }

        public GamePurchaseBuilder withGameId(GameId gameId) {
            this.gameId = gameId;
            return this;
        }

        public GamePurchaseBuilder withAmount(java.math.BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public GamePurchaseBuilder withCurrency(String currency) {
            this.currency = currency;
            return this;
        }

        public GamePurchaseBuilder withStripeSessionId(String stripeSessionId) {
            this.stripeSessionId = stripeSessionId;
            return this;
        }

        public GamePurchase build() {
            return GamePurchase.create(profileId, gameId, amount, currency, stripeSessionId);
        }

        public GamePurchase buildCompleted() {
            var purchase = build();
            purchase.complete("pi_test_" + java.util.UUID.randomUUID());
            return purchase;
        }
    }

    // Friendship Builders

    public static FriendshipBuilder aFriendship() {
        return new FriendshipBuilder();
    }

    public static class FriendshipBuilder {
        private ProfileId requesterId = ProfileId.generate();
        private ProfileId addresseeId = ProfileId.generate();

        public FriendshipBuilder withRequesterId(ProfileId requesterId) {
            this.requesterId = requesterId;
            return this;
        }

        public FriendshipBuilder withAddresseeId(ProfileId addresseeId) {
            this.addresseeId = addresseeId;
            return this;
        }

        public Friendship build() {
            return Friendship.createRequest(requesterId, addresseeId);
        }

        public Friendship buildAccepted() {
            var friendship = build();
            friendship.accept(addresseeId);
            return friendship;
        }

        public Friendship buildBlocked() {
            return Friendship.createBlock(
                    FriendshipId.generate(), requesterId, addresseeId);
        }
    }

    // ChatRoom Builders

    public static ChatRoomBuilder aChatRoom() {
        return new ChatRoomBuilder();
    }

    public static class ChatRoomBuilder {
        private String name = "Test Chat Room";
        private ChatRoomType type = ChatRoomType.GROUP;
        private LobbyId gameSessionId = null;
        private Set<ProfileId> participantIds = new HashSet<>(
                Set.of(ProfileId.generate(), ProfileId.generate()));

        public ChatRoomBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public ChatRoomBuilder asGameChat(LobbyId gameSessionId) {
            this.type = ChatRoomType.GAME;
            this.gameSessionId = gameSessionId;
            return this;
        }

        public ChatRoomBuilder asDirectChat() {
            this.type = ChatRoomType.DIRECT;
            this.participantIds = new HashSet<>(Set.of(ProfileId.generate(), ProfileId.generate()));
            return this;
        }

        public ChatRoomBuilder asGroupChat() {
            this.type = ChatRoomType.GROUP;
            return this;
        }

        public ChatRoomBuilder withParticipants(Set<ProfileId> participantIds) {
            this.participantIds = new HashSet<>(participantIds);
            return this;
        }

        public ChatRoom build() {
            if (type == ChatRoomType.GAME && gameSessionId == null) {
                gameSessionId = LobbyId.generate();
            }
            return new ChatRoom(name, type, gameSessionId, participantIds);
        }
    }

    // ChatMessage Builders

    public static ChatMessageBuilder aChatMessage() {
        return new ChatMessageBuilder();
    }

    public static class ChatMessageBuilder {
        private ChatRoomId chatRoomId = ChatRoomId.generate();
        private ProfileId senderId = ProfileId.generate();
        private String senderUsername = "testuser";
        private String content = "Test message content";

        public ChatMessageBuilder withChatRoomId(ChatRoomId chatRoomId) {
            this.chatRoomId = chatRoomId;
            return this;
        }

        public ChatMessageBuilder withSenderId(ProfileId senderId) {
            this.senderId = senderId;
            return this;
        }

        public ChatMessageBuilder withSenderUsername(String senderUsername) {
            this.senderUsername = senderUsername;
            return this;
        }

        public ChatMessageBuilder withContent(String content) {
            this.content = content;
            return this;
        }

        public ChatMessage build() {
            return new ChatMessage(chatRoomId, senderId, senderUsername, content);
        }
    }

    // ProfileId Helpers

    public static ProfileId aProfileId() {
        return ProfileId.generate();
    }

    public static ProfileId anAiProfileId() {
        return ProfileId.of("AI");
    }

    public static GameId aGameId() {
        return GameId.generate();
    }

    public static LobbyId aLobbyId() {
        return LobbyId.generate();
    }

    public static ChatRoomId aChatRoomId() {
        return ChatRoomId.generate();
    }
}
