//package be.kdg.ip3.arc.chat.shared;
//
//import org.springframework.util.Assert;
//
//import java.util.Objects;
//import java.util.UUID;
//
//public record GameSessionId(String id) {
//
//    public GameSessionId {
//        Assert.notNull(id, "id must not be null");
//        Assert.hasText(id, "id must not be empty");
//    }
//
//    public static GameSessionId of(String id) {
//        return new GameSessionId(id);
//    }
//
//    public static GameSessionId generate() {
//        return new GameSessionId(UUID.randomUUID().toString());
//    }
//
//    @Override
//    public boolean equals(Object o) {
//        if (o == null || getClass() != o.getClass()) return false;
//        GameSessionId that = (GameSessionId) o;
//        return Objects.equals(id, that.id);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hashCode(id);
//    }
//
//    @Override
//    public String toString() {
//        return id;
//    }
//}
