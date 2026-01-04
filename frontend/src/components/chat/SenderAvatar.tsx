import {Avatar} from '@mui/material';
import {useUserProfile} from '../../hooks/useChat';
import React from "react";

interface SenderAvatarProps {
    userId?: string;
    username: string;
    show: boolean;
    onClick?: (e: React.MouseEvent<HTMLElement>) => void;
}

function getAvatarInitial(name: string): string {
    return name?.charAt(0)?.toUpperCase() || '?';
}

export function SenderAvatar({userId, username, show, onClick}: SenderAvatarProps) {
    const {data: senderProfile} = useUserProfile(show ? userId : undefined);

    if (!show) return null;

    if (senderProfile?.avatarUrl) {
        return (
            <img
                src={senderProfile.avatarUrl}
                alt={username}
                onClick={onClick}
                style={{
                    width: 32,
                    height: 32,
                    objectFit: 'cover',
                    borderRadius: 8,
                    cursor: onClick ? 'pointer' : 'default'
                }}
            />
        );
    }

    return (
        <Avatar
            onClick={onClick}
            sx={{
                width: 32,
                height: 32,
                fontSize: '0.875rem',
                cursor: onClick ? 'pointer' : 'default'
            }}
        >
            {getAvatarInitial(username)}
        </Avatar>
    );
}
