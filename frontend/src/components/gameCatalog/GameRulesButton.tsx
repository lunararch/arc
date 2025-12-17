import React, {useState} from 'react';
import {IconButton, Tooltip} from '@mui/material';
import MenuBookIcon from '@mui/icons-material/MenuBook';
import { api } from '../../services/api';
import { GameRulesModal } from './GameRulesModal';

interface Props {
    gameId: string;
    gameName?: string;
}

export const GameRulesButton = ({ gameId, gameName }: Props) => {
    const [open, setOpen] = useState(false);
    const [rulesText, setRulesText] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);
    const [ignoreBackdrop, setIgnoreBackdrop] = useState(false);

    const openRules = async (e: React.MouseEvent) => {
        e.stopPropagation();
        if (loading) return;
        setOpen(true);
        setIgnoreBackdrop(true);
        setTimeout(() => setIgnoreBackdrop(false), 0);
        setLoading(true);
        try {
            const r = await api.getGameRules(gameId);
            setRulesText(r);
        } catch (err) {
            console.warn('Failed to fetch rules', err);
            setRulesText(null);
        } finally {
            setLoading(false);
        }
    };

    return (
        <>
            <Tooltip title="Rules">
                <IconButton size="small" onClick={openRules} aria-label={`Show rules for ${gameName || gameId}`}>
                    <MenuBookIcon fontSize="small" />
                </IconButton>
            </Tooltip>
            <GameRulesModal open={open} title={`${gameName || 'Game'} - Spelregels`} rules={rulesText} loading={loading} ignoreBackdrop={ignoreBackdrop} onClose={() => { setOpen(false); setRulesText(null); }} />
        </>
    );
};

export default GameRulesButton;
