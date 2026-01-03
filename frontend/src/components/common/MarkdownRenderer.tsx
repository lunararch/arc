import { Box, Typography } from '@mui/material';
import ReactMarkdown from 'react-markdown';

interface MarkdownRendererProps {
  content: string;
}

export const MarkdownRenderer = ({ content }: MarkdownRendererProps) => {
  return (
    <Box
      sx={{
        color: 'text.primary',
        '& h1': {
          fontSize: '2rem',
          fontWeight: 700,
          mt: 3,
          mb: 2,
          pb: 1,
          borderBottom: '2px solid',
          borderColor: 'divider'
        },
        '& h2': {
          fontSize: '1.5rem',
          fontWeight: 600,
          mt: 2.5,
          mb: 1.5,
          color: 'primary.main'
        },
        '& h3': {
          fontSize: '1.25rem',
          fontWeight: 600,
          mt: 2,
          mb: 1,
          color: 'text.primary'
        },
        '& p': {
          mb: 1.5,
          lineHeight: 1.7,
          fontSize: '0.95rem'
        },
        '& ul, & ol': {
          pl: 3,
          mb: 2,
          '& li': {
            mb: 0.5,
            lineHeight: 1.6
          }
        },
        '& code': {
          bgcolor: 'action.hover',
          px: 0.75,
          py: 0.25,
          borderRadius: 1,
          fontSize: '0.875rem',
          fontFamily: 'monospace'
        },
        '& pre': {
          bgcolor: 'action.hover',
          p: 2,
          borderRadius: 1,
          overflow: 'auto',
          mb: 2,
          '& code': {
            bgcolor: 'transparent',
            p: 0
          }
        },
        '& blockquote': {
          borderLeft: '4px solid',
          borderColor: 'primary.main',
          pl: 2,
          ml: 0,
          my: 2,
          fontStyle: 'italic',
          color: 'text.secondary'
        },
        '& strong': {
          fontWeight: 700,
          color: 'text.primary'
        },
        '& em': {
          fontStyle: 'italic'
        },
        '& a': {
          color: 'primary.main',
          textDecoration: 'none',
          '&:hover': {
            textDecoration: 'underline'
          }
        },
        '& hr': {
          my: 3,
          border: 'none',
          borderTop: '1px solid',
          borderColor: 'divider'
        }
      }}
    >
      <ReactMarkdown
        components={{
          h1: ({...props}) => <Typography variant="h4" gutterBottom sx={{
            fontSize: '2rem',
            fontWeight: 700,
            mt: 3,
            mb: 2,
            pb: 1,
            borderBottom: '2px solid',
            borderColor: 'divider'
          }} {...props} />,
          h2: ({...props}) => <Typography variant="h5" gutterBottom sx={{
            fontSize: '1.5rem',
            fontWeight: 600,
            mt: 2.5,
            mb: 1.5,
            color: 'primary.main'
          }} {...props} />,
          h3: ({...props}) => <Typography variant="h6" gutterBottom sx={{
            fontSize: '1.25rem',
            fontWeight: 600,
            mt: 2,
            mb: 1,
            color: 'text.primary'
          }} {...props} />,
          h4: ({...props}) => <Typography variant="subtitle1" gutterBottom sx={{
            fontWeight: 600,
            mt: 1.5,
            mb: 1
          }} {...props} />,
          h5: ({...props}) => <Typography variant="subtitle2" gutterBottom sx={{
            fontWeight: 600,
            mt: 1.5,
            mb: 1
          }} {...props} />,
          h6: ({...props}) => <Typography variant="subtitle2" gutterBottom sx={{
            fontWeight: 600,
            mt: 1.5,
            mb: 1
          }} {...props} />,
          p: ({...props}) => <Typography paragraph sx={{
            mb: 1.5,
            lineHeight: 1.7,
            fontSize: '0.95rem'
          }} {...props} />,
          li: ({...props}) => <Typography component="li" sx={{
            mb: 0.5,
            lineHeight: 1.6
          }} {...props} />,
          ul: ({...props}) => <Typography component="ul" sx={{
            pl: 3,
            mb: 2
          }} {...props} />,
          ol: ({...props}) => <Typography component="ol" sx={{
            pl: 3,
            mb: 2
          }} {...props} />,
          code: ({...props}) => <Typography component="code" sx={{
            bgcolor: 'action.hover',
            px: 0.75,
            py: 0.25,
            borderRadius: 1,
            fontSize: '0.875rem',
            fontFamily: 'monospace'
          }} {...props} />,
          pre: ({...props}) => <Typography component="pre" sx={{
            bgcolor: 'action.hover',
            p: 2,
            borderRadius: 1,
            overflow: 'auto',
            mb: 2,
            '& code': {
              bgcolor: 'transparent',
              p: 0
            }
          }} {...props} />,
          blockquote: ({...props}) => <Typography component="blockquote" sx={{
            borderLeft: '4px solid',
            borderColor: 'primary.main',
            pl: 2,
            ml: 0,
            my: 2,
            fontStyle: 'italic',
            color: 'text.secondary'
          }} {...props} />,
          strong: ({...props}) => <Typography component="strong" sx={{
            fontWeight: 700,
            color: 'text.primary'
          }} {...props} />,
          em: ({...props}) => <Typography component="em" sx={{
            fontStyle: 'italic'
          }} {...props} />,
          a: ({...props}) => <Typography component="a" sx={{
            color: 'primary.main',
            textDecoration: 'none',
            '&:hover': {
              textDecoration: 'underline'
            }
          }} {...props} />,
          hr: ({...props}) => <Typography component="hr" sx={{
            my: 3,
            border: 'none',
            borderTop: '1px solid',
            borderColor: 'divider'
          }} {...props} />
        }}
      >
        {content}
      </ReactMarkdown>
    </Box>
  );
};
