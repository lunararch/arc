export interface ChatbotRequest {
    question: string;
    team_number: number;
    game_name: string;
}

export interface ChatbotSource {
    id: number;
    source: string;
    content: string;
}

export interface ChatbotResponse {
    answer: string;
    sources: ChatbotSource[];
}

export interface ChatbotMessage {
    id: string;
    content: string;
    isUser: boolean;
    timestamp: Date;
    sources?: ChatbotSource[];
    isLoading?: boolean;
}
