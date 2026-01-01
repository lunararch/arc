export interface ChatbotRequest {
    question: string;
    team_number: number;
    game_name: string;
    user_id: string;
}

export interface ChatbotSource {
    id: number;
    source: string;
    content: string;
}

export type ChatbotResponse = string;

export interface ChatbotMessage {
    id: string;
    content: string;
    isUser: boolean;
    timestamp: Date;
    sources?: ChatbotSource[];
    isLoading?: boolean;
}
