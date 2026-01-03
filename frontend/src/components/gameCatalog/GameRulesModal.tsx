import Dialog from '@mui/material/Dialog';
import DialogTitle from '@mui/material/DialogTitle';
import DialogContent from '@mui/material/DialogContent';
import IconButton from '@mui/material/IconButton';
import CircularProgress from '@mui/material/CircularProgress';
import Typography from '@mui/material/Typography';
import CloseIcon from '@mui/icons-material/Close';
import {MarkdownRenderer} from '../common/MarkdownRenderer';

interface Props {
    open: boolean;
    title?: string;
    rules?: string | null;
    loading?: boolean;
    ignoreBackdrop?: boolean;
    onClose: () => void;
}

export const GameRulesModal = ({ open, title, rules, loading, ignoreBackdrop, onClose }: Props) => {
    const handleClose = (_event: unknown, reason?: string) => {
        if (ignoreBackdrop && reason === 'backdropClick') return;
        onClose();
    };

    return (
        <Dialog
            open={open}
            onClose={handleClose}
            fullWidth
            maxWidth="md"
            aria-labelledby="game-rules-title"
        >
            <DialogTitle id="game-rules-title"
                         sx={{display: 'flex', alignItems: 'center', justifyContent: 'space-between', pr: 1}}>
                <Typography variant="h6">{title || 'Game Rules'}</Typography>
                <IconButton aria-label="close" onClick={() => onClose()} size="small">
                    <CloseIcon/>
                </IconButton>
            </DialogTitle>
            <DialogContent dividers sx={{bgcolor: 'background.paper', minHeight: 200}}>
                {loading ? (
                    <div style={{display: 'flex', alignItems: 'center', justifyContent: 'center', padding: 24}}>
                        <CircularProgress/>
                    </div>
                ) : rules ? (
                    <MarkdownRenderer content={rules} />
                ) : (
                    <Typography color="text.secondary">No rules available for this game.</Typography>
                )}
            </DialogContent>
        </Dialog>
    );
};
