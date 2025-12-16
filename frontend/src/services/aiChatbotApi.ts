import type { ChatbotRequest, ChatbotResponse } from '../types/aiChatbot';
import { getAuthHeaders } from './api';

const PLATFORM_API_URL = import.meta.env.VITE_API_URL || '/api/platform';

export const aiChatbotApi = {
    chat: async (
        question: string,
        gameName: string = 'go',
        teamNumber: number = 19
    ): Promise<ChatbotResponse> => {
        const request: ChatbotRequest = {
            question,
            team_number: teamNumber,
            game_name: gameName.toUpperCase(),
        };

        const response = await fetch(`${PLATFORM_API_URL}/chatbot/chat`, {
            method: 'POST',
            headers: {
                ...getAuthHeaders(),
            },
            body: JSON.stringify(request),
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(`Chatbot request failed: ${response.status} - ${errorText}`);
        }

        return response.json();
    },
};
