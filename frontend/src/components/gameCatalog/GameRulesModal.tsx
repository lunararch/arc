import { useEffect } from 'react';
import { createPortal } from 'react-dom';
import './GameRulesModal.css';

interface Props {
    open: boolean;
    title?: string;
    rules?: string | null;
    loading?: boolean;
    ignoreBackdrop?: boolean;
    onClose: () => void;
}

export const GameRulesModal = ({ open, title, rules, loading, ignoreBackdrop, onClose }: Props) => {
    useEffect(() => {
        if (!open) return;
        const prev = document.body.style.overflow;
        document.body.style.overflow = 'hidden';
        return () => { document.body.style.overflow = prev; };
    }, [open]);

    if (!open) return null;

    const handleBackdropClick = () => {
        if (ignoreBackdrop) return;
        onClose();
    };

    const modal = (
        <div className="rules-modal__backdrop" onClick={handleBackdropClick}>
            <div className="rules-modal__panel" onClick={(e) => e.stopPropagation()} role="dialog" aria-modal="true">
                <div className="rules-modal__header">
                    <h2>{title || 'Game Rules'}</h2>
                    <button className="rules-modal__close" onClick={onClose} aria-label="Close">✕</button>
                </div>
                <div className="rules-modal__content">
                    {loading ? (
                        <div>Loading rules…</div>
                    ) : rules ? (
                        <pre className="rules-modal__text">{rules}</pre>
                    ) : (
                        <div>No rules available for this game.</div>
                    )}
                </div>
            </div>
        </div>
    );

    return createPortal(modal, document.body);
};
