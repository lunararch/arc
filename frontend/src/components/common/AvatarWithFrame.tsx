import {Avatar, Box, type SxProps, type Theme} from '@mui/material';
import {useCustomization} from '../../hooks';
import React from "react";

interface AvatarWithFrameProps {
    src?: string;
    alt?: string;
    size?: number;
    children?: React.ReactNode;
    sx?: SxProps<Theme>;
}

export function AvatarWithFrame({src, alt, size = 40, children, sx}: AvatarWithFrameProps) {
    const {data: customization} = useCustomization();
    const frameUrl = customization?.frameItem?.assetUrl;

    return (
        <Box sx={{position: 'relative', display: 'inline-block'}}>
            <Avatar
                src={src}
                alt={alt}
                sx={{
                    width: size,
                    height: size,
                    borderRadius: 1,
                    ...sx
                }}
            >
                {children}
            </Avatar>
            {frameUrl && (
                <Box
                    component="img"
                    src={frameUrl}
                    alt="Avatar frame"
                    sx={{
                        position: 'absolute',
                        top: -size * 0.1,
                        left: -size * 0.1,
                        width: size * 1.2,
                        height: size * 1.2,
                        pointerEvents: 'none',
                    }}
                />
            )}
        </Box>
    );
}
