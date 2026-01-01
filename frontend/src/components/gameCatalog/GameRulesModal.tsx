import Dialog from '@mui/material/Dialog';
import DialogTitle from '@mui/material/DialogTitle';
import DialogContent from '@mui/material/DialogContent';
import IconButton from '@mui/material/IconButton';
import CircularProgress from '@mui/material/CircularProgress';
import Typography from '@mui/material/Typography';
import CloseIcon from '@mui/icons-material/Close';
import ReactMarkdown from 'react-markdown';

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
                    <ReactMarkdown
                        components={{
                            h1: ({...props}) => <Typography variant="h4" gutterBottom {...props} />,
                            h2: ({...props}) => <Typography variant="h5" gutterBottom {...props} />,
                            h3: ({...props}) => <Typography variant="h6" gutterBottom {...props} />,
                            h4: ({...props}) => <Typography variant="subtitle1" gutterBottom {...props} />,
                            h5: ({...props}) => <Typography variant="subtitle2" gutterBottom {...props} />,
                            h6: ({...props}) => <Typography variant="subtitle2" gutterBottom {...props} />,
                            p: ({...props}) => <Typography paragraph {...props} />,
                            li: ({...props}) => <Typography component="li" {...props} />,
                            code: ({...props}) => <Typography component="code" sx={{
                                bgcolor: 'action.hover',
                                px: 0.5,
                                borderRadius: 0.5,
                                fontFamily: 'monospace'
                            }} {...props} />,
                            pre: ({...props}) => <Typography component="pre" sx={{
                                bgcolor: 'action.hover',
                                p: 2,
                                borderRadius: 1,
                                overflow: 'auto',
                                fontFamily: 'monospace'
                            }} {...props} />,
                        }}
                    >
                        {rules}
                    </ReactMarkdown>
                ) : (
                    <Typography color="text.secondary">No rules available for this game.</Typography>
                )}
            </DialogContent>
        </Dialog>
    );
};
