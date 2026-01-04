//package be.kdg.ip3.arc.chatbot.api.dto;
//
//import lombok.Getter;
//
//import java.util.List;
//
//@Getter
//public class ChatbotResponse {
//
//    private String answer;
//    private List<Source> sources;
//
//    public ChatbotResponse() {
//    }
//
//    public ChatbotResponse(String answer, List<Source> sources) {
//        this.answer = answer;
//        this.sources = sources;
//    }
//
//    public String getAnswer() {
//        return answer;
//    }
//
//    public void setAnswer(String answer) {
//        this.answer = answer;
//    }
//
//    public List<Source> getSources() {
//        return sources;
//    }
//
//    public void setSources(List<Source> sources) {
//        this.sources = sources;
//    }
//
//    public static class Source {
//        private int id;
//        private String source;
//        private String content;
//
//        public Source() {
//        }
//
//        public Source(int id, String source, String content) {
//            this.id = id;
//            this.source = source;
//            this.content = content;
//        }
//
//        public void setId(int id) {
//            this.id = id;
//        }
//
//        public void setSource(String source) {
//            this.source = source;
//        }
//
//        public void setContent(String content) {
//            this.content = content;
//        }
//    }
//}
