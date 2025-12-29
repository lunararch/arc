import {useEffect} from 'react';
import {useQueryClient} from '@tanstack/react-query';
import {lobbyApi} from '../services/lobbyApi'
import {api} from '../services/api';
import {getKeycloak} from '../keycloak';
import {LobbyStatus} from '../types/lobby';
import type {ActiveGame} from '../context/ActiveGameContext';
import {AUTO_START_CHECK_INTERVAL, DEFAULT_MAX_PLAYERS} from '../constants';
import {useProfile} from './useProfile';

export function useAutoStartCheck(lobbyId: string | null, status: LobbyStatus | undefined) {
    const queryClient = useQueryClient();

    useEffect(() => {
        if (!lobbyId) return;
        if (status !== LobbyStatus.WAITING && status !== LobbyStatus.FULL) return;

        const interval = setInterval(async () => {
            try {
                await lobbyApi.checkAutoStart(lobbyId);
                queryClient.invalidateQueries({queryKey: ['lobby', lobbyId]});
            } catch (error) {
                console.error('Error checking auto-start:', error);
            }
        }, AUTO_START_CHECK_INTERVAL);

        return () => clearInterval(interval);
    }, [lobbyId, status, queryClient]);
}

export function useStopPollingOnGameStart(
    status: LobbyStatus | undefined,
    onStop: (shouldStop: boolean) => void
) {
    useEffect(() => {
        if (status === LobbyStatus.IN_PROGRESS || status === LobbyStatus.COMPLETED) {
            onStop(true);
        }
    }, [status, onStop]);
}

export function useGameRedirect(
    lobbyId: string | null,
    gameId: string | undefined,
    status: LobbyStatus | undefined,
    participantIds: string[] | undefined,
    maxPlayers: number | undefined,
    onStartEmbedded?: (game: ActiveGame) => void
) {
    const {data: profile} = useProfile();
    
    useEffect(() => {
        if (!lobbyId || !gameId) return;
        if (status !== LobbyStatus.IN_PROGRESS) return;

        const startGame = async () => {
            try {
                const game = await api.getGameById(gameId);
                const keycloak = getKeycloak();
                const token = keycloak.token;
                const myId = profile?.id || null;

                if (!token) {
                    console.error('No authentication token available for game redirect');
                    return;
                }

                if (onStartEmbedded) {
                    console.log(`[useGameRedirect] Starting ${game.name} in embedded mode`);
                    onStartEmbedded({
                        lobbyId,
                        gameId,
                        gameName: game.name,
                        gameUrl: game.gameUrl,
                        participantIds: participantIds || [],
                        maxPlayers: maxPlayers || DEFAULT_MAX_PLAYERS,
                    });
                    return;
                }

                const participantsParam = participantIds && participantIds.length > 0
                    ? `&participants=${encodeURIComponent(participantIds.join(','))}`
                    : '';
                const myIdParam = myId ? `&myId=${encodeURIComponent(myId)}` : '';
                const maxPlayersParam = maxPlayers ? `&maxPlayers=${maxPlayers}` : '';
                const lobbyIdParam = `&lobbyId=${encodeURIComponent(lobbyId)}`;

                console.log('Redirecting with participants:', participantIds);
                console.log('Participants param:', participantsParam);
                console.log('Max players:', maxPlayers);

                let gameInstanceId = lobbyId;

                const prefixPatterns = ['lobby-', 'game-', 'session-', 'room-'];
                for (const prefix of prefixPatterns) {
                    if (gameInstanceId.startsWith(prefix)) {
                        gameInstanceId = gameInstanceId.substring(prefix.length);
                        break;
                    }
                }

                const gameUrlWithSlash: string = game.gameUrl.endsWith("/") ? game.gameUrl : game.gameUrl + "/";

                const gameUrlMap: Record<string, string> = {
                    [game.name]: `${gameUrlWithSlash}game/${gameInstanceId}?token=${encodeURIComponent(token)}${participantsParam}${myIdParam}${maxPlayersParam}${lobbyIdParam}`,
                };

                const gameUrl = gameUrlMap[game.name] || gameUrlMap[game.name.toLowerCase()] || gameUrlMap[game.name.toUpperCase()];

                if (gameUrl) {
                    console.log(`Redirecting to ${game.name}: ${gameUrl.split('?')[0]}...`);
                    window.location.href = gameUrl;
                } else {
                    console.warn(`No URL mapping found for game: ${game.name} (ID: ${gameId})`);
                }
            } catch (error) {
                console.error('Error fetching game details for redirect:', error);
            }
        };

        startGame();
    }, [lobbyId, gameId, status, participantIds, maxPlayers, onStartEmbedded, profile?.id]);
}
