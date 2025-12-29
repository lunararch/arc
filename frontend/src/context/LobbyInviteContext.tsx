import {createContext, type ReactNode, useEffect, useRef, useState} from 'react';
import {useNavigate} from 'react-router-dom';
import {useMutation, useQueryClient} from '@tanstack/react-query';
import {useDeclineInvite, useMyPendingInvites} from '../hooks';
import {lobbyInviteApi} from '../services/lobbyInviteApi';
import LobbyInviteModal from '../components/lobby/LobbyInviteModal';
import type {LobbyInvite} from '../types/lobby';

interface LobbyInviteContextType {
    currentInvite: LobbyInvite | null;
    hasBlockingInvite: boolean;
}

const LobbyInviteContext = createContext<LobbyInviteContextType | undefined>(undefined);

interface LobbyInviteProviderProps {
    children: ReactNode;
}

export function LobbyInviteProvider({children}: LobbyInviteProviderProps) {
    const navigate = useNavigate();
    const queryClient = useQueryClient();
    const [currentInvite, setCurrentInvite] = useState<LobbyInvite | null>(null);
    const shownInviteIds = useRef<Set<string>>(new Set());
    const isFirstLoad = useRef(true);

    const {data: pendingInvites} = useMyPendingInvites();

    const handleAcceptSuccess = (lobbyId: string, gameId: string) => {
        if (currentInvite) {
            shownInviteIds.current.add(currentInvite.id);
        }
        setCurrentInvite(null);
        queryClient.invalidateQueries({queryKey: ['lobbyInvites']});
        queryClient.invalidateQueries({queryKey: ['lobbies']});
        navigate(`/lobby/${gameId}/${lobbyId}`);
    };

    const acceptMutation = useMutation({
        mutationFn: (inviteId: string) => lobbyInviteApi.acceptInvite(inviteId),
        onSuccess: (lobby) => {
            queryClient.invalidateQueries({queryKey: ['lobbyInvites']});
            queryClient.invalidateQueries({queryKey: ['lobby', lobby.lobbyId]});
            queryClient.invalidateQueries({queryKey: ['lobbies']});
            handleAcceptSuccess(lobby.lobbyId, lobby.gameId);
        },
    });

    const declineMutation = useDeclineInvite();

    useEffect(() => {
        if (!pendingInvites || pendingInvites.length === 0) {
            if (isFirstLoad.current) {
                isFirstLoad.current = false;
            }
            return;
        }

        if (isFirstLoad.current) {
            isFirstLoad.current = false;
            const firstInvite = pendingInvites[0];
            if (firstInvite && !currentInvite) {
                setCurrentInvite(firstInvite);
            }
            return;
        }

        const newInvite = pendingInvites.find(invite => !shownInviteIds.current.has(invite.id));

        if (newInvite && !currentInvite) {
            setCurrentInvite(newInvite);
        }
    }, [pendingInvites, currentInvite]);

    const handleAccept = () => {
        if (currentInvite) {
            acceptMutation.mutate(currentInvite.id);
        }
    };

    const handleDecline = () => {
        if (currentInvite) {
            shownInviteIds.current.add(currentInvite.id);
            declineMutation.mutate(currentInvite.id, {
                onSuccess: () => {
                    setCurrentInvite(null);
                    // Check if there are more pending invites to show
                    const nextInvite = pendingInvites?.find(
                        invite => !shownInviteIds.current.has(invite.id)
                    );
                    if (nextInvite) {
                        setCurrentInvite(nextInvite);
                    }
                },
            });
        }
    };

    return (
        <LobbyInviteContext.Provider
            value={{
                currentInvite,
                hasBlockingInvite: !!currentInvite,
            }}
        >
            {children}
            <LobbyInviteModal
                invite={currentInvite}
                onAccept={handleAccept}
                onDecline={handleDecline}
                isAccepting={acceptMutation.isPending}
                isDeclining={declineMutation.isPending}
            />
        </LobbyInviteContext.Provider>
    );
}